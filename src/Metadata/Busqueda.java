package Metadata;

import java.util.ArrayList;

public class Busqueda {
      public final ArrayList<Integer> offsets = new ArrayList<>(); //offsets de los registros encontrados
        public int registrosLeidos; //registros leidos del .dat
        public int nodosVisitados; 
        public double tiempoMs;
        public long tiempoNs;
        public boolean usoIndice; //tru si se resolvio con arbol B, false si fue secuencial
}
