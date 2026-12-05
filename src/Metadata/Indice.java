
package Metadata;

public class Indice {
    Campo campo;            
    int ordenArbol;                        
    String nombreArchivo;   

    public Indice(Campo campo, int ordenArbol, String nombreArchivo) {
        this.campo = campo;
        this.ordenArbol = ordenArbol;
        this.nombreArchivo = nombreArchivo;
    }

    public Campo getCampo() {
        return campo;
    }

    public int getOrdenArbol() {
        return ordenArbol;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

}
