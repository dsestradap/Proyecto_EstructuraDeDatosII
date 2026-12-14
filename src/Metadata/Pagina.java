package Metadata;

import java.util.ArrayList;

public class Pagina {
      public final ArrayList<String[]> filas = new ArrayList<>();
        /** Cursor para pedir la pagina siguiente; -1 si no hay mas. */
        public long siguiente = -1;
        public int registrosLeidos;   // registros leidos del .dat para armar ESTA pagina
        public int nodosVisitados;    // nodos de arbol B visitados para armar ESTA pagina
}
