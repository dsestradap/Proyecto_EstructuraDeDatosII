package Metadata;

public class LlaveForanea {
    private final Campo campoLocal;
    private final String archivoReferenciado; // Nombre base del .dat padre (ej. "Vuelos")
    private final String campoReferenciado;   // Nombre de la PK del padre (ej. "VueloID")

    public LlaveForanea(Campo campoLocal, String archivoReferenciado, String campoReferenciado) {
        this.campoLocal = campoLocal;
        this.archivoReferenciado = archivoReferenciado;
        this.campoReferenciado = campoReferenciado;
    }

    public Campo getCampoLocal() {
        return campoLocal;
    }

    public String getArchivoReferenciado() {
        return archivoReferenciado;
    }

    public String getCampoReferenciado() {
        return campoReferenciado;
    }

    @Override
    public String toString() {
        return campoLocal.getNombre() + " -> " + archivoReferenciado + "." + campoReferenciado;
    }
}
