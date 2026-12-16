package Visualizaciones;
import ClasesArbolB.NodoB;
public class ItemArbol {
    private NodoB nodo; //nodo del arbol que represetna la linea
    private int nivel; //profundidad del nodo, 0 en raiz

    public ItemArbol(NodoB nodo, int nivel) {
        this.nodo = nodo;
        this.nivel = nivel;
    }
    
    /*
    Texto que se muestra en el JTree, ejemplo: Nivel 1: { 23 | 34 }
    Agrega (hoja) si es hoja
    */
    @Override
    public String toString(){
        String llaves = "";
        for (int i = 0; i < nodo.getCantidadLlaves(); i++) {
            if (i > 0)
                llaves += " | ";
            llaves += nodo.getLlaves()[i].getValor();
        } 
        return "Nivel " + nivel + (nodo.isEsHoja() ? " (hoja)" : "") + ": { " + llaves + " }";
    }

    public NodoB getNodo() {
        return nodo;
    }

    public int getNivel() {
        return nivel;
    }
}//item arbol
