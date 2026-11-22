
package Metadata;

public class Indice {
    Campo campo;            
    int ordenArbol;               
    boolean unico;          
    String nombreArchivo;   

    public Indice(Campo campo, int ordenArbol, boolean unico, String nombreArchivo) {
        this.campo = campo;
        this.ordenArbol = ordenArbol;
        this.unico = unico;
        this.nombreArchivo = nombreArchivo;
    }

    public Campo getCampo() {
        return campo;
    }

    public int getOrdenArbol() {
        return ordenArbol;
    }

    public boolean isUnico() {
        return unico;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }
}
