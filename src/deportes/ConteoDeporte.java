package deportes;

// Un deporte con una cantidad asociada (por ejemplo, cuántos estudiantes lo tienen como interés). Es lo que
// guarda el montículo para sacar los deportes más pedidos
public class ConteoDeporte {
    private final Deporte deporte;
    private final int cantidad;

    public ConteoDeporte(Deporte deporte, int cantidad) {
        this.deporte = deporte;
        this.cantidad = cantidad;
    }

    public Deporte getDeporte() { // O(1)
        return deporte;
    }

    public int getCantidad() { // O(1)
        return cantidad;
    }

    // más cantidad tiene más prioridad; con empate, el nombre alfabéticamente menor
    public static int compararPrioridad(ConteoDeporte a, ConteoDeporte b) { // O(L)
        if (a.cantidad != b.cantidad) {
            return Integer.compare(a.cantidad, b.cantidad);
        }
        return NormalizadorNombre.normalizar(b.deporte.getNombreCurso())
                .compareTo(NormalizadorNombre.normalizar(a.deporte.getNombreCurso()));
    }

    @Override
    public String toString() { // O(1)
        return deporte.getNombreCurso() + " (" + cantidad + ")";
    }
}
