package interfaz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

import deportes.ConteoDeporte;
import estructuras.Monticulo;

// El montículo de demanda dibujado de las dos formas: como árbol (los primeros cinco niveles) y como el
// arreglo que lo guarda, donde los hijos de la posición i están en 2i + 1 y 2i + 2
class DibujoMonticulo extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final int NIVELES = 5;

    private String[] nombres = new String[0];
    private int[] cantidades = new int[0];
    private int total;

    DibujoMonticulo() {
        setPreferredSize(new Dimension(900, 430));
    }

    void mostrar(Monticulo<ConteoDeporte> monticulo) {
        total = monticulo.size();
        int n = Math.min(total, (1 << NIVELES) - 1);
        nombres = new String[n];
        cantidades = new int[n];
        for (int i = 0; i < n; i++) {
            ConteoDeporte c = monticulo.elemento(i);
            nombres[i] = c.getDeporte().getNombreCurso();
            cantidades[i] = c.getCantidad();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        Graphics2D g = (Graphics2D) graficos.create();
        Estilo.suavizar(g);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());
        if (nombres.length == 0) {
            g.setFont(Estilo.NORMAL);
            g.setColor(Estilo.GRIS_TEXTO);
            Estilo.textoCentrado(g, "No hay deportes registrados.", getWidth() / 2.0, getHeight() / 2.0);
            g.dispose();
            return;
        }
        int altoNivel = 62;
        double[] xs = new double[nombres.length];
        double[] ys = new double[nombres.length];
        for (int i = 0; i < nombres.length; i++) {
            int nivel = 31 - Integer.numberOfLeadingZeros(i + 1);
            int posicion = i + 1 - (1 << nivel);
            double ancho = getWidth() / (double) (1 << nivel);
            xs[i] = ancho * (posicion + 0.5);
            ys[i] = 30 + nivel * altoNivel;
        }
        Estilo.linea(g, new Color(0xE0, 0xB8, 0x94), 1.5f);
        for (int i = 1; i < nombres.length; i++) {
            int padre = (i - 1) / 2;
            g.draw(new Line2D.Double(xs[padre], ys[padre], xs[i], ys[i]));
        }
        int anchoNodo = Math.min(110, getWidth() / 16 - 4);
        for (int i = 0; i < nombres.length; i++) {
            RoundRectangle2D caja = new RoundRectangle2D.Double(xs[i] - anchoNodo / 2.0, ys[i] - 17, anchoNodo, 34,
                    10, 10);
            g.setColor(i == 0 ? Estilo.NARANJA : Estilo.NARANJA_CLARO);
            g.fill(caja);
            Estilo.linea(g, Estilo.NARANJA, 1.1f);
            g.draw(caja);
            g.setColor(i == 0 ? Color.WHITE : Estilo.NARANJA.darker());
            g.setFont(Estilo.NEGRITA_PEQUENA);
            Estilo.textoCentrado(g, Estilo.recortar(g, nombres[i], anchoNodo - 6), xs[i], ys[i] - 6);
            g.setFont(Estilo.PEQUENA);
            Estilo.textoCentrado(g, String.valueOf(cantidades[i]), xs[i], ys[i] + 9);
        }

        // el mismo montículo como arreglo
        int y = 30 + NIVELES * altoNivel + 4;
        int celdas = Math.min(nombres.length, 15);
        double ancho = Math.min(96, (getWidth() - 20.0) / celdas);
        g.setFont(Estilo.NEGRITA_PEQUENA);
        g.setColor(Estilo.TEXTO);
        g.drawString("Arreglo (posiciones 0 a " + (celdas - 1) + " de " + total + "):", 10, y);
        for (int i = 0; i < celdas; i++) {
            double x = 10 + i * ancho;
            g.setColor(i == 0 ? Estilo.NARANJA_CLARO : Color.WHITE);
            g.fill(new java.awt.geom.Rectangle2D.Double(x, y + 8, ancho, 36));
            g.setColor(Estilo.GRIS_BORDE);
            g.draw(new java.awt.geom.Rectangle2D.Double(x, y + 8, ancho, 36));
            g.setColor(Estilo.TEXTO);
            g.setFont(Estilo.PEQUENA);
            Estilo.textoCentrado(g, Estilo.recortar(g, nombres[i], (int) ancho - 6), x + ancho / 2, y + 20);
            Estilo.textoCentrado(g, String.valueOf(cantidades[i]), x + ancho / 2, y + 34);
            g.setColor(Estilo.GRIS_TEXTO);
            Estilo.textoCentrado(g, String.valueOf(i), x + ancho / 2, y + 56);
        }
        g.dispose();
    }
}
