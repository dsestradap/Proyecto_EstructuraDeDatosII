package Metadata;

import Metadata.Campo;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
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
    
    private String validarNombre(String nombre, Campo campoNuevo){
        if(nombre == null || nombre.isBlank() || nombre.isEmpty())
            return "Error. El nombre no puede estar vacio.";
        for (int i = 0; i < campos.size(); i++) {
            if (campoNuevo.getNombre().equalsIgnoreCase(nombre)) 
                return "Error. Este campo ya ha sido agregado";
        }
        return "";
    }
    
    public String agregarCampo(Campo campoNuevo, boolean esLlavePrimaria) {
        String errorValidarNombre = validarNombre(campoNuevo.nombre, campoNuevo);
        if(!errorValidarNombre.isEmpty())
            return errorValidarNombre;
        
        if(campoNuevo.getTipo() == null)
            return "Error. Ingrese un tipo de dato";
        if(campoNuevo.getTipo() == Campo.Tipo.TEXTO){
            if(campoNuevo.getLongitudMaxima() < 0)
                return "Error. Ingrese una longitud valida.";
        }else if (campoNuevo.getLongitudMaxima() != 0)
            return "Error. Solo el tipo texto tiene longitud maxima.";
        
        String errorValidarValor = Campo.validarValor(campoNuevo.getTipo(), campoNuevo.getLongitudMaxima(), campoNuevo.getValorDefecto());
        if (!errorValidarValor.isEmpty())
            return "Error. " + errorValidarValor;
        
        //registros activos
        if (esLlavePrimaria) {
            if(llavePrimaria != null)
                return "Error. Este archivo ya tiene llave primaria. Si desea cambiarla la llave primaria, agrege el campo y utilice el menu campos.";
            if (campoNuevo.getTipo() == Campo.Tipo.BOOLEANO) 
                return "Error. Este campo no puede ser la llave primaria.";
            if(campoNuevo.getValorDefecto() != null)
                return "Error. La llave primaria no puede tener valor por defecto.";
            
        }
        campos.add(campoNuevo);
        if(esLlavePrimaria){
            campoNuevo.setObligatorio(true);
            llavePrimaria = campoNuevo;
        }
        return "Campo agregado correctamente.";
    }

    public String renombrarCampo(Campo campo, String nombreNuevo) {
        if(campo == null || !campos.contains(campo))
            return "Error. Este campo no existe.";
        if (nombreNuevo == null || nombreNuevo.isBlank() || nombreNuevo.isEmpty()) 
            return "Error. Ingrese un nombre valido.";
        if(nombreNuevo.equalsIgnoreCase(campo.getNombre()))
            return "Error. El nombre nuevo es igual al actual.";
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
    
    public String reducirLongitud(Campo campo, int longitudNueva){
        if(campo == null || !campos.contains(campo))
            return "Error. Este campo no existe.";
        if(campo.getTipo() != Campo.Tipo.TEXTO)
            return "Error. Solo los campos tienen longitud maxima.";
        if(longitudNueva < 1)
            return "Error. Longitud invalida.";
        if(campo.getValorDefecto() != null && campo.getValorDefecto().length() > longitudNueva)
            return "Error. El valor defecto no cabe en la longitud nueva.";
        //registros activos
        campo.setLongitudMaxima(longitudNueva);
        return "Longitud reducida correctamente.";
    }
    
    public String cambiarTipo(Campo campo, Campo.Tipo tipoNuevo, int longitudNueva){
        if(campo == null || !campos.contains(campo))
            return "Error. Este campo no existe";
        if(tipoNuevo == null)
            return "Error. Elija un tipo de dato";
        if(tipoNuevo == campo.getTipo())
            return "Error. Este campo ya es este tipo.";
        if(tipoNuevo == Campo.Tipo.TEXTO){
            if(longitudNueva < 1)
                return "Error. Longitud invalida";
            else
                longitudNueva = 0;
        }
        String errorValorDefecto = Campo.validarValor(tipoNuevo, longitudNueva, campo.getValorDefecto());
        if(!errorValorDefecto.isEmpty())
            return errorValorDefecto;
        if(campo == llavePrimaria && tipoNuevo == Campo.Tipo.BOOLEANO)
            return "Erro. Este campo es la llave primaria, y la llave primaria no puede ser booleano";
        //llave foranea
        // validar defecto
        //registros activos
        
        campo.setTipo(tipoNuevo);
        campo.setLongitudMaxima(longitudNueva);
        return "Tipo cambiado correctamente.";
    }

    public String borrarCampo(Campo campoBorrar) {
        if (campoBorrar == null || !campos.contains(campoBorrar)) 
            return "Error. Este campo no esta contenido";
        if (campoBorrar == llavePrimaria) 
            return "Error. No se puede borrar la llave primaria.";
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
    
    public ArrayList<Campo> getCampos() { return campos; }
    public Campo getLlavePrimaria() { return llavePrimaria; }
    public String getNombreArchivo() { return nombreArchivo; }
}
    