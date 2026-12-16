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
    int cantidadLlaves; //llaves en uso
    boolean esHoja; //true si el nodo tiene hijos

    public NodoB(ArbolB arbol, boolean esHoja) {
        this.arbol = arbol;
        this.esHoja = esHoja;
        this.llaves = new Llave[arbol.grado -1];
        this.hijos = new NodoB[arbol.grado];
        this.cantidadLlaves = 0;
    }

    //devuelve la posicion de la primera llave mayor o igual a k, o cantidadLlaves si todas son menores
    //Indica por que hijo hay que bajar
    int buscarEnNodo(Llave k){
        int i = 0;
        while(i < cantidadLlaves && arbol.comparar(k, llaves[i]) > 0)
            i++;
        return i;
    }
    
    //Busqueda exacta, cuenta nodos visitados
    Llave buscar(Llave k){
        arbol.nodosVisitados++;
        int i = buscarEnNodo(k);
        if(i < cantidadLlaves && arbol.comparar(k, llaves[i]) == 0)
            return llaves[i]; //esta en el nodo
        if(esHoja)
            return null;
        return hijos[i].buscar(k); //baja por el hijo que corresponde
    }
    
    /*
    Divide el hijo lleno de hijos[i], subiendo la mediana
    El hijo conserva la mitad izquierda y un nodo nuevo la derecha
    */
    void split(int i){
        NodoB  y = hijos[i]; //hijo que se divide
        NodoB z = new NodoB(arbol, y.esHoja); 
        int medio = arbol.maxLlaves / 2;
        z.cantidadLlaves = arbol.minLlaves;
        //las llaves de la derecha de medio pasan a z
        for (int j = 0; j < arbol.minLlaves; j++)
            z.llaves[j] = y.llaves[medio + 1 + j];
        //si no son hojas se reparten los hijos
        if (!y.esHoja){
            for (int j = 0; j <= arbol.minLlaves; j++)
                z.hijos[j] = y.hijos[medio + 1 + j];
        }
        y.cantidadLlaves = medio; //y se quda con la mitad izquierda
        //se abre espacio para el hijo nuevo y la llave sube
        for (int j = cantidadLlaves; j >= i + 1; j--) 
            hijos[j + 1] = hijos[j];
        hijos[i + 1] = z;
        for (int j = cantidadLlaves - 1; j >= i; j--) 
            llaves[j + 1] = llaves[j];
        llaves[i] = y.llaves[medio]; //sube llave del medio
        cantidadLlaves++;
    }
    
    /*
    Insertar k en el subarbol cuando no esta lleno
    */
    void insertarNoLleno(Llave k){
        int i = cantidadLlaves - 1;//se empieza por la ultima llave
        if(esHoja){
            //corre a la derecha las llaves mayores a k para abrir espacio
            while(i >= 0 && arbol.comparar(k, llaves[i]) < 0){
                llaves[i + 1] = llaves[i];
                i--;
            }
            llaves[i + 1] = k;
            cantidadLlaves++;
        }else{
            //busca el hijo por donde bajar
            while(i >= 0 && arbol.comparar(k, llaves[i]) < 0)
                i--;
            i++;
            if(hijos[i].cantidadLlaves == arbol.maxLlaves){//hijo lleno, se divide
                split(i);
                if(arbol.comparar(k, llaves[i]) > 0)//la llave que subio decide a que mitad ir
                    i++;
            }
            hijos[i].insertarNoLleno(k);
        }
    }
    
    //El hijo i toma una llave de su hermano izquierdo pasadon por el padre
    //La llave del padre baja al hijo y la ultima del hermano sube al padre
    void prestarIzquierda(int i){
        NodoB hijo = hijos[i]; // el que necesita una llve
        NodoB her = hijos[i-1]; //tiene de sobra
        //se abre espacio al inicio del hijo
        for (int j = hijo.cantidadLlaves - 1; j >= 0; j--) 
            hijo.llaves[j+1] = hijo.llaves[j];
        
        if(!hijo.esHoja)
            for (int j = hijo.cantidadLlaves; j >= 0; j--)
                hijo.hijos[j+1] = hijo.hijos[j];
        hijo.llaves[0] = llaves[i-1]; //baja la llave de padre
        
        if(!hijo.esHoja)
            hijo.hijos[0] = her.hijos[her.cantidadLlaves];//el ultimo hijo del hermano pasa al hijo
        llaves[i-1] = her.llaves[her.cantidadLlaves - 1];//sube la ultima llave del hermano
        hijo.cantidadLlaves++;
        her.cantidadLlaves--;
    }
    
    //El hijo i toma una llave de su hermano derecho, pasando por el padre:
    //la llave del padre baja al final del hijo y la primera del hermano sube al padre.
    void prestarDerecha(int i){
        NodoB hijo = hijos[i];//necesita llave
        NodoB her = hijos[i+1];//hermano derecha que tiene de sobra
        hijo.llaves[hijo.cantidadLlaves] = llaves[i];//baja la llave de padre
        if(!hijo.esHoja)
            hijo.hijos[hijo.cantidadLlaves + 1] = her.hijos[0];//el primero hijo del hermano pasa al hijo
        llaves[i] = her.llaves[0];//suba la primera llave del hermano
        for (int j = 1; j < her.cantidadLlaves; j++) 
            her.llaves[j-1] = her.llaves[j];
        if(!her.esHoja){
            for (int j = 1; j <= her.cantidadLlaves; j++) 
                her.hijos[j-1] = her.hijos[j];
        }
        hijo.cantidadLlaves++;
        her.cantidadLlaves--;
    }
    /*
    Fusiona hijos[i] y hijos[i+1] en un solo nodo, bajando la llave del padre que los separa
    Se usa cuando niguno de los dos tiene llaves de sobra
    */
    void merge(int i){
        NodoB y = hijos[i]; //se queda con todo
        NodoB z = hijos[i+1];//es absorbida
        y.llaves[y.cantidadLlaves] = llaves[i]; //baja la llave separadora al padre
        for (int j = 0; j < z.cantidadLlaves; j++) 
            y.llaves[y.cantidadLlaves + 1 + j] = z.llaves[j];
        if(!y.esHoja){
            for (int j = 0; j <= z.cantidadLlaves; j++) 
                y.hijos[y.cantidadLlaves + 1 + j] = z.hijos[j];
        }
        y.cantidadLlaves = y.cantidadLlaves + z.cantidadLlaves + 1;
        //el padre cierra el espacio de la llave y del hijo que desaparecion
        for (int j = i + 1; j < cantidadLlaves; j++) 
            llaves[j-1] = llaves[j];
        for (int j = i + 2; j <= cantidadLlaves; j++) 
            hijos[j-1] = hijos[j];
        cantidadLlaves--;
    }
    
    /*
    Garantiza que hijos[i] tenga mas llaves que el minimo antes de bajar a el
    pide prestadoa un hermano y si no puede, se fusiona
    */
    void asegurarMinimo(int i){
        if(i > 0 && hijos[i-1].cantidadLlaves > arbol.minLlaves)
            prestarIzquierda(i); //el hermano izuiqerdo tiene de sobra
        else if(i < cantidadLlaves && hijos[i+1].cantidadLlaves > arbol.minLlaves)
            prestarDerecha(i); //el hermano derecho tiene de sobra
        else if (i < cantidadLlaves)
            merge(i); //se fusiona con el hermano derecho
        else merge(i-1); //es el ultimo hijo, se fusiona con el izquierdo
    }
    
 
    //Devuelve la llave mas grande del subarbo izquierdo de llaves [i]
    Llave obtenerPredecesor(int i){
        NodoB x = hijos[i];
        while(!x.esHoja)
            x = x.hijos[x.cantidadLlaves]; //ultimo hijo
        return x.llaves[x.cantidadLlaves - 1];
    }
    
    //Devuelve la llave mas pequena del subarbol derecho de llaves[i]
    Llave obtenerSucesor(int i){
        NodoB x = hijos[i+1];
        while(!x.esHoja)
            x = x.hijos[0];//primer hijo
        return x.llaves[0];
    }
    
    //elimina k del subarbol de este noodo, cuidando que ningun nodo baje del minimo de llaves
    void eliminar(Llave k){
        int i = buscarEnNodo(k);
        if(i < cantidadLlaves && arbol.comparar(k, llaves[i]) == 0){//esta en nodo
            if(esHoja){
                //caso 1: esta en una hoja, se quita y se corren las demas
                for (int j = i + 1; j < cantidadLlaves; j++) 
                    llaves[j - 1] = llaves[j];
                cantidadLlaves--;
            }else if (hijos[i].cantidadLlaves > arbol.minLlaves){
                //caso 2a: el hijo izquiero tiene de sobra, se remplzada por su predecesor
                Llave p = obtenerPredecesor(i);
                llaves[i] = p;
                hijos[i].eliminar(p);
            }else if(hijos[i+1].cantidadLlaves > arbol.minLlaves){
                //caseo 2b: el hijo derecho tiene de sobra, se reemplzada por su sucesor
                Llave s = obtenerSucesor(i);
                llaves[i]= s;
                hijos[i+1].eliminar(s);
            }else{
                //caso 2c: ambos estan en el minimo, se fusiona y se elimina en el resultante
                merge(i);
                hijos[i].eliminar(k);
            }
        }else{//no esta en nodo
            if(esHoja)
                return;//no existe
            //caso 3: hay que bajar por hijos[i], si esta en el minimo se refuerza antes
            if(hijos[i].cantidadLlaves == arbol.minLlaves){
                asegurarMinimo(i);
                if(i > cantidadLlaves)// el hijo se fusionó con su hermano izquierdo, quedó una posición antes
                    i--;
            }
            hijos[i].eliminar(k);
        }//else
    }//eliminar
    
    //Agrega a resultado las llaves entre incio y fin
    void buscarRango(Llave inicio, Llave fin, ArrayList<Llave> resultado){
        arbol.nodosVisitados++;
        int i = buscarEnNodo(inicio); //primera llave>= inicio
        while(i < cantidadLlaves){
            //el hijo i tiene valores menores que llave[i]
            if(!esHoja && arbol.comparar(llaves[i], inicio) != 0)
                hijos[i].buscarRango(inicio, fin, resultado);
            if(arbol.comparar(llaves[i], fin) > 0) //se paso del rango
                return;
            resultado.add(llaves[i]); //esta en el rango
            if(arbol.comparar(llaves[i], fin) == 0) //lego al final del rango
                return;
            i++;
        }
        //si se recorrieron todas las llaves, falta el ultimo hijo
        if(!esHoja)
            hijos[i].buscarRango(inicio, fin, resultado);
    }
    
    /*
    Escribe el nodo en el .idx y luego sus hijos (recorrido en preorden)
    Por cada nodo se escribe esHoja, cantidad de llaves y llave (valor + offset)
    */
    void escribir(DataOutputStream out) throws Exception {
        out.writeBoolean(esHoja);  
        out.writeInt(cantidadLlaves);
        for (int i = 0; i < cantidadLlaves; i++) {
            out.writeUTF(llaves[i].valor);
            out.writeInt(llaves[i].offset);
        }
        //los hijos vanuno tras otros
        if(!esHoja)
            for (int i = 0; i <= cantidadLlaves; i++)
                hijos[i].escribir(out);
    }
    
    //Cuenta las llaves del nodo y sus descendientes
    public int contarLlaves(){
        int total = cantidadLlaves;
        if(!esHoja)
            for (int i = 0; i <= cantidadLlaves; i++)
                total += hijos[i].contarLlaves();
        return total;
    }
    
    /*
    Leer un nodo .idx y recursivamente sus hijos
    Valida la cantidad de llaves para que un archivo danado lance exception
    */
    static NodoB leer(DataInputStream in, ArbolB arbol) throws IOException {
        boolean hoja = in.readBoolean(); // es hoja
        NodoB n = new NodoB(arbol, hoja);
        int cant = in.readInt(); //cantidad de llaves
        if(cant < 0 || cant > arbol.maxLlaves)
            throw new IOException("Nodo con cantidad de llaves inválida.");
        n.cantidadLlaves = cant;
        for (int i = 0; i < cant; i++) { //cada llave, valor y offset
            String valor = in.readUTF();
            int offset = in.readInt();
            n.llaves[i] = new Llave(valor, offset);
        }
        if(!hoja) // los hijos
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
