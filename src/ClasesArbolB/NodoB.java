package ClasesArbolB;
import Metadata.ContenidoMetadata;
import Metadata.Campo;
public class NodoB {
    ArbolB arbol;
    Llave[] llaves;//t-1
    NodoB[] hijos;//t
    int cantidadLlaves;
    boolean esHoja;

    public NodoB(ArbolB arbol, boolean esHoja) {
        this.arbol = arbol;
        this.esHoja = esHoja;
        this.llaves = new Llave[arbol.grado -1];
        this.hijos = new NodoB[arbol.grado];
        this.cantidadLlaves = 0;
    }

    int buscarEnNodo(Llave k){
        int i = 0;
        while(i < cantidadLlaves && arbol.comparar(k, llaves[i]) > 0)
            i++;
        return i;
    }
    
    Llave buscar(Llave k){
        arbol.nodosVisitados++;
        int i = buscarEnNodo(k);
        if(i < cantidadLlaves && arbol.comparar(k, llaves[i]) == 0)
            return llaves[i];
        if(esHoja)
            return null;
        return hijos[i].buscar(k);
    }
    
    void split(int i){
        NodoB  y = hijos[i];
        NodoB z = new NodoB(arbol, y.esHoja);
        int medio = arbol.maxLlaves / 2;
        z.cantidadLlaves = arbol.minLlaves;
        for (int j = 0; j < arbol.minLlaves; j++)
            z.llaves[j] = y.llaves[medio + 1 + j];
        if (!y.esHoja){
            for (int j = 0; j <= arbol.minLlaves; j++)
                z.hijos[j] = y.hijos[medio + 1 + j];
        }
        y.cantidadLlaves = medio;
        for (int j = cantidadLlaves; j >= i + 1; j--) 
            hijos[j + 1] = hijos[j];
        hijos[i + 1] = z;
        for (int j = cantidadLlaves - 1; j >= i; j--) 
            llaves[j + 1] = llaves[j];
        llaves[i] = y.llaves[medio];
        cantidadLlaves++;
    }
    
    void insertarNoLleno(Llave k){
        int i = cantidadLlaves - 1;
        if(esHoja){
            while(i >= 0 && arbol.comparar(k, llaves[i]) < 0){
                llaves[i + 1] = llaves[i];
                i--;
            }
            llaves[i + 1] = k;
            cantidadLlaves++;
        }else{
            while(i >= 0 && arbol.comparar(k, llaves[i]) < 0)
                i--;
            i++;
            if(hijos[i].cantidadLlaves == arbol.maxLlaves){
                split(i);
                if(arbol.comparar(k, llaves[i]) > 0)
                    i++;
            }
            hijos[i].insertarNoLleno(k);
        }
    }
    
    
}//class nodo b
