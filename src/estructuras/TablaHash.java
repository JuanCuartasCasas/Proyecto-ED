package estructuras;

// Tabla hash de clave y valor con encadenamiento: cada cubeta es una lista simple de entradas. La posición de
// una clave sale de su hashCode, así que buscar, insertar y eliminar cuestan O(1) en promedio. Cuando la carga
// (entradas / cubetas) pasa de 0,75 se duplica el arreglo y se reubican las entradas, para que las listas
// sigan cortas. No guarda las claves en ningún orden. Los valores no pueden ser null, porque buscar retorna
// null para decir que la clave no está.
public class TablaHash<K, V> {

    private static final double CARGA_MAXIMA = 0.75;

    private static class Entrada<K, V> {
        final K clave;
        V valor;
        Entrada<K, V> siguiente;

        Entrada(K clave, V valor, Entrada<K, V> siguiente) {
            this.clave = clave;
            this.valor = valor;
            this.siguiente = siguiente;
        }
    }

    private Entrada<K, V>[] cubetas;
    private int tamano;

    public TablaHash() {
        this(16);
    }

    // la capacidad se redondea a una potencia de 2 para calcular la cubeta con una máscara de bits
    @SuppressWarnings({"unchecked", "rawtypes"})
    public TablaHash(int capacidadInicial) {
        int capacidad = 1;
        while (capacidad < capacidadInicial) {
            capacidad *= 2;
        }
        cubetas = (Entrada<K, V>[]) new Entrada[capacidad];
    }

    public V buscar(K clave) { // O(1) en promedio
        for (Entrada<K, V> e = cubetas[indice(clave)]; e != null; e = e.siguiente) {
            if (e.clave.equals(clave)) {
                return e.valor;
            }
        }
        return null;
    }

    public boolean contiene(K clave) { // O(1) en promedio
        return buscar(clave) != null;
    }

    // inserta la pareja; si la clave ya existe, cambia el valor
    public void insertar(K clave, V valor) { // O(1) amortizado en promedio
        if (valor == null) {
            throw new IllegalArgumentException("El valor no puede ser null");
        }
        int i = indice(clave);
        for (Entrada<K, V> e = cubetas[i]; e != null; e = e.siguiente) {
            if (e.clave.equals(clave)) {
                e.valor = valor;
                return;
            }
        }
        cubetas[i] = new Entrada<>(clave, valor, cubetas[i]); // se agrega al inicio de la cubeta
        tamano++;
        if (tamano > CARGA_MAXIMA * cubetas.length) {
            redimensionar();
        }
    }

    // quita la clave y retorna su valor, o null si no estaba
    public V eliminar(K clave) { // O(1) en promedio
        int i = indice(clave);
        Entrada<K, V> anterior = null;
        for (Entrada<K, V> e = cubetas[i]; e != null; anterior = e, e = e.siguiente) {
            if (e.clave.equals(clave)) {
                if (anterior == null) {
                    cubetas[i] = e.siguiente;
                } else {
                    anterior.siguiente = e.siguiente;
                }
                tamano--;
                return e.valor;
            }
        }
        return null;
    }

    public int size() { // O(1)
        return tamano;
    }

    public boolean isEmpty() { // O(1)
        return tamano == 0;
    }

    public int capacidad() { // O(1)
        return cubetas.length;
    }

    // cuántas entradas hay en una cubeta (para ver qué tan repartidas quedaron las claves)
    public int longitudCubeta(int i) { // O(longitud de la cubeta)
        int largo = 0;
        for (Entrada<K, V> e = cubetas[i]; e != null; e = e.siguiente) {
            largo++;
        }
        return largo;
    }

    public DLL<V> valores() { // O(n + capacidad), sin orden
        DLL<V> lista = new DLL<>();
        for (Entrada<K, V> cubeta : cubetas) {
            for (Entrada<K, V> e = cubeta; e != null; e = e.siguiente) {
                lista.pushBack(e.valor);
            }
        }
        return lista;
    }

    public DLL<K> claves() { // O(n + capacidad), sin orden
        DLL<K> lista = new DLL<>();
        for (Entrada<K, V> cubeta : cubetas) {
            for (Entrada<K, V> e = cubeta; e != null; e = e.siguiente) {
                lista.pushBack(e.clave);
            }
        }
        return lista;
    }

    // Se mezclan los bits altos del hashCode con los bajos antes de tomar los bajos con la máscara; así
    // claves cuyo hashCode solo cambia en los bits altos no caen todas en la misma cubeta
    private int indice(K clave) { // O(1)
        if (clave == null) {
            throw new IllegalArgumentException("La clave no puede ser null");
        }
        int h = clave.hashCode();
        h ^= (h >>> 16);
        return h & (cubetas.length - 1);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void redimensionar() { // O(n), pero ocurre cada vez que n se duplica: O(1) amortizado
        Entrada<K, V>[] viejas = cubetas;
        cubetas = (Entrada<K, V>[]) new Entrada[viejas.length * 2];
        for (Entrada<K, V> cubeta : viejas) {
            Entrada<K, V> e = cubeta;
            while (e != null) {
                Entrada<K, V> siguiente = e.siguiente;
                int i = indice(e.clave);
                e.siguiente = cubetas[i];
                cubetas[i] = e;
                e = siguiente;
            }
        }
    }
}
