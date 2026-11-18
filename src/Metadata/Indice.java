/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Metadata;

/**
 *
 * @author mache
 */
public class Indice {
    String campo;            
    int orden;               
    boolean unico;          
    String archivoIndice;   

    public Indice(String campo, int orden, boolean unico, String archivoIndice) {
        this.campo = campo;
        this.orden = orden;
        this.unico = unico;
        this.archivoIndice = archivoIndice;
    }

    public String getCampo() {
        return campo;
    }

    public int getOrden() {
        return orden;
    }

    public boolean isUnico() {
        return unico;
    }

    public String getArchivoIndice() {
        return archivoIndice;
    }
}
