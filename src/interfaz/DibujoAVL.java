package interfaz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

import deportes.ClaveRanking;
import deportes.Deporte;
import deportes.SistemaDeportesFinal;
import estructuras.ArbolAVL;
import estructuras.DLL;

// Dibujo del AVL del ranking: cada nodo es un deporte con su cantidad de practicantes y la altura del nodo.
// La posición horizontal es la del recorrido inorden, así que leído de izquierda a derecha es el ranking
class DibujoAVL extends JComponent implements ArbolAVL.VisitaDibujo<ClaveRanking> {
    private static final long serialVersionUID = 1L;
    private static final int ANCHO_NODO = 92;
    private static final int ALTO_NIVEL = 70;

    private String[] nombres = new String[0];
    private int[] cantidades = new int[0];
    private int[] alturas = new int[0];
    private int[] niveles = new int[0];
    private int[] aristas = new int[0];
    private int cantidadAristas;
    private int nivelMaximo;

    void mostrar(SistemaDeportesFinal sistema) {
        DLL<Deporte> enOrden = sistema.deportesPorPracticantes();
        int d = enOrden.size();
        nombres = new String[d];
        cantidades = new int[d];
        alturas = new int[d];
        niveles = new int[d];
        aristas = new int[2 * Math.max(0, d - 1)];
        cantidadAristas = 0;
        nivelMaximo = 0;
        int i = 0;
        for (Deporte deporte : enOrden) {
            nombres[i++] = deporte.getNombreCurso();
        }
        sistema.dibujarRanking(this);
        setPreferredSize(new Dimension(Math.max(600, d * (ANCHO_NODO + 6) + 40),
                Math.max(300, (nivelMaximo + 1) * ALTO_NIVEL + 60)));
        revalidate();
        repaint();
    }

    @Override
    public void nodo(ClaveRanking clave, int altura, int nivel, int orden) {
        cantidades[orden] = clave.getCantidad();
        alturas[orden] = altura;
        niveles[orden] = nivel;
        nivelMaximo = Math.max(nivelMaximo, nivel);
    }

    @Override
    public void arista(int ordenPadre, int ordenHijo) {
        aristas[cantidadAristas++] = ordenPadre;
        aristas[cantidadAristas++] = ordenHijo;
    }

    private double x(int orden) {
        double paso = Math.max(ANCHO_NODO + 6, (getWidth() - 40.0) / Math.max(1, nombres.length));
        return 20 + paso * (orden + 0.5);
    }

    private double y(int orden) {
        return 36 + niveles[orden] * ALTO_NIVEL;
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
            Estilo.textoCentrado(g, "El ranking está vacío.", getWidth() / 2.0, getHeight() / 2.0);
            g.dispose();
            return;
        }
        Estilo.linea(g, new Color(0x9F, 0xB3, 0xC8), 1.5f);
        for (int i = 0; i < cantidadAristas; i += 2) {
            g.draw(new Line2D.Double(x(aristas[i]), y(aristas[i]), x(aristas[i + 1]), y(aristas[i + 1])));
        }
        for (int i = 0; i < nombres.length; i++) {
            double cx = x(i);
            double cy = y(i);
            RoundRectangle2D caja = new RoundRectangle2D.Double(cx - ANCHO_NODO / 2.0, cy - 18, ANCHO_NODO, 36, 12,
                    12);
            g.setColor(niveles[i] == 0 ? Estilo.AZUL_OSCURO : Estilo.AZUL_CLARO);
            g.fill(caja);
            Estilo.linea(g, Estilo.AZUL, 1.2f);
            g.draw(caja);
            g.setColor(niveles[i] == 0 ? Color.WHITE : Estilo.AZUL_OSCURO);
            g.setFont(Estilo.NEGRITA_PEQUENA);
            Estilo.textoCentrado(g, Estilo.recortar(g, nombres[i], ANCHO_NODO - 10), cx, cy - 6);
            g.setFont(Estilo.PEQUENA);
            Estilo.textoCentrado(g, cantidades[i] + " pract. · h " + alturas[i], cx, cy + 9);
        }
        g.dispose();
    }
}
