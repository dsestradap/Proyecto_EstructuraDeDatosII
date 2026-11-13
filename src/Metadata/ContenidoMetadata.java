package Metadata;

import Metadata.Campo;
import java.util.ArrayList;

public class ContenidoMetadata {
    String nombreArchivo;
    int versionFormato;
    ArrayList<Campo> campos;
    
    enum PoliticaFit{FIRSTFIT, BESTFIT, WORSTFIT};
    PoliticaFit politicaFit;
    

    
    //contadores
    int registrosActivos;
    int registrosEliminados;
    int byteLibres;
    
    void agregarCampo(Campo campoNuevo){
        
    }
    
    void renombrarCampo(String campoViejo, String campoNuevo){
        
    }
    
    void borrarCampo(String nombre){
        
    }
    