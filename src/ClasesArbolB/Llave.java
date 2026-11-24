package ClasesArbolB;

public class Llave {
    String valor; 
    int offset;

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
