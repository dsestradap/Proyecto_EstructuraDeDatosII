package Metadata;

import Metadata.Campo;
import java.nio.file.Path;
import java.util.ArrayList;
import javax.swing.JOptionPane;

public class ContenidoMetadata {
    String nombreArchivo;
    int versionFormato;
    ArrayList<Campo> campos = new ArrayList<>();
    Campo llavePrimaria;
    //indices definidos
    //llaves foraneas
    int cabeza;

    public enum PoliticaFit {FIRSTFIT, BESTFIT, WORSTFIT};
    PoliticaFit politicaFit;
    int registrosActivos;
    int registrosEliminados;
    int byteLibres;
    final ArrayList<String> indicesPorBorrar = new ArrayList<>();
    
     public ContenidoMetadata() {}
    public ContenidoMetadata(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }

    void agregarCampo(Campo campoNuevo) {
        //VALIDAR CAMPO CUANDO SE ESTA CREANDO
        boolean valido = true;
        for (int i = 0; i < campos.size(); i++) {
            if (campoNuevo.getNombre().equalsIgnoreCase(campos.get(i).getNombre())) {
                valido = false;
                JOptionPane.showMessageDialog(null, "Este campo ya ha sido agregado", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        if (valido) {
            campos.add(campoNuevo);
            //mensaje bueno
        }
    }

    void renombrarCampo(Campo campo, String nombreNuevo) {
        boolean valido = true;
        if (nombreNuevo == null || nombreNuevo.isBlank()) {
            valido = false;
            JOptionPane.showMessageDialog(null, "Ingrese un nombre valido.", "Error", JOptionPane.ERROR_MESSAGE);
        }
        for (int i = 0; i < campos.size(); i++) {
            if (nombreNuevo.equalsIgnoreCase(campos.get(i).getNombre())) {
                valido = false;
                JOptionPane.showMessageDialog(null, "Este campo ya ha sido agregado", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        if (valido) {
            String nombreViejo = campo.getNombre();
            if (llavePrimaria.getNombre().equalsIgnoreCase(nombreViejo)) {
                llavePrimaria.setNombre(nombreNuevo);
            }
            //indexes y llaves
            campo.setNombre(nombreNuevo);
            //mensaje nuevo
        }
    }

    void borrarCampo(Campo campoBorrar) {
        boolean valido = true;
        if (campoBorrar == llavePrimaria) {
            valido = false;
            JOptionPane.showMessageDialog(null, "No se puede borrar la llave primaria.", "Error", JOptionPane.ERROR_MESSAGE);
        }
        if (!campos.contains(campoBorrar)) {
            valido = false;
            JOptionPane.showMessageDialog(null, "Este campo no esta contenido", "Error", JOptionPane.ERROR_MESSAGE);
        }
        //validacion fk
        //indice asociado
        if(valido){
            campos.remove(campoBorrar);
            //mensaje bueno
        }
    }

     public void guardar(Path ruta) throws ArchivoException {
     
     }
     
     public static ContenidoMetadata cargar(Path ruta) throws ArchivoException {
         return new ContenidoMetadata();
     }
    
}
    