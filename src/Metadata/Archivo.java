package Metadata;

import AvailList.AvailList;
import ClasesArbolB.ArbolB;
import ClasesArbolB.Llave;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;

public class Archivo {
    
    private final Path carpeta;
    private final String base;
    private final ContenidoMetadata metadata;
    private boolean cambios;
    private final HashMap<Indice, ArbolB> arboles = new HashMap<>();
    private int lecturas;
    private static final int TAM_CABECERA_BLOQUE = 5;
    private static final int TAM_COLA_BLOQUE = 4;
    private static final int MARCA_ACTIVO = 1;
    private static final int MARCA_HUECO = 0;

    private Archivo(Path carpeta, String base, ContenidoMetadata metadata, boolean cambios) {
        this.carpeta = carpeta; this.base = base; this.metadata = metadata; this.cambios = cambios;
    }

    public static String validarNombreBase(String n) {
        if (n == null || n.isEmpty()) return "El nombre no puede estar vacío.";
        if (n.length() > 100) return "El nombre es demasiado largo.";
        if (!n.matches("[A-Za-z0-9_\\-]+"))
            return "Use solo letras, números, guion y guion bajo (sin espacios ni acentos).";
        return "";
    }
    
    public static Archivo crear(File carpeta, String nombre) throws ArchivoException {
        String e = validarNombreBase(nombre);
        if (!e.isEmpty()) {
            throw new ArchivoException(e);
        }
        if (carpeta == null || !carpeta.isDirectory()) {
            throw new ArchivoException("La carpeta no existe.");
        }
        Path dir = carpeta.toPath();
        if (Files.exists(dir.resolve(nombre + ".dat"))) {
            throw new ArchivoException("Ya existe un archivo con ese nombre en esa carpeta.");
        }
        return new Archivo(dir, nombre, new ContenidoMetadata(nombre), true);
    }

    public static Archivo abrir(File archivoDat) throws ArchivoException {
        String nombre = archivoDat.getName();
        if (!nombre.endsWith(".dat")) {
            throw new ArchivoException("Seleccione un archivo .dat.");
        }
        String base = nombre.substring(0, nombre.length() - 4);
        Path dir = archivoDat.getAbsoluteFile().getParentFile().toPath();

        ContenidoMetadata m = ContenidoMetadata.cargar(archivoDat.toPath());
        Archivo a = new Archivo(dir, base, m, false);
        a.cargarIndices();
        return a;
    }


    public void guardar() throws ArchivoException {
        metadata.guardar(rutaDat());
        arboles.keySet().retainAll(metadata.getIndices());
        for(Indice indice : metadata.getIndices()){
            ArbolB arbol = getArbol(indice);
            if(arbol.getGrado() != indice.getOrdenArbol()){
                reconstruirIndice(indice);
                arbol = arboles.get(indice);
            }
            arbol.guardar(rutaIndice(indice));
        }
        
        try {
            for (String idx : metadata.indicesPorBorrar) {
                Files.deleteIfExists(carpeta.resolve(idx));
            }
        } catch (IOException e) {
            throw new ArchivoException("No se pudo escribir el archivo de datos: " + e.getMessage());
        }
        metadata.indicesPorBorrar.clear();
        cambios = false;
    }

    public ContenidoMetadata getMetadata() {
        return metadata;
    }

    public Path getCarpeta() {
        return carpeta;
    }

    public boolean hayCambios() {
        return cambios;
    }

    public void marcarCambios() {
        cambios = true;
    }


    public Path rutaDat() {
        return carpeta.resolve(base + ".dat");
    }
    
    private File rutaIndice(Indice indice){
        return carpeta.resolve(indice.getNombreArchivo()).toFile();
    }
    
    private ArbolB crearArbolVacio(Indice indice) throws ArchivoException{
        ArbolB arbol = new ArbolB(indice.getOrdenArbol(), indice.getCampo().getTipo());
        if(!arbol.isValido())
            throw new ArchivoException("No se pudo crear el indice de " + indice.getCampo().getNombre() + ".");
        return arbol;
    }
    
    public ArbolB getArbol(Indice indice) throws ArchivoException{
        ArbolB arbol = arboles.get(indice);
        if(arbol == null){
            arbol = crearArbolVacio(indice);
            arboles.put(indice, arbol);
        }
        return arbol;
    }
    
    public void reconstruirIndice(Indice indice) throws ArchivoException{
        ArbolB nuevo = crearArbolVacio(indice);
        if(metadata.registrosActivos > 0){
            //recorrer .dat registro
            //mandar mensaje de indices reconstruidos
        }
        arboles.put(indice, nuevo);
        cambios = true;
    }
    
    private void cargarIndices() throws ArchivoException{
        arboles.clear();
        for(Indice indice : metadata.getIndices()){
            File f = rutaIndice(indice);
            if(!f.exists()){
                reconstruirIndice(indice);
                continue;
            }
            ArbolB arbol = ArbolB.cargar(f, indice.getCampo().getTipo());
            if(arbol.getGrado() != indice.getOrdenArbol())
                reconstruirIndice(indice);
            else
                arboles.put(indice, arbol);
        }//for
    }//cargar indices
    
    public void introducirRegistro(String[] valores) throws ArchivoException {
         final String[] v = normalizar(valores);
        try (RandomAccessFile raf = abrirDat("rw")) {
            introducirEn(raf, new AvailList(raf, metadata), v);
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al introducir el registro: " + e.getMessage());
        }
        marcarCambios();
        persistirEncabezado();
        throw new ArchivoException("Pendiente de implementar: introducirRegistro.");
    }
    
    private int introducirEn(RandomAccessFile raf, AvailList avail, String[] valores)
            throws ArchivoException, IOException {
        String error = validarValores(valores);
        if (!error.isEmpty()) {
            throw new ArchivoException(error);
        }
        Campo pk = metadata.getLlavePrimaria();
        int ipk = metadata.getCampos().indexOf(pk);
        if (existeValorEn(raf, pk, valores[ipk])) {
            throw new ArchivoException("Ya existe un registro con " + pk.getNombre() + " = " + valores[ipk] + ".");
        }
        byte[] payload = codificar(valores);
        int necesario = tamanoBloque(payload);
        int[] ubicacion = reservarEspacio(raf, avail, necesario);
        escribirBloque(raf, ubicacion[0], ubicacion[1], payload);
        agregarLlaves(valores, ubicacion[0]);
        metadata.registrosActivos++;
        return ubicacion[0];
    }
    
    public Busqueda buscarPorCampo(Campo campo, String valor) throws ArchivoException {
        try (RandomAccessFile raf = abrirDat("r")) {
            return buscarEn(raf, campo, valor == null ? "" : valor.trim(), null);
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al buscar: " + e.getMessage());
        }
    }
    
    public Busqueda buscarPorRango(Campo campo, String desde, String hasta) throws ArchivoException {
        try (RandomAccessFile raf = abrirDat("r")) {
            return buscarEn(raf, campo, desde == null ? "" : desde.trim(), hasta == null ? "" : hasta.trim());
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al buscar: " + e.getMessage());
        }
    }
    
    public String[] leerRegistro(int offset) throws ArchivoException {
            try (RandomAccessFile raf = abrirDat("r")) {
            return leerEn(raf, offset);
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al leer el registro: " + e.getMessage());
        }
    }
    
    public void modificarRegistro(int offset, String[] nuevos) throws ArchivoException {
        throw new ArchivoException("Pendiente de implementar: modificarRegistro.");
    }
    
    public void borrarRegistro(int offset) throws ArchivoException {
        try (RandomAccessFile raf = abrirDat("rw")) {
            AvailList avail = new AvailList(raf, metadata);
            String[] valores = leerEn(raf, offset);
            int slot = leerInt(raf, offset);
            quitarLlaves(valores, offset);
            //avail.liberar(offset, slot); METODO PENDIENTE AVAIL LIST
            metadata.registrosActivos--;
            metadata.registrosEliminados++;
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al borrar el registro: " + e.getMessage());
        }
        marcarCambios();
        persistirEncabezado();
        throw new ArchivoException("Pendiente de implementar: borrarRegistro.");
    }
    
    public Pagina listarPagina(long cursor, int max) throws ArchivoException {
        final Pagina p = new Pagina();
        final int tamano = max <= 0 ? 20 : max;
        if (!Files.exists(rutaDat())) {
            return p;
        }
        int lec0 = lecturas;
        try (RandomAccessFile raf = abrirDat("r")) {
            p.siguiente = escanear(raf, cursor, (off, v) -> {
                p.filas.add(v);
                return p.filas.size() < tamano;
            });
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al listar: " + e.getMessage());
        }
        p.registrosLeidos = lecturas - lec0;
        return p;
    }
    
    public ResumenCarga cargarCSV(File csv) throws ArchivoException {
        throw new ArchivoException("Pendiente de implementar: cargarCSV.");
    }
    
    public void crearIndice(Campo campo, int orden) throws ArchivoException {
        throw new ArchivoException("Pendiente de implementar: crearIndice con registros existentes.");
    }
    
    public Pagina cruzarPagina(Archivo otro, Campo propio, Campo ajeno, boolean incluirSinCoincidencia,
            long cursor, int max) throws ArchivoException {
        throw new ArchivoException("Pendiente de implementar: cruzarPagina.");
    }
    
    public String validarCruce(Archivo otro, Campo propio, Campo ajeno) {
        if (otro == null || propio == null || ajeno == null) {
            return "Seleccione el archivo y el campo de cada lado.";
        }
        Campo.Tipo a = propio.getTipo();
        Campo.Tipo b = ajeno.getTipo();
        boolean numericos = (a == Campo.Tipo.ENTERO || a == Campo.Tipo.DECIMAL)
                && (b == Campo.Tipo.ENTERO || b == Campo.Tipo.DECIMAL);
        if (a != b && !numericos) {
            return "Los campos no son compatibles: " + propio.getNombre() + " es " + a
                    + " y " + ajeno.getNombre() + " es " + b + ".";
        }
        return "";
    }

    private RandomAccessFile abrirDat(String modo) throws ArchivoException {
        if (!Files.exists(rutaDat())) {
            throw new ArchivoException("El archivo todavía no existe en disco. Guárdelo primero.");
        }
        try {
            return new RandomAccessFile(rutaDat().toFile(), modo);
        } catch (IOException e) {
            throw new ArchivoException("No se pudo abrir el archivo de datos: " + e.getMessage());
        }
    }
    
    private String[] normalizar(String[] valores) {
        ArrayList<Campo> cs = metadata.getCampos();
        String[] r = new String[cs.size()];
        for (int i = 0; i < r.length; i++) {
            String v = (valores != null && i < valores.length && valores[i] != null) ? valores[i] : "";
            r[i] = cs.get(i).getTipo() == Campo.Tipo.TEXTO ? v : v.trim();
            if (r[i].trim().isEmpty()) {
                r[i] = "";
            }
        }
        return r;
    }
    
      private void persistirEncabezado() throws ArchivoException {
        metadata.guardar(rutaDat());
    }
      
    private String validarValores(String[] valores) {
        ArrayList<Campo> cs = metadata.getCampos();
        if (valores == null || valores.length != cs.size()) {
            return "La cantidad de valores no coincide con los campos del archivo.";
        }
        for (int i = 0; i < cs.size(); i++) {
            Campo c = cs.get(i);
            String v = valores[i];
            if (v.isEmpty()) {
                if (c.isObligatorio()) {
                    return "El campo " + c.getNombre() + " es obligatorio.";
                }
                continue;
            }
            String e = Campo.validarValor(c.getTipo(), c.getLongitudMaxima(), c.getOpciones(), v);
            if (!e.isEmpty()) {
                return "Campo " + c.getNombre() + ": " + e;
            }
        }
        return "";
    }
    
     private boolean existeValorEn(RandomAccessFile raf, Campo campo, String valor) throws ArchivoException, IOException {
        return !buscarEn(raf, campo, valor, null).offsets.isEmpty();
    }
     
    private Busqueda buscarEn(RandomAccessFile raf, Campo campo, final String desde, String hasta)
            throws ArchivoException, IOException {
        final int ip = metadata.getCampos().indexOf(campo);
        if (ip < 0) {
            throw new ArchivoException("El campo no pertenece a este archivo.");
        }
        String e = validarBusqueda(campo, desde);
        if (e.isEmpty() && hasta != null) {
            e = validarBusqueda(campo, hasta);
        }
        if (!e.isEmpty()) {
            throw new ArchivoException(e);
        }
        final String fin = hasta == null ? desde : hasta;
        final Busqueda b = new Busqueda();
        long t0 = System.nanoTime();
        int lec0 = lecturas;

        Indice ix = metadata.getIndicePorCampo(campo);
        try {
            if (ix != null) {
                ArbolB arbol = getArbol(ix);
                ArrayList<Llave> r = arbol.buscarRango(new Llave(desde, Integer.MIN_VALUE),
                        new Llave(fin, Integer.MAX_VALUE));
                b.usoIndice = true;
                b.nodosVisitados = arbol.getNodosVisitados();
                for (Llave l : r) {
                    b.offsets.add(l.getOffset());
                }
                b.registrosLeidos = b.offsets.size();
            } else {
                final Campo.Tipo tipo = campo.getTipo();
                escanear(raf, ContenidoMetadata.INICIO_DATOS, (off, v) -> {
                    String x = v[ip];
                    if (x.isEmpty()) {
                        return true;
                    }
                    if (Campo.comparar(tipo, x, desde) >= 0 && Campo.comparar(tipo, x, fin) <= 0) {
                        b.offsets.add(off);
                    }
                    return true;
                });
                b.registrosLeidos = lecturas - lec0;
            }
        } catch (RuntimeException ex) {
            throw new ArchivoException("No se pudo comparar el valor buscado con los datos del campo " + campo.getNombre() + ".");
        }
        b.tiempoNs = System.nanoTime() - t0;
        b.tiempoMs = b.tiempoNs / 1000000;
        return b;
    }
    
    private String validarBusqueda(Campo c, String v) {
        if (v == null || v.isEmpty()) {
            return "Escriba un valor para buscar en " + c.getNombre() + ".";
        }
        return Campo.validarValor(c.getTipo(), c.getLongitudMaxima(), c.getOpciones(), v);
    }

    private byte[] codificar(String[] valores) throws ArchivoException {
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream out = new java.io.DataOutputStream(bos);
        try {
            for (int i = 0; i < valores.length; i++) {
                byte[] b = valores[i].getBytes(StandardCharsets.UTF_8);
                if (b.length > 65535) {
                    throw new ArchivoException("El valor del campo " + metadata.getCampos().get(i).getNombre()
                            + " es demasiado largo para guardarlo.");
                }
                out.writeShort(b.length);
                out.write(b);
            }
        } catch (IOException e) {
            throw new ArchivoException("No se pudo armar el registro: " + e.getMessage());
        }
        return bos.toByteArray();
    }

    private int tamanoBloque(byte[] payload) {
        return Math.max(TAM_CABECERA_BLOQUE + payload.length + TAM_COLA_BLOQUE, metadata.tamanoMinimoHueco);
    }
    
    private String[] decodificar(byte[] cuerpo, int offset) throws ArchivoException {
        ArrayList<Campo> cs = metadata.getCampos();
        String[] valores = new String[cs.size()];
        ByteBuffer bb = ByteBuffer.wrap(cuerpo);
        for (int i = 0; i < valores.length; i++) {
            if (bb.remaining() < 2) {
                throw new ArchivoException("Registro dañado en el offset " + offset + ".");
            }
            int len = bb.getShort() & 0xFFFF;
            if (len > bb.remaining()) {
                throw new ArchivoException("Registro dañado en el offset " + offset + ".");
            }
            byte[] b = new byte[len];
            bb.get(b);
            valores[i] = new String(b, StandardCharsets.UTF_8);
        }
        return valores;
    }
    
    private int[] reservarEspacio(RandomAccessFile raf, AvailList avail, int necesario) throws ArchivoException, IOException {
        int off = avail.reservar(necesario); // METODO DE AVAIL PENDIENTE
        if (off >= 0) {
            return new int[]{off, leerInt(raf, off)};
        }
        return new int[]{(int) raf.length(), necesario};
    }

    private void escribirBloque(RandomAccessFile raf, int offset, int slot, byte[] payload) throws IOException {
        ByteBuffer bb = ByteBuffer.allocate(slot);
        bb.putInt(slot);
        bb.put((byte) MARCA_ACTIVO);
        bb.put(payload);
        bb.putInt(slot - TAM_COLA_BLOQUE, slot); // boundary tag
        raf.seek(offset);
        raf.write(bb.array());
    }
    
    private void agregarLlaves(String[] valores, int offset) throws ArchivoException {
        ArrayList<Campo> cs = metadata.getCampos();
        for (Indice ix : metadata.getIndices()) {
            int p = cs.indexOf(ix.getCampo());
            if (p >= 0 && !valores[p].isEmpty()) {
                getArbol(ix).insertar(new Llave(valores[p], offset));
            }
        }
    }
    
    private long escanear(RandomAccessFile raf, long desde, VisitanteRegistro visitante) throws ArchivoException, IOException {
        long fin = raf.length();
        long pos = Math.max(desde, ContenidoMetadata.INICIO_DATOS);
        byte[] h = new byte[TAM_CABECERA_BLOQUE];
        boolean detenido = false;
        while (pos < fin) {
            raf.seek(pos);
            raf.readFully(h);
            int tam = ByteBuffer.wrap(h).getInt();
            int marca = h[4];
            validarBloque(pos, tam, marca, fin);
            if (marca == MARCA_ACTIVO) {
                if (detenido) {
                    return pos; // siguiente registro activo
                }
                String[] valores = leerCuerpo(raf, pos, tam);
                if (!visitante.visitar((int) pos, valores)) {
                    detenido = true;
                }
            }
            pos += tam;
        }
        return -1;
    }
    
    private int leerInt(RandomAccessFile raf, long pos) throws IOException {
        byte[] b = new byte[4];
        raf.seek(pos);
        raf.readFully(b);
        return ByteBuffer.wrap(b).getInt();
    }
    
    private void validarBloque(long pos, int tam, int marca, long finArchivo) throws ArchivoException {
        if (tam < TAM_CABECERA_BLOQUE + TAM_COLA_BLOQUE || pos + tam > finArchivo
                || (marca != MARCA_ACTIVO && marca != MARCA_HUECO)) {
            throw new ArchivoException("El archivo de datos está dañado en el offset " + pos + ".");
        }
    }
    
    private String[] leerCuerpo(RandomAccessFile raf, long offset, int tam) throws ArchivoException, IOException {
        byte[] cuerpo = new byte[tam - TAM_CABECERA_BLOQUE];
        raf.readFully(cuerpo);
        lecturas++;
        return decodificar(cuerpo, (int) offset);
    }
    
    private String[] leerEn(RandomAccessFile raf, int offset) throws ArchivoException, IOException {
        if (offset < ContenidoMetadata.INICIO_DATOS || offset + TAM_CABECERA_BLOQUE > raf.length()) {
            throw new ArchivoException("Offset inválido: " + offset + ".");
        }
        raf.seek(offset);
        byte[] h = new byte[TAM_CABECERA_BLOQUE];
        raf.readFully(h);
        int tam = ByteBuffer.wrap(h).getInt();
        int marca = h[4];
        validarBloque(offset, tam, marca, raf.length());
        if (marca != MARCA_ACTIVO) {
            throw new ArchivoException("El offset " + offset + " no es un registro activo.");
        }
        return leerCuerpo(raf, offset, tam);
    }
    
    private void quitarLlaves(String[] valores, int offset) throws ArchivoException {
        ArrayList<Campo> cs = metadata.getCampos();
        for (Indice ix : metadata.getIndices()) {
            int p = cs.indexOf(ix.getCampo());
            if (p >= 0 && !valores[p].isEmpty()) {
                getArbol(ix).eliminar(new Llave(valores[p], offset));
            }
        }
    }
}
