package ClasesArbolB;
import Metadata.ContenidoMetadata;
import Metadata.Campo;
import java.util.ArrayList;
public class ArbolB {
    NodoB raiz;
    int grado; //t
    int maxLlaves; //t-1
    int minLlaves; //t/2 -1
    Campo.Tipo tipo ;    
    int nodosVisitados;
    boolean valido;
    
    public ArbolB(int grado, Campo.Tipo tipo){
        if(!validarParametros(grado, tipo).isEmpty()){
            valido = false;
            return;
        }
        this.grado = grado;
        this.maxLlaves = grado - 1;
        this.minLlaves = grado / 2 -1;
        this.tipo = tipo;
        this.raiz = new NodoB(this, true);
    }
    public String validarParametros(int grado, Campo.Tipo tipo){
        String error = ContenidoMetadata.validar(grado);
        if(!error.isEmpty())
            return error;
        if(tipo == null)
            return "Error. El tipo de llave es obligatorio.";
        return "";
    }
    int comparar(Llave a, Llave b){
        return Campo.comparar(tipo, a.valor, b.valor);
    }
    public Llave buscar(Llave k){
        nodosVisitados = 0;
        if (!valido || k== null){
            return null;
        }
        return raiz.buscar(k);
    }
    
    public int getNodosVisitados(){
        return nodosVisitados;
    }
    
    public boolean insertar(Llave k){
        nodosVisitados = 0;
        if(!valido || k == null)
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

    public boolean isValido(){
        return valido;
    }
    
    public ArrayList<Llave> buscarRango(Llave inicio, Llave fin){
        nodosVisitados = 0;
        ArrayList<Llave> resultado = new ArrayList<>();
        if(raiz == null || inicio == null || fin == null)
            return resultado;
        if(comparar(inicio, fin) > 0)
            return resultado;
        raiz.buscarRango(inicio, fin, resultado);
        return resultado;
    }
}//class arbol b
