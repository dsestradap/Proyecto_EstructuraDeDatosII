package ClasesArbolB;

public class NodoB {
    Llave[] llaves;//t-1
    NodoB[] hijos;//t
    int cantidadLlaves;
    boolean esHoja;
    int t; //max = t-1, min = t/2-1

    public NodoB(int t, boolean esHoja) {
        this.esHoja = esHoja;
        this.t = t;
        this.llaves = new Llave[t-1];
        this.hijos = new NodoB[t];
        this.cantidadLlaves = 0;
    }
    
    int buscarEnNodo(Llave k){
        int i = 0;
        //comparacion
        return i;
    }
    
}//class nodo b
