package Metadata;

public class Indice {
    Campo campo; // campo que se indexa     
    int ordenArbol; //orden del arbol B                   
    String nombreArchivo; //archivo .idx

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
