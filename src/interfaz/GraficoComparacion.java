package interfaz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

// Dos barras por operación (Entrega 2 y entrega final) en escala logarítmica: cada línea vertical es 10
// veces la anterior, para que quepan juntos tiempos de nanosegundos y de milisegundos
class GraficoComparacion extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final Color COLOR_E2 = new Color(0x9A, 0xA5, 0xB1);

    private String[] operaciones = new String[0];
    private long[] entrega2 = new long[0];
    private long[] entregaFinal = new long[0];

    GraficoComparacion() {
        setPreferredSize(new Dimension(520, 320));
    }

    void mostrar(String[] operaciones, long[] entrega2, long[] entregaFinal) {
        this.operaciones = operaciones;
        this.entrega2 = entrega2;
        this.entregaFinal = entregaFinal;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        Graphics2D g = (Graphics2D) graficos.create();
        Estilo.suavizar(g);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setFont(Estilo.PEQUENA);
        if (operaciones.length == 0) {
            g.setColor(Estilo.GRIS_TEXTO);
            Estilo.textoCentrado(g, "Presione Medir para comparar las dos versiones con los datos cargados.",
                    getWidth() / 2.0, getHeight() / 2.0);
            g.dispose();
            return;
        }
        long maximo = 10;
        for (int i = 0; i < operaciones.length; i++) {
            maximo = Math.max(maximo, Math.max(entrega2[i], entregaFinal[i]));
        }
        int decadas = (int) Math.ceil(Math.log10(maximo));
        int izquierda = 150;
        int derecha = 20;
        int arriba = 28;
        int abajo = 30;
        double ancho = getWidth() - izquierda - derecha;
        double altoFila = (getHeight() - arriba - abajo) / (double) operaciones.length;

        // líneas de referencia: 1 ns, 10 ns, 100 ns...
        for (int d = 0; d <= decadas; d++) {
            double x = izquierda + ancho * d / decadas;
            Estilo.linea(g, Estilo.GRIS_BORDE, 1f);
            g.draw(new Line2D.Double(x, arriba - 4, x, getHeight() - abajo));
            g.setColor(Estilo.GRIS_TEXTO);
            Estilo.textoCentrado(g, Estilo.tiempo((long) Math.pow(10, d)), x, getHeight() - abajo + 12);
        }

        double barra = Math.min(12, altoFila / 2 - 3);
        for (int i = 0; i < operaciones.length; i++) {
            double y = arriba + i * altoFila;
            g.setColor(Estilo.TEXTO);
            g.drawString(Estilo.recortar(g, operaciones[i], izquierda - 12), 8, (float) (y + altoFila / 2 + 4));
            barra(g, entrega2[i], decadas, izquierda, ancho, y + altoFila / 2 - barra - 1, barra, COLOR_E2);
            barra(g, entregaFinal[i], decadas, izquierda, ancho, y + altoFila / 2 + 1, barra, Estilo.AZUL);
        }

        // leyenda
        g.setColor(COLOR_E2);
        g.fillRect(izquierda, 8, 12, 10);
        g.setColor(Estilo.TEXTO);
        g.drawString("Entrega 2 (AVL, listas y cola)", izquierda + 18, 17);
        g.setColor(Estilo.AZUL);
        g.fillRect(izquierda + 210, 8, 12, 10);
        g.setColor(Estilo.TEXTO);
        g.drawString("Final (hash, grafo, conjuntos, montículo, AVL)", izquierda + 228, 17);
        g.dispose();
    }

    private static void barra(Graphics2D g, long nanos, int decadas, int izquierda, double ancho, double y,
                              double alto, Color color) {
        double largo = nanos <= 1 ? 2 : ancho * Math.log10(nanos) / decadas;
        g.setColor(color);
        g.fill(new RoundRectangle2D.Double(izquierda, y, Math.max(2, largo), alto, 4, 4));
        g.setColor(Estilo.GRIS_TEXTO);
        g.drawString(Estilo.tiempo(nanos), (float) (izquierda + largo + 4), (float) (y + alto - 1));
    }
}
