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

    String agregarCampo(Campo campoNuevo) {
        //VALIDAR CAMPO CUANDO SE ESTA CREANDO
        for (int i = 0; i < campos.size(); i++) {
            if (campoNuevo.getNombre().equalsIgnoreCase(campos.get(i).getNombre())) 
                return "Error. Este campo ya ha sido agregado";
        }
        //registros activos
        campos.add(campoNuevo);
        return "Campo agregado correctamente.";
    }

    String renombrarCampo(Campo campo, String nombreNuevo) {
        if(!campos.contains(campo))
            return "Error. Este campo no existe.";
        if (nombreNuevo == null || nombreNuevo.isBlank()) 
            return "Error. Ingrese un nombre valido.";
        
        for (int i = 0; i < campos.size(); i++) {
            if (nombreNuevo.equalsIgnoreCase(campos.get(i).getNombre())) 
                return "Error. Este campo ya ha sido agregado";
        }
        String nombreViejo = campo.getNombre();
        if (llavePrimaria.getNombre().equalsIgnoreCase(nombreViejo)) 
            llavePrimaria.setNombre(nombreNuevo);
        
        //indexes y llaves
        campo.setNombre(nombreNuevo);
        return "Campo renombrado correctamente.";
    }
    
    String reducirLongitud(Campo campo, int longitudNueva){
        if(!campos.contains(campo))
            return "Error. Este campo no esta contenido.";
        if(campo.getTipo() != Campo.Tipo.TEXTO)
            return "Error. Solo los campos tienen longitud maxima.";
        if(longitudNueva < 1)
            return "Error. Longitud invalida.";
        if(campo.getValorDefecto().length() > longitudNueva)
            return "Error. El valor defecto no cabe en la longitud nueva.";
        //registros activos
        campo.setLongitudMaxima(longitudNueva);
        return "Longitud reducida.";
    }
    
    String cambiarTipo(Campo campo, Campo.Tipo tipoNuevo, int longitudNueva){
        if(!campos.contains(campo))
            return "Error. Este campo no existe";
        if(tipoNuevo == null)
            return "Error. Elija un tipo de dato";
        if(tipoNuevo == campo.getTipo())
            return "Error. Este campo ya es este tipo.";
        if(campo == llavePrimaria && tipoNuevo == Campo.Tipo.BOOLEANO)
            return "Erro. Este campo es la llave primaria, y la llave primaria no puede ser booleano";
        //llave foranea
        // validar defecto
        //registros activos
        
        campo.setTipo(tipoNuevo);
        campo.setLongitudMaxima(longitudNueva);
        return "Tipo cambiado.";
    }

    String borrarCampo(Campo campoBorrar) {
        if (campoBorrar == llavePrimaria) 
            return "Error. No se puede borrar la llave primaria.";
        
        if (!campos.contains(campoBorrar)) 
            return "Error. Este campo no esta contenido";
        
        //llave foranea
        //validacion fk
        //indice asociado

        campos.remove(campoBorrar);
        return "Campo borrado correctamente.";
    }
    
    public String crearLlavePrimaria(Campo campo){
        if(!campos.contains(campo))
            return "Error. Este campo no existe.";
        if(campo == llavePrimaria)
            return "Este campo ya es la llave primaria.";
        if(campo.getTipo() == Campo.Tipo.BOOLEANO)
            return "Error. Este campo no puede ser la llave primaria.";
        //indices
        campo.setObligatorio(true);
        llavePrimaria = campo;
        return "Llave primaria creada.";
        
    }

     public void guardar(Path ruta) throws ArchivoException {
   
     }
     
     public static ContenidoMetadata cargar(Path ruta) throws ArchivoException {
         return new ContenidoMetadata();
     }
    
}
    