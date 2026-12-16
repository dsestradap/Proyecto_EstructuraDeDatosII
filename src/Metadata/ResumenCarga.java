package Metadata;

import java.util.ArrayList;


public class ResumenCarga {
    public int insertados; //filas insertadas correctamente
    public int rechazados; //filas que no se insertaron
    public final ArrayList<String> errores = new ArrayList<>(); //motivos de rechazo con numero de fila
}
