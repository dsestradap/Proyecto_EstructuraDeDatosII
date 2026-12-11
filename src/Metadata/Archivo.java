package Metadata;

import ClasesArbolB.ArbolB;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.io.RandomAccessFile;
import java.util.HashMap;

public class Archivo {
    
    private final Path carpeta;
    private final String base;
    private final ContenidoMetadata metadata;
    private boolean cambios;
    private final HashMap<Indice, ArbolB> arboles = new HashMap<>();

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
        return new Archivo(dir, base, m, false);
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
}
