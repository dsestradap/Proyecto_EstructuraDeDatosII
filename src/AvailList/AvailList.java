package AvailList;

import Metadata.ArchivoException;
import Metadata.ContenidoMetadata;
import java.io.RandomAccessFile;

public class AvailList {

    private static final int TAM_META_HUECO = 17;
    private static final int POS_TAMANO = 0;
    private static final int POS_MARCA = 4;
    private static final int POS_ANTERIOR = 5;
    private static final int POS_SIGUIENTE = 9;
    private final RandomAccessFile raf;
    private final ContenidoMetadata meta;

    public AvailList(RandomAccessFile raf, ContenidoMetadata meta) {
        this.raf = raf;
        this.meta = meta;
    }
    
    void buscarHueco(int tamanoNecesario){
        switch (meta.getPoliticaFit()) {
            case FIRSTFIT:
                buscarFirstFit();
                break;
            case BESTFIT:
                buscarBestFit();
                break;
            case WORSTFIT:
                buscarWorstFit();
                break;
        }
    }
    void buscarFirstFit(){
        
    }

    void buscarBestFit() {

    }

    void buscarWorstFit() {

    }

    int leerTamano(int offset) throws ArchivoException {
        try {
            raf.seek(offset + POS_TAMANO );
            return raf.readInt();
        } catch (java.io.IOException e) {
             throw new ArchivoException("No se pudo leer el tamaño del hueco: " + e.getMessage());
        }
    }

    int leerSiguiente(int offset) throws ArchivoException{
        try {
            raf.seek(offset + POS_SIGUIENTE );
            return raf.readInt();
        } catch (java.io.IOException e) {
             throw new ArchivoException("No se pudo leer el siguiente del hueco: " + e.getMessage());
        }
    }
    
    int leerAnterior(int offset)throws ArchivoException{
        try {
            raf.seek(offset + POS_ANTERIOR);
            return raf.readInt();
        } catch (java.io.IOException e) {
             throw new ArchivoException("No se pudo leer el anterior del hueco: " + e.getMessage());
        }
    }
    
    void escribirHueco(int offset, int tamano, int anteior, int siguiente){
        
    }
}
