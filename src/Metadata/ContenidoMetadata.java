package Metadata;

import Metadata.Campo;
import java.nio.file.Path;
import java.util.ArrayList;

public class ContenidoMetadata {

    //atributos de contenido metadata
    /* firma, nombreArchivo, version, tamanio de encabezado en bytes,
    posicion de donde inician los datos en bytes, prefijo de los primeros 10
    bytes fijos, cabeza de avail list, tamanio minimo que puede tener un hueco
    lista de campos del archivo, campo llave primaria, lista de campos indexados,
    lista de llavesForaneas, orden defecto del arbol
    */
    
    static final byte[] FIRMA = {'M', 'D', 'B', 'M'};
    String nombreArchivo = "";
    static final int VERSION_ACTUAL = 2;
    public static final int TAM_ENCABEZADO = 16384; //bytes
    public static final int INICIO_DATOS = TAM_ENCABEZADO;
    private static final int PREFIJO = 10;
    int versionFormato = VERSION_ACTUAL;
    int cabeza = -1;
    int tamanoMinimoHueco = 24;
    ArrayList<Campo> campos = new ArrayList<>();
    Campo llavePrimaria;
    ArrayList<Indice> indices = new ArrayList<>();
    ArrayList<LlaveForanea> llavesForaneas = new ArrayList<>();
    public static final int ORDEN_DEFECTO = 6;

    /*
    tipo de politica para el avail list, contadores de activos,
    eliminados, bytes libres, lista de indices por borrar (cola pendiente 
    con los nombres de los archivos .idx de los indices eliminados en el programa
    para eliminarlos del disco al guardar la metadata)
    */
    public enum PoliticaFit {
        FIRSTFIT, BESTFIT, WORSTFIT
    };
    PoliticaFit politicaFit = PoliticaFit.FIRSTFIT;
    long registrosActivos;
    long registrosEliminados;
    long byteLibres;
    final ArrayList<String> indicesPorBorrar = new ArrayList<>();

    public ContenidoMetadata() {
    }

    public ContenidoMetadata(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    //validacion del nombre del campo sin caracteres invalidos, o que un campo con ese nombre exista
    private String validarNombre(String nombre, Campo campoNuevo) {
        if (nombre == null || nombre.isBlank() || nombre.isEmpty()) {
            return "Error. El nombre no puede estar vacio.";
        }
        if (!nombre.matches("[A-Za-z][A-Za-z0-9_]*")) {
            return "Error. Use solo letras, números y guion bajo (sin espacios ni acentos), y debe empezar con una letra.";
        }
        for (Campo c : campos) {
            if (c != campoNuevo && c.getNombre().equalsIgnoreCase(nombre)) {
                return "Error. Este campo ya ha sido agregado";
            }
        }
        return "";
    }

    //metodo para agregarCampo
    public String agregarCampo(Campo campoNuevo, boolean esLlavePrimaria) {
        //valida que no se pueda agregar campos si ya hay registros activos
        if (registrosActivos > 0) {
            return "Error. No se pueden agregar ni modificar campos cuando ya existen registros en el archivo.";
        }
        String errorValidarNombre = validarNombre(campoNuevo.nombre, campoNuevo);
        if (!errorValidarNombre.isEmpty()) {
            return errorValidarNombre;
        }

        if (campoNuevo.getTipo() == null) {
            return "Error. Ingrese un tipo de dato";
        }
        if (campoNuevo.getTipo() == Campo.Tipo.TEXTO) {
            //65535 es el numero mas grande que cabe en 16 bits
            if (campoNuevo.getLongitudMaxima() < 1 || campoNuevo.getLongitudMaxima() > 65535) {
                return "Error. Ingrese una longitud valida.";
            }
        } else if (campoNuevo.getLongitudMaxima() != 0) {
            return "Error. Solo el tipo texto tiene longitud maxima.";
        }
        if (campoNuevo.getTipo() == Campo.Tipo.ENUM) {
            String errorOpciones = validarOpcionesEnum(campoNuevo.getOpciones());
            if (!errorOpciones.isEmpty()) {
                return errorOpciones;
            }
            ArrayList<String> limpias = new ArrayList<>();
            for (String op : campoNuevo.getOpciones()) {
                limpias.add(op.trim());
            }
            campoNuevo.setOpciones(limpias);
        }
        String errorValidarValor = Campo.validarValor(campoNuevo.getTipo(), campoNuevo.getLongitudMaxima(), campoNuevo.getOpciones(), campoNuevo.getValorDefecto());
        if (!errorValidarValor.isEmpty()) {
            return "Error. " + errorValidarValor;
        }

        //registros activos
        if (esLlavePrimaria) {
            if (llavePrimaria != null) {
                return "Error. Este archivo ya tiene llave primaria. Si desea cambiarla la llave primaria, agrege el campo y utilice el menu campos.";
            }
            if (campoNuevo.getTipo() == Campo.Tipo.BOOLEANO) {
                return "Error. Este campo no puede ser la llave primaria.";
            }
            if (campoNuevo.getTipo() == Campo.Tipo.ENUM) {
                return "Error. Este campo no puede ser la llave primaria.";
            }
            if (campoNuevo.getValorDefecto() != null) {
                return "Error. La llave primaria no puede tener valor por defecto.";
            }
        }
        campos.add(campoNuevo);
        if (esLlavePrimaria) {
            campoNuevo.setObligatorio(true);
            llavePrimaria = campoNuevo;
            indiceLlavePrimaria(campoNuevo);
        }
        return "Campo agregado correctamente.";
    }

    //metodo de renombrar campo con mismas validaciones
    public String renombrarCampo(Campo campo, String nombreNuevo) {
        if (registrosActivos > 0) {
            return "Error. No se pueden agregar ni modificar campos cuando ya existen registros en el archivo.";
        }
        if (campo == null || !campos.contains(campo)) {
            return "Error. Este campo no existe.";
        }
        if (nombreNuevo == null || nombreNuevo.isBlank() || nombreNuevo.isEmpty()) {
            return "Error. Ingrese un nombre valido.";
        }
        nombreNuevo = nombreNuevo.trim();
        if (nombreNuevo.equalsIgnoreCase(campo.getNombre())) {
            return "Error. El nombre nuevo es igual al actual.";
        }
        String errorNombre = validarNombre(nombreNuevo, campo);
        if (!errorNombre.isEmpty()) {
            return errorNombre;
        }
        for (int i = 0; i < campos.size(); i++) {
            if (nombreNuevo.equalsIgnoreCase(campos.get(i).getNombre())) {
                return "Error. Este campo ya ha sido agregado";
            }
        }

        campo.setNombre(nombreNuevo);
        return "Campo renombrado correctamente.";
    }

    //metodo de reducir la longitud de un campo texto 
    public String reducirLongitud(Campo campo, int longitudNueva) {
        if (registrosActivos > 0) {
            return "Error. No se pueden agregar ni modificar campos cuando ya existen registros en el archivo.";
        }
        if (campo == null || !campos.contains(campo)) {
            return "Error. Este campo no existe.";
        }
        if (campo.getTipo() != Campo.Tipo.TEXTO) {
            return "Error. Solo los campos de texto tienen longitud maxima.";
        }
        if (longitudNueva < 1) {
            return "Error. Longitud invalida.";
        }
        if (campo.getValorDefecto() != null && campo.getValorDefecto().length() > longitudNueva) {
            return "Error. El valor defecto no cabe en la longitud nueva.";
        }
        if (longitudNueva >= campo.getLongitudMaxima()) {
            return "Error. La longitud nueva debe ser menor que la actual (" + campo.getLongitudMaxima() + ").";
        }
        campo.setLongitudMaxima(longitudNueva);
        return "Longitud reducida correctamente.";
    }

    //metodo de cambiar el tipo de un campo a otro
    public String cambiarTipo(Campo campo, Campo.Tipo tipoNuevo, int longitudNueva, ArrayList<String> opciones) {
        if (registrosActivos > 0) {
            return "Error. No se pueden agregar ni modificar campos cuando ya existen registros en el archivo.";
        }
        if (campo == null || !campos.contains(campo)) {
            return "Error. Este campo no existe";
        }
        if (tipoNuevo == null) {
            return "Error. Elija un tipo de dato";
        }
        if (tipoNuevo == campo.getTipo()) {
            return "Error. Este campo ya es este tipo.";
        }
        if (tipoNuevo == Campo.Tipo.TEXTO) {
            if (longitudNueva < 1 || longitudNueva > 65535) {
                return "Error. Longitud invalida.";
            }
        } else {
            longitudNueva = 0;
        }
        if (tipoNuevo == Campo.Tipo.ENUM) {
            String errorOpciones = validarOpcionesEnum(opciones);
            if (!errorOpciones.isEmpty()) {
                return errorOpciones;
            }
            ArrayList<String> limpias = new ArrayList<>();
            for (String op : opciones) {
                limpias.add(op.trim());
            }
            opciones = limpias;
        } else {
            opciones = new ArrayList<>();
        }

        String errorValorDefecto = Campo.validarValor(tipoNuevo, longitudNueva, opciones, campo.getValorDefecto());
        if (!errorValorDefecto.isEmpty()) {
            return "Error. " + errorValorDefecto;
        }
        if (campo == llavePrimaria && (tipoNuevo == Campo.Tipo.BOOLEANO || tipoNuevo == Campo.Tipo.ENUM)) {
            return "Error. Este campo es la llave primaria, y la llave primaria no puede ser " + tipoNuevo.name().toLowerCase();
        }

        if (getLlaveForaneaPorCampo(campo) != null) {
            return "Error. No se puede cambiar el tipo de un campo que es llave foránea.";
        }

        campo.setTipo(tipoNuevo);
        campo.setLongitudMaxima(longitudNueva);
        campo.setOpciones(opciones);
        return "Tipo cambiado correctamente.";
    }

    //metodo de borrar campos junto con sus indices y si es llave foranea
    public String borrarCampo(Campo campoBorrar) {
        if (registrosActivos > 0) {
            return "Error. No se pueden agregar ni modificar campos cuando ya existen registros en el archivo.";
        }
        if (campoBorrar == null || !campos.contains(campoBorrar)) {
            return "Error. Este campo no esta contenido";
        }
        if (campoBorrar == llavePrimaria) {
            return "Error. No se puede borrar la llave primaria.";
        }
        Indice indice = getIndicePorCampo(campoBorrar);
        if (indice != null) {
            indices.remove(indice);
            indicesPorBorrar.add(indice.getNombreArchivo());
        }

        LlaveForanea fk = getLlaveForaneaPorCampo(campoBorrar);
        if (fk != null) {
            llavesForaneas.remove(fk);
        }

        campos.remove(campoBorrar);
        return "Campo borrado correctamente.";
    }

    //calcula el tamanio en bytes de un string
    private static int tamanioUTF(String s) {
        int n = 2;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0x0001 && c <= 0x007F) {
                n += 1;
            } else if (c > 0x07FF) {
                n += 3;
            } else {
                n += 2;
            }
        }
        return n;
    }

    //calcula el tamanio en bytes de la metadata existente
    private int tamMetadata() {
        int t = PREFIJO;
        t += tamanioUTF(nombreArchivo) + tamanioUTF(politicaFit.name());
        t += 36; // hueco minimo 4, cabeza 8, activos 8, eliminados 8, bytes libres 8
        t += tamanioUTF(llavePrimaria.getNombre());
        t += 2; // cantidad campos
        for (Campo c : campos) {
            t += tamanioUTF(c.getNombre()) + tamanioUTF(c.getTipo().name());
            if (c.getTipo() == Campo.Tipo.ENUM) {
                t += tamanioUTF(String.join(",", c.getOpciones()));
            }
            t += 4; // longitud 2, obligatorio 1, tieneDefecto 1
            t += tamanioUTF(c.getValorDefecto() == null ? "" : c.getValorDefecto());
        }
        t += 2; // cantidad indices
        for (Indice ix : indices) {
            t += tamanioUTF(ix.getCampo().getNombre()) + 2 + tamanioUTF(ix.getNombreArchivo());
        }

        t += 2; // cantidad llaves foraneas
        for (LlaveForanea fk : llavesForaneas) {
            t += tamanioUTF(fk.getCampoLocal().getNombre())
                    + tamanioUTF(fk.getArchivoReferenciado())
                    + tamanioUTF(fk.getCampoReferenciado());
        }
        return t;
    }

    //metodo de guardar el encabezado con randomaccessfile
    public void guardar(Path ruta) throws ArchivoException {
        String error = validar();
        if (!error.isEmpty()) {
            throw new ArchivoException(error);
        }

        if (tamMetadata() > TAM_ENCABEZADO) {
            throw new ArchivoException("La metadata es demasiado grande para el encabezado (" + TAM_ENCABEZADO + " bytes).");
        }
        try (java.io.RandomAccessFile raf = new java.io.RandomAccessFile(ruta.toFile(), "rw")) {
            /*hace que el file al momento de guardarlo por primera vez, sea del tam del encabezado
            pues no tiene registros ingresados aun, solo la metadata
            */
            if (raf.length() < TAM_ENCABEZADO) {
                raf.setLength(TAM_ENCABEZADO);
            }
            raf.seek(0);
            raf.write(FIRMA);
            raf.writeShort(versionFormato);
            raf.writeInt(0);

            raf.writeUTF(nombreArchivo);
            raf.writeUTF(politicaFit.name());
            raf.writeInt(tamanoMinimoHueco);
            raf.writeInt(cabeza);
            raf.writeLong(registrosActivos);
            raf.writeLong(registrosEliminados);
            raf.writeLong(byteLibres);
            raf.writeUTF(llavePrimaria.getNombre());

            raf.writeShort(campos.size());
            for (Campo c : campos) {
                raf.writeUTF(c.getNombre());
                raf.writeUTF(c.getTipo().name());
                if (c.getTipo() == Campo.Tipo.ENUM) {
                    raf.writeUTF(String.join(",", c.getOpciones()));
                }
                raf.writeShort(c.getLongitudMaxima());
                raf.writeBoolean(c.isObligatorio());
                raf.writeBoolean(c.getValorDefecto() != null);
                raf.writeUTF(c.getValorDefecto() == null ? "" : c.getValorDefecto());
            }
            raf.writeShort(indices.size());
            for (Indice indice : indices) {
                raf.writeUTF(indice.getCampo().getNombre());
                raf.writeShort(indice.getOrdenArbol());
                raf.writeUTF(indice.getNombreArchivo());
            }
            raf.writeShort(llavesForaneas.size());
            for (LlaveForanea fk : llavesForaneas) {
                raf.writeUTF(fk.getCampoLocal().getNombre());
                raf.writeUTF(fk.getArchivoReferenciado());
                raf.writeUTF(fk.getCampoReferenciado());
            }
            /*
            escribe lo restante del tamanio del encabezado no utilizado con ceros,
            y fuerza la escritura en el disco, getFilePointer obtiene la posicion exacta
            en bytes (offset), usada para calcular la longitud real del metadata
            */
            long fin = raf.getFilePointer();
            byte[] ceros = new byte[(int) (TAM_ENCABEZADO - fin)];
            raf.write(ceros);
            raf.seek(PREFIJO - 4);
            raf.writeInt((int) fin - PREFIJO);
            raf.getFD().sync();
        } catch (java.io.IOException e) {
            throw new ArchivoException("Error de escritura: " + e.getMessage());
        }
    }

    //metodo de cargar encabezado con el randomaccessfile
    public static ContenidoMetadata cargar(Path ruta) throws ArchivoException {
        ContenidoMetadata m = new ContenidoMetadata();
        try (java.io.RandomAccessFile raf = new java.io.RandomAccessFile(ruta.toFile(), "r")) {
            if (raf.length() < TAM_ENCABEZADO) {
                throw new ArchivoException("El archivo no es compatible o esta dañado.");
            }
            raf.seek(0);
            byte[] firma = new byte[4];
            raf.readFully(firma);
            if (!java.util.Arrays.equals(firma, FIRMA)) {
                throw new ArchivoException("El archivo no es compatible o esta dañado.");
            }
            m.versionFormato = raf.readUnsignedShort();
            if (m.versionFormato != VERSION_ACTUAL) {
                throw new ArchivoException("Versión de formato no soportada.");
            }

            int largo = raf.readInt();
            if (largo < 0 || largo > TAM_ENCABEZADO - PREFIJO) {
                throw new ArchivoException("Metadata dañada (longitud inválida).");
            }

            m.nombreArchivo = raf.readUTF();
            try {
                m.politicaFit = PoliticaFit.valueOf(raf.readUTF());
            } catch (IllegalArgumentException e) {
                throw new ArchivoException("Metadata dañada (política inválida).");
            }
            m.tamanoMinimoHueco = raf.readInt();
            m.cabeza = raf.readInt();
            m.registrosActivos = raf.readLong();
            m.registrosEliminados = raf.readLong();
            m.byteLibres = raf.readLong();
            String nombrePk = raf.readUTF();

            int n = raf.readUnsignedShort();
            for (int i = 0; i < n; i++) {
                String nombre = raf.readUTF();
                Campo.Tipo tipo;
                try {
                    tipo = Campo.Tipo.valueOf(raf.readUTF());
                } catch (IllegalArgumentException e) {
                    throw new ArchivoException("Metadata dañada (tipo inválido en el campo " + i + ").");
                }
                ArrayList<String> ops = new ArrayList<>();
                if (tipo == Campo.Tipo.ENUM) {
                    for (String op : raf.readUTF().split(",")) {
                        if (!op.trim().isEmpty()) {
                            ops.add(op.trim());
                        }
                    }
                }
                int longitud = raf.readUnsignedShort();
                boolean obligatorio = raf.readBoolean();
                boolean tieneDefecto = raf.readBoolean();
                String defecto = raf.readUTF();
                m.campos.add(new Campo(ops, nombre, longitud, tipo, obligatorio, tieneDefecto ? defecto : null));
            }
            int ni = raf.readUnsignedShort();
            for (int i = 0; i < ni; i++) {
                String nombreCampo = raf.readUTF();
                int orden = raf.readUnsignedShort();
                String archivoIndice = raf.readUTF();
                Campo campo = null;
                for (Campo c : m.campos) {
                    if (c.getNombre().equals(nombreCampo)) {
                        campo = c;
                    }
                }
                if (campo == null) {
                    throw new ArchivoException("Metadata dañada, indice inexistente.");
                }
                if (!validar(orden).isEmpty()) {
                    throw new ArchivoException("Metadata dañada, indice invalido.");
                }
                m.indices.add(new Indice(campo, orden, archivoIndice));
            }

            //busca la llave primaria una vez
            for (Campo c : m.campos) {
                if (c.getNombre().equals(nombrePk)) {
                    m.llavePrimaria = c;
                }
            }
            /*
            comprueba que el offset no ha llegado el byte final de la declaracion
            del metadata, 10 bytes fijos + largo de todo lo demas
            */
            if (raf.getFilePointer() < PREFIJO + largo) {
                int nfk = raf.readUnsignedShort();
                for (int i = 0; i < nfk; i++) {
                    String nombreLocal = raf.readUTF();
                    String archivoRef = raf.readUTF();
                    String campoRef = raf.readUTF();
                    Campo campoLocal = m.buscarCampo(nombreLocal);
                    if (campoLocal == null) {
                        throw new ArchivoException("Metadata dañada, llave foránea sobre campo inexistente.");
                    }
                    m.llavesForaneas.add(new LlaveForanea(campoLocal, archivoRef, campoRef));
                }
            }
            
            if (raf.getFilePointer() != PREFIJO + largo) {
                throw new ArchivoException("Metadata dañada (longitud no coincide).");
            }

        } catch (java.io.EOFException e) {
            throw new ArchivoException("Metadata dañada o incompleta.");
        } catch (java.io.UTFDataFormatException e) {
            throw new ArchivoException("Metadata dañada (texto inválido).");
        } catch (java.io.FileNotFoundException e) {
            throw new ArchivoException("No existe el archivo: " + ruta.getFileName());
        } catch (java.io.IOException e) {
            throw new ArchivoException("No se pudo leer el archivo: " + e.getMessage());
        }
        String error = m.validar();
        if (!error.isEmpty()) {
            throw new ArchivoException("Metadata dañada: " + error);
        }
        return m;
    }

    //metodo general de validaciones 
    public String validar() {
        if (nombreArchivo == null || nombreArchivo.isEmpty()) {
            return "El archivo no tiene nombre.";
        }
        if (campos.isEmpty()) {
            return "El archivo debe tener al menos un campo.";
        }
        if (llavePrimaria == null || !campos.contains(llavePrimaria)) {
            return "Debe existir exactamente una llave primaria.";
        }
        if (!llavePrimaria.isObligatorio()) {
            return "La llave primaria debe ser obligatoria.";
        }
        for (int i = 0; i < campos.size(); i++) {
            Campo c = campos.get(i);
            if (c.getNombre() == null || c.getNombre().isBlank()) {
                return "Hay un campo sin nombre.";
            }
            for (int j = 0; j < i; j++) {
                if (campos.get(j).getNombre().equalsIgnoreCase(c.getNombre())) {
                    return "Nombre de campo repetido: " + c.getNombre();
                }
            }
            if (c.getTipo() == null) {
                return "El campo " + c.getNombre() + " no tiene tipo.";
            }
            if (c.getTipo() == Campo.Tipo.TEXTO && (c.getLongitudMaxima() < 1 || c.getLongitudMaxima() > 65535)) {
                return "Longitud maxima invalida en " + c.getNombre() + ".";
            }
            if (c.getTipo() != Campo.Tipo.TEXTO && c.getLongitudMaxima() != 0) {
                return "Solo los campos de texto tienen longitud maxima: " + c.getNombre();
            }
            if (c.getTipo() == Campo.Tipo.ENUM) {
                String errorOpciones = validarOpcionesEnum(c.getOpciones());
                if (!errorOpciones.isEmpty()) {
                    return "El campo " + c.getNombre() + " (Enum): " + errorOpciones.replace("Error. ", "");
                }
            }
            if (!Campo.validarValor(c.getTipo(), c.getLongitudMaxima(), c.getOpciones(), c.getValorDefecto()).isEmpty()) {
                return "Valor por defecto invalido en " + c.getNombre() + ".";
            }
        }
        for (int i = 0; i < indices.size(); i++) {
            Indice ix = indices.get(i);
            if (ix.getCampo() == null || !campos.contains(ix.getCampo())) {
                return "Indice sobre un campo inexistente.";
            }
            if (!validar(ix.getOrdenArbol()).isEmpty()) {
                return "Orden invalido en el indice de " + ix.getCampo().getNombre() + ".";
            }
            if (ix.getNombreArchivo() == null || !ix.getNombreArchivo().matches("[A-Za-z0-9_\\-]+\\.idx")) {
                return "Nombre de archivo de indice invalido en " + ix.getCampo().getNombre() + ".";
            }
            for (int j = 0; j < i; j++) {
                if (indices.get(j).getCampo() == ix.getCampo()) {
                    return "Hay dos indices sobre " + ix.getCampo().getNombre() + ".";
                }
                if (indices.get(j).getNombreArchivo().equalsIgnoreCase(ix.getNombreArchivo())) {
                    return "Dos indices usan el mismo archivo: " + ix.getNombreArchivo();
                }
            }
        }

        for (int i = 0; i < llavesForaneas.size(); i++) {
            LlaveForanea fk = llavesForaneas.get(i);
            if (fk.getCampoLocal() == null || !campos.contains(fk.getCampoLocal())) {
                return "Llave foránea sobre un campo inexistente.";
            }
            if (fk.getArchivoReferenciado() == null || fk.getArchivoReferenciado().isBlank()
                    || fk.getCampoReferenciado() == null || fk.getCampoReferenciado().isBlank()) {
                return "Definición incompleta en la llave foránea de " + fk.getCampoLocal().getNombre() + ".";
            }
            for (int j = 0; j < i; j++) {
                if (llavesForaneas.get(j).getCampoLocal() == fk.getCampoLocal()) {
                    return "Hay dos llaves foráneas sobre " + fk.getCampoLocal().getNombre() + ".";
                }
            }
        }
        Indice indiceLlavePrimaria = getIndicePorCampo(llavePrimaria);
        if (indiceLlavePrimaria == null) {
            return "La llave primaria no tiene indice.";
        }
        return "";
    }

    //metodo de validar las opciones del enum
    private String validarOpcionesEnum(ArrayList<String> opciones) {
        if (opciones == null || opciones.size() < 2) {
            return "Error. Un campo Enum necesita al menos dos opcion.";
        }
        for (String op : opciones) {
            if (op == null || op.isBlank()) {
                return "Error. Las opciones no pueden estar vacias.";
            }
            if (op.contains(",")) {
                return "Error. Las opciones no pueden contener comas.";
            }
        }
        return "";
    }

    //metodo que genera el nombre del archivo indice dependiendo el campo
    String nombreArchivoIndice(String campo) {
        String seguro = campo.replaceAll("[^A-Za-z0-9_]", "_");
        String base = nombreArchivo + "_" + seguro;
        String nombre = base + ".idx";
        int n = 2;
        while (existeArchivoIndice(nombre)) {
            nombre = base + "_" + (n++) + ".idx";
        }
        return nombre;
    }

    //valida si existe un archivo indice 
    private boolean existeArchivoIndice(String nombre) {
        for (Indice ix : indices) {
            if (ix.nombreArchivo.equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }

    //valida el cambio de orden del indice 
    public String cambiarOrdenIndice(Campo campo, int ordenNuevo) {
        if (campo == null || !campos.contains(campo)) {
            return "Error. Este campo no existe.";
        }
        Indice ix = getIndicePorCampo(campo);
        if (ix == null) {
            return "Error. Este campo no tiene índice.";
        }
        String errorOrden = validar(ordenNuevo);
        if (!errorOrden.isEmpty()) {
            return "Error. " + errorOrden;
        }
        ix.ordenArbol = ordenNuevo;
        return "Orden cambiado. Reconstruya el índice para aplicarlo.";
    }

    public static boolean esError(String mensaje) {
        return mensaje.startsWith("Error");
    }

    public ArrayList<Campo> getCampos() {
        return campos;
    }

    public Campo getLlavePrimaria() {
        return llavePrimaria;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    
    //metodo de conseguir el indice de un campo 
    public Indice getIndicePorCampo(Campo campo) {
        for (int i = 0; i < indices.size(); i++) {
            if (indices.get(i).getCampo() == campo) {
                return indices.get(i);
            }
        }
        return null;
    }

    //metodo de buscar un campo
    public Campo buscarCampo(String nombre) {
        for (int i = 0; i < campos.size(); i++) {
            if (campos.get(i).getNombre().equalsIgnoreCase(nombre)) {
                return campos.get(i);
            }
        }
        return null;
    }

    //metodo de crear un indice segun el orden del arbol, 
    public String crearIndice(Campo campo, int ordenArbol) {
        if (campo == null || !campos.contains(campo)) {
            return "Error. El campo no existe.";
        }
        if (getIndicePorCampo(campo) != null) {
            return "Error. Este campo ya tiene un indice.";
        }
        String errorOrden = validar(ordenArbol);
        if (!errorOrden.isEmpty()) {
            return "Error. " + errorOrden;
        }
        if (registrosActivos > 0) {
            return "Error. Con registros existentes el indice se construye leyendo el archivo de datos.";
        }
        String archivoIndice = nombreArchivoIndice(campo.getNombre());
        indicesPorBorrar.remove(archivoIndice);
        indices.add(new Indice(campo, ordenArbol, archivoIndice));
        return "Indice creado correctamente.";
    }

    //metodo de borrar un indice
    public String borrarIndice(Indice indice) {
        if (indice == null || !indices.contains(indice)) {
            return "Error. El indice no existe.";
        }
        if (indice.getCampo() == llavePrimaria) {
            return "Error. No se puede borrar el indice de la llave primaria.";
        }
        indices.remove(indice);
        indicesPorBorrar.add(indice.getNombreArchivo());
        return "Indice eliminado correctamente";
    }

    //metodo que crea un indice en la llave primaria
    public void indiceLlavePrimaria(Campo llavePrimaria) {
        Indice actual = getIndicePorCampo(llavePrimaria);
        if (actual != null) {
            return;
        }
        crearIndice(llavePrimaria, ORDEN_DEFECTO);
    }

    public ArrayList<Indice> getIndices() {
        return indices;
    }

    public ArrayList<String> getIndicesPorBorrar() {
        return indicesPorBorrar;
    }

    //validacion del orden del arbol
    public static String validar(int orden) {
        if (orden < 4) {
            return "El orden debe ser al menos 4.";
        }
        if (orden % 2 != 0) {
            return "El orden debe ser par(4, 6, 8, ...).";
        }
        return "";
    }

    public PoliticaFit getPoliticaFit() {
        return politicaFit;
    }

    public void setPoliticaFit(PoliticaFit politicaFit) {
        this.politicaFit = politicaFit;
    }

    public long getByteLibres() {
        return byteLibres;
    }

    public void setByteLibres(long byteLibres) {
        this.byteLibres = byteLibres;
    }

    public void setCabeza(int cabeza) {
        this.cabeza = cabeza;
    }

    public int getCabeza() {
        return cabeza;
    }

    public int getTamanoMinimoHueco() {
        return tamanoMinimoHueco;
    }

    public long getRegistrosActivos() {
        return registrosActivos;
    }

    public boolean tieneRegistrosActivos() {
        return registrosActivos > 0;
    }

    public void setRegistrosEliminados(long registrosEliminados) {
        this.registrosEliminados = registrosEliminados;
    }

    public long getRegistrosEliminados() {
        return registrosEliminados;
    }

    public ArrayList<LlaveForanea> getLlavesForaneas() {
        return llavesForaneas;
    }

    public LlaveForanea getLlaveForaneaPorCampo(Campo campo) {
        for (LlaveForanea fk : llavesForaneas) {
            if (fk.getCampoLocal() == campo) {
                return fk;
            }
        }
        return null;
    }

}//contenido metadata class
