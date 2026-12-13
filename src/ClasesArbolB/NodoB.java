package ClasesArbolB;
import Metadata.ContenidoMetadata;
import Metadata.Campo;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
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
    
    void prestarIzquierda(int i){
        NodoB hijo = hijos[i];
        NodoB her = hijos[i-1];
        for (int j = hijo.cantidadLlaves - 1; j >= 0; j--) 
            hijo.llaves[j+1] = hijo.llaves[j];
        
        if(!hijo.esHoja)
            for (int j = hijo.cantidadLlaves; j >= 0; j--)
                hijo.hijos[j+1] = hijo.hijos[j];
        hijo.llaves[0] = llaves[i-1];
        
        if(!hijo.esHoja)
            hijo.hijos[0] = her.hijos[her.cantidadLlaves];
        llaves[i-1] = her.llaves[her.cantidadLlaves - 1];
        hijo.cantidadLlaves++;
        her.cantidadLlaves--;
    }
    
    void prestarDerecha(int i){
        NodoB hijo = hijos[i];
        NodoB her = hijos[i+1];
        hijo.llaves[hijo.cantidadLlaves] = llaves[i];
        if(!hijo.esHoja)
            hijo.hijos[hijo.cantidadLlaves + 1] = her.hijos[0];
        llaves[i] = her.llaves[0];
        for (int j = 1; j < her.cantidadLlaves; j++) 
            her.llaves[j-1] = her.llaves[j];
        if(!her.esHoja){
            for (int j = 1; j <= her.cantidadLlaves; j++) 
                her.hijos[j-1] = her.hijos[j];
        }
        hijo.cantidadLlaves++;
        her.cantidadLlaves--;
    }
    void merge(int i){
        NodoB y = hijos[i];
        NodoB z = hijos[i+1];
        y.llaves[y.cantidadLlaves] = llaves[i];
        for (int j = 0; j < z.cantidadLlaves; j++) 
            y.llaves[y.cantidadLlaves + 1 + j] = z.llaves[j];
        if(!y.esHoja){
            for (int j = 0; j <= z.cantidadLlaves; j++) 
                y.hijos[y.cantidadLlaves + 1 + j] = z.hijos[j];
        }
        y.cantidadLlaves = y.cantidadLlaves + z.cantidadLlaves + 1;
        for (int j = i + 1; j < cantidadLlaves; j++) 
            llaves[j-1] = llaves[j];
        for (int j = i + 2; j <= cantidadLlaves; j++) 
            hijos[j-1] = hijos[j];
        cantidadLlaves--;
    }
    
    void asegurarMinimo(int i){
        if(i > 0 && hijos[i-1].cantidadLlaves > arbol.minLlaves)
            prestarIzquierda(i);
        else if(i < cantidadLlaves && hijos[i+1].cantidadLlaves > arbol.minLlaves)
            prestarDerecha(i);
        else if (i < cantidadLlaves)
            merge(i);
        else merge(i-1);
    }
    
    Llave obtenerPredecesor(int i){
        NodoB x = hijos[i];
        while(!x.esHoja)
            x = x.hijos[x.cantidadLlaves];
        return x.llaves[x.cantidadLlaves - 1];
    }
    
    Llave obtenerSucesor(int i){
        NodoB x = hijos[i+1];
        while(!x.esHoja)
            x = x.hijos[0];
        return x.llaves[0];
    }
    
    void eliminar(Llave k){
        int i = buscarEnNodo(k);
        if(i < cantidadLlaves && arbol.comparar(k, llaves[i]) == 0){//esta en nodo
            if(esHoja){
                for (int j = i + 1; j < cantidadLlaves; j++) 
                    llaves[j - 1] = llaves[j];
                cantidadLlaves--;
            }else if (hijos[i].cantidadLlaves > arbol.minLlaves){
                Llave p = obtenerPredecesor(i);
                llaves[i] = p;
                hijos[i].eliminar(p);
            }else if(hijos[i+1].cantidadLlaves > arbol.minLlaves){
                Llave s = obtenerSucesor(i);
                llaves[i]= s;
                hijos[i+1].eliminar(s);
            }else{
                merge(i);
                hijos[i].eliminar(k);
            }
        }else{//no esta en nodo
            if(esHoja)
                return;//no existe
            if(hijos[i].cantidadLlaves == arbol.minLlaves){
                asegurarMinimo(i);
                if(i > cantidadLlaves)
                    i--;
            }
            hijos[i].eliminar(k);
        }//else
    }//eliminar
    
    void buscarRango(Llave inicio, Llave fin, ArrayList<Llave> resultado){
        arbol.nodosVisitados++;
        int i = buscarEnNodo(inicio);
        while(i < cantidadLlaves){
            if(!esHoja && arbol.comparar(llaves[i], inicio) != 0)
                hijos[i].buscarRango(inicio, fin, resultado);
            if(arbol.comparar(llaves[i], fin) > 0)
                return;
            resultado.add(llaves[i]);
            if(arbol.comparar(llaves[i], fin) == 0)
                return;
            i++;
        }
        if(!esHoja)
            hijos[i].buscarRango(inicio, fin, resultado);
    }
    
    void escribir(DataOutputStream out) throws Exception {
        out.writeBoolean(esHoja);  
        out.writeInt(cantidadLlaves);
        for (int i = 0; i < cantidadLlaves; i++) {
            out.writeUTF(llaves[i].valor);
            out.writeInt(llaves[i].offset);
        }
        if(!esHoja)
            for (int i = 0; i <= cantidadLlaves; i++)
                hijos[i].escribir(out);
    }
    
    public int contarLlaves(){
        int total = cantidadLlaves;
        if(!esHoja)
            for (int i = 0; i <= cantidadLlaves; i++)
                total += hijos[i].contarLlaves();
        return total;
    }
    
    static NodoB leer(DataInputStream in, ArbolB arbol) throws IOException {
        boolean hoja = in.readBoolean();
        NodoB n = new NodoB(arbol, hoja);
        int cant = in.readInt();
        if(cant < 0 || cant > arbol.maxLlaves)
            throw new IOException("Nodo con cantidad de llaves inválida.");
        n.cantidadLlaves = cant;
        for (int i = 0; i < cant; i++) {
            String valor = in.readUTF();
            int offset = in.readInt();
            n.llaves[i] = new Llave(valor, offset);
        }
        if(!hoja)
            for (int i = 0; i <= cant; i++)
                n.hijos[i] = leer(in, arbol);
        return n;
    }

    public ArbolB getArbol() {
        return arbol;
    }

    public Llave[] getLlaves() {
        return llaves;
    }

    public NodoB[] getHijos() {
        return hijos;
    }

    public int getCantidadLlaves() {
        return cantidadLlaves;
    }

    public boolean isEsHoja() {
        return esHoja;
    }
    
    
}//class nodo b
