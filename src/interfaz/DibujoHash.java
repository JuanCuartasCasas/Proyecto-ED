package interfaz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

import javax.swing.JComponent;

import deportes.SistemaDeportesFinal;

// Estado de la tabla hash de estudiantes: factor de carga, cuántas cubetas tienen 0, 1, 2... estudiantes y
// un mapa de las primeras cubetas coloreadas según su longitud
class DibujoHash extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final int GRUPOS = 6; // 0, 1, 2, 3, 4 y 5 o más
    private static final int CELDAS = 1024;

    private int capacidad;
    private int estudiantes;
    private int maxima;
    private final int[] porLongitud = new int[GRUPOS];
    private int[] muestra = new int[0];

    DibujoHash() {
        setPreferredSize(new Dimension(700, 420));
    }

    void mostrar(SistemaDeportesFinal sistema) {
        capacidad = sistema.capacidadTablaEstudiantes();
        estudiantes = sistema.cantidadEstudiantes();
        maxima = 0;
        for (int i = 0; i < GRUPOS; i++) {
            porLongitud[i] = 0;
        }
        muestra = new int[Math.min(CELDAS, capacidad)];
        for (int i = 0; i < capacidad; i++) {
            int largo = sistema.longitudCubetaEstudiantes(i);
            porLongitud[Math.min(largo, GRUPOS - 1)]++;
            maxima = Math.max(maxima, largo);
            if (i < muestra.length) {
                muestra[i] = largo;
            }
        }
        repaint();
    }

    private static Color colorDe(int largo) {
        switch (largo) {
            case 0:
                return new Color(0xEE, 0xF1, 0xF4);
            case 1:
                return new Color(0x9E, 0xC1, 0xE3);
            case 2:
                return new Color(0x4F, 0x86, 0xBE);
            case 3:
                return Estilo.AZUL_OSCURO;
            default:
                return Estilo.NARANJA;
        }
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        Graphics2D g = (Graphics2D) graficos.create();
        Estilo.suavizar(g);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());
        int x0 = 16;
        g.setFont(Estilo.SUBTITULO);
        g.setColor(Estilo.AZUL_OSCURO);
        double carga = capacidad == 0 ? 0 : estudiantes / (double) capacidad;
        g.drawString(String.format("%d estudiantes en %d cubetas: factor de carga %.2f", estudiantes, capacidad,
                carga).replace('.', ','), x0, 26);
        g.setFont(Estilo.PEQUENA);
        g.setColor(Estilo.GRIS_TEXTO);
        g.drawString("Encadenamiento: cada cubeta es una lista. La tabla duplica su tamaño al pasar de 0,75 de carga; "
                + "la cubeta más larga tiene " + maxima + ".", x0, 46);

        // histograma: cubetas por longitud
        int arriba = 80;
        int alto = 150;
        int anchoBarra = 70;
        int maximo = 1;
        for (int v : porLongitud) {
            maximo = Math.max(maximo, v);
        }
        for (int i = 0; i < GRUPOS; i++) {
            int x = x0 + 30 + i * (anchoBarra + 24);
            double h = alto * porLongitud[i] / (double) maximo;
            g.setColor(colorDe(i == GRUPOS - 1 ? 4 : i));
            g.fill(new Rectangle2D.Double(x, arriba + alto - h, anchoBarra, h));
            g.setColor(Estilo.GRIS_BORDE);
            g.draw(new Rectangle2D.Double(x, arriba + alto - h, anchoBarra, h));
            g.setColor(Estilo.TEXTO);
            Estilo.textoCentrado(g, String.valueOf(porLongitud[i]), x + anchoBarra / 2.0, arriba + alto - h - 9);
            g.setColor(Estilo.GRIS_TEXTO);
            Estilo.textoCentrado(g, (i == GRUPOS - 1 ? "5 o más" : String.valueOf(i)), x + anchoBarra / 2.0,
                    arriba + alto + 14);
        }
        g.drawString("Cantidad de cubetas según cuántos estudiantes guardan (0, 1, 2…)", x0 + 30, arriba + alto + 34);

        // mapa de las primeras cubetas
        int y = arriba + alto + 60;
        g.setColor(Estilo.TEXTO);
        g.setFont(Estilo.NEGRITA_PEQUENA);
        g.drawString("Primeras " + muestra.length + " cubetas (cada cuadro es una cubeta; más oscuro, más "
                + "estudiantes)", x0, y);
        int lado = 11;
        int porFila = Math.max(1, (getWidth() - 2 * x0) / (lado + 2));
        for (int i = 0; i < muestra.length; i++) {
            int fila = i / porFila;
            int columna = i % porFila;
            g.setColor(colorDe(muestra[i]));
            g.fillRect(x0 + columna * (lado + 2), y + 10 + fila * (lado + 2), lado, lado);
        }
        g.dispose();
    }
}
