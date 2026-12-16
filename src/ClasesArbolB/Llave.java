package ClasesArbolB;

public class Llave {
    String valor; //valor del campo indexado
    int offset; //posicion en bytes de registro

    public Llave(String valor, int offset) {
        this.valor = valor;
        this.offset = offset;
    }

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }
}
