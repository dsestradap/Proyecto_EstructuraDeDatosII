package ClasesArbolB;

import Metadata.ArchivoException;
import Metadata.ContenidoMetadata;
import Metadata.Campo;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;

public class ArbolB {

    NodoB raiz;
    int grado; //t
    int maxLlaves; //t-1
    int minLlaves; //t/2 -1
    Campo.Tipo tipo;
    int nodosVisitados; //nodos recorridos en la ultima operacion (para metricas)
    boolean valido; //false si el constructor recibio un tipo invalido
    static final byte[] FIRMA = {'I', 'D', 'X', 'B'}; //primero 4 bytes, verifican el formato
    static final int GRADO_MAXIMO = 1024; //top al cargar, para rechazar .ids danados

    public ArbolB(int grado, Campo.Tipo tipo) {
        if (!validarParametros(grado, tipo).isEmpty()) {
            valido = false;
            return;
        }
        this.grado = grado;
        this.maxLlaves = grado - 1;
        this.minLlaves = grado / 2 - 1;
        this.tipo = tipo;
        this.raiz = new NodoB(this, true);
        this.valido = true;
    }

    //Valida el orden con la regla del metadata y que el tipo no sea null
    public String validarParametros(int grado, Campo.Tipo tipo) {
        String error = ContenidoMetadata.validar(grado);
        if (!error.isEmpty()) {
            return error;
        }
        if (tipo == null) {
            return "Error. El tipo de llave es obligatorio.";
        }
        return "";
    }
    
    //Compara dos llave por el valor
    int comparar(Llave a, Llave b) {
        return Campo.comparar(tipo, a.valor, b.valor);
    }

    //Busqueda exacta, baja desde raiz hasta encotnrar la llave
    public Llave buscar(Llave k) {
        nodosVisitados = 0; //reinicia la metrica
        if (!valido || k == null) {
            return null;
        }
        return raiz.buscar(k);
    }

    public int getNodosVisitados() {
        return nodosVisitados;
    }

    //Inserta una llave. No permite valores repetidos
    public boolean insertar(Llave k) {
        nodosVisitados = 0;
        if (!valido || k == null) {
            return false;
        }
        if (raiz.buscar(k) != null) {
            return false;
        }
        NodoB r = raiz;
        if (r.cantidadLlaves == maxLlaves) { //raiz llena, arbol crece
            NodoB s = new NodoB(this, false); // nueva raiz
            s.hijos[0] = r; //raiz vieja para a ser primer hijo
            raiz = s;
            s.split(0); // se divide la raiz
            s.insertarNoLleno(k);
        } else {
            r.insertarNoLleno(k);
        }
        return true;
    }

    //Eliminar una llave de arbol, rebalanceando con prestamos y funciones
    public boolean eliminar(Llave k) {
        nodosVisitados = 0;
        if (k == null || raiz == null || raiz.buscar(k) == null) {
            return false;
        }
        raiz.eliminar(k);
        //Si la raiz queda sin lalves pero tiene hijo, el hijo pasa a ser la raiz
        if (raiz.cantidadLlaves == 0 && !raiz.esHoja) {
            raiz = raiz.hijos[0];
        }
        return true;
    }

    public boolean isValido() {
        return valido;
    }

    //Busqueda por rango, devuelve las llaves entre inicio y fin
    public ArrayList<Llave> buscarRango(Llave inicio, Llave fin) {
        nodosVisitados = 0;
        ArrayList<Llave> resultado = new ArrayList<>();
        if (raiz == null || inicio == null || fin == null) {
            return resultado;
        }
        if (comparar(inicio, fin) > 0) {//rango invertido, no hay resultados
            return resultado;
        }
        raiz.buscarRango(inicio, fin, resultado);
        return resultado;
    }

    /*
    Guarda el arbon en un archivo .idx
    Primero se escribe el temporal y al final lo rechaza
    */
    public void guardar(File archivo) throws ArchivoException {
        if (!valido) {
            throw new ArchivoException("El árbol no es válido, no se puede guardar.");
        }
        File tmp = new File(archivo.getPath() + ".tmp");
        try (RandomAccessFile raf = new RandomAccessFile(tmp, "rw")) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(buffer);
            //encabezado
            out.write(FIRMA);
            out.writeInt(grado);
            out.writeInt(raiz.contarLlaves());
            //nodos - raiz y depues hijos
            raiz.escribir(out);

            raf.setLength(0);//limpia el temporal por si habia uno viejo
            raf.write(buffer.toByteArray());
            raf.getFD().sync();
        } catch (Exception e) {
            throw new ArchivoException("No se pudo guardar el índice: " + e.getMessage());
        }
        try {
            //Se remplaza el temporal si todo salio bien
            java.nio.file.Files.move(tmp.toPath(), archivo.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            throw new ArchivoException("No se pudo reemplazar el índice: " + e.getMessage());
        }
    }
    
    /*
    Carga un arbol desde su archivo .idx, verificando que no este danado
    */
    public static ArbolB cargar(File archivo, Campo.Tipo tipo) throws ArchivoException {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(archivo)))) {
            //encabezado
            byte[] firma = new byte[4];
            in.readFully(firma);
            if (!java.util.Arrays.equals(firma, FIRMA)) {
                throw new ArchivoException("El archivo no es un índice válido.");
            }
            int grado = in.readInt();
            int total = in.readInt();
            if (grado > GRADO_MAXIMO) {
                throw new ArchivoException("El índice está dañado (orden inválido).");
            }

            ArbolB arbol = new ArbolB(grado, tipo);
            if (!arbol.valido) {
                throw new ArchivoException("El índice tiene un orden o tipo inválido.");
            }
            //nodos
            arbol.raiz = NodoB.leer(in, arbol);//reconstruye la raiz y sus hijos

            //si las lalves leidas no coinciden con el total del encabezado, el archivo esta danado
            if (arbol.raiz.contarLlaves() != total) {
                throw new ArchivoException("El archivo de índice está dañado.");
            }
            return arbol;
        } catch (EOFException e) {
            throw new ArchivoException("El índice está dañado o incompleto.");
        } catch (FileNotFoundException e) {
            throw new ArchivoException("No existe el archivo de índice: " + archivo.getName());
        } catch (IOException e) {
            throw new ArchivoException("No se pudo cargar el índice: " + e.getMessage());
        }
    }

    public int getGrado() {
        return grado;
    }

    //Cambia el offset de una llave cuando su registro se mueve de lugar sin cambiar la llave
    public boolean actualizarOffset(Llave k, int nuevoOffset) {
        nodosVisitados = 0;
        if (!valido || k == null) {
            return false;
        }
        Llave existente = raiz.buscar(k); //devuelve la llave guardada en el nodo
        if (existente == null) {
            return false;
        }
        existente.setOffset(nuevoOffset);
        return true;
    }

    public NodoB getRaiz() {
        return raiz;
    }
    
    //Devuelve el numero de niveles
    public int altura() {
        int h = 1;
        NodoB n = raiz;
        while (!n.esHoja) {
            n = n.hijos[0];
            h++;
        }
    return h;
}
    
    
}//class arbol b
