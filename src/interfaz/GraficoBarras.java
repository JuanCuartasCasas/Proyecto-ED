package interfaz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

// Barras horizontales sencillas: una etiqueta y un valor por fila, la más larga ocupa todo el ancho
class GraficoBarras extends JComponent {
    private static final long serialVersionUID = 1L;

    private String[] etiquetas = new String[0];
    private int[] valores = new int[0];
    private final Color color;
    private final String vacio;

    GraficoBarras(Color color, String vacio) {
        this.color = color;
        this.vacio = vacio;
        setPreferredSize(new Dimension(380, 260));
    }

    void mostrar(String[] etiquetas, int[] valores) {
        this.etiquetas = etiquetas;
        this.valores = valores;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        Graphics2D g = (Graphics2D) graficos.create();
        Estilo.suavizar(g);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setFont(Estilo.PEQUENA);
        if (valores.length == 0) {
            g.setColor(Estilo.GRIS_TEXTO);
            Estilo.textoCentrado(g, vacio, getWidth() / 2.0, getHeight() / 2.0);
            g.dispose();
            return;
        }
        int maximo = 1;
        for (int v : valores) {
            maximo = Math.max(maximo, v);
        }
        int anchoEtiqueta = 110;
        int anchoValor = 54;
        double alto = Math.min(26, (getHeight() - 8.0) / valores.length);
        double barra = Math.max(6, alto - 8);
        for (int i = 0; i < valores.length; i++) {
            double y = 4 + i * alto;
            g.setColor(Estilo.TEXTO);
            String etiqueta = Estilo.recortar(g, etiquetas[i], anchoEtiqueta - 8);
            g.drawString(etiqueta, 0, (float) (y + alto / 2 + 4));
            double largo = (getWidth() - anchoEtiqueta - anchoValor) * (valores[i] / (double) maximo);
            g.setColor(color);
            g.fill(new RoundRectangle2D.Double(anchoEtiqueta, y + (alto - barra) / 2, Math.max(2, largo), barra, 4, 4));
            g.setColor(Estilo.GRIS_TEXTO);
            g.drawString(String.valueOf(valores[i]), (float) (anchoEtiqueta + largo + 6), (float) (y + alto / 2 + 4));
        }
        g.dispose();
    }
}
