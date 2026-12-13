package Metadata;

import AvailList.AvailList;
import ClasesArbolB.ArbolB;
import ClasesArbolB.Llave;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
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
    private static final int MAX_ERRORES = 0;

    private Archivo(Path carpeta, String base, ContenidoMetadata metadata, boolean cambios) {
        this.carpeta = carpeta;
        this.base = base;
        this.metadata = metadata;
        this.cambios = cambios;
    }

    public static String validarNombreBase(String n) {
        if (n == null || n.isEmpty()) {
            return "El nombre no puede estar vacío.";
        }
        if (n.length() > 100) {
            return "El nombre es demasiado largo.";
        }
        if (!n.matches("[A-Za-z0-9_\\-]+")) {
            return "Use solo letras, números, guion y guion bajo (sin espacios ni acentos).";
        }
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
        for (Indice indice : metadata.getIndices()) {
            ArbolB arbol = getArbol(indice);
            if (arbol.getGrado() != indice.getOrdenArbol()) {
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

    private File rutaIndice(Indice indice) {
        return carpeta.resolve(indice.getNombreArchivo()).toFile();
    }

    private ArbolB crearArbolVacio(Indice indice) throws ArchivoException {
        ArbolB arbol = new ArbolB(indice.getOrdenArbol(), indice.getCampo().getTipo());
        if (!arbol.isValido()) {
            throw new ArchivoException("No se pudo crear el indice de " + indice.getCampo().getNombre() + ".");
        }
        return arbol;
    }

    public ArbolB getArbol(Indice indice) throws ArchivoException {
        ArbolB arbol = arboles.get(indice);
        if (arbol == null) {
            arbol = crearArbolVacio(indice);
            arboles.put(indice, arbol);
        }
        return arbol;
    }

    public void reconstruirIndice(Indice indice) throws ArchivoException {
        final ArbolB nuevo = crearArbolVacio(indice);
        final int ip = metadata.getCampos().indexOf(indice.getCampo());
        if (ip < 0) {
            throw new ArchivoException("El campo del indice no existe en el archivo.");
        }
        if (metadata.registrosActivos > 0 && Files.exists(rutaDat())) {
            try (RandomAccessFile raf = abrirDat("r")) {
                escanear(raf, ContenidoMetadata.INICIO_DATOS, (off, v) -> {
                    if (!v[ip].isEmpty()) {
                        if (!nuevo.insertar(new Llave(v[ip], off))) {
                            throw new ArchivoException("Valor duplicado al reconstruir el indice de "
                                    + indice.getCampo().getNombre() + ": " + v[ip]);
                        }
                    }
                    return true;
                });
            } catch (IOException e) {
                throw new ArchivoException("Error de disco al reconstruir el indice: " + e.getMessage());
            }
        }
        arboles.put(indice, nuevo);
        cambios = true;
    }

    private void cargarIndices() throws ArchivoException {
        arboles.clear();
        for (Indice indice : metadata.getIndices()) {
            File f = rutaIndice(indice);
            if (!f.exists()) {
                reconstruirIndice(indice);
                continue;
            }
            ArbolB arbol = ArbolB.cargar(f, indice.getCampo().getTipo());
            if (arbol.getGrado() != indice.getOrdenArbol()) {
                reconstruirIndice(indice);
            } else {
                arboles.put(indice, arbol);
            }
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
        persistirIndices();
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
        validarIndicesUnicos(valores);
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
        String[] actuales = leerRegistro(offset);
        String[] v = normalizar(nuevos);

        String error = validarValores(v);
        if (!error.isEmpty()) {
            throw new ArchivoException(error);
        }

        Campo pk = metadata.getLlavePrimaria();
        int ipk = metadata.getCampos().indexOf(pk);
        if (!v[ipk].equals(actuales[ipk])) {
            try (RandomAccessFile raf = abrirDat("r")) {
                if (existeValorEn(raf, pk, v[ipk])) {
                    throw new ArchivoException("Ya existe un registro con " + pk.getNombre() + " = " + v[ipk] + ".");
                }
            } catch (IOException e) {
                throw new ArchivoException("Error de disco al validar la llave primaria: " + e.getMessage());
            }
        }

        ArrayList<Campo> campos = metadata.getCampos();
        for (Indice indice : metadata.getIndices()) {
            int pos = campos.indexOf(indice.getCampo());
            if (pos >= 0 && !v[pos].isEmpty() && !v[pos].equals(actuales[pos])) {
                if (getArbol(indice).buscar(new Llave(v[pos], 0)) != null) {
                    throw new ArchivoException("Valor duplicado en el indice unico de "
                            + indice.getCampo().getNombre() + ": " + v[pos]);
                }
            }
        }

        borrarRegistro(offset);
        try {
            introducirRegistro(v);
            metadata.registrosEliminados--;
            persistirEncabezado();
        } catch (ArchivoException ex) {
            introducirRegistro(actuales);
            metadata.registrosEliminados--;
            persistirEncabezado();
            throw ex;
        }

    }

    public void borrarRegistro(int offset) throws ArchivoException {
        try (RandomAccessFile raf = abrirDat("rw")) {
            AvailList avail = new AvailList(raf, metadata);
            String[] valores = leerEn(raf, offset);
            int slot = leerInt(raf, offset);
            quitarLlaves(valores, offset);
            avail.liberar(offset, slot);
            metadata.registrosActivos--;
            metadata.registrosEliminados++;
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al borrar el registro: " + e.getMessage());
        }
        marcarCambios();
        persistirEncabezado();
        persistirIndices();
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
        if (csv == null || !csv.isFile()) {
            throw new ArchivoException("El archivo CSV no existe.");
        }
        ResumenCarga resumen = new ResumenCarga();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(csv), StandardCharsets.UTF_8))) {
            RandomAccessFile raf = abrirDat("rw");
            ArrayList<String> encabezado = leerFilaCSV(br);
            if (encabezado == null) {
                throw new ArchivoException("El CSV esta vacio");
            }

            int[] col = mapearColumnasCSV(encabezado);
            AvailList avail = new AvailList(raf, metadata);
            int numFila = 1;
            ArrayList<String> fila;
            while ((fila = leerFilaCSV(br)) != null) {
                numFila++;
                if (fila.size() == 1 && fila.get(0).trim().isEmpty()) {
                    continue;
                }
                if (fila.size() != encabezado.size()) {
                    rechazarFila(resumen, numFila, "tiene " + fila.size() + " columnas y se esperaban " + encabezado.size() + ".");
                    continue;
                }
                try {
                    introducirEn(raf, avail, normalizar(armarValores(fila, col)));
                    resumen.insertados++;
                } catch (ArchivoException e) {
                    rechazarFila(resumen, numFila, e.getMessage());
                }
            }

        } catch (IOException e) {
            persistirEncabezado();
            throw new ArchivoException("Error al cargar el CSV: " + e.getMessage());
        }
        guardar();
        return resumen;
    }

    private void rechazarFila(ResumenCarga r, int fila, String motivo) {
        r.rechazados++;
        if (r.errores.size() < MAX_ERRORES) {
            r.errores.add("Fila " + fila + ": " + motivo);
        }
    }

    private ArrayList<String> leerFilaCSV(BufferedReader br) throws IOException {
        String linea = br.readLine();
        if (linea == null) {
            return null;
        }
        ArrayList<String> campos = new ArrayList<>();
        String actual = "";
        boolean entreComillas = false;
        int i = 0;
        while (true) {
            if (i >= linea.length()) {
                if (!entreComillas) {
                    break;
                }
                String sig = br.readLine();
                if (sig == null) {
                    break;
                }
                actual += "\n";
                linea = sig;
                i = 0;
                continue;
            }
            char c = linea.charAt(i);
            if (entreComillas) {
                if (c == '"') {
                    if (i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                        actual += '"';
                        i++;
                    } else {
                        entreComillas = false;
                    }
                } else {
                    actual += c;
                }
            } else if (c == '"') {
                entreComillas = true;
            } else if (c == ',') {
                campos.add(actual);
                actual = "";
            } else {
                actual += c;
            }
            i++;
        }
        campos.add(actual);
        if (campos.get(0).startsWith("\uFEFF")) {
            campos.set(0, campos.get(0).substring(1));
        }
        return campos;
    }

    private int[] mapearColumnasCSV(ArrayList<String> encabezado) throws ArchivoException {
        ArrayList<Campo> cs = metadata.getCampos();
        int[] col = new int[cs.size()];
        java.util.Arrays.fill(col, -1);
        for (int j = 0; j < encabezado.size(); j++) {
            String nombre = encabezado.get(j).trim();
            Campo c = metadata.buscarCampo(nombre);
            if (c == null) {
                throw new ArchivoException("La columna \"" + nombre + "\" del CSV no existe en el archivo.");
            }
            int i = cs.indexOf(c);
            if (col[i] != -1) {
                throw new ArchivoException("La columna \"" + nombre + "\" está repetida en el CSV.");
            }
            col[i] = j;
        }
        for (int i = 0; i < cs.size(); i++) {
            Campo c = cs.get(i);
            if (col[i] == -1 && c.isObligatorio() && c.getValorDefecto() == null) {
                throw new ArchivoException("Falta en el CSV la columna obligatoria " + c.getNombre() + ".");
            }
        }
        return col;
    }

    private String[] armarValores(ArrayList<String> fila, int[] col) {
        ArrayList<Campo> cs = metadata.getCampos();
        String[] v = new String[cs.size()];
        for (int i = 0; i < v.length; i++) {
            Campo c = cs.get(i);
            if (col[i] < 0) {
                v[i] = c.getValorDefecto() == null ? "" : c.getValorDefecto();
            } else {
                v[i] = fila.get(col[i]);
                if (c.getTipo() == Campo.Tipo.BOOLEANO) {
                    v[i] = v[i].trim().toLowerCase();
                }
            }
        }//for
        return v;
    }

    public void crearIndice(Campo campo, int orden) throws ArchivoException {
        String msg = metadata.crearIndice(campo, orden);
        if (!ContenidoMetadata.esError(msg)) {
            getArbol(metadata.getIndicePorCampo(campo));
            marcarCambios();
            return;
        }
        if (campo == null || !metadata.getCampos().contains(campo)) {
            throw new ArchivoException("El campo no existe.");
        }
        if (metadata.getIndicePorCampo(campo) != null) {
            throw new ArchivoException("Este campo ya tiene un índice.");
        }
        String errOrden = ContenidoMetadata.validar(orden);
        if (!errOrden.isEmpty()) {
            throw new ArchivoException(errOrden);
        }
        String nombreIdx = metadata.nombreArchivoIndice(campo.getNombre());
        metadata.getIndicesPorBorrar().remove(nombreIdx);
        Indice nuevo = new Indice(campo, orden, nombreIdx);
        metadata.getIndices().add(nuevo);
        try {
            reconstruirIndice(nuevo);
        } catch (ArchivoException ex) {
            metadata.getIndices().remove(nuevo);
            arboles.remove(nuevo);
            throw ex;
        }
    }

    public Pagina cruzarPagina(Archivo otro, Campo propio, Campo ajeno, boolean incluirSinCoincidencia,
            long cursor, int max) throws ArchivoException {
        String err = validarCruce(otro, propio, ajeno);
        if (!err.isEmpty()) {
            throw new ArchivoException(err);
        }
        final int ip = metadata.getCampos().indexOf(propio);
        if (ip < 0 || otro.metadata.getCampos().indexOf(ajeno) < 0) {
            throw new ArchivoException("El campo no pertenece al archivo.");
        }
        Indice ixOtro = otro.metadata.getIndicePorCampo(ajeno);
        if (ixOtro == null) {
            throw new ArchivoException("El archivo " + otro.metadata.getNombreArchivo()
                    + " no tiene indice sobre " + ajeno.getNombre() + ".");
        }
        final ArbolB arbolOtro = otro.getArbol(ixOtro);
        final int tamano = max <= 0 ? 20 : max;
        final int columnasOtro = otro.metadata.getCampos().size();
        final Pagina p = new Pagina();

        int lecA0 = lecturas;
        int lecB0 = otro.lecturas;
        long t0 = System.nanoTime();
        int[] nodos = {0};

        try (RandomAccessFile rafA = abrirDat("r"); RandomAccessFile rafB = otro.abrirDat("r")) {
            p.siguiente = escanear(rafA, cursor, (off, v) -> {
                String valor = v[ip].trim();
                String[] pareja = null;
                if (!valor.isEmpty()) {
                    Llave hallada = arbolOtro.buscar(new Llave(valor, 0));
                    nodos[0] += arbolOtro.getNodosVisitados();
                    if (hallada != null) {
                        try {
                            pareja = otro.leerEn(rafB, hallada.getOffset());
                        } catch (ArchivoException ex) {
                            System.getLogger(Archivo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                        } catch (IOException ex) {
                            System.getLogger(Archivo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                        }
                    }
                }
                if (pareja != null || incluirSinCoincidencia) {
                    if (pareja == null) {
                        pareja = new String[columnasOtro];
                        java.util.Arrays.fill(pareja, "");
                    }
                    String[] fila = new String[v.length + pareja.length];
                    System.arraycopy(v, 0, fila, 0, v.length);
                    System.arraycopy(pareja, 0, fila, v.length, pareja.length);
                    p.filas.add(fila);
                }
                return p.filas.size() < tamano;
            });
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al cruzar: " + e.getMessage());
        }
        p.registrosLeidos = (lecturas - lecA0) + (otro.lecturas - lecB0);
        // opcional: agrega a Pagina los campos nodosVisitados (int) y tiempoMs (double)
        p.nodosVisitados = nodos[0];
        // p.tiempoMs = (System.nanoTime() - t0) / 1000000.0;
        return p;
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
                b.registrosLeidos = 0;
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
        b.tiempoMs = b.tiempoNs / 1000000.0;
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
        int off = avail.reservar(necesario);
        if (off >= 0) {
            return new int[]{off, avail.getUltimoTamanoReservado()};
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
                if (!getArbol(ix).insertar(new Llave(valores[p], offset))) {
                    throw new ArchivoException("Valor duplicado en el indice unico de " + ix.getCampo().getNombre() + ".");
                }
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

    private void validarIndicesUnicos(String[] valores) throws ArchivoException {
        ArrayList<Campo> campos = metadata.getCampos();
        for (Indice indice : metadata.getIndices()) {
            int posicion = campos.indexOf(indice.getCampo());
            if (posicion >= 0 && !valores[posicion].isEmpty() && getArbol(indice).buscar(new Llave(valores[posicion], 0)) != null) {
                throw new ArchivoException("Valor duplicado en el indice unico de " + indice.getCampo().getNombre() + ": " + valores[posicion]);
            }
        }
    }

    private void persistirIndices() throws ArchivoException {
        for (Indice indice : metadata.getIndices()) {
            getArbol(indice).guardar(rutaIndice(indice));
        }
    }
}
