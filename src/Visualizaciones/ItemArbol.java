package Visualizaciones;
import ClasesArbolB.ArbolB;
import ClasesArbolB.NodoB;
public class ItemArbol {
    private NodoB nodo;
    private int nivel;

    public ItemArbol(NodoB nodo, int nivel) {
        this.nodo = nodo;
        this.nivel = nivel;
    }
    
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
