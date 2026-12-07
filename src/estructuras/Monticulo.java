package estructuras;

import java.util.Comparator;

// Montículo binario en un arreglo: el elemento de mayor prioridad está en la raíz (posición 0) y los hijos
// de la posición i están en 2i + 1 y 2i + 2. La prioridad la decide el Comparator que se pasa al crearlo:
// sale primero el elemento que el comparador considera mayor. Ver el máximo cuesta O(1), e insertar y
// extraer O(log n). Construirlo de una vez con n elementos (heapify) cuesta O(n).
public class Monticulo<T> {

    private Object[] arreglo;
    private int tamano;
    private final Comparator<T> prioridad;

    public Monticulo(Comparator<T> prioridad) {
        this.prioridad = prioridad;
        this.arreglo = new Object[16];
    }

    // construye el montículo con todos los elementos de la lista, bajando cada padre desde el último
    public static <T> Monticulo<T> construir(DLL<T> elementos, Comparator<T> prioridad) { // O(n)
        Monticulo<T> m = new Monticulo<>(prioridad);
        m.arreglo = new Object[Math.max(16, elementos.size())];
        for (T elemento : elementos) {
            m.arreglo[m.tamano++] = elemento;
        }
        for (int i = m.tamano / 2 - 1; i >= 0; i--) {
            m.bajar(i);
        }
        return m;
    }

    public void insertar(T elemento) { // O(log n) amortizado
        if (tamano == arreglo.length) {
            Object[] nuevo = new Object[arreglo.length * 2];
            System.arraycopy(arreglo, 0, nuevo, 0, tamano);
            arreglo = nuevo;
        }
        arreglo[tamano] = elemento;
        tamano++;
        subir(tamano - 1);
    }

    public T verMaximo() { // O(1)
        if (tamano == 0) {
            throw new IllegalStateException("El montículo está vacío");
        }
        return elemento(0);
    }

    public T extraerMaximo() { // O(log n)
        T maximo = verMaximo();
        tamano--;
        arreglo[0] = arreglo[tamano];
        arreglo[tamano] = null;
        if (tamano > 0) {
            bajar(0);
        }
        return maximo;
    }

    public int size() { // O(1)
        return tamano;
    }

    public boolean isEmpty() { // O(1)
        return tamano == 0;
    }

    // elemento en una posición del arreglo (para dibujar el montículo como árbol)
    @SuppressWarnings("unchecked")
    public T elemento(int posicion) { // O(1)
        if (posicion < 0 || posicion >= tamano) {
            throw new IllegalArgumentException("Posición fuera del montículo: " + posicion);
        }
        return (T) arreglo[posicion];
    }

    // el hijo sube mientras tenga más prioridad que su padre
    private void subir(int i) { // O(log n)
        while (i > 0) {
            int padre = (i - 1) / 2;
            if (prioridad.compare(elemento(i), elemento(padre)) <= 0) {
                return;
            }
            intercambiar(i, padre);
            i = padre;
        }
    }

    // el padre baja mientras alguno de sus hijos tenga más prioridad
    private void bajar(int i) { // O(log n)
        while (true) {
            int izquierdo = 2 * i + 1;
            int derecho = izquierdo + 1;
            int mayor = i;
            if (izquierdo < tamano && prioridad.compare(elemento(izquierdo), elemento(mayor)) > 0) {
                mayor = izquierdo;
            }
            if (derecho < tamano && prioridad.compare(elemento(derecho), elemento(mayor)) > 0) {
                mayor = derecho;
            }
            if (mayor == i) {
                return;
            }
            intercambiar(i, mayor);
            i = mayor;
        }
    }

    private void intercambiar(int a, int b) { // O(1)
        Object temporal = arreglo[a];
        arreglo[a] = arreglo[b];
        arreglo[b] = temporal;
    }
}
