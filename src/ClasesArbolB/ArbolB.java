package ClasesArbolB;
import Metadata.ContenidoMetadata;
import Metadata.Campo;
public class ArbolB {
    NodoB raiz;
    int grado; //t
    int maxLlaves; //t-1
    int minLlaves; //t/2 -1
    Campo.Tipo tipo ;
    boolean unico; //false -> llave = valor + offset
    int nodosVisitados;
    
    public ArbolB(int grado){
        String err = ContenidoMetadata.validar(grado);
        if(!err.isEmpty())
            return;
        if(tipo == null)
            return;
        this.grado = grado;
        this.maxLlaves = grado - 1;
        this.minLlaves = grado / 2 -1;
        this.tipo = tipo;
        this.unico = unico;
        this.raiz = new NodoB(this, true);
    }
    int comparar(Llave a, Llave b){
        int campo = Campo.comparar(tipo, a.valor, b.valor);
        if (campo != 0 || unico)
            return campo;
        return Integer.compare(a.offset, b.offset);
    }
    public Llave busacr(Llave k){
        nodosVisitados = 0;
        if (k== null){
            return null;
        }
        return raiz.buscar(k);
    }
    
    public int getNodosVisitados(){
        return nodosVisitados;
    }
    
    public boolean insertar(Llave k){
        nodosVisitados = 0;
        if(k == null)
            return false;
        if(raiz.buscar(k) != null)
            return false;
        NodoB r = raiz;
        if(r.cantidadLlaves == maxLlaves){
            NodoB s = new NodoB(this, false);
            s.hijos[0] = r;
            raiz = s;
            s.split(0);
            s.insertarNoLleno(k);
        }else{
            r.insertarNoLleno(k);
        }
        return true;
    }
    
    public boolean eliminar(Llave k){
        nodosVisitados = 0;
        if(k == null || raiz == null || raiz.buscar(k) == null)
            return false;
        raiz.eliminar(k);
        if(raiz.cantidadLlaves == 0 && !raiz.esHoja)
            raiz = raiz.hijos[0];
        return true;
    }

}//class arbol b
