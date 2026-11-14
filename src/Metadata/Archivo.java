/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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

/**
 *
 * @author mache
 */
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
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(dat)))) {
            byte[] magic = new byte[4];
            in.readFully(magic);
            if (!Arrays.equals(magic, FIRMA)) {
                throw new ArchivoException("El archivo de datos no es de este programa o está dañado.");
            }
            if (in.readUnsignedShort() != DAT_VERSION) {
                throw new ArchivoException("Versión del archivo de datos no soportada.");
            }
        } catch (EOFException e) {
            throw new ArchivoException("El archivo de datos está dañado (incompleto).");
        } catch (IOException e) {
            throw new ArchivoException("No se pudo leer el archivo de datos: " + e.getMessage());
        }
    }

    public void guardar() throws ArchivoException {
        metadata.guardar(rutaMeta());
        try {
            if (!Files.exists(rutaDat())) {
                try (DataOutputStream o = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(rutaDat())))) {
                    o.write(FIRMA);
                    o.writeShort(DAT_VERSION);
                    o.write(new byte[DAT_ENCABEZADO - 6]);   // reservado
                }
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

    public ContenidoMetadata getMetadata() {
        return metadata;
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
