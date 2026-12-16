package AvailList;

import Metadata.ArchivoException;
import Metadata.ContenidoMetadata;
import static Metadata.ContenidoMetadata.PoliticaFit.BESTFIT;
import static Metadata.ContenidoMetadata.PoliticaFit.WORSTFIT;
import java.io.RandomAccessFile;
import java.util.ArrayList;

public class AvailList {

    //Tamaño minimo que puede tener un hueco: 4(tamaño) +1(marca) +4(anterior) +4(siguiente) +4(tamaño repetido)
    private static final int TAM_META_HUECO = 17;
    
    //un int ocupa 4 bytes se usa para ubicar el footer(offset +tamaño - 4)
    private static final int TAM_INT = 4;
    
    //El byte que indica si un hueco esta libre o en uso.
    public static final byte MARCA_HUECO = 0;  //bloque libre
    public static final byte MARCA_ACTIVO = 1; //bloque en uso
    
    //Posiciones en bytes de cada campo del encabezado
    private static final int POS_TAMANO = 0;
    private static final int POS_MARCA = 4;
    private static final int POS_ANTERIOR = 5;
    private static final int POS_SIGUIENTE = 9;
    
    //Tamano real del ultimo bloque que se reservo. Puede ser mayor al pedido
    //si el sobrante era muy pequeño para hacer otro  hueco; Se usa para saber 
    //cuantos bytes ecribir. 
    private int ultimoTamanoReservado;
    private final RandomAccessFile raf; //El archivo .dat abierto, donde se leen y escriben los huecos
    private final ContenidoMetadata meta; //Metadata del arcivo

    public AvailList(RandomAccessFile raf, ContenidoMetadata meta) {
        this.raf = raf;
        this.meta = meta;
    }
    
    //Lee el tamaño de un hueco dado su offset del inicio
    //El tamaño son los primeros 4 bytes del bloque
    int leerTamano(int offset) throws ArchivoException {
        try {
            //Se mueve al inicio del bloque + la posicion del tamaño
            raf.seek(offset + POS_TAMANO);
            //Lee 4 bytes y los devuelve como un int
            return raf.readInt();
        } catch (java.io.IOException e) { // Error de disco:
            throw new ArchivoException("No se pudo leer el tamaño del hueco: " + e.getMessage());
        }
    }

    //Lee el offset del hueco Siguiente en el avail list, dado el offset de un hueco.
    //Devuelve -1 si este hueco es el ultimo de la lista. 
    int leerSiguiente(int offset) throws ArchivoException {
        try {
            //Salta 9 bytes desde el inicio del hueco: 4(tamaño) + 1(marca) + 4(anterior)
            raf.seek(offset + POS_SIGUIENTE);
            //Lee los 4 bytes del campo "siguiente"
            return raf.readInt();
        } catch (java.io.IOException e) { // Error de disco:
            throw new ArchivoException("No se pudo leer el siguiente del hueco: " + e.getMessage());
        }
    }

    //Lee el offset del hueco ANTERIOR en el avail list, dado el offset de un hueco.
    /// Devuelve -1 si este hueco es el primero de la lista (la cabeza).
    int leerAnterior(int offset) throws ArchivoException {
        try {
            //Salta 5 bytes desde el inicio del hueco: 4(tamaño) + 1(marca)
            raf.seek(offset + POS_ANTERIOR);
            //Lee los 4 bytes del campo "anterior"
            return raf.readInt();
        } catch (java.io.IOException e) { // Error de disco:
            throw new ArchivoException("No se pudo leer el anterior del hueco: " + e.getMessage());
        }
    }
    //Escribe un hueco campleto en el archivo: encabezado (tamaño, marca, anterior, siguiente) y el 
    //footer(los ultimos 4 bytes del bloque). S usa cada vez qu se crea un nuevo hueco o se cambia el tamaño.
    void escribirHueco(int offset, int tamano, int anterior, int siguiente) throws ArchivoException {
        // Un hueco más pequeño que 17 bytes no cabría su propio encabezado + footer
        if (tamano < TAM_META_HUECO) {
            throw new ArchivoException("El tamaño minimo: " + TAM_META_HUECO + ". El tamaño que se recibio: " + tamano);
        }
        try {
            raf.seek(offset + POS_TAMANO); //inicio del hueco
            raf.writeInt(tamano);          //bytes 0-3: tamaño del hueco
            raf.writeByte(MARCA_HUECO);    //byte 4: marca 0 = libre
            raf.writeInt(anterior);        //bytes 5-8: puntero al hueco anterior
            raf.writeInt(siguiente);       //bytes 9-12: puntero al hueco siguiente
            //Footer: el ultimos 4 bytes del bloque
            //Sirve para que, al liberar el bloque del adelante, se pueda leer este tamano
            //y fusionar los dos huecos.
            raf.seek(offset + tamano - TAM_INT);
            raf.writeInt(tamano);
        } catch (java.io.IOException e) {// Error de disco:
            throw new ArchivoException("No se pudo escribir el hueco: " + e.getMessage());
        }
    }
    
    //Cambia solo el puntero "anterior" de un hueco que ya existe en el archivo, 
    //sin tocar su tamaño, su marca ni su puntero "siguiente"
    void escribirAnterior(int offset, int valor) throws ArchivoException {
        try {
            // Salta 5 bytes desde el inicio del hueco: 4 (tamaño) + 1 (marca)
            raf.seek(offset + POS_ANTERIOR);
            // Sobrescribe los 4 bytes del campo "anterior"
            raf.writeInt(valor);
        } catch (java.io.IOException e) {// Error de disco:
            throw new ArchivoException("No se pudo escribir el anterior del hueco: " + e.getMessage());
        }
    }

    //Cambia solo el puntero "siguiente" de un hueco que ya existe en el archivo, 
    //sin tocar su tamaño, su marca ni su puntero "anterior"
    void escribirSiguiente(int offset, int valor) throws ArchivoException {
        try {
            //Salta 9 bytes desde el inicio del hueco: 4 (tamaño) + 1 (marca) + 4 (anterior)
            raf.seek(offset + POS_SIGUIENTE);
            //Sobrescribe los 4 bytes del campo "siguiente"
            raf.writeInt(valor);
        } catch (java.io.IOException e) {// Error de disco:
            throw new ArchivoException("No se pudo escribir el siguiente del hueco: " + e.getMessage());
        }
    }

    //Dice si en offset empieza un hueco libre o en uso.
    //Se usa al fusionar huecos vecinos en liberar()
    boolean esHueco(int offset) throws ArchivoException {
        try {
            //Si el offset es negativo o la posicion de la marca cae fuera del archivo,
            //no hay ningun bloque ahi, asi que no puede ser hueco.
            //esto cubre el caso de un bloque que termina al final del archivo. 
            if (offset < 0 || offset + POS_MARCA >= raf.length()) {
                return false;
            }
            // Salta al byte de la marca (offset + 4): primero van los 4 bytes del tamaño
            raf.seek(offset + POS_MARCA);
            byte valor = raf.readByte();
            // MARCA_HUECO = 0 -> hueco; MARCA_ACTIVO = 1 -> registro
            return valor == MARCA_HUECO;
        } catch (java.io.IOException e) {// Error de disco:
            throw new ArchivoException("No se pudo leer la marca: " + e.getMessage());
        }
    }

    //Decide si un huevo NUEVO debe ir antes que uno EXISTENTE en la lista, segun la politica.
    //Sirve para insertar la lista ordenada. 
    private boolean iraAntes(int nuevo, int existente) {
        return switch (meta.getPoliticaFit()) {
            case BESTFIT -> nuevo < existente;//lista de menor a mayor
            case WORSTFIT -> nuevo > existente;//lista de mayor a menor
            default -> true; //FIRSTFIT: Siempre va al inicio
        }; 
    }

    //Mete un hueco en el avail list en la posicion que le toca segun la politica
    //lo escribe en el archivo y reenlaza a sus archivos
    void insertarEnLista(int offset, int tamano) throws ArchivoException {
        int ant = -1;//No hay anterior
        int sig = meta.getCabeza();//Empieza mirando el primer hueco de la lisat
        int limite = limiteIteraciones();//Tope para detectar listas corruptas
        int pasos = 0;
        
        //Avanza por la lista mientras el nuevo no vaya antes del hueco actual
        while (sig != -1 && !iraAntes(tamano, leerTamano(sig))) {
            //Si da mas vueltas que huecos posibles, la lista tiene un ciclo
            if (++pasos > limite) {
                throw new ArchivoException("Avail list corrupta: ciclo detectado.");
            }
            ant = sig; //El hueco actual pasa a ser el anterior del nuevo 
            sig = leerSiguiente(sig);//Y se mira el siguiente
        }
        
        //Escribe el hueco nuevo ya con sus vecinos
        escribirHueco(offset, tamano, ant, sig);
        
        //Reenlaza al vecino de atras para que apunte al nuevo.
        //Si no hay vecino de atras, el nuevo es la cabeza de la lista
        if (ant != -1) {
            escribirSiguiente(ant, offset);
        } else {
            meta.setCabeza(offset);
        }
        //Reenlaza al vecino de adelante para que su "anterior" sea el nuevo
        if (sig != -1) {
            escribirAnterior(sig, offset);
        }
        //Suma el tamaño al contador de bytes libre de la metadata
        meta.setByteLibres(meta.getByteLibres() + tamano);
    }

    //Quira un hueco de la lista enlazada: hace que su vecino de atras y su vecino de 
    //adelante se apunten entre si, y se resta su tamaño de los bytes libres.
    //No se borra los bytes del hueco en el archivo; solo lo desconceta de la lisat.
    //Se usa cuando un hueco se reserva o se fusiona con otro.
    void sacarDeLista(int offset) throws ArchivoException {
        //Se leen los datos del hueco antes de reenlazar a los vecinos
        int ant = leerAnterior(offset); //vecino de atras (-1 si es la cabeza)
        int sig = leerSiguiente(offset);//vecino de adelante (-1 si es el ultimo
        int tam = leerTamano(offset);   // se necesita para actualizar byteLibres
        if (ant != -1) {
            escribirSiguiente(ant, sig);//el de atras ahora apunta al de adelante
        } else {
            meta.setCabeza(sig);//Si no hay nadie atras, el de adelante para a ser el primero
        }
        if (sig != -1) {
            escribirAnterior(sig, ant);//El de adelante ahora apunto al de atras
        }
        //El espacio de este hueco ya no esta disponible en la lista
        meta.setByteLibres(meta.getByteLibres() - tam);
    }

    //Calcula cuantos huecos pueden existir como maximo, para detectar listas corruptas.
    //Un hueco ocupa al menos 17 bytes, asi que en un archivo de N bytes no caben mas de
    //N / 17 huecos. SI al recorrer la lista supera los pasos maximos, hay un ciclo.
    private int limiteIteraciones() throws ArchivoException {
        try {
            return (int) (raf.length() / TAM_META_HUECO) + 1;
        } catch (java.io.IOException e) {// Error de disco:
            throw new ArchivoException("No se pudo leer el tamaño del archivo: " + e.getMessage());
        }
    }

    //Busca en la lista el hueco donde reservar un bloque de tamanoNecesario bytes.
    //Devuelve el offset del hueco elegido o -1 si ninguno sirve (por lo que se guardaria
    //al final del archivo). Como la lista se mantiene ordenada segun la politica, no hace 
    //falta revisarla completa.
    int buscarHueco(int tamanoNecesario) throws ArchivoException {
        int cabeza = meta.getCabeza();
        //Lista vacia: no hay huecos
        if (cabeza == -1) {
            return -1;
        }
        //WORSTFIT: solo se revisa la cabeza con el hueco mas grande
        if (meta.getPoliticaFit() == ContenidoMetadata.PoliticaFit.WORSTFIT) {
            return cabe(leerTamano(cabeza), tamanoNecesario) ? cabeza : -1;
        }
        //FIRSTFIT: recorre hasta el primero que quepa
        //BESTFIT: la lista esta ordenada de menor a mayor, asi que el primero que quepa
        return buscarFirstFit(tamanoNecesario);
    }

    //Recorre el avail list desde la cabeza y devuelve el offset del primer hueco cuyo
    //tamaño alcance para guardar tamanoNecesario bytes. Devuelve -1 si ninguno cabe.
    int buscarFirstFit(int tamanoNecesario) throws ArchivoException {
        int actual = meta.getCabeza(); //Empieza por el primer hueco de la lista
        int limite = limiteIteraciones();//Tope para detectar listas corruptas
        int pasos = 0;
        //Se detiene al llegar al final de la lista (-1)
        while (actual != -1) {
            //Mas pasos que huecos posibles significa que la lista da un ciclo
            if (++pasos > limite) {
                throw new ArchivoException("Avail list corrupta: ciclo detectado.");
            }
            //Si este hueco alcanza, se devuelve de inmediato sin revisar los demas
            if (cabe(leerTamano(actual), tamanoNecesario)) {
                return actual;
            }
            //Si no alcanza, pasa al siguiente hueco de la lista
            actual = leerSiguiente(actual);
        }
        //Se recorrio toda la lista y ninguno alcanzo
        return -1;
    }

    //Reodena el avail list segun la politica actual. Devuelve true si cambio algo.
    //Se usa cuando se cambia la politica o se abre un archivo cuya lista quedo en otro orden.
    //Solo cambia los punteros anterior/siguiente: no edita los datos.
    public boolean reordenar() throws ArchivoException {
        ContenidoMetadata.PoliticaFit p = meta.getPoliticaFit();
        //FIRSTFIT acepta cualquier orden, asi que no hay nada que arreglar
        if (p == ContenidoMetadata.PoliticaFit.FIRSTFIT) {
            return false;
        }
        //Orden actual de la lista, leida del archivo: cada elemento es {offset, tamano}
        ArrayList<int[]> actual = listarHuecos();
        //Copia que se ordena segun la politica (la original se conserva para comparar)
        ArrayList<int[]> ordenada = new ArrayList<>(actual);
        if (p == ContenidoMetadata.PoliticaFit.BESTFIT) {
            ordenada.sort((x, y) -> Integer.compare(x[1], y[1])); //Menor a mayor
        } else {
            ordenada.sort((x, y) -> Integer.compare(y[1], x[1])); //Mayor a menor
        }
        //Compara las dos listas hueco por hueco, si ya conciden, no hay nada que cambiar
        boolean igual = true;
        for (int i = 0; i < actual.size(); i++) {
            if (actual.get(i)[0] != ordenada.get(i)[0]) {
                igual = false;
                break;
            }
        }
        if (igual) {
            return false;
        }
        //Reescribe los punteros de cada hueco segun el nuevo orden.
        //El primer no tiene anterior (-1) y el ultimo no tiene siguiente (-1)
        for (int i = 0; i < ordenada.size(); i++) {
            int off = ordenada.get(i)[0];
            escribirAnterior(off, i == 0 ? -1 : ordenada.get(i - 1)[0]);
            escribirSiguiente(off, i == ordenada.size() - 1 ? -1 : ordenada.get(i + 1)[0]);
        }
        //El primer hueco de la lista ordenada pasa a ser la cabeza
        meta.setCabeza(ordenada.get(0)[0]);
        return true;
    }

    //Dice si un hueco de tamaño tam alcanza para guardar necesario bytes
    private boolean cabe(int tam, int necesario) {
        return tam >= necesario;
    }

    //Toma un hueco elegido por BuscarHueco y la parte en dos:
    //  -la parte de adelante (necesario bytes9 es la que se entrega para el registro
    //  -El sobrante se queda como hueco nuevo, de vuelta en la lista
    //Si el sibrante es demasiado pequeño para ser un hueco, se entrega el hueco completo.
    //Devuelte el tamaño real entregado que puede ser mayor que "necesario"
    int dividirHueco(int offset, int necesario) throws ArchivoException {
        int tam = leerTamano(offset);
        //El sobrante debe medir al menos el minimo configurado y nunca menos de 17 bytes
        int minimo = Math.max(meta.getTamanoMinimoHueco(), TAM_META_HUECO); 
        //El hueco original sal de la lista
        sacarDeLista(offset);
        int sobrante = tam - necesario;
        if (sobrante >= minimo) {
            //El sobrante empieza justo donde termina la parte entregada
            //insertarEnLista lo escribe y lo coloca en su lugar segun su politica
            insertarEnLista(offset + necesario, sobrante);
            return necesario;
        }
        //Sobrante muy pequeño que se entrega todo el hueco ( queda un poco de 
        //escpacio desperdiciado dentro del bloque, que es "fragmentacion interna")
        return tam;
    }

    //Reserva espacio para un bloqque de "tamano" bytes usando el avail list
    //Devuelve el offset donde se debe escribir o -1 si no hay ningun hueco que sirve,
    //por lo que se ingresa alfinal del archivo. EL tamaño real reservado se consulta 
    //despues con getUltimoTamanoReservado().
    public int reservar(int tamano) throws ArchivoException {
        if (tamano <= 0) {
            throw new ArchivoException("El tamaño a reservar debe ser mayor que 0.");
        }
        //Un bloque nunca puede medir menos de 17 bytes, para que al liberarse
        //pueda convertise en un hueco valido
        if (tamano < TAM_META_HUECO) {
            tamano = TAM_META_HUECO;
        }
        //Busca segun la politica
        int offset = buscarHueco(tamano);
        if (offset == -1) {
            //No hay hueco: se guarda el tamaño para que el que llama lo use al final del archivo
            ultimoTamanoReservado = tamano;
            return -1;
        }
        //Hay hueco: se parte y se guarda cuanto se entrego realmente
        ultimoTamanoReservado = dividirHueco(offset, tamano);
        return offset;
    }

    //Tamaño real del ultimo bloqur reservado con reservar(). Puede ser mayor que el 
    //pedidio si el sobrante era muy pequeño y se entrego el hueco completo.
    public int getUltimoTamanoReservado() {
        return ultimoTamanoReservado;
    }

    //Devuelve un bloque al avail list, fusionandolocon los hueco veccinos
    //para evitar muchos huecos pequeños pegados.
    public void liberar(int offset, int tamano) throws ArchivoException {
        if (tamano < TAM_META_HUECO) {
            throw new ArchivoException("No se puede liberar menos de " + TAM_META_HUECO + " bytes. Se recibio: " + tamano);
        }
        //El bloque siguiente empieza justo donde termina este
        int posSiguiente = offset + tamano;
        if (esHueco(posSiguiente)) {
            int tamSiguiente = leerTamano(posSiguiente);
            sacarDeLista(posSiguiente); //El hueco vecino desaparece como hueco aparte
            tamano += tamSiguiente;     //Y su espacio se suma al que se libera
        }
        //Solo si no es el primer bloque del archivo
        if (offset > ContenidoMetadata.INICIO_DATOS) {
            //El footer del blorque anterior (4 bytes antes del offset) dice cuanto mide
            int tamAnterior = leerTamano(offset - TAM_INT);
            int inicioAnterior = offset - tamAnterior; //De ahi se calcula donde empieza
            //Se verifica que de verdad sea un bloque valido antes de fusionar: 
            //  - tamaño mayor a 17 y dentro del area de datos
            //  - esa posicion si esta marcada como hueco 
            //  - su tamaño de inicio concide con su footer
            if (tamAnterior >= TAM_META_HUECO && inicioAnterior >= ContenidoMetadata.INICIO_DATOS
                    && esHueco(inicioAnterior) && leerTamano(inicioAnterior) == tamAnterior) {
                sacarDeLista(inicioAnterior);//El hueco de atras se une al nuevo
                offset = inicioAnterior;     //El hueco fusionado empieza en el de atras
                tamano += tamAnterior;
            }
        }
        //Se inserta el hueco resultante, ya fusionado, en la lista segun la politica
        insertarEnLista(offset, tamano);
    }

    //Devuelve todos los huecos de la lista en el orden en que estan elazados.
    //Cada elemento es {offset, tamaño}. Sirve para listados y para reordenr.
    public ArrayList<int[]> listarHuecos() throws ArchivoException {
        ArrayList<int[]> huecos = new ArrayList<>();
        int actual = meta.getCabeza();
        int limite = limiteIteraciones(); //Tope para detectar listas corruptas
        while (actual != -1) {
            //Si se acumulan mas hueco de los pisibles, la lista tiene un ciclo
            if (huecos.size() > limite) {
                throw new ArchivoException("Avail list corrupta: ciclo detectado.");
            }
            huecos.add(new int[]{actual, leerTamano(actual)});
            actual = leerSiguiente(actual); //Avanza al siguiente hueco 
        }
        return huecos;
    }

    //Cantidad de hecos que hay en el avail list
    public int contarHuecos() throws ArchivoException {
        return listarHuecos().size();
    }

    //Porcentaje del area de datos que esta libre : bytes libre / bytes de datos * 100.
    //El area de datos es el archivo sin el encabezado 
    public double porcentajeFragmentacion() throws ArchivoException {
        try {
            long datos = raf.length() - ContenidoMetadata.INICIO_DATOS;
            //Si el archivo todavia no tiene datos, se evita dividir entre cero
            if (datos <= 0) {
                return 0;
            }
            return meta.getByteLibres() * 100.0 / datos;
        } catch (java.io.IOException e) { //Error de disco
            throw new ArchivoException("No se pudo leer el tamaño del archivo: " + e.getMessage());
        }
    }

    //Vacia el avail list: deja la metadata sin huecos y sin eliminados.
    //Solo modifica la metadata en memoria. No escribe nada en el archivo
    //Es util cuando el .dat se recontruye desde cero y ya no hay hueco. 
    public void reiniciar() {
        meta.setCabeza(-1); //-1 = lista vacia
        meta.setByteLibres(0);
        meta.setRegistrosEliminados(0);
    }
}
