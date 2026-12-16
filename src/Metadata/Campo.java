package Metadata;
import java.util.ArrayList;
import java.math.BigDecimal;

public class Campo {
    public enum Tipo {ENTERO, DECIMAL, TEXTO, FECHA, BOOLEANO, ENUM};
    ArrayList<String> opciones = new ArrayList<>(); //valores permitidos si es enum
    String nombre;
    int longitudMaxima; //max caracteres, solo texto
    Tipo tipo;
    boolean obligatorio; //true si el campo puede quedar vacio
    String valorDefecto; //valor que se usa si no se escribe nada
    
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
    
    //Valida un valor escrtio por el usuario, "" si es valido
    public static String validarValor(Tipo tipo, int longitudMax, ArrayList<String> opciones, String valor) {
        if (valor == null) {
            return "";
        }

        switch (tipo) {
            case ENTERO:
                try {
                    long n = Long.parseLong(valor.trim());
                    if(n<0){
                        return "Valor inválido. No se permiten números negativos. Ejemplo: 25.";
                    }
                } catch (Exception e) {
                    return "Valor inválido. Ejemplo: 25 o 90.";
                }
                break;
            case DECIMAL:
                try {
                    double d = Double.parseDouble(valor.trim());
                    if(d<0){
                        return "Valor inválido. No se permiten números negativos. Ejemplo: 3.14.";
                    }
                    //new java.math.BigDecimal(valor.trim());
                } catch (Exception e) {
                    return "Valor inválido. Ejemplo: 2.14 o 3.15";
                }
                break;
            case TEXTO:
                if (valor.length() > longitudMax) {
                    return "Valor inválido. Máximo de caracteres: " + longitudMax + ". Ejemplo: información.";
                }
                break;
            case FECHA:
                try {
                    java.time.LocalDate.parse(valor.trim());
                } catch (Exception e) {
                    return "Valor inválido. Formato valido: AAAA-MM-DD (Ejemplo: 2026-08-21)";
                }
                break;
            case BOOLEANO:
                if (!valor.equals("true") && !valor.equals("false")) {
                    return "Valor inválido. Opciones validas: true o false";
                }
                break;
            case ENUM:
                if (opciones == null || !opciones.contains(valor.trim())) {
                    return "Valor inválido. Debe ser una de las opciones: "+opciones ;
                }
                break;
        }
        return "";
    }
    /** Compara dos valores segun el tipo
     * Utilizado por el arbol B para ordenar las llves
     * negativo si a < b, 0 si son iguales y positivo si a > b
     */
    public static int comparar(Tipo tipo, String a, String b){
        switch(tipo){
            case ENTERO:
                return Long.compare(Long.parseLong(a.trim()), Long.parseLong(b.trim()));
            case DECIMAL:
                return new java.math.BigDecimal(a.trim()).compareTo(new java.math.BigDecimal(b.trim()));
            case FECHA:
                return java.time.LocalDate.parse(a.trim()).compareTo(java.time.LocalDate.parse(b.trim()));
            case BOOLEANO:
                return Boolean.compare(Boolean.parseBoolean(a.trim()), Boolean.parseBoolean(b.trim()));
            default:
                return a.compareTo(b);
        }
    }//comparar
    @Override
    
    public String toString() {
        return nombre;
    }
}
