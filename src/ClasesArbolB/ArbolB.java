package ClasesArbolB;
import Metadata.ContenidoMetadata;

public class ArbolB {
    NodoB raiz;
    int grado; //t
    int maxLlave; //t-1
    int minLlaves; //t/2 -1
    
    public ArbolB(int grado){
        //validar orden
        this.grado = grado;
        this.maxLlave = grado - 1;
        this.minLlaves = grado / 2 -1;
        this.raiz = new NodoB(grado, true);
    }
    
    

    

}//class arbol b
