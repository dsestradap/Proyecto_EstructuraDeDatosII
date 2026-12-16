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
    private final String base; // nombre base sin extension
    private final ContenidoMetadata metadata;
    private boolean cambios;
    private final HashMap<Indice, ArbolB> arboles = new HashMap<>();
    //contador de lecturas de registros leidos para metricas
    private int lecturas;
    //tamanio de la cabecera inicial del registro (4-tamanio, 1-estado)
    private static final int TAM_CABECERA_BLOQUE = 5;
    //tamanio de los 4 bytes finales del registro (el tamanio total)
    private static final int TAM_COLA_BLOQUE = 4;
    //indica el estado activo registro
    private static final int MARCA_ACTIVO = 1;
    //estado hueco registro
    private static final int MARCA_HUECO = 0;
    //valida que cuando se carga un CSV no haya errores, 
    private static final int MAX_ERRORES = 0;

    private Archivo(Path carpeta, String base, ContenidoMetadata metadata, boolean cambios) {
        this.carpeta = carpeta;
        this.base = base;
        this.metadata = metadata;
        this.cambios = cambios;
    }

    //metodo que valida el nombre base del archivo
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

    //metodo que crear el archivo .dat
    public static Archivo crear(File carpeta, String nombre) throws ArchivoException {
        String e = validarNombreBase(nombre);
        if (!e.isEmpty()) {
            throw new ArchivoException(e);
        }
        if (carpeta == null || !carpeta.isDirectory()) {
            throw new ArchivoException("La carpeta no existe.");
        }
        Path dir = carpeta.toPath();
        //validar que no haya un archivo con ese nombre para no reescribirlo 
        if (Files.exists(dir.resolve(nombre + ".dat"))) {
            throw new ArchivoException("Ya existe un archivo con ese nombre en esa carpeta.");
        }
        return new Archivo(dir, nombre, new ContenidoMetadata(nombre), true);
    }

    //metodo para abrir archivo .dat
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
        a.reordenarAvailList();
        return a;
    }

    /*metodo que guarda el archivo .dat
    guarda lo que es la metadata y los indices, 
     */
    public void guardar() throws ArchivoException {
        metadata.guardar(rutaDat());
        // limpia la cache arboles para descartar indices eliminados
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
        verificarIndicesAlDia();
    }//cargar indices

    //Si el indice de la llave primaria no tiene tantas llaves como registros acticos, los.idx
    //quedan desfasados(se cerro sin guardar): se recontruye todos desde el .dat
    private void verificarIndicesAlDia() throws ArchivoException {
        Campo pk = metadata.getLlavePrimaria();
        if (pk == null) {
            return;
        }
        for (Indice indice : metadata.getIndices()) {
            if (indice.getCampo().getNombre().equals(pk.getNombre())) {
                ArbolB arbol = arboles.get(indice);
                if (arbol != null && arbol.getRaiz().contarLlaves() != metadata.registrosActivos) {
                    for (Indice ix : metadata.getIndices()) {
                        reconstruirIndice(ix);
                    }
                }
                return;
            }
        }
    }

    //metodo para introducir el registro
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

    /*metodo que introduce los registros al archivo
    1. valida tipos de dato, que la llave primaria no se repita, que no se repitan
    indices unicos, que la llave foranea (si la hay) exista en el archivo padre
    2. convierte valores a bytes, suma los bytes de la cabecera y la cola para 
    conseguir el tamanio necesario del registro, en reserva espacio se encuentra
    un hueco segun la politica, o lo asigna al final de archivo
    3. escribe el registro en el offset calculado, registra la nueva llave 
    e incrementa el contador y devuelve el offset 
     */
    private int introducirEn(RandomAccessFile raf, AvailList avail, String[] valores, HashMap<String, Archivo> cacheRef)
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
        validarLlavesForaneas(valores, cacheRef);
        byte[] payload = codificar(valores);
        int necesario = tamanoBloque(payload);

        long longitudInicial = raf.length();
        // ubicacion[0] offset de donde inicia, ubicacion[1] tamanio total
        int[] ubicacion = reservarEspacio(raf, avail, necesario);
        int offset = ubicacion[0];
        int slot = ubicacion[1];
        boolean vinoDeHueco = offset < longitudInicial;

        try {
            // 1. Insertar primero en todos los índices (con rollback interno si falla alguno)
            agregarLlaves(valores, offset);
            // 2. Escribir el bloque en disco una vez que todas las llaves quedaron indexadas
            escribirBloque(raf, offset, slot, payload);
        } catch (ArchivoException | IOException | RuntimeException ex) {
            // Revertir llaves si el fallo ocurrio al escribir en disco
            try {
                quitarLlaves(valores, offset);
            } catch (Exception ignored) {
            }
            // Devolver el hueco al Avail List o restaurar el tamanio previo del archivo
            if (vinoDeHueco) {
                try {
                    avail.liberar(offset, slot);
                } catch (Exception ignored) {
                }
            } else if (raf.length() != longitudInicial) {
                try {
                    raf.setLength(longitudInicial);
                } catch (Exception ignored) {
                }
            }
            if (ex instanceof ArchivoException) {
                throw (ArchivoException) ex;
            }
            if (ex instanceof IOException) {
                throw (IOException) ex;
            }
            throw new ArchivoException("No se pudo introducir el registro: " + ex.getMessage());
        }

        metadata.registrosActivos++;
        return offset;
    }

    //metodo sobrecargado para cuando el usuario solo introduce un solo registro
    private int introducirEn(RandomAccessFile raf, AvailList avail, String[] valores)
            throws ArchivoException, IOException {
        return introducirEn(raf, avail, valores, new HashMap<>());
    }

    //metodo para buscar de forma exacta 
    public Busqueda buscarPorCampo(Campo campo, String valor) throws ArchivoException {
        try (RandomAccessFile raf = abrirDat("r")) {
            return buscarEn(raf, campo, valor == null ? "" : valor.trim(), null);
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al buscar: " + e.getMessage());
        }
    }

    //metodo para buscar por rango
    public Busqueda buscarPorRango(Campo campo, String desde, String hasta) throws ArchivoException {
        try (RandomAccessFile raf = abrirDat("r")) {
            return buscarEn(raf, campo, desde == null ? "" : desde.trim(), hasta == null ? "" : hasta.trim());
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al buscar: " + e.getMessage());
        }
    }

    //metodo de lectura directa por posicion, recibe offset y salta a el, devuelve campos
    public String[] leerRegistro(int offset) throws ArchivoException {
        try (RandomAccessFile raf = abrirDat("r")) {
            return leerEn(raf, offset);
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al leer el registro: " + e.getMessage());
        }
    }

    /*metodo para modificar un registro
    validaciones de campos de registro, llave primaria, indices duplicados
    valida que no se haya modificado una llave primaria que otros archivos dependen
    de ella, valida que si se cambian los datos de un registro donde tiene una llave 
    foranea de otro, valida que estos nuevos datos esten en el archivo "padre"
    borra primero el registro e introduce el nuevo
     */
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

        if (!v[ipk].equals(actuales[ipk])) {
            verificarSinReferenciasExternas(actuales[ipk]);
        }
        validarLlavesForaneas(v, new HashMap<>());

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

    // metodo para borrar un registro, 
    public void borrarRegistro(int offset) throws ArchivoException {
        try (RandomAccessFile raf = abrirDat("rw")) {
            AvailList avail = new AvailList(raf, metadata);
            String[] valores = leerEn(raf, offset);
            Campo pk = metadata.getLlavePrimaria();
            int ipk = metadata.getCampos().indexOf(pk);
            if (ipk >= 0) {
                verificarSinReferenciasExternas(valores[ipk]);
            }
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

    // metodo que lee max registros para no cargar todo el archivo en memoria
    // desde una posicion en bytes especifica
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

    //metodo para cargar un csv como registros prueba 
    public ResumenCarga cargarCSV(File csv) throws ArchivoException {
        if (csv == null || !csv.isFile()) {
            throw new ArchivoException("El archivo CSV no existe.");
        }
        ResumenCarga resumen = new ResumenCarga();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(csv), StandardCharsets.UTF_8)); RandomAccessFile raf = abrirDat("rw")) {
            ArrayList<String> encabezado = leerFilaCSV(br);
            if (encabezado == null) {
                throw new ArchivoException("El CSV esta vacio");
            }

            int[] col = mapearColumnasCSV(encabezado);
            AvailList avail = new AvailList(raf, metadata);
            int numFila = 1;
            ArrayList<String> fila;
            HashMap<String, Archivo> cacheRef = new HashMap<>();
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
                    introducirEn(raf, avail, normalizar(armarValores(fila, col)), cacheRef);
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

    //metodo para mostrar filas que no son permitidas en el archivo
    private void rechazarFila(ResumenCarga r, int fila, String motivo) {
        r.rechazados++;
        if (r.errores.size() < MAX_ERRORES) {
            r.errores.add("Fila " + fila + ": " + motivo);
        }
    }

    //metodo que lee la fila del csv, parsing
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
        // elimina el caracter invisible del inicio
        if (campos.get(0).startsWith("\uFEFF")) {
            campos.set(0, campos.get(0).substring(1));
        }
        return campos;
    }

    // metodo que conecta cada campo definido en la metadata con el campo del CSV,
    // sin importar el orden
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

    //metodo que arma los valores del registro dependiendo el campo
    // con las filas del csv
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

    /*
    metodo que realiza el cruce de forma paginada con otro archivo,
    por campo, usando el arbol b ajeno o de forma secuencial
     */
    public Pagina cruzarPagina(Archivo otro, Campo propio, Campo ajeno, boolean incluirSinCoincidencia,
            long cursor, int max) throws ArchivoException {
        String err = validarCruce(otro, propio, ajeno);
        if (!err.isEmpty()) {
            throw new ArchivoException(err);
        }
        final int ip = metadata.getCampos().indexOf(propio);
        final int ipOtro = otro.metadata.getCampos().indexOf(ajeno);
        if (ip < 0 || ipOtro < 0) {
            throw new ArchivoException("El campo no pertenece al archivo.");
        }

        // El índice es opcional: si existe se usa; si no, se escanea el archivo ajeno
        Indice ixOtro = otro.metadata.getIndicePorCampo(ajeno);
        final ArbolB arbolOtro = (ixOtro != null) ? otro.getArbol(ixOtro) : null;
        final Campo.Tipo tipoAjeno = ajeno.getTipo();
        final int tamano = max <= 0 ? 20 : max;
        final int columnasOtro = otro.metadata.getCampos().size();
        final Pagina p = new Pagina();

        int lecA0 = lecturas;
        int lecB0 = otro.lecturas;
        int[] nodos = {0};

        try (RandomAccessFile rafA = abrirDat("r"); RandomAccessFile rafB = otro.abrirDat("r")) {
            p.siguiente = escanear(rafA, cursor, (off, v) -> {
                String valor = v[ip].trim();
                ArrayList<String[]> parejas = new ArrayList<>();

                if (!valor.isEmpty()) {
                    try {
                        if (arbolOtro != null) {
                            Llave hallada = arbolOtro.buscar(new Llave(valor, 0));
                            nodos[0] += arbolOtro.getNodosVisitados();
                            if (hallada != null) {
                                parejas.add(otro.leerEn(rafB, hallada.getOffset()));
                            }
                        } else {
                            otro.escanear(rafB, ContenidoMetadata.INICIO_DATOS, (offB, vB) -> {
                                if (!vB[ipOtro].isEmpty() && Campo.comparar(tipoAjeno, vB[ipOtro], valor) == 0) {
                                    parejas.add(vB);
                                }
                                return true;
                            });
                        }
                    } catch (IOException ex) {
                        throw new ArchivoException("Error de lectura al cruzar: " + ex.getMessage());
                    }
                }

                if (!parejas.isEmpty()) {
                    for (String[] pareja : parejas) {
                        String[] fila = new String[v.length + pareja.length];
                        System.arraycopy(v, 0, fila, 0, v.length);
                        System.arraycopy(pareja, 0, fila, v.length, pareja.length);
                        p.filas.add(fila);
                    }
                } else if (incluirSinCoincidencia) {
                    String[] vacia = new String[columnasOtro];
                    java.util.Arrays.fill(vacia, "");
                    String[] fila = new String[v.length + vacia.length];
                    System.arraycopy(v, 0, fila, 0, v.length);
                    System.arraycopy(vacia, 0, fila, v.length, vacia.length);
                    p.filas.add(fila);
                }

                return p.filas.size() < tamano;
            });
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al cruzar: " + e.getMessage());
        }

        p.registrosLeidos = (lecturas - lecA0) + (otro.lecturas - lecB0);
        p.nodosVisitados = nodos[0];
        return p;
    }

    //metodo que genera el archivo cruzado con los campos de ambos archivos
    public Archivo generarArchivoCruce(Archivo otro, Campo propio, Campo ajeno,
            boolean incluirSinCoincidencia, File carpetaDestino, String nombreNuevo) throws ArchivoException {
        String err = validarCruce(otro, propio, ajeno);
        if (!err.isEmpty()) {
            throw new ArchivoException(err);
        }
        final int ip = metadata.getCampos().indexOf(propio);
        final int ipOtro = otro.metadata.getCampos().indexOf(ajeno);
        if (ip < 0 || ipOtro < 0) {
            throw new ArchivoException("El campo no pertenece al archivo.");
        }

        Archivo nuevo = Archivo.crear(carpetaDestino, nombreNuevo);
        ContenidoMetadata metaNuevo = nuevo.getMetadata();
        metaNuevo.setPoliticaFit(this.metadata.getPoliticaFit());

        // 1. Copiar campos del archivo base (conservando su llave primaria)
        Campo pkBase = this.metadata.getLlavePrimaria();
        for (Campo c : this.metadata.getCampos()) {
            boolean esPk = (c == pkBase);
            ArrayList<String> ops = c.getOpciones() == null ? new ArrayList<>() : new ArrayList<>(c.getOpciones());
            Campo copia = new Campo(ops, c.getNombre(), c.getLongitudMaxima(), c.getTipo(),
                    c.isObligatorio(), esPk ? null : c.getValorDefecto());
            String msg = metaNuevo.agregarCampo(copia, esPk);
            if (ContenidoMetadata.esError(msg)) {
                throw new ArchivoException(msg);
            }
        }

        // 2. Copiar campos del archivo ajeno (renombrando si hay choque de nombres)
        String sufijoAjeno = otro.metadata.getNombreArchivo().replaceAll("[^A-Za-z0-9_]", "_");
        for (Campo c : otro.metadata.getCampos()) {
            String nombreCampo = c.getNombre();
            if (metaNuevo.buscarCampo(nombreCampo) != null) {
                String baseNombre = nombreCampo + "_" + sufijoAjeno;
                nombreCampo = baseNombre;
                int n = 2;
                while (metaNuevo.buscarCampo(nombreCampo) != null) {
                    nombreCampo = baseNombre + "_" + (n++);
                }
            }
            boolean obligatorio = !incluirSinCoincidencia && c.isObligatorio();
            ArrayList<String> ops = c.getOpciones() == null ? new ArrayList<>() : new ArrayList<>(c.getOpciones());
            Campo copia = new Campo(ops, nombreCampo, c.getLongitudMaxima(), c.getTipo(),
                    obligatorio, c.getValorDefecto());
            String msg = metaNuevo.agregarCampo(copia, false);
            if (ContenidoMetadata.esError(msg)) {
                throw new ArchivoException(msg);
            }
        }

        // 3. Crear encabezado de 16 KB y el .idx de la llave primaria en disco
        nuevo.guardar();

        Indice ixOtro = otro.metadata.getIndicePorCampo(ajeno);
        final ArbolB arbolOtro = (ixOtro != null) ? otro.getArbol(ixOtro) : null;
        final Campo.Tipo tipoAjeno = ajeno.getTipo();
        final int columnasOtro = otro.metadata.getCampos().size();

        // 4. Recorrer todo el archivo base e insertar cada fila resultante
        try (RandomAccessFile rafA = abrirDat("r"); RandomAccessFile rafB = otro.abrirDat("r"); RandomAccessFile rafNuevo = nuevo.abrirDat("rw")) {

            AvailList availNuevo = new AvailList(rafNuevo, metaNuevo);

            escanear(rafA, ContenidoMetadata.INICIO_DATOS, (off, v) -> {
                String valor = v[ip].trim();
                ArrayList<String[]> parejas = new ArrayList<>();

                if (!valor.isEmpty()) {
                    try {
                        if (arbolOtro != null) {
                            Llave hallada = arbolOtro.buscar(new Llave(valor, 0));
                            if (hallada != null) {
                                parejas.add(otro.leerEn(rafB, hallada.getOffset()));
                            }
                        } else {
                            otro.escanear(rafB, ContenidoMetadata.INICIO_DATOS, (offB, vB) -> {
                                if (!vB[ipOtro].isEmpty() && Campo.comparar(tipoAjeno, vB[ipOtro], valor) == 0) {
                                    parejas.add(vB);
                                }
                                return true;
                            });
                        }
                    } catch (IOException ex) {
                        throw new ArchivoException("Error de lectura durante el cruce: " + ex.getMessage());
                    }
                }

                try {
                    if (!parejas.isEmpty()) {
                        for (String[] pareja : parejas) {
                            String[] fila = new String[v.length + pareja.length];
                            System.arraycopy(v, 0, fila, 0, v.length);
                            System.arraycopy(pareja, 0, fila, v.length, pareja.length);
                            nuevo.introducirEn(rafNuevo, availNuevo, nuevo.normalizar(fila));
                        }
                    } else if (incluirSinCoincidencia) {
                        String[] vacia = new String[columnasOtro];
                        java.util.Arrays.fill(vacia, "");
                        String[] fila = new String[v.length + vacia.length];
                        System.arraycopy(v, 0, fila, 0, v.length);
                        System.arraycopy(vacia, 0, fila, v.length, vacia.length);
                        nuevo.introducirEn(rafNuevo, availNuevo, nuevo.normalizar(fila));
                    }
                } catch (IOException ex) {
                    throw new ArchivoException("Error al escribir registro cruzado: " + ex.getMessage());
                }
                return true;
            });
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al generar el archivo del cruce: " + e.getMessage());
        }

        // 5. Persistir metadata final (registrosActivos) y el árbol B
        nuevo.guardar();
        return nuevo;
    }

    //metodo para obtener los datos del archivo y mostrarlos
    public String obtenerEstadisticasArchivo() throws ArchivoException {
        long tamArchivo = 0;
        try {
            if (Files.exists(rutaDat())) {
                tamArchivo = Files.size(rutaDat());
            }
        } catch (IOException e) {
            throw new ArchivoException("No se pudo leer el tamaño del archivo: " + e.getMessage());
        }

        long tamEncabezado = tamArchivo >= ContenidoMetadata.TAM_ENCABEZADO
                ? ContenidoMetadata.TAM_ENCABEZADO : 0;
        long bytesLibres = metadata.getByteLibres();
        long bytesActivos = Math.max(0, tamArchivo - tamEncabezado - bytesLibres);
        long activos = metadata.getRegistrosActivos();
        long eliminados = metadata.getRegistrosEliminados();
        String pk = metadata.getLlavePrimaria() != null
                ? metadata.getLlavePrimaria().getNombre() : "N/A";

        return "Archivo: " + metadata.getNombreArchivo() + ".dat"
                + "\nPolítica de ajuste: " + metadata.getPoliticaFit()
                + "\nLlave primaria: " + pk
                + "\nCampos: " + metadata.getCampos().size()
                + "\nÍndices: " + metadata.getIndices().size()
                + "\n\nRegistros activos: " + activos
                + "\nRegistros eliminados: " + eliminados
                + "\nTotal registros (histórico): " + (activos + eliminados)
                + "\n\nBytes ocupados (activos): " + bytesActivos + " bytes"
                + "\nBytes libres: " + bytesLibres + " bytes"
                + "\nTamaño de encabezado: " + tamEncabezado + " bytes"
                + "\nTamaño total en disco: " + tamArchivo + " bytes";
    }

    //metodo para obtener los datos del avail list
    public String obtenerResumenAvailList() throws ArchivoException {
        if (!Files.exists(rutaDat())) {
            throw new ArchivoException("El archivo de datod todavia no existe.");
        }
        ArrayList<int[]> huecos;
        double fragmentacion;
        try (RandomAccessFile raf = abrirDat("r")) {
            AvailList avail = new AvailList(raf, metadata);
            huecos = avail.listarHuecos();
            fragmentacion = avail.porcentajeFragmentacion();
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al leer el avail list: " + e.getMessage());
        }
        long total = 0;
        for (int[] h : huecos) {
            total += h[1];
        }
        StringBuilder sb = new StringBuilder();//Constructor para evitar crear muchos Strings
        sb.append("Política de ubicación: ").append(metadata.getPoliticaFit());//muesta la politica
        sb.append("\nSlots disponibles: ").append(huecos.size()); //Muestra la cantidad de huecos
        sb.append("\nEspacio libre total: ").append(total).append(" bytes"); //Muestra la suma calculada
        sb.append(String.format("\nFragmentación: %.2f %%", fragmentacion)); //%.2f se usa para imprimir el numero con 2 decimales
        if (huecos.isEmpty()) {
            sb.append("\n\nNo hay huecos disponibles.");
        } else {
            sb.append("\n\nPrimeros slots (orden real de la lista):");
            for (int i = 0; i < Math.min(5, huecos.size()); i++) {
                sb.append("\n  ").append(i + 1).append(". offset ").append(huecos.get(i)[0])
                        .append(" - ").append(huecos.get(i)[1]).append(" bytes");
            }
            int[] mayor = huecos.get(0), menor = huecos.get(0);
            for (int[] h : huecos) {
                if (h[1] > mayor[1]) {
                    mayor = h;
                }
                if (h[1] < menor[1]) {
                    menor = h;
                }
            }
            sb.append("\n\nSlot más grande:\n  offset ").append(mayor[0]).append(" - ").append(mayor[1]).append(" bytes");
            sb.append("\n\nSlot más pequeño:\n  offset ").append(menor[0]).append(" - ").append(menor[1]).append(" bytes");
        }
        return sb.toString(); //convierte el sb en un string. 
    }

    //metodo que valida el cruce, que los campos sean compatibles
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

    //metodo que verifica que el archivo .dat exista en el disco y lo abre en modo lectura
    // o escritura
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

    //metodo que normaliza los valores de los campos 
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

    //metodo que hace que se fuerce el guardado del encabezado de metadata
    private void persistirEncabezado() throws ArchivoException {
        metadata.guardar(rutaDat());
    }

    //metodo que valida los valores introducidos segun los campos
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

    //metodo que comprueba si existen al menos un registro activo con campo que coincida
    // con el valor que se busca
    private boolean existeValorEn(RandomAccessFile raf, Campo campo, String valor) throws ArchivoException, IOException {
        return !buscarEn(raf, campo, valor, null).offsets.isEmpty();
    }

    //metodo que busca registro por el valor exacto o rango usando el arbol B o secuencial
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
        //metodo que retorna el valor actual del origen de tiempo de la java
        // virtual machine
        b.tiempoNs = System.nanoTime() - t0;
        b.tiempoMs = b.tiempoNs / 1000000.0;
        return b;
    }

    //metodo que valida la busqueda segun el campo seleccionado
    private String validarBusqueda(Campo c, String v) {
        if (v == null || v.isEmpty()) {
            return "Escriba un valor para buscar en " + c.getNombre() + ".";
        }
        return Campo.validarValor(c.getTipo(), c.getLongitudMaxima(), c.getOpciones(), v);
    }

    /*
    metodo de "serializacion" de los valores del registro, que los pone como un arreglo
    de bytes, poniendo a cada campo la longitud de 2 bytes
     */
    private byte[] codificar(String[] valores) throws ArchivoException {
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream out = new java.io.DataOutputStream(bos);
        try {
            for (int i = 0; i < valores.length; i++) {
                //convierte el texto campo a un arreglo de bytes
                //standardCharsets es para las tildes y caracteres especiales 
                byte[] b = valores[i].getBytes(StandardCharsets.UTF_8);
                // 2 bytes 
                if (b.length > 65535) {
                    throw new ArchivoException("El valor del campo " + metadata.getCampos().get(i).getNombre()
                            + " es demasiado largo para guardarlo.");
                }
                //escribe primero el tamanio en bytes del campo y despues el contenido
                out.writeShort(b.length);
                out.write(b);
            }
        } catch (IOException e) {
            throw new ArchivoException("No se pudo armar el registro: " + e.getMessage());
        }
        return bos.toByteArray();
    }

    //metodo que calcula el tamanio del registro segun la cantidad de bytes 
    // cabecera 4 tamanio + 1 estado + x tamanio de registro + 4 tamanio
    private int tamanoBloque(byte[] payload) {
        return Math.max(TAM_CABECERA_BLOQUE + payload.length + TAM_COLA_BLOQUE, metadata.tamanoMinimoHueco);
    }

    //metodo que decodifica los bytes del payload en un arreglo de cadenas leyendo la longitud 
    // de cada campo y validando que el bloque no sea invalido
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

    //metodo que busca en el avail list en un hueco libre con bytes necesarios o lo
    // asigna al final
    private int[] reservarEspacio(RandomAccessFile raf, AvailList avail, int necesario) throws ArchivoException, IOException {
        int off = avail.reservar(necesario);
        if (off >= 0) {
            return new int[]{off, avail.getUltimoTamanoReservado()};
        }
        return new int[]{(int) raf.length(), necesario};
    }

    // metodo en memoria que pone un bloque activo (cabecera de tamanio y estado, payload
    // relleno y boundary tag de tamanio) y lo escribe en el .dat en el offset
    private void escribirBloque(RandomAccessFile raf, int offset, int slot, byte[] payload) throws IOException {
        ByteBuffer bb = ByteBuffer.allocate(slot);
        bb.putInt(slot);
        bb.put((byte) MARCA_ACTIVO);
        bb.put(payload);
        bb.putInt(slot - TAM_COLA_BLOQUE, slot); // boundary tag
        raf.seek(offset);
        raf.write(bb.array());
    }

    //metodo que inserta en cada arbol b del archivo los campos indexados no vacios
    private void agregarLlaves(String[] valores, int offset) throws ArchivoException {
        ArrayList<Campo> cs = metadata.getCampos();
        ArrayList<Indice> insertados = new ArrayList<>();
        try {
            for (Indice ix : metadata.getIndices()) {
                int p = cs.indexOf(ix.getCampo());
                if (p >= 0 && !valores[p].isEmpty()) {
                    if (!getArbol(ix).insertar(new Llave(valores[p], offset))) {
                        throw new ArchivoException("Valor duplicado en el indice unico de " + ix.getCampo().getNombre() + ".");
                    }
                    insertados.add(ix);
                }
            }
        } catch (ArchivoException | RuntimeException ex) {
            for (Indice ix : insertados) {
                int p = cs.indexOf(ix.getCampo());
                try {
                    getArbol(ix).eliminar(new Llave(valores[p], offset));
                } catch (Exception ignored) {
                }
            }
            if (ex instanceof ArchivoException) {
                throw (ArchivoException) ex;
            }
            throw new ArchivoException("Error al indexar el registro: " + ex.getMessage());
        }
    }

    //metodo que recorre de forma secuencial los bloques de .dat si busca de rango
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

    //metodo que se posicion en pos y lee el entero de 4 bytes desde el archivo 
    private int leerInt(RandomAccessFile raf, long pos) throws IOException {
        byte[] b = new byte[4];
        raf.seek(pos);
        raf.readFully(b);
        return ByteBuffer.wrap(b).getInt();
    }

    //metodo que verifica que el tamanio del bloque, su limite con el fin de archivo, 
    // y su estado
    private void validarBloque(long pos, int tam, int marca, long finArchivo) throws ArchivoException {
        if (tam < TAM_CABECERA_BLOQUE + TAM_COLA_BLOQUE || pos + tam > finArchivo
                || (marca != MARCA_ACTIVO && marca != MARCA_HUECO)) {
            throw new ArchivoException("El archivo de datos está dañado en el offset " + pos + ".");
        }
    }

    //metodo que lee los bytes despues de la cabecera del bloque, leyendo el registro
    private String[] leerCuerpo(RandomAccessFile raf, long offset, int tam) throws ArchivoException, IOException {
        byte[] cuerpo = new byte[tam - TAM_CABECERA_BLOQUE];
        raf.readFully(cuerpo);
        lecturas++;
        return decodificar(cuerpo, (int) offset);
    }

    //metodo que valida el offset y la cabecera de un bloque especifico y devuelve los valores 
    // decodificados si esta activo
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

    //metodo que elimina de cada arbol el archivo el campo indexado no vacio
    private void quitarLlaves(String[] valores, int offset) throws ArchivoException {
        ArrayList<Campo> cs = metadata.getCampos();
        for (Indice ix : metadata.getIndices()) {
            int p = cs.indexOf(ix.getCampo());
            if (p >= 0 && !valores[p].isEmpty()) {
                getArbol(ix).eliminar(new Llave(valores[p], offset));
            }
        }
    }

    //metodo que verifica que ningun valo no vacio de los campos indexados exista en el arbol b
    // para evitar duplicados
    private void validarIndicesUnicos(String[] valores) throws ArchivoException {
        ArrayList<Campo> campos = metadata.getCampos();
        for (Indice indice : metadata.getIndices()) {
            int posicion = campos.indexOf(indice.getCampo());
            if (posicion >= 0 && !valores[posicion].isEmpty() && getArbol(indice).buscar(new Llave(valores[posicion], 0)) != null) {
                throw new ArchivoException("Valor duplicado en el indice unico de " + indice.getCampo().getNombre() + ": " + valores[posicion]);
            }
        }
    }

    //metodo que persiste el guardado en disco de los arboles b 
    private void persistirIndices() throws ArchivoException {
        for (Indice indice : metadata.getIndices()) {
            getArbol(indice).guardar(rutaIndice(indice));
        }
    }

    //metodo que declara una llave foranea hacia la llave primaria de otro .dat con validaciones
    public void declararLlaveForanea(Campo campoLocal, File archivoReferenciadoDat) throws ArchivoException {
        if (campoLocal == null || !metadata.getCampos().contains(campoLocal)) {
            throw new ArchivoException("El campo seleccionado no pertenece a este archivo.");
        }
        if (metadata.getLlaveForaneaPorCampo(campoLocal) != null) {
            throw new ArchivoException("El campo " + campoLocal.getNombre() + " ya tiene una llave foránea declarada.");
        }
        if (campoLocal.getTipo() == Campo.Tipo.BOOLEANO || campoLocal.getTipo() == Campo.Tipo.ENUM) {
            throw new ArchivoException("Un campo " + campoLocal.getTipo() + " no puede ser llave foránea.");
        }
        if (archivoReferenciadoDat == null || !archivoReferenciadoDat.isFile()) {
            throw new ArchivoException("El archivo referenciado no existe o no está disponible.");
        }

        Archivo ref = Archivo.abrir(archivoReferenciadoDat);
        ContenidoMetadata metaRef = ref.getMetadata();

        if (metaRef.getNombreArchivo().equalsIgnoreCase(metadata.getNombreArchivo())) {
            throw new ArchivoException("Un archivo no puede referenciarse a sí mismo como llave foránea.");
        }
        Campo pkRef = metaRef.getLlavePrimaria();
        if (pkRef == null) {
            throw new ArchivoException("El archivo referenciado no tiene llave primaria.");
        }
        if (campoLocal.getTipo() != pkRef.getTipo()) {
            throw new ArchivoException("Tipos incompatibles: " + campoLocal.getNombre() + " es "
                    + campoLocal.getTipo() + " y " + metaRef.getNombreArchivo() + "." + pkRef.getNombre()
                    + " es " + pkRef.getTipo() + ".");
        }

        LlaveForanea nuevaFk = new LlaveForanea(campoLocal, metaRef.getNombreArchivo(), pkRef.getNombre());

        // Si ya hay registros activos en este archivo, validar que todos existan en el padre antes de aceptar
        if (metadata.registrosActivos > 0 && Files.exists(rutaDat())) {
            Indice ixPkRef = metaRef.getIndicePorCampo(pkRef);
            if (ixPkRef == null) {
                throw new ArchivoException("El archivo referenciado no tiene índice en su llave primaria.");
            }
            ArbolB arbolPkRef = ref.getArbol(ixPkRef);
            int posLocal = metadata.getCampos().indexOf(campoLocal);
            try (RandomAccessFile raf = abrirDat("r")) {
                escanear(raf, ContenidoMetadata.INICIO_DATOS, (off, v) -> {
                    String val = v[posLocal];
                    if (!val.isEmpty() && arbolPkRef.buscar(new Llave(val, 0)) == null) {
                        throw new ArchivoException("No se puede declarar la llave foránea: el registro existente con "
                                + campoLocal.getNombre() + " = '" + val + "' no existe en "
                                + metaRef.getNombreArchivo() + "." + pkRef.getNombre() + ".");
                    }
                    return true;
                });
            } catch (IOException e) {
                throw new ArchivoException("Error al verificar registros existentes: " + e.getMessage());
            }
        }

        metadata.getLlavesForaneas().add(nuevaFk);
        marcarCambios();
        if (Files.exists(rutaDat())) {
            persistirEncabezado();
        }
    }

    //metodo que elimina la def de llave foranea asociado con el campo indicado y actualiza metadata
    public void eliminarLlaveForanea(Campo campoLocal) throws ArchivoException {
        LlaveForanea fk = metadata.getLlaveForaneaPorCampo(campoLocal);
        if (fk == null) {
            throw new ArchivoException("Este campo no tiene llave foránea.");
        }
        metadata.getLlavesForaneas().remove(fk);
        marcarCambios();
        if (Files.exists(rutaDat())) {
            persistirEncabezado();
        }
    }

    //metodo que comprueba en el arbol b primario de cada archivo padre que los valores
    // foraneos no vacios existan antes de guardar
    private void validarLlavesForaneas(String[] valores, HashMap<String, Archivo> cacheRef) throws ArchivoException {
        if (metadata.getLlavesForaneas().isEmpty()) {
            return;
        }
        ArrayList<Campo> cs = metadata.getCampos();
        for (LlaveForanea fk : metadata.getLlavesForaneas()) {
            int pos = cs.indexOf(fk.getCampoLocal());
            if (pos < 0) {
                continue;
            }
            String val = valores[pos];
            if (val == null || val.isEmpty()) {
                continue; // Si es obligatorio, validarValores ya lo rechazó
            }

            String nombreRef = fk.getArchivoReferenciado();
            Archivo ref = cacheRef.get(nombreRef);
            if (ref == null) {
                Path rutaRef = carpeta.resolve(nombreRef + ".dat");
                if (!Files.exists(rutaRef) || !Files.isRegularFile(rutaRef)) {
                    throw new ArchivoException("Integridad referencial: el archivo referenciado '"
                            + nombreRef + ".dat' no está disponible en la carpeta.");
                }
                try {
                    ref = Archivo.abrir(rutaRef.toFile());
                } catch (ArchivoException ex) {
                    throw new ArchivoException("Integridad referencial: no se pudo abrir el archivo referenciado '"
                            + nombreRef + ".dat': " + ex.getMessage());
                }
                cacheRef.put(nombreRef, ref);
            }

            Campo pkRef = ref.getMetadata().getLlavePrimaria();
            Indice ixPk = (pkRef != null) ? ref.getMetadata().getIndicePorCampo(pkRef) : null;
            if (pkRef == null || ixPk == null) {
                throw new ArchivoException("Integridad referencial: el índice primario de '"
                        + nombreRef + "' no está disponible.");
            }

            ArbolB arbolPk = ref.getArbol(ixPk);
            if (arbolPk.buscar(new Llave(val, 0)) == null) {
                throw new ArchivoException("Integridad referencial: el valor '" + val + "' en "
                        + fk.getCampoLocal().getNombre() + " no existe en "
                        + nombreRef + "." + fk.getCampoReferenciado() + ".");
            }
        }
    }

    //metodo que revisa los demas archivos .dat de la carpeta con llaves foraneas hacia otro archivo
    //para que no se borre o cambie una llave primaria no referenciada
    private void verificarSinReferenciasExternas(String valorPk) throws ArchivoException {
        if (valorPk == null || valorPk.isEmpty() || carpeta == null || !Files.isDirectory(carpeta)) {
            return;
        }
        String miNombre = metadata.getNombreArchivo();
        Path miRuta = rutaDat().toAbsolutePath().normalize();

        java.util.List<Path> archivosDat;
        try (java.util.stream.Stream<Path> stream = Files.list(carpeta)) {
            archivosDat = stream
                    .filter(p -> Files.isRegularFile(p)
                    && p.getFileName().toString().toLowerCase().endsWith(".dat")
                    && !p.toAbsolutePath().normalize().equals(miRuta))
                    .collect(java.util.stream.Collectors.toList());
        } catch (IOException e) {
            throw new ArchivoException("No se pudo revisar referencias en la carpeta: " + e.getMessage());
        }

        for (Path pathHijo : archivosDat) {
            ContenidoMetadata metaHijo;
            try {
                metaHijo = ContenidoMetadata.cargar(pathHijo);
            } catch (ArchivoException ex) {
                continue; // Ignora .dat ajenos al formato MDBM
            }

            for (LlaveForanea fk : metaHijo.getLlavesForaneas()) {
                if (!fk.getArchivoReferenciado().equalsIgnoreCase(miNombre)) {
                    continue;
                }
                Archivo hijo;
                try {
                    hijo = Archivo.abrir(pathHijo.toFile());
                } catch (ArchivoException ex) {
                    throw new ArchivoException("Integridad referencial: no se puede eliminar (" + valorPk
                            + ") porque no se pudo verificar el archivo dependiente '"
                            + metaHijo.getNombreArchivo() + ".dat': " + ex.getMessage());
                }

                Campo campoFk = fk.getCampoLocal();
                int colFk = metaHijo.getCampos().indexOf(campoFk);
                if (colFk < 0) {
                    continue;
                }

                // Si el campo FK tiene índice propio, búsqueda directa O(log n)
                Indice ixFk = metaHijo.getIndicePorCampo(campoFk);
                if (ixFk != null) {
                    if (hijo.getArbol(ixFk).buscar(new Llave(valorPk, 0)) != null) {
                        throw new ArchivoException("Integridad referencial: no se puede eliminar el registro ("
                                + valorPk + ") porque está referenciado en '"
                                + metaHijo.getNombreArchivo() + "." + campoFk.getNombre() + "'.");
                    }
                } else {
                    // Escaneo secuencial deteniéndose en la primera coincidencia
                    final Campo.Tipo tipoFk = campoFk.getTipo();
                    final boolean[] encontrado = {false};
                    try (RandomAccessFile rafHijo = hijo.abrirDat("r")) {
                        hijo.escanear(rafHijo, ContenidoMetadata.INICIO_DATOS, (off, v) -> {
                            if (!v[colFk].isEmpty() && Campo.comparar(tipoFk, v[colFk], valorPk) == 0) {
                                encontrado[0] = true;
                                return false; // Detiene el escaneo de inmediato
                            }
                            return true;
                        });
                    } catch (IOException e) {
                        throw new ArchivoException("Error al verificar referencias en '"
                                + metaHijo.getNombreArchivo() + ".dat': " + e.getMessage());
                    }
                    if (encontrado[0]) {
                        throw new ArchivoException("Integridad referencial: no se puede eliminar el registro ("
                                + valorPk + ") porque está referenciado en '"
                                + metaHijo.getNombreArchivo() + "." + campoFk.getNombre() + "'.");
                    }
                }
            }
        }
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

    //Reordena el avail list en el .dat segun la politica actual de la metadata.
    //Se llama al abrir un archivo (por si su lista quedo en otro orden) y al cambiar 
    //la politica. Si el archivo aun no existe, no hay lista que reordenar.
    private void reordenarAvailList() throws ArchivoException {
        //Archivo recien creado: todavia no hay .dat, asi qeu no hay huecos
        if (!Files.exists(rutaDat())) {
            return;
        }
        boolean cambio; //true si reordenar() modifico puntero o la cabeza
        //Se abre el .dat en lecturas y escritura: try-with-resources lo cierra solo
        try (RandomAccessFile raf = abrirDat("rw")) {
            cambio = new AvailList(raf, metadata).reordenar();
        } catch (IOException e) {
            throw new ArchivoException("Error de disco al reordenar el avail list: " + e.getMessage());
        }
        //Si cambio el orden, la cabeza de la lista pudo cambiar: se guarda en el encabezado
        //del archivo. Se hace despues de cerrar el raf de arriva.
        //Si no hubo cambios, no se escribe nada.
        if (cambio) {
            persistirEncabezado();
        }
    }

    //Cambia la politica de ubicacion del archivo abierto.La lista se reordena de inmediato,
    //porque cada politica necesita un orden distinto para que la busqueda funcione bien. 
    public void cambiarPoliticaFit(ContenidoMetadata.PoliticaFit nueva) throws ArchivoException {
        //Cambia la politica en la metadata (en memoria)
        metadata.setPoliticaFit(nueva);
        //Reacomoda los hueco del .dat para la nueva politica
        reordenarAvailList();
        //Guarda la politica nueva en el encabezado del .dat. Se hace siempre (aunque la lista
        //ya estuviera en orden), porque la politica misma cambio.
        if (Files.exists(rutaDat())) {
            persistirEncabezado();
        }
        //Marca el archivo con cambios pendientes para que "Guardar" y la pregunta
        //al salir lo tomen en cuenta
        marcarCambios();
    }

    //metodo que exporta los registros activos del archivo a csv
    public int exportarCompletoExcel(File destino) throws ArchivoException {
        java.util.List<String> encabezados = new ArrayList<>();
        for (Campo c : metadata.getCampos()) {
            encabezados.add(c.getNombre());
        }

        final int[] total = {0};
        try (java.io.BufferedWriter bw = Files.newBufferedWriter(destino.toPath(), StandardCharsets.UTF_8)) {
            escribirEncabezadoCsv(bw, encabezados);
            if (Files.exists(rutaDat())) {
                try (RandomAccessFile raf = abrirDat("r")) {
                    escanear(raf, ContenidoMetadata.INICIO_DATOS, (off, v) -> {
                        try {
                            escribirFilaCsv(bw, encabezados.size(), v);
                        } catch (IOException e) {
                            throw new ArchivoException("No se pudo escribir el archivo CSV: " + e.getMessage());
                        }
                        total[0]++;
                        return true;
                    });
                }
            }
        } catch (IOException e) {
            throw new ArchivoException("No se pudo escribir el archivo CSV: " + e.getMessage());
        }
        return total[0];
    }

    /**
     * Exporta todos los registros activos del archivo abierto a un arreglo de
     * objetos JSON.
     */
    public int exportarCompletoJSON(File destino) throws ArchivoException {
        java.util.List<String> encabezados = new ArrayList<>();
        java.util.List<Campo.Tipo> tipos = new ArrayList<>();
        for (Campo c : metadata.getCampos()) {
            encabezados.add(c.getNombre());
            tipos.add(c.getTipo());
        }

        final int[] total = {0};
        final boolean[] primero = {true};
        try (java.io.BufferedWriter bw = Files.newBufferedWriter(destino.toPath(), StandardCharsets.UTF_8)) {
            bw.write("[\n");
            if (Files.exists(rutaDat())) {
                try (RandomAccessFile raf = abrirDat("r")) {
                    escanear(raf, ContenidoMetadata.INICIO_DATOS, (off, v) -> {
                        try {
                            if (!primero[0]) {
                                bw.write(",\n");
                            }
                            primero[0] = false;
                            escribirObjetoJson(bw, encabezados, tipos, v);
                        } catch (IOException e) {
                            throw new ArchivoException("No se pudo escribir el archivo JSON: " + e.getMessage());
                        }
                        total[0]++;
                        return true;
                    });
                }
            }
            if (!primero[0]) {
                bw.write("\n");
            }
            bw.write("]\n");
        } catch (IOException e) {
            throw new ArchivoException("No se pudo escribir el archivo JSON: " + e.getMessage());
        }
        return total[0];
    }

    /**
     * Exporta a CSV todas las filas obtenidas previamente en una búsqueda.
     */
    public int exportarBusquedaExcel(File destino, java.util.List<Integer> offsets) throws ArchivoException {
        java.util.List<String> encabezados = new ArrayList<>();
        for (Campo c : metadata.getCampos()) {
            encabezados.add(c.getNombre());
        }

        int total = 0;
        try (java.io.BufferedWriter bw = Files.newBufferedWriter(destino.toPath(), StandardCharsets.UTF_8)) {
            escribirEncabezadoCsv(bw, encabezados);
            if (offsets != null && !offsets.isEmpty() && Files.exists(rutaDat())) {
                try (RandomAccessFile raf = abrirDat("r")) {
                    for (int off : offsets) {
                        String[] fila = leerEn(raf, off);
                        escribirFilaCsv(bw, encabezados.size(), fila);
                        total++;
                    }
                }
            }
        } catch (IOException e) {
            throw new ArchivoException("No se pudo escribir el archivo CSV: " + e.getMessage());
        }
        return total;
    }

    /**
     * Exporta a JSON todas las filas obtenidas previamente en una búsqueda.
     */
    public int exportarBusquedaJSON(File destino, java.util.List<Integer> offsets) throws ArchivoException {
        java.util.List<String> encabezados = new ArrayList<>();
        java.util.List<Campo.Tipo> tipos = new ArrayList<>();
        for (Campo c : metadata.getCampos()) {
            encabezados.add(c.getNombre());
            tipos.add(c.getTipo());
        }

        int total = 0;
        boolean primero = true;
        try (java.io.BufferedWriter bw = Files.newBufferedWriter(destino.toPath(), StandardCharsets.UTF_8)) {
            bw.write("[\n");
            if (offsets != null && !offsets.isEmpty() && Files.exists(rutaDat())) {
                try (RandomAccessFile raf = abrirDat("r")) {
                    for (int off : offsets) {
                        String[] fila = leerEn(raf, off);
                        if (!primero) {
                            bw.write(",\n");
                        }
                        primero = false;
                        escribirObjetoJson(bw, encabezados, tipos, fila);
                        total++;
                    }
                }
            }
            if (!primero) {
                bw.write("\n");
            }
            bw.write("]\n");
        } catch (IOException e) {
            throw new ArchivoException("No se pudo escribir el archivo JSON: " + e.getMessage());
        }
        return total;
    }

    /**
     * Ejecuta el cruce completo entre este archivo y 'otro', exportando el
     * resultado a CSV.
     */
    public int exportarCruceExcel(File destino, Archivo otro, Campo propio, Campo ajeno,
            boolean incluirSinCoincidencia) throws ArchivoException {
        String err = validarCruce(otro, propio, ajeno);
        if (!err.isEmpty()) {
            throw new ArchivoException(err);
        }
        final int ip = metadata.getCampos().indexOf(propio);
        final int ipOtro = otro.metadata.getCampos().indexOf(ajeno);
        if (ip < 0 || ipOtro < 0) {
            throw new ArchivoException("El campo no pertenece al archivo.");
        }

        java.util.List<String> encabezados = new ArrayList<>();
        java.util.List<Campo.Tipo> tipos = new ArrayList<>();
        construirEsquemaCruce(otro, encabezados, tipos);

        Indice ixOtro = otro.metadata.getIndicePorCampo(ajeno);
        final ArbolB arbolOtro = (ixOtro != null) ? otro.getArbol(ixOtro) : null;
        final Campo.Tipo tipoAjeno = ajeno.getTipo();
        final int columnasAjeno = otro.metadata.getCampos().size();
        final int[] total = {0};

        try (java.io.BufferedWriter bw = Files.newBufferedWriter(destino.toPath(), StandardCharsets.UTF_8)) {
            escribirEncabezadoCsv(bw, encabezados);
            if (Files.exists(rutaDat())) {
                try (RandomAccessFile rafA = abrirDat("r"); RandomAccessFile rafB = otro.abrirDat("r")) {
                    escanear(rafA, ContenidoMetadata.INICIO_DATOS, (off, v) -> {
                        String valor = v[ip].trim();
                        final boolean[] tuvoPareja = {false};

                        if (!valor.isEmpty()) {
                            if (arbolOtro != null) {
                                Llave hallada = arbolOtro.buscar(new Llave(valor, 0));
                                if (hallada != null) {
                                    try {
                                        String[] pareja = otro.leerEn(rafB, hallada.getOffset());
                                        escribirFilaCruceCsv(bw, v, pareja, columnasAjeno);
                                    } catch (IOException e) {
                                        throw new ArchivoException("No se pudo escribir el archivo CSV: " + e.getMessage());
                                    }
                                    total[0]++;
                                    tuvoPareja[0] = true;
                                }
                            } else {
                                try {
                                    otro.escanear(rafB, ContenidoMetadata.INICIO_DATOS, (offB, vB) -> {
                                        if (!vB[ipOtro].isEmpty() && Campo.comparar(tipoAjeno, vB[ipOtro], valor) == 0) {
                                            try {
                                                escribirFilaCruceCsv(bw, v, vB, columnasAjeno);
                                            } catch (IOException e) {
                                                throw new ArchivoException("No se pudo escribir el archivo CSV: " + e.getMessage());
                                            }
                                            total[0]++;
                                            tuvoPareja[0] = true;
                                        }
                                        return true;
                                    });
                                } catch (IOException e) {
                                    throw new ArchivoException("Error de lectura al cruzar: " + e.getMessage());
                                }
                            }
                        }

                        if (!tuvoPareja[0] && incluirSinCoincidencia) {
                            try {
                                escribirFilaCruceCsv(bw, v, null, columnasAjeno);
                            } catch (IOException e) {
                                throw new ArchivoException("No se pudo escribir el archivo CSV: " + e.getMessage());
                            }
                            total[0]++;
                        }
                        return true;
                    });
                }
            }
        } catch (IOException e) {
            throw new ArchivoException("No se pudo escribir el archivo CSV: " + e.getMessage());
        }
        return total[0];
    }

    /**
     * Ejecuta el cruce completo entre este archivo y 'otro', exportando el
     * resultado a JSON.
     */
    public int exportarCruceJSON(File destino, Archivo otro, Campo propio, Campo ajeno,
            boolean incluirSinCoincidencia) throws ArchivoException {
        String err = validarCruce(otro, propio, ajeno);
        if (!err.isEmpty()) {
            throw new ArchivoException(err);
        }
        final int ip = metadata.getCampos().indexOf(propio);
        final int ipOtro = otro.metadata.getCampos().indexOf(ajeno);
        if (ip < 0 || ipOtro < 0) {
            throw new ArchivoException("El campo no pertenece al archivo.");
        }

        java.util.List<String> encabezados = new ArrayList<>();
        java.util.List<Campo.Tipo> tipos = new ArrayList<>();
        construirEsquemaCruce(otro, encabezados, tipos);

        Indice ixOtro = otro.metadata.getIndicePorCampo(ajeno);
        final ArbolB arbolOtro = (ixOtro != null) ? otro.getArbol(ixOtro) : null;
        final Campo.Tipo tipoAjeno = ajeno.getTipo();
        final int[] total = {0};
        final boolean[] primero = {true};

        try (java.io.BufferedWriter bw = Files.newBufferedWriter(destino.toPath(), StandardCharsets.UTF_8)) {
            bw.write("[\n");
            if (Files.exists(rutaDat())) {
                try (RandomAccessFile rafA = abrirDat("r"); RandomAccessFile rafB = otro.abrirDat("r")) {
                    escanear(rafA, ContenidoMetadata.INICIO_DATOS, (off, v) -> {
                        String valor = v[ip].trim();
                        final boolean[] tuvoPareja = {false};

                        if (!valor.isEmpty()) {
                            if (arbolOtro != null) {
                                Llave hallada = arbolOtro.buscar(new Llave(valor, 0));
                                if (hallada != null) {
                                    try {
                                        String[] pareja = otro.leerEn(rafB, hallada.getOffset());
                                        if (!primero[0]) {
                                            bw.write(",\n");
                                        }
                                        primero[0] = false;
                                        escribirObjetoCruceJson(bw, encabezados, tipos, v, pareja);
                                    } catch (IOException e) {
                                        throw new ArchivoException("No se pudo escribir el archivo JSON: " + e.getMessage());
                                    }
                                    total[0]++;
                                    tuvoPareja[0] = true;
                                }
                            } else {
                                try {
                                    otro.escanear(rafB, ContenidoMetadata.INICIO_DATOS, (offB, vB) -> {
                                        if (!vB[ipOtro].isEmpty() && Campo.comparar(tipoAjeno, vB[ipOtro], valor) == 0) {
                                            try {
                                                if (!primero[0]) {
                                                    bw.write(",\n");
                                                }
                                                primero[0] = false;
                                                escribirObjetoCruceJson(bw, encabezados, tipos, v, vB);
                                            } catch (IOException e) {
                                                throw new ArchivoException("No se pudo escribir el archivo JSON: " + e.getMessage());
                                            }
                                            total[0]++;
                                            tuvoPareja[0] = true;
                                        }
                                        return true;
                                    });
                                } catch (IOException e) {
                                    throw new ArchivoException("Error de lectura al cruzar: " + e.getMessage());
                                }
                            }
                        }

                        if (!tuvoPareja[0] && incluirSinCoincidencia) {
                            try {
                                if (!primero[0]) {
                                    bw.write(",\n");
                                }
                                primero[0] = false;
                                escribirObjetoCruceJson(bw, encabezados, tipos, v, null);
                            } catch (IOException e) {
                                throw new ArchivoException("No se pudo escribir el archivo JSON: " + e.getMessage());
                            }
                            total[0]++;
                        }
                        return true;
                    });
                }
            }
            if (!primero[0]) {
                bw.write("\n");
            }
            bw.write("]\n");
        } catch (IOException e) {
            throw new ArchivoException("No se pudo escribir el archivo JSON: " + e.getMessage());
        }
        return total[0];
    }

    /**
     * Arma las columnas del resultado de un cruce: primero los campode este archivo
     * y despues del otro archivo. Si un nombre de campo se repite (sin importar mayusculas),
     * al del otro archivo se le agrega como sufijo el nombre de ese archivo. Llena las listas
     * de encabezados y de tipos recibidas.  
     */
    private void construirEsquemaCruce(Archivo otro, java.util.List<String> encabezados,
            java.util.List<Campo.Tipo> tipos) {
        java.util.Set<String> usados = new java.util.HashSet<>();

        for (Campo c : metadata.getCampos()) {
            encabezados.add(c.getNombre());
            tipos.add(c.getTipo());
            usados.add(c.getNombre().toLowerCase());
        }

        String sufijo = otro.metadata.getNombreArchivo();
        for (Campo c : otro.metadata.getCampos()) {
            String nombre = c.getNombre();
            if (usados.contains(nombre.toLowerCase())) {
                nombre = nombre + "_" + sufijo;
            }
            encabezados.add(nombre);
            tipos.add(c.getTipo());
            usados.add(nombre.toLowerCase());
        }
    }

    //metodo que escribe el encabezado para leer los caracteres especiales, y los nombres de las columnas
    private static void escribirEncabezadoCsv(java.io.BufferedWriter bw, java.util.List<String> encabezados)
            throws IOException {
        bw.write('\uFEFF');
        for (int c = 0; c < encabezados.size(); c++) {
            if (c > 0) {
                bw.write(",");
            }
            bw.write(escaparCsv(encabezados.get(c)));
        }
        bw.newLine();
    }
    
    //metodo que escriba la linea csv con los valores recortados de un registro
    private static void escribirFilaCsv(java.io.BufferedWriter bw, int numColumnas, String[] fila)
            throws IOException {
        for (int c = 0; c < numColumnas; c++) {
            if (c > 0) {
                bw.write(",");
            }
            String val = (fila != null && c < fila.length && fila[c] != null) ? fila[c].trim() : "";
            bw.write(escaparCsv(val));
        }
        bw.newLine();
    }
    
    //metodo que escriba una linea csv uniendo la columna del registro base con el cruzado
    private static void escribirFilaCruceCsv(java.io.BufferedWriter bw, String[] base, String[] pareja,
            int columnasAjeno) throws IOException {
        for (int c = 0; c < base.length; c++) {
            if (c > 0) {
                bw.write(",");
            }
            String val = (base[c] != null) ? base[c].trim() : "";
            bw.write(escaparCsv(val));
        }
        for (int c = 0; c < columnasAjeno; c++) {
            bw.write(",");
            String val = (pareja != null && c < pareja.length && pareja[c] != null) ? pareja[c].trim() : "";
            bw.write(escaparCsv(val));
        }
        bw.newLine();
    }
    
    /**
     * Prepara un valor para ponerlo en una celda CSV. Si contiene coma, comillas o 
     * salto de linea, lo encierra entre comillas y duplica las comillas internas.
     * Un valor null se convierte en texto vacio.
     */
    private static String escaparCsv(String val) {
        if (val == null) {
            return "";
        }
        if (val.contains(",") || val.contains("\"") || val.contains("\n") || val.contains("\r")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }
    
    //escribe el objeto json con los pares campo 
    private static void escribirObjetoJson(java.io.BufferedWriter bw, java.util.List<String> encabezados,
            java.util.List<Campo.Tipo> tipos, String[] fila) throws IOException {
        bw.write("  {\n");
        for (int c = 0; c < encabezados.size(); c++) {
            String val = (fila != null && c < fila.length && fila[c] != null) ? fila[c].trim() : "";
            Campo.Tipo tipo = tipos.get(c);
            bw.write("    \"" + escaparJson(encabezados.get(c)) + "\": " + formatearValorJson(val, tipo));
            if (c < encabezados.size() - 1) {
                bw.write(",");
            }
            bw.write("\n");
        }
        bw.write("  }");
    }

    //escribe el objeto json combinando los campsos de los archivos cruzados
    private static void escribirObjetoCruceJson(java.io.BufferedWriter bw, java.util.List<String> encabezados,
            java.util.List<Campo.Tipo> tipos, String[] base, String[] pareja) throws IOException {
        bw.write("  {\n");
        for (int c = 0; c < encabezados.size(); c++) {
            String val;
            if (c < base.length) {
                val = (base[c] != null) ? base[c].trim() : "";
            } else {
                int idxAjeno = c - base.length;
                val = (pareja != null && idxAjeno < pareja.length && pareja[idxAjeno] != null)
                        ? pareja[idxAjeno].trim() : "";
            }
            Campo.Tipo tipo = tipos.get(c);
            bw.write("    \"" + escaparJson(encabezados.get(c)) + "\": " + formatearValorJson(val, tipo));
            if (c < encabezados.size() - 1) {
                bw.write(",");
            }
            bw.write("\n");
        }
        bw.write("  }");
    }
    /**
     * Convierte un valor de texto a su forma en JSON segun el tipo del campo. Vacio pasa a null; los numeros
     * validos y los booleanos reconocidos se escriben sin comillas; todo lo demas se escribe como texto entre 
     * comillas.
     */
    private static String formatearValorJson(String val, Campo.Tipo tipo) {
        if (val.isEmpty()) {
            return "null";
        }
        String t = tipo.name();
        if (t.equals("ENTERO") || t.equals("DECIMAL") || t.equals("REAL") || t.equals("FLOTANTE")) {
            try {
                Double.parseDouble(val);
                return val;
            } catch (NumberFormatException ignored) {
            }
        } else if (t.equals("BOOLEANO")) {
            if (val.equalsIgnoreCase("true") || val.equals("1") || val.equalsIgnoreCase("si") || val.equalsIgnoreCase("sí")) {
                return "true";
            }
            if (val.equalsIgnoreCase("false") || val.equals("0") || val.equalsIgnoreCase("no")) {
                return "false";
            }
        }
        return "\"" + escaparJson(val) + "\"";
    }

    /**
     * Escapa un texto para que sea valido dentro de una cadena JSON: comillas, barra
     * invertida y caracteres especiales (salto de linea, tabulacion, etc.). Los demas 
     * caracteres de control se escriben en formato unicode .
     */
    private static String escaparJson(String s) {
       StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (ch < 0x20) {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
            }
        }
        return sb.toString();
    }
}
