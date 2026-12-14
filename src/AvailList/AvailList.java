package AvailList;

import Metadata.ArchivoException;
import Metadata.ContenidoMetadata;
import static Metadata.ContenidoMetadata.PoliticaFit.BESTFIT;
import static Metadata.ContenidoMetadata.PoliticaFit.FIRSTFIT;
import static Metadata.ContenidoMetadata.PoliticaFit.WORSTFIT;
import java.io.RandomAccessFile;
import java.util.ArrayList;

public class AvailList {

    private static final int TAM_META_HUECO = 17;
    private static final int TAM_INT = 4;

    public static final byte MARCA_HUECO = 0;
    public static final byte MARCA_ACTIVO = 1;

    private static final int POS_TAMANO = 0;
    private static final int POS_MARCA = 4;
    private static final int POS_ANTERIOR = 5;
    private static final int POS_SIGUIENTE = 9;

    private int ultimoTamanoReservado;
    private final RandomAccessFile raf;
    private final ContenidoMetadata meta;

    public AvailList(RandomAccessFile raf, ContenidoMetadata meta) {
        this.raf = raf;
        this.meta = meta;
    }

    int leerTamano(int offset) throws ArchivoException {
        try {
            raf.seek(offset + POS_TAMANO);
            return raf.readInt();
        } catch (java.io.IOException e) {
            throw new ArchivoException("No se pudo leer el tamaño del hueco: " + e.getMessage());
        }
    }

    int leerSiguiente(int offset) throws ArchivoException {
        try {
            raf.seek(offset + POS_SIGUIENTE);
            return raf.readInt();
        } catch (java.io.IOException e) {
            throw new ArchivoException("No se pudo leer el siguiente del hueco: " + e.getMessage());
        }
    }

    int leerAnterior(int offset) throws ArchivoException {
        try {
            raf.seek(offset + POS_ANTERIOR);
            return raf.readInt();
        } catch (java.io.IOException e) {
            throw new ArchivoException("No se pudo leer el anterior del hueco: " + e.getMessage());
        }
    }

    void escribirHueco(int offset, int tamano, int anterior, int siguiente) throws ArchivoException {
        if (tamano < TAM_META_HUECO) {
            throw new ArchivoException("El tamaño minimo: " + TAM_META_HUECO + ". El tamaño que se recibio: " + tamano);
        }
        try {
            raf.seek(offset + POS_TAMANO);
            raf.writeInt(tamano);
            raf.writeByte(MARCA_HUECO);
            raf.writeInt(anterior);
            raf.writeInt(siguiente);
            raf.seek(offset + tamano - TAM_INT);
            raf.writeInt(tamano);
        } catch (java.io.IOException e) {
            throw new ArchivoException("No se pudo escribir el hueco: " + e.getMessage());
        }
    }

    void escribirAnterior(int offset, int valor) throws ArchivoException {
        try {
            raf.seek(offset + POS_ANTERIOR);
            raf.writeInt(valor);
        } catch (java.io.IOException e) {
            throw new ArchivoException("No se pudo escribir el anterior del hueco: " + e.getMessage());
        }
    }

    void escribirSiguiente(int offset, int valor) throws ArchivoException {
        try {
            raf.seek(offset + POS_SIGUIENTE);
            raf.writeInt(valor);
        } catch (java.io.IOException e) {
            throw new ArchivoException("No se pudo escribir el siguiente del hueco: " + e.getMessage());
        }
    }

    boolean esHueco(int offset) throws ArchivoException {
        try {
            if (offset < 0 || offset + POS_MARCA >= raf.length()) {
                return false;
            }
            raf.seek(offset + POS_MARCA);
            byte valor = raf.readByte();
            return valor == MARCA_HUECO;
        } catch (java.io.IOException e) {
            throw new ArchivoException("No se pudo leer la marca: " + e.getMessage());
        }
    }

    private boolean iraAntes(int nuevo, int existente) {
        switch (meta.getPoliticaFit()) {
            case BESTFIT:
                return nuevo < existente;   //de menor a mayor 
            case WORSTFIT:
                return nuevo > existente;   // de mayor a menor
            default:
                return true;
        }
    }

    void insertarEnLista(int offset, int tamano) throws ArchivoException {
        int ant = -1;
        int sig = meta.getCabeza();
        int limite = limiteIteraciones();
        int pasos = 0;
        while (sig != -1 && !iraAntes(tamano, leerTamano(sig))) {
            if (++pasos > limite) {
                throw new ArchivoException("Avail list corrupta: ciclo detectado.");
            }
            ant = sig;
            sig = leerSiguiente(sig);
        }
        escribirHueco(offset, tamano, ant, sig);
        if (ant != -1) {
            escribirSiguiente(ant, offset);
        } else {
            meta.setCabeza(offset);
        }
        if (sig != -1) {
            escribirAnterior(sig, offset);
        }
        meta.setByteLibres(meta.getByteLibres() + tamano);
    }

    void sacarDeLista(int offset) throws ArchivoException {
        int ant = leerAnterior(offset);
        int sig = leerSiguiente(offset);
        int tam = leerTamano(offset);
        if (ant != -1) {
            escribirSiguiente(ant, sig);
        } else {
            meta.setCabeza(sig);
        }
        if (sig != -1) {
            escribirAnterior(sig, ant);
        }
        meta.setByteLibres(meta.getByteLibres() - tam);
    }

    private int limiteIteraciones() throws ArchivoException {
        try {
            return (int) (raf.length() / TAM_META_HUECO) + 1;
        } catch (java.io.IOException e) {
            throw new ArchivoException("No se pudo leer el tamaño del archivo: " + e.getMessage());
        }
    }

    int buscarHueco(int tamanoNecesario) throws ArchivoException {
        int cabeza = meta.getCabeza();
        if (cabeza == -1) {
            return -1;
        }
        if (meta.getPoliticaFit() == ContenidoMetadata.PoliticaFit.WORSTFIT) {
            return cabe(leerTamano(cabeza), tamanoNecesario) ? cabeza : -1;
        }
        return buscarFirstFit(tamanoNecesario);
    }

    int buscarFirstFit(int tamanoNecesario) throws ArchivoException {
        int actual = meta.getCabeza();
        int limite = limiteIteraciones();
        int pasos = 0;
        while (actual != -1) {
            if (++pasos > limite) {
                throw new ArchivoException("Avail list corrupta: ciclo detectado.");
            }
            if (cabe(leerTamano(actual), tamanoNecesario)) {
                return actual;
            }
            actual = leerSiguiente(actual);
        }
        return -1;
    }

    public boolean reordenar() throws ArchivoException {
        ContenidoMetadata.PoliticaFit p = meta.getPoliticaFit();
        if (p == ContenidoMetadata.PoliticaFit.FIRSTFIT) {
            return false;
        }
        ArrayList<int[]> actual = listarHuecos();
        ArrayList<int[]> ordenada = new ArrayList<>(actual);
        if (p == ContenidoMetadata.PoliticaFit.BESTFIT) {
            ordenada.sort((x, y) -> Integer.compare(x[1], y[1]));
        } else {
            ordenada.sort((x, y) -> Integer.compare(y[1], x[1]));
        }
        boolean igual = true;
        for (int i = 0; i < actual.size(); i++) {
            if (actual.get(i)[0] != ordenada.get(i)[0]) {
                igual = false;
                break;
            }
        }
        if (igual) {
            return false;
        }
        for (int i = 0; i < ordenada.size(); i++) {
            int off = ordenada.get(i)[0];
            escribirAnterior(off, i == 0 ? -1 : ordenada.get(i - 1)[0]);
            escribirSiguiente(off, i == ordenada.size() - 1 ? -1 : ordenada.get(i + 1)[0]);
        }
        meta.setCabeza(ordenada.get(0)[0]);
        return true;
    }

    private boolean cabe(int tam, int necesario) {
        return tam >= necesario;
    }

    int dividirHueco(int offset, int necesario) throws ArchivoException {
        int tam = leerTamano(offset);
        int minimo = Math.max(meta.getTamanoMinimoHueco(), TAM_META_HUECO); // evitar que el tamaño minimo nunca sea menor que 17
        sacarDeLista(offset);
        int sobrante = tam - necesario;
        if (sobrante >= minimo) {
            insertarEnLista(offset + necesario, sobrante);
            return necesario;
        }
        return tam;
    }

    public int reservar(int tamano) throws ArchivoException {
        if (tamano <= 0) {
            throw new ArchivoException("El tamaño a reservar debe ser mayor que 0.");
        }
        if (tamano < TAM_META_HUECO) {
            tamano = TAM_META_HUECO;
        }
        int offset = buscarHueco(tamano);
        if (offset == -1) {
            ultimoTamanoReservado = tamano;
            return -1;
        }
        ultimoTamanoReservado = dividirHueco(offset, tamano);
        return offset;
    }

    public int getUltimoTamanoReservado() {
        return ultimoTamanoReservado;
    }

    public void liberar(int offset, int tamano) throws ArchivoException {
        if (tamano < TAM_META_HUECO) {
            throw new ArchivoException("No se puede liberar menos de " + TAM_META_HUECO + " bytes. Se recibio: " + tamano);
        }
        int posSiguiente = offset + tamano;
        if (esHueco(posSiguiente)) {
            int tamSiguiente = leerTamano(posSiguiente);
            sacarDeLista(posSiguiente);
            tamano += tamSiguiente;
        }
        if (offset > ContenidoMetadata.INICIO_DATOS) {
            int tamAnterior = leerTamano(offset - TAM_INT);
            int inicioAnterior = offset - tamAnterior;
            if (tamAnterior >= TAM_META_HUECO && inicioAnterior >= ContenidoMetadata.INICIO_DATOS
                    && esHueco(inicioAnterior) && leerTamano(inicioAnterior) == tamAnterior) {
                sacarDeLista(inicioAnterior);
                offset = inicioAnterior;
                tamano += tamAnterior;
            }
        }
        insertarEnLista(offset, tamano);
    }

    public ArrayList<int[]> listarHuecos() throws ArchivoException {
        ArrayList<int[]> huecos = new ArrayList<>();
        int actual = meta.getCabeza();
        int limite = limiteIteraciones();
        while (actual != -1) {
            if (huecos.size() > limite) {
                throw new ArchivoException("Avail list corrupta: ciclo detectado.");
            }
            huecos.add(new int[]{actual, leerTamano(actual)});
            actual = leerSiguiente(actual);
        }
        return huecos;
    }

    public int contarHuecos() throws ArchivoException {
        return listarHuecos().size();
    }

    public double porcentajeFragmentacion() throws ArchivoException {
        try {
            long datos = raf.length() - ContenidoMetadata.INICIO_DATOS;
            if (datos <= 0) {
                return 0;
            }
            return meta.getByteLibres() * 100.0 / datos;
        } catch (java.io.IOException e) {
            throw new ArchivoException("No se pudo leer el tamaño del archivo: " + e.getMessage());
        }
    }

    public void reiniciar() {
        meta.setCabeza(-1);
        meta.setByteLibres(0);
        meta.setRegistrosEliminados(0);
    }
}
