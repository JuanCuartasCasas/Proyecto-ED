package interfaz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

import deportes.Deporte;
import deportes.Estudiante;

// Dibujo del camino de una conexión: estudiante de origen, intermediarios y contacto, con el deporte que
// comparte cada pareja sobre la línea que los une, y al final el deporte de interés que practica el contacto
class DibujoCamino extends JComponent {
    private static final long serialVersionUID = 1L;

    private transient Estudiante[] camino = new Estudiante[0];
    private transient Deporte[] enlaces = new Deporte[0];
    private transient Deporte interes;

    DibujoCamino() {
        setPreferredSize(new Dimension(600, 190));
    }

    void mostrar(Estudiante[] camino, Deporte interes) {
        this.camino = camino;
        this.interes = interes;
        enlaces = new Deporte[Math.max(0, camino.length - 1)];
        for (int i = 0; i + 1 < camino.length; i++) {
            enlaces[i] = Textos.deporteEnComun(camino[i], camino[i + 1]);
        }
        repaint();
    }

    void limpiar() {
        mostrar(new Estudiante[0], null);
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        Graphics2D g = (Graphics2D) graficos.create();
        Estilo.suavizar(g);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());
        if (camino.length == 0) {
            g.dispose();
            return;
        }
        int nodos = camino.length + 1;
        double margen = 70;
        double paso = (getWidth() - 2 * margen) / Math.max(1, nodos - 1);
        double y = getHeight() / 2.0;
        double radio = 22;

        for (int i = 0; i < nodos - 1; i++) {
            double x1 = margen + i * paso;
            double x2 = margen + (i + 1) * paso;
            boolean ultimo = i == nodos - 2;
            Estilo.linea(g, ultimo ? Estilo.VERDE : Estilo.AZUL, 2f);
            g.draw(new Line2D.Double(x1 + radio, y, x2 - (ultimo ? 48 : radio) - 6, y));
            flecha(g, x2 - (ultimo ? 48 : radio) - 4, y);
            if (!ultimo && enlaces[i] != null) {
                etiqueta(g, enlaces[i].getNombreCurso(), (x1 + x2) / 2, y - 22, Estilo.AZUL_CLARO, Estilo.AZUL_OSCURO);
            } else if (ultimo) {
                g.setFont(Estilo.PEQUENA);
                g.setColor(Estilo.VERDE);
                Estilo.textoCentrado(g, "practica", (x1 + x2) / 2, y - 14);
            }
        }

        for (int i = 0; i < camino.length; i++) {
            double x = margen + i * paso;
            Color relleno = i == 0 ? Estilo.AZUL_OSCURO : i == camino.length - 1 ? Estilo.VERDE : Estilo.AZUL;
            g.setColor(relleno);
            g.fill(new Ellipse2D.Double(x - radio, y - radio, 2 * radio, 2 * radio));
            g.setColor(Color.WHITE);
            g.setFont(Estilo.NEGRITA_PEQUENA);
            Estilo.textoCentrado(g, iniciales(camino[i].getNombre()), x, y);
            g.setColor(Estilo.TEXTO);
            g.setFont(Estilo.NORMAL);
            Estilo.textoCentrado(g, Estilo.recortar(g, camino[i].getNombre(), (int) Math.max(70, paso - 10)), x,
                    y + radio + 16);
            g.setFont(Estilo.PEQUENA);
            g.setColor(Estilo.GRIS_TEXTO);
            String papel = i == 0 ? "origen" : i == camino.length - 1 ? "contacto" : "intermediario";
            Estilo.textoCentrado(g, papel + " · " + camino[i].getId(), x, y + radio + 32);
        }

        if (interes != null) {
            double x = margen + (nodos - 1) * paso;
            etiqueta(g, interes.getNombreCurso(), x, y, Estilo.VERDE_CLARO, Estilo.VERDE.darker());
            g.setFont(Estilo.PEQUENA);
            g.setColor(Estilo.GRIS_TEXTO);
            Estilo.textoCentrado(g, "deporte de interés", x, y + radio + 16);
        }
        g.dispose();
    }

    private static void etiqueta(Graphics2D g, String texto, double x, double y, Color fondo, Color letra) {
        g.setFont(Estilo.NEGRITA_PEQUENA);
        int ancho = g.getFontMetrics().stringWidth(texto) + 16;
        RoundRectangle2D caja = new RoundRectangle2D.Double(x - ancho / 2.0, y - 11, ancho, 22, 11, 11);
        g.setColor(fondo);
        g.fill(caja);
        Estilo.linea(g, letra, 1f);
        g.draw(caja);
        g.setColor(letra);
        Estilo.textoCentrado(g, texto, x, y);
    }

    private static void flecha(Graphics2D g, double x, double y) {
        Path2D punta = new Path2D.Double();
        punta.moveTo(x, y);
        punta.lineTo(x - 8, y - 5);
        punta.lineTo(x - 8, y + 5);
        punta.closePath();
        g.fill(punta);
    }

    private static String iniciales(String nombre) {
        String[] partes = nombre.trim().split("\\s+");
        String texto = partes[0].substring(0, 1);
        if (partes.length > 1) {
            texto += partes[1].substring(0, 1);
        }
        return texto.toUpperCase();
    }
}
