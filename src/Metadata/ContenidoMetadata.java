package Metadata;

import Metadata.Campo;
import java.util.ArrayList;

public class ContenidoMetadata {
    String nombreArchivo;
    int versionFormato;
    ArrayList<Campo> campos;
    
    //contadores
    int registrosActivos;
    int registrosEliminados;
    int byteLibres;
}
