package Metadata;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.io.RandomAccessFile;

public class Archivo {
    private static final byte[] FIRMA = {'M', 'D', 'B', 'D'};
    private static final int DAT_VERSION = 1;
    private static final int DAT_ENCABEZADO = 16;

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
        if (Files.exists(dir.resolve(nombre + ".meta")) || Files.exists(dir.resolve(nombre + ".dat"))) {
            throw new ArchivoException("Ya existe un archivo con ese nombre en esa carpeta.");
        }
        return new Archivo(dir, nombre, new ContenidoMetadata(nombre), true);
    }

    public static Archivo abrir(File archivoMeta) throws ArchivoException {
        String nombre = archivoMeta.getName();
        if (!nombre.endsWith(".meta")) {
            throw new ArchivoException("Seleccione un archivo .meta.");
        }
        String base = nombre.substring(0, nombre.length() - 5);
        Path dir = archivoMeta.getAbsoluteFile().getParentFile().toPath();

        ContenidoMetadata m = ContenidoMetadata.cargar(archivoMeta.toPath());
        revisarEncabezadoDat(dir.resolve(base + ".dat"));
        return new Archivo(dir, base, m, false);
    }

    private static void revisarEncabezadoDat(Path dat) throws ArchivoException {
        if (!Files.exists(dat)) {
            throw new ArchivoException("Falta el archivo de datos: " + dat.getFileName());
        }
        try (RandomAccessFile raf = new RandomAccessFile(dat.toFile(), "r")) {
            if (raf.length() < DAT_ENCABEZADO) {
                throw new ArchivoException("El archivo de datos está dañado (incompleto).");
            }
            raf.seek(0);
            byte[] magic = new byte[4];
            raf.readFully(magic);
            if (!Arrays.equals(magic, FIRMA)) {
                throw new ArchivoException("El archivo de datos no es de este programa o está dañado.");
            }
            if (raf.readUnsignedShort() != DAT_VERSION) {
                throw new ArchivoException("Versión del archivo de datos no soportada.");
            }
        } catch (IOException e) {
            throw new ArchivoException("No se pudo leer el archivo de datos: " + e.getMessage());
        }
    }

    public void guardar() throws ArchivoException {
        metadata.guardar(rutaMeta());
        try {
            if (!Files.exists(rutaDat())) {
                escribirEncabezadoDat();
            }
            for (String idx : metadata.indicesPorBorrar) {
                Files.deleteIfExists(carpeta.resolve(idx));
            }
        } catch (IOException e) {
            throw new ArchivoException("No se pudo escribir el archivo de datos: " + e.getMessage());
        }
        metadata.indicesPorBorrar.clear();
        cambios = false;
    }

    private void escribirEncabezadoDat() throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(rutaDat().toFile(), "rw")) {
            raf.setLength(0);
            raf.seek(0);
            raf.write(FIRMA);
            raf.writeShort(DAT_VERSION);
            raf.write(new byte[DAT_ENCABEZADO - 6]);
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

    public Path rutaMeta() {
        return carpeta.resolve(base + ".meta");
    }

    public Path rutaDat() {
        return carpeta.resolve(base + ".dat");
    }
}
