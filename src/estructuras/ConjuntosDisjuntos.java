package estructuras;

// Conjuntos disjuntos (union-find) sobre los enteros 0, 1, 2, ... Cada conjunto es un árbol y su raíz es el
// representante. Unir por rango (el árbol más bajo cuelga del más alto) y comprimir caminos al buscar dejan
// cada operación en O(α(n)), donde α es la inversa de la función de Ackermann y vale menos de 5 para
// cualquier n práctico, es decir, casi O(1). Lo que no se puede hacer es separar un conjunto: para eso hay
// que reiniciar y volver a unir.
public class ConjuntosDisjuntos {

    private int[] padre;
    private int[] rango;
    private int cantidad; // cuántos elementos hay
    private int conjuntos; // cuántos conjuntos distintos hay

    public ConjuntosDisjuntos() {
        padre = new int[16];
        rango = new int[16];
    }

    // agrega un elemento nuevo en su propio conjunto y retorna su número
    public int agregar() { // O(1) amortizado
        if (cantidad == padre.length) {
            int[] nuevoPadre = new int[padre.length * 2];
            int[] nuevoRango = new int[rango.length * 2];
            System.arraycopy(padre, 0, nuevoPadre, 0, cantidad);
            System.arraycopy(rango, 0, nuevoRango, 0, cantidad);
            padre = nuevoPadre;
            rango = nuevoRango;
        }
        padre[cantidad] = cantidad;
        rango[cantidad] = 0;
        conjuntos++;
        return cantidad++;
    }

    // asegura que existan los elementos 0 .. n - 1
    public void asegurar(int n) { // O(n - cantidad)
        while (cantidad < n) {
            agregar();
        }
    }

    // representante del conjunto de x; en el camino, cada nodo pasa a apuntar a su abuelo (compresión a la mitad)
    public int buscar(int x) { // O(α(n))
        revisar(x);
        while (padre[x] != x) {
            padre[x] = padre[padre[x]];
            x = padre[x];
        }
        return x;
    }

    // une los conjuntos de a y b; retorna false si ya estaban juntos
    public boolean unir(int a, int b) { // O(α(n))
        int raizA = buscar(a);
        int raizB = buscar(b);
        if (raizA == raizB) {
            return false;
        }
        if (rango[raizA] < rango[raizB]) {
            padre[raizA] = raizB;
        } else if (rango[raizA] > rango[raizB]) {
            padre[raizB] = raizA;
        } else {
            padre[raizB] = raizA;
            rango[raizA]++;
        }
        conjuntos--;
        return true;
    }

    public boolean mismoConjunto(int a, int b) { // O(α(n))
        return buscar(a) == buscar(b);
    }

    // vuelve a dejar cada uno de los elementos existentes en su propio conjunto
    public void reiniciar() { // O(n)
        for (int i = 0; i < cantidad; i++) {
            padre[i] = i;
            rango[i] = 0;
        }
        conjuntos = cantidad;
    }

    public int cantidadElementos() { // O(1)
        return cantidad;
    }

    public int cantidadConjuntos() { // O(1)
        return conjuntos;
    }

    private void revisar(int x) {
        if (x < 0 || x >= cantidad) {
            throw new IllegalArgumentException("Elemento fuera de los conjuntos: " + x);
        }
    }
}
