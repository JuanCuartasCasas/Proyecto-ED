package estructuras;

// Grafo no dirigido con listas de adyacencia. Los vértices son enteros 0, 1, 2, ... y cada uno tiene una lista
// doblemente enlazada con sus aristas. Cada arista se guarda dos veces (una en cada extremo) y cada copia
// conoce el nodo de su gemela, así que al eliminar un vértice se borran sus aristas de las listas de los
// vecinos en O(1) cada una, sin buscarlas. Los números de los vértices eliminados se reutilizan.
public class Grafo {

    // arista vista desde uno de sus extremos: a qué vértice llega y dónde está su copia en la lista del otro
    public static class Arista {
        private final int destino;
        private DLLNode<Arista> gemela;

        Arista(int destino) {
            this.destino = destino;
        }

        public int getDestino() { // O(1)
            return destino;
        }
    }

    // condición que debe cumplir el vértice al que se quiere llegar en un recorrido
    public interface Condicion {
        boolean cumple(int vertice);
    }

    private DLL<Arista>[] adyacentes;
    private boolean[] activo;
    private int usados; // vértices creados alguna vez (los activos más los libres)
    private int[] libres; // pila de números de vértices eliminados, para reutilizarlos
    private int cantidadLibres;
    private int cantidadAristas;

    // datos del recorrido por anchura: en qué recorrido se visitó cada vértice y desde cuál se llegó
    private int[] marca;
    private int[] anterior;
    private int numeroRecorrido;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Grafo() {
        adyacentes = (DLL<Arista>[]) new DLL[16];
        activo = new boolean[16];
        libres = new int[16];
        marca = new int[16];
        anterior = new int[16];
    }

    // crea un vértice sin aristas y retorna su número
    public int agregarVertice() { // O(1) amortizado
        int v;
        if (cantidadLibres > 0) {
            v = libres[--cantidadLibres];
        } else {
            if (usados == adyacentes.length) {
                crecer();
            }
            v = usados++;
        }
        adyacentes[v] = new DLL<>();
        activo[v] = true;
        return v;
    }

    public void agregarArista(int u, int v) { // O(1)
        revisar(u);
        revisar(v);
        if (u == v) {
            throw new IllegalArgumentException("No se permiten aristas de un vértice a sí mismo");
        }
        DLLNode<Arista> enU = adyacentes[u].pushBack(new Arista(v));
        DLLNode<Arista> enV = adyacentes[v].pushBack(new Arista(u));
        enU.getData().gemela = enV;
        enV.getData().gemela = enU;
        cantidadAristas++;
    }

    public boolean existeArista(int u, int v) { // O(grado(u))
        revisar(u);
        for (Arista a : adyacentes[u]) {
            if (a.destino == v) {
                return true;
            }
        }
        return false;
    }

    // quita el vértice y todas sus aristas; cada arista se borra de la lista del vecino con su gemela
    public void eliminarVertice(int v) { // O(grado(v))
        revisar(v);
        for (Arista a : adyacentes[v]) {
            adyacentes[a.destino].deleteNode(a.gemela);
            cantidadAristas--;
        }
        adyacentes[v] = null;
        activo[v] = false;
        if (cantidadLibres == libres.length) {
            int[] nuevo = new int[libres.length * 2];
            System.arraycopy(libres, 0, nuevo, 0, cantidadLibres);
            libres = nuevo;
        }
        libres[cantidadLibres++] = v;
    }

    public int grado(int v) { // O(1)
        revisar(v);
        return adyacentes[v].size();
    }

    // copia de los vecinos de v
    public DLL<Integer> vecinos(int v) { // O(grado(v))
        revisar(v);
        DLL<Integer> lista = new DLL<>();
        for (Arista a : adyacentes[v]) {
            lista.pushBack(a.destino);
        }
        return lista;
    }

    public boolean esVertice(int v) { // O(1)
        return v >= 0 && v < usados && activo[v];
    }

    public int cantidadVertices() { // O(1)
        return usados - cantidadLibres;
    }

    public int cantidadAristas() { // O(1)
        return cantidadAristas;
    }

    // mayor número de vértice usado más uno (los números válidos están entre 0 y este valor)
    public int limiteVertices() { // O(1)
        return usados;
    }

    // Recorrido por anchura desde origen hasta el primer vértice que cumpla la condición. La cola descubre los
    // vértices por niveles, así que el primero que cumple está a la menor cantidad de aristas posible. Cada
    // vértice se revisa al descubrirlo, para detenerse antes. Retorna el camino de origen a ese vértice, o una
    // lista vacía si no hay ninguno alcanzable. Cada vértice y cada arista se revisan a lo sumo una vez
    public DLL<Integer> caminoMasCorto(int origen, Condicion destino) { // O(V + E)
        revisar(origen);
        numeroRecorrido++;
        Queue<Integer> cola = new Queue<>();
        marca[origen] = numeroRecorrido;
        anterior[origen] = -1;
        cola.enqueue(origen);
        while (!cola.isEmpty()) {
            int actual = cola.dequeue();
            for (Arista a : adyacentes[actual]) {
                int vecino = a.destino;
                if (marca[vecino] == numeroRecorrido) {
                    continue;
                }
                marca[vecino] = numeroRecorrido;
                anterior[vecino] = actual;
                if (destino.cumple(vecino)) {
                    DLL<Integer> camino = new DLL<>();
                    for (int v = vecino; v != -1; v = anterior[v]) {
                        camino.pushFront(v);
                    }
                    return camino;
                }
                cola.enqueue(vecino);
            }
        }
        return new DLL<>();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void crecer() { // O(V), cada vez que se duplica la capacidad
        int nueva = adyacentes.length * 2;
        DLL<Arista>[] nuevasAdyacentes = (DLL<Arista>[]) new DLL[nueva];
        System.arraycopy(adyacentes, 0, nuevasAdyacentes, 0, usados);
        adyacentes = nuevasAdyacentes;
        boolean[] nuevoActivo = new boolean[nueva];
        System.arraycopy(activo, 0, nuevoActivo, 0, usados);
        activo = nuevoActivo;
        int[] nuevaMarca = new int[nueva];
        System.arraycopy(marca, 0, nuevaMarca, 0, usados);
        marca = nuevaMarca;
        anterior = new int[nueva];
    }

    private void revisar(int v) {
        if (!esVertice(v)) {
            throw new IllegalArgumentException("No existe el vértice " + v);
        }
    }
}
