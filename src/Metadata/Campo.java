package Metadata;
import java.util.ArrayList;


public class Campo {
    public enum Tipo {ENTERO, DECIMAL, TEXTO, FECHA, BOOLEANO, ENUM};
    ArrayList<String> opciones = new ArrayList<>();
    String nombre;
    int longitudMaxima;
    Tipo tipo;
    boolean obligatorio;
    String valorDefecto;
    
    public Campo(String nombre, int longitudMaxima, Tipo tipo, boolean obligatorio, String valorDefecto) {
        this.nombre = nombre;
        this.longitudMaxima = longitudMaxima;
        this.tipo = tipo;
        this.obligatorio = obligatorio;
        this.valorDefecto = valorDefecto;
    }

    public Campo(ArrayList<String>  opciones, String nombre, int longitudMaxima, Tipo tipo, boolean obligatorio, String valorDefecto) {
        this.opciones = opciones;
        this.nombre = nombre;
        this.longitudMaxima = longitudMaxima;
        this.tipo = tipo;
        this.obligatorio = obligatorio;
        this.valorDefecto = valorDefecto;
    }
    

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getLongitudMaxima() {
        return longitudMaxima;
    }

    public void setLongitudMaxima(int longitudMaxima) {
        this.longitudMaxima = longitudMaxima;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public void setTipo(Tipo tipo) {
        this.tipo = tipo;
    }

    public boolean isObligatorio() {
        return obligatorio;
    }

    public void setObligatorio(boolean obligatorio) {
        this.obligatorio = obligatorio;
    }

    public String getValorDefecto() {
        return valorDefecto;
    }

    public void setValorDefecto(String valorDefecto) {
        this.valorDefecto = valorDefecto;
    }

    public ArrayList<String> getOpciones() {
        return opciones;
    }

    public void setOpciones(ArrayList<String> opciones) {
        this.opciones = opciones;
    }

    public static String validarValor(Tipo tipo, int longitudMax, ArrayList<String> opciones, String valor) {
        if (valor == null) {
            return "";
        }

        switch (tipo) {
            case ENTERO:
                try {
                    Long.parseLong(valor.trim());
                } catch (Exception e) {
                    return "Valor invalido.";
                }
                break;
            case DECIMAL:
                try {
                    new java.math.BigDecimal(valor.trim());
                } catch (Exception e) {
                    return "Valor invalido.";
                }
                break;
            case TEXTO:
                if (valor.length() > longitudMax) {
                    return "Valor invalido.";
                }
                break;
            case FECHA:
                try {
                    java.time.LocalDate.parse(valor.trim());
                } catch (Exception e) {
                    return "Valor invalido.";
                }
                break;
            case BOOLEANO:
                if (!valor.equals("true") && !valor.equals("false")) {
                    return "Valor invalido.";
                }
                break;
            case ENUM:
                if (opciones == null || !opciones.contains(valor.trim())) {
                    return "Valor invalido.";
                }
                break;
        }
        return "";
    }

    @Override
    public String toString() {
        return nombre;
    }
}
