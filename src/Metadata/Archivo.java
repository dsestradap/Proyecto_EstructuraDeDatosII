package Metadata;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.io.RandomAccessFile;

public class Archivo {
    
    private final Path carpeta;
    private final String base;
    private final ContenidoMetadata metadata;
    private boolean cambios;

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
        return new Archivo(dir, base, m, false);
    }


    public void guardar() throws ArchivoException {
        metadata.guardar(rutaDat());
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
}
