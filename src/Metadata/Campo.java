package Metadata;

public class Campo {
    enum Tipo {ENTERO, DECIMAL, TEXTO, FECHA, BOOLEANO};
    String nombre;
    int longitudMaxima;
    Tipo tipo;
    boolean obligatorio;
    String valorDefecto;
    
    /*
    PROBANDO LAS COSAS DE GITHUB PORFIS SERVIR
    AAAAAAAA
    A
    A
    A
    A*/

    public Campo(String nombre, int longitudMaxima, Tipo tipo, boolean obligatorio, String valorDefecto) {
        int cambio = 1;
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
}
