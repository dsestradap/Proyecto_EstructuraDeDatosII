package Metadata;

import Metadata.Campo;
import java.nio.file.Path;
import java.util.ArrayList;

public class ContenidoMetadata {

    static final byte[] FIRMA = {'M', 'D', 'B', 'D'};
    String nombreArchivo = "";
    static final int VERSION_ACTUAL = 1;
    int versionFormato = 1;
    long cabeza = -1;
    int tamanoMinimoHueco = 24;
    ArrayList<Campo> campos = new ArrayList<>();
    Campo llavePrimaria;
    ArrayList<Indice> indices = new ArrayList<>();
    public static final int ORDEN_DEFECTO = 6;

    //llaves foraneas
    
    public enum PoliticaFit {
        FIRSTFIT, BESTFIT, WORSTFIT
    };
    PoliticaFit politicaFit = PoliticaFit.FIRSTFIT;
    long registrosActivos;
    long registrosEliminados;
    long byteLibres;
    final ArrayList<String> indicesPorBorrar = new ArrayList<>();

    public ContenidoMetadata() {}

    public ContenidoMetadata(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    private String validarNombre(String nombre, Campo campoNuevo) {
        if (nombre == null || nombre.isBlank() || nombre.isEmpty()) {
            return "Error. El nombre no puede estar vacio.";
        }
        for (Campo c : campos) {
            if (c.getNombre().equalsIgnoreCase(nombre)) {
                return "Error. Este campo ya ha sido agregado";
            }
        }
        return "";
    }

    public String agregarCampo(Campo campoNuevo, boolean esLlavePrimaria) {
        String errorValidarNombre = validarNombre(campoNuevo.nombre, campoNuevo);
        if (!errorValidarNombre.isEmpty()) {
            return errorValidarNombre;
        }

        if (campoNuevo.getTipo() == null) {
            return "Error. Ingrese un tipo de dato";
        }
        if (campoNuevo.getTipo() == Campo.Tipo.TEXTO) {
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
            if (campoNuevo.getValorDefecto() != null) {
                return "Error. La llave primaria no puede tener valor por defecto.";
            }

        }
        campos.add(campoNuevo);
        if (esLlavePrimaria) {
            campoNuevo.setObligatorio(true);
            llavePrimaria = campoNuevo;
        }
        return "Campo agregado correctamente.";
    }

    public String renombrarCampo(Campo campo, String nombreNuevo) {
        if (campo == null || !campos.contains(campo)) {
            return "Error. Este campo no existe.";
        }
        if (nombreNuevo == null || nombreNuevo.isBlank() || nombreNuevo.isEmpty()) {
            return "Error. Ingrese un nombre valido.";
        }
        if (nombreNuevo.equalsIgnoreCase(campo.getNombre())) {
            return "Error. El nombre nuevo es igual al actual.";
        }
        for (int i = 0; i < campos.size(); i++) {
            if (nombreNuevo.equalsIgnoreCase(campos.get(i).getNombre())) {
                return "Error. Este campo ya ha sido agregado";
            }
        }
        String nombreViejo = campo.getNombre();

        //indexes y llaves
        campo.setNombre(nombreNuevo);
        return "Campo renombrado correctamente.";
    }

    public String reducirLongitud(Campo campo, int longitudNueva) {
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
        //registros activos
        campo.setLongitudMaxima(longitudNueva);
        return "Longitud reducida correctamente.";
    }

    public String cambiarTipo(Campo campo, Campo.Tipo tipoNuevo, int longitudNueva, ArrayList<String> opciones) {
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
        if (campo == llavePrimaria && tipoNuevo == Campo.Tipo.BOOLEANO) {
            return "Error. Este campo es la llave primaria, y la llave primaria no puede ser booleano";
        }
        //llave foranea
        // validar defecto
        //registros activos

        campo.setTipo(tipoNuevo);
        campo.setLongitudMaxima(longitudNueva);
        campo.setOpciones(opciones);
        return "Tipo cambiado correctamente.";
    }

    public String borrarCampo(Campo campoBorrar) {
        if (campoBorrar == null || !campos.contains(campoBorrar)) {
            return "Error. Este campo no esta contenido";
        }
        if (campoBorrar == llavePrimaria) {
            return "Error. No se puede borrar la llave primaria.";
        }
        //llave foranea
        //validacion fk
        Indice indice = getIndicePorCampo(campoBorrar);
        if(indice != null){
            indices.remove(indice);
            indicesPorBorrar.add(indice.getNombreArchivo());
        }

        campos.remove(campoBorrar);
        return "Campo borrado correctamente.";
    }

    public String crearLlavePrimaria(Campo campo) {
        if (!campos.contains(campo)) {
            return "Error. Este campo no existe.";
        }
        if (campo == llavePrimaria) {
            return "Error. Este campo ya es la llave primaria.";
        }
        if (campo.getTipo() == Campo.Tipo.BOOLEANO) {
            return "Error. Este campo no puede ser la llave primaria.";
        }
        //indices
        campo.setObligatorio(true);
        llavePrimaria = campo;
        indiceLlavePrimaria(campo);
        return "Llave primaria creada.";
    }

    public void guardar(Path ruta) throws ArchivoException {
        String error = validar();
        if (!error.isEmpty()) {
            throw new ArchivoException(error);
        }

        Path tmp = java.nio.file.Paths.get(ruta.toString() + ".tmp");
        // guardado temporal del archivo por cualquier error
        try (java.io.DataOutputStream o = new java.io.DataOutputStream(
                new java.io.BufferedOutputStream(java.nio.file.Files.newOutputStream(tmp)))) {

            o.write(FIRMA);
            o.writeShort(versionFormato);
            o.writeUTF(nombreArchivo);
            o.writeUTF(politicaFit.name());
            o.writeInt(tamanoMinimoHueco);
            o.writeLong(cabeza);
            o.writeLong(registrosActivos);
            o.writeLong(registrosEliminados);
            o.writeLong(byteLibres);
            o.writeUTF(llavePrimaria.getNombre());
            o.writeShort(campos.size());
            for (Campo c : campos) {
                o.writeUTF(c.getNombre());
                o.writeUTF(c.getTipo().name());
                if (c.getTipo() == Campo.Tipo.ENUM) {
                    o.writeUTF(String.join(",", c.getOpciones()));
                }
                o.writeShort(c.getLongitudMaxima()); //longitud maxima del campo
                o.writeBoolean(c.isObligatorio());
                o.writeBoolean(c.getValorDefecto() != null);
                o.writeUTF(c.getValorDefecto() == null ? "" : c.getValorDefecto());
            }
            o.write(indices.size());
            for(Indice indice : indices){
                o.writeUTF(indice.getCampo().getNombre());
                o.writeShort(indice.getOrdenArbol());
                o.writeBoolean(indice.isUnico());
                o.writeUTF(indice.getNombreArchivo());
            }

            // guardado de indices 
        } catch (java.io.IOException e) {
            throw new ArchivoException("Error de escritura: " + e.getMessage());
        }
        try {
            java.nio.file.Files.move(tmp, ruta, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (java.io.IOException e) {
            throw new ArchivoException("No se pudo reemplazar el archivo: " + e.getMessage());
        }
    }

    public static ContenidoMetadata cargar(Path ruta) throws ArchivoException {
        ContenidoMetadata m = new ContenidoMetadata();
        try (java.io.DataInputStream in = new java.io.DataInputStream(
                new java.io.BufferedInputStream(java.nio.file.Files.newInputStream(ruta)))) {
            byte[] firma = new byte[4];
            in.readFully(firma);
            if (!java.util.Arrays.equals(firma, FIRMA)) {
                throw new ArchivoException("El archivo no es compatible o esta danado.");
            }
            m.versionFormato = in.readUnsignedShort();
            if (m.versionFormato != VERSION_ACTUAL) {
                throw new ArchivoException("Versión de formato no soportada.");
            }

            m.nombreArchivo = in.readUTF();
            try {
                m.politicaFit = PoliticaFit.valueOf(in.readUTF());
            } catch (IllegalArgumentException e) {
                throw new ArchivoException("Metadata dañada (política inválida).");
            }
            m.tamanoMinimoHueco = in.readInt();
            m.cabeza = in.readLong();
            m.registrosActivos = in.readLong();
            m.registrosEliminados = in.readLong();
            m.byteLibres = in.readLong();
            String nombrePk = in.readUTF();

            int n = in.readUnsignedShort();
            for (int i = 0; i < n; i++) {
                String nombre = in.readUTF();
                Campo.Tipo tipo;
                try {
                    tipo = Campo.Tipo.valueOf(in.readUTF());
                } catch (IllegalArgumentException e) {
                    throw new ArchivoException("Metadata dañada (tipo inválido en el campo " + i + ").");
                }
                ArrayList<String> ops = new ArrayList<>();
                if (tipo == Campo.Tipo.ENUM) {
                    for (String op : in.readUTF().split(",")) {
                        if (!op.trim().isEmpty()) {
                            ops.add(op.trim());
                        }
                    }
                }
                int longitud = in.readUnsignedShort();
                boolean obligatorio = in.readBoolean();
                boolean tieneDefecto = in.readBoolean();
                String defecto = in.readUTF();
                m.campos.add(new Campo(ops, nombre, longitud, tipo, obligatorio, tieneDefecto ? defecto : null));
            }
            int ni = in.readUnsignedShort();
            for (int i = 0; i < ni; i++) {
                String nombreCampo = in.readUTF();
                int orden = in.readUnsignedShort();
                boolean unico = in.readBoolean();
                String archivoIndice = in.readUTF();
                Campo campo = null;
                for(Campo c : m.campos){
                    if(c.getNombre().equals(nombreCampo))
                        campo = c;
                }
                if (campo == null)
                    throw new ArchivoException("Metadata dañada, indice inexistente).");
                if (orden < 3)
        throw new ArchivoException("Metadata dañada, indice invalido.");
                m.indices.add(new Indice(campo, orden , unico, archivoIndice));
            }
            
            //busca la llave primaria una vez
            // cargado de indices
            for (Campo c : m.campos) {
                if (c.getNombre().equals(nombrePk)) {
                    m.llavePrimaria = c;
                }
            }
        } catch (java.io.EOFException e) {
            throw new ArchivoException("Metadata dañada o incompleta.");
        } catch (java.nio.file.NoSuchFileException e) {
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
        return "";
    }

    private String validarOpcionesEnum(ArrayList<String> opciones) {
        if (opciones == null || opciones.isEmpty()) {
            return "Error. Un campo Enum necesita al menos una opcion.";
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

    private Campo buscarCampo(String nombre) {
        for (Campo c : campos) {
            if (c.getNombre().equals(nombre)) {
                return c;
            }
        }
        return null;
    }

    Indice buscarIndice(String nombreCampo) {
        for (Indice ix : indices) {
            if (ix.campo.equals(nombreCampo)) {
                return ix;
            }
        }
        return null;
    }

    private String nombreArchivoIndice(String campo) {
        String base = nombreArchivo + "_" + campo;
        String nombre = base + ".idx";
        int n = 2;
        while (existeArchivoIndice(nombre)) {
            nombre = base + "_" + (n++) + ".idx";
        }
        return nombre;
    }

    private boolean existeArchivoIndice(String nombre) {
        for (Indice ix : indices) {
            if (ix.archivoIndice.equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }

    private void asegurarIndiceLlavePrimaria() {
        Indice ix = buscarIndice(llavePrimaria.getNombre());
        if (ix == null) {
            indices.add(new Indice(llavePrimaria.getNombre(), ORDEN_DEFECTO, true,
                    nombreArchivoIndice(llavePrimaria.getNombre())));
        } else {
            ix.unico = true;
        }
    }

    public String agregarIndice(Campo campo, int orden, boolean unico) {
        if (campo == null || !campos.contains(campo)) {
            return "Error. Este campo no existe.";
        }
        if (buscarIndice(campo.getNombre()) != null) {
            return "Error. Este campo ya tiene un índice.";
        }
        if (orden < 3 || orden > 1000) {
            return "Error. El orden del árbol B debe estar entre 3 y 1000.";
        }
        if (registrosActivos > 0) {
            return "Error. Con registros existentes el índice se construye leyendo el archivo de datos.";
        };

        String archivoIdx = nombreArchivoIndice(campo.getNombre());
        indicesPorBorrar.remove(archivoIdx);
        indices.add(new Indice(campo.getNombre(), orden, unico, archivoIdx));
        return "Índice creado correctamente.";
    }

    public String borrarIndice(Campo campo) {
        if (campo == null || !campos.contains(campo)) {
            return "Error. Este campo no existe.";
        }
        Indice ix = buscarIndice(campo.getNombre());
        if (ix == null) {
            return "Error. Este campo no tiene índice.";
        }
        if (campo == llavePrimaria) {
            return "Error. El índice de la llave primaria es obligatorio y no se puede borrar.";
        }

        indicesPorBorrar.add(ix.archivoIndice);
        indices.remove(ix);
        return "Índice borrado correctamente.";
    }

    public String cambiarOrdenIndice(Campo campo, int ordenNuevo) {
        if (campo == null || !campos.contains(campo)) {
            return "Error. Este campo no existe.";
        }
        Indice ix = buscarIndice(campo.getNombre());
        if (ix == null) {
            return "Error. Este campo no tiene índice.";
        }
        if (ordenNuevo < 3 || ordenNuevo > 1000) {
            return "Error. El orden del árbol B debe estar entre 3 y 1000.";
        }
        ix.orden = ordenNuevo;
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
    
    public Indice getIndicePorCampo(Campo campo){
        for (int i = 0; i < indices.size(); i++) {
            if(indices.get(i).getCampo() == campo)
                return indices.get(i);
        }
        return null;
    }
    public Campo buscarCampo(String nombre){
        for (int i = 0; i < campos.size(); i++) {
            if(campos.get(i).getNombre().equalsIgnoreCase(nombre))
                return campos.get(i);
        }
        return null;
    }
    
    public String crearIndice(Campo campo, int ordenArbol, boolean unico){
        if(campo == null || !campos.contains(campo))
            return "Error. El campo no existe.";
        if(getIndicePorCampo(campo) != null)
            return "Error. Este campo ya tiene un indice.";
        if(ordenArbol < 3)
            return "Error. El orden no puede ser menor que 3.";
        String archivoIndice = campo.getNombre() + '_' + nombreArchivo + ".ind";
        indices.add(new Indice(campo, ordenArbol, unico, archivoIndice));
        return "Indice creado correctamente.";
    }
    
    public String borrarIndice(Indice indice){
        if (indice == null || !indices.contains(indice))
            return "Error. El indice no existe.";
        if(indice.getCampo() == llavePrimaria)
            return "Error. No se puede borrar el indice de la llave primaria.";
        indices.remove(indice);
        indicesPorBorrar.add(indice.getNombreArchivo());
        return "Indice eliminado correctamente";
    }
    
    public void indiceLlavePrimaria(Campo llavePrimaria){
        Indice actual = getIndicePorCampo(llavePrimaria);
        if(llavePrimaria != null){
            if(actual.isUnico())
                return;
            indices.remove(actual);
        }
        crearIndice(llavePrimaria, 6, true); //6 es valor defecto
    }
}
