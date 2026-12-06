package interfaz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JComponent;

import deportes.Comunidad;
import deportes.Deporte;
import deportes.Estudiante;
import estructuras.TablaHash;

// Dibujo de una comunidad como parte del grafo bipartito: los deportes en un círculo interior (naranja), los
// estudiantes en un círculo exterior (azul) y una línea por cada deporte que practica cada estudiante
class DibujoComunidad extends JComponent {
    private static final long serialVersionUID = 1L;
    static final int MAXIMO_ESTUDIANTES = 48;

    private transient Estudiante[] estudiantes = new Estudiante[0];
    private transient Deporte[] deportes = new Deporte[0];
    private int total;
    private String vacio = "Elija una comunidad de la lista.";

    DibujoComunidad() {
        setPreferredSize(new Dimension(520, 460));
    }

    void mostrar(Comunidad comunidad) {
        if (comunidad == null) {
            estudiantes = new Estudiante[0];
            deportes = new Deporte[0];
            vacio = "No hay comunidades: ningún par de estudiantes comparte un deporte.";
            repaint();
            return;
        }
        total = comunidad.getEstudiantes().size();
        int cantidad = Math.min(total, MAXIMO_ESTUDIANTES);
        estudiantes = new Estudiante[cantidad];
        int i = 0;
        for (Estudiante e : comunidad.getEstudiantes().valoresEnOrden()) {
            if (i == cantidad) {
                break;
            }
            estudiantes[i++] = e;
        }
        // deportes distintos de los estudiantes dibujados, en el orden en que aparecen
        TablaHash<Deporte, Integer> vistos = new TablaHash<>();
        Deporte[] encontrados = new Deporte[16];
        int d = 0;
        for (Estudiante e : estudiantes) {
            for (Estudiante.Practica p : e.getPractica()) {
                if (!vistos.contiene(p.getDeporte())) {
                    vistos.insertar(p.getDeporte(), d);
                    if (d == encontrados.length) {
                        Deporte[] mas = new Deporte[d * 2];
                        System.arraycopy(encontrados, 0, mas, 0, d);
                        encontrados = mas;
                    }
                    encontrados[d++] = p.getDeporte();
                }
            }
        }
        deportes = new Deporte[d];
        System.arraycopy(encontrados, 0, deportes, 0, d);
        // los estudiantes se ordenan por su primer deporte para que las líneas se crucen menos
        ordenarPorPrimerDeporte(vistos);
        repaint();
    }

    private void ordenarPorPrimerDeporte(TablaHash<Deporte, Integer> posicion) {
        for (int i = 1; i < estudiantes.length; i++) {
            Estudiante actual = estudiantes[i];
            int clave = posicion.buscar(actual.getPractica().topFront().getDeporte());
            int j = i - 1;
            while (j >= 0 && posicion.buscar(estudiantes[j].getPractica().topFront().getDeporte()) > clave) {
                estudiantes[j + 1] = estudiantes[j];
                j--;
            }
            estudiantes[j + 1] = actual;
        }
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        Graphics2D g = (Graphics2D) graficos.create();
        Estilo.suavizar(g);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());
        if (estudiantes.length == 0) {
            g.setFont(Estilo.NORMAL);
            g.setColor(Estilo.GRIS_TEXTO);
            Estilo.textoCentrado(g, vacio, getWidth() / 2.0, getHeight() / 2.0);
            g.dispose();
            return;
        }
        double cx = getWidth() / 2.0;
        double cy = getHeight() / 2.0 - 8;
        // elipses: los estudiantes afuera y los deportes adentro, aprovechando el ancho del panel
        double radioY = Math.max(60, getHeight() / 2.0 - 40);
        double radioX = Math.max(80, Math.min(getWidth() / 2.0 - 90, radioY * (deportes.length > 12 ? 2.6 : 1.7)));
        double escalaInterior = deportes.length == 1 ? 0 : deportes.length <= 3 ? 0.3 : 0.52;

        double[][] posDeporte = new double[deportes.length][2];
        if (deportes.length > 12) {
            // con muchos deportes no caben en un círculo: van en una cuadrícula en el centro
            int columnas = columnasDeportes();
            int filas = (deportes.length + columnas - 1) / columnas;
            double anchoCelda = radioX * 1.4 / columnas;
            double altoCelda = Math.min(24, radioY * 1.2 / filas);
            for (int i = 0; i < deportes.length; i++) {
                posDeporte[i][0] = cx - radioX * 0.7 + anchoCelda * (i % columnas + 0.5);
                posDeporte[i][1] = cy - altoCelda * filas / 2.0 + altoCelda * (i / columnas + 0.5);
            }
        }
        for (int i = 0; deportes.length <= 12 && i < deportes.length; i++) {
            double angulo = -Math.PI / 2 + 2 * Math.PI * i / deportes.length;
            posDeporte[i][0] = cx + radioX * escalaInterior * Math.cos(angulo);
            posDeporte[i][1] = cy + radioY * escalaInterior * Math.sin(angulo);
        }
        double[][] posEstudiante = new double[estudiantes.length][2];
        for (int i = 0; i < estudiantes.length; i++) {
            double angulo = -Math.PI / 2 + 2 * Math.PI * (i + 0.5) / estudiantes.length;
            posEstudiante[i][0] = cx + radioX * Math.cos(angulo);
            posEstudiante[i][1] = cy + radioY * Math.sin(angulo);
        }

        // una línea por cada deporte que practica cada estudiante
        Estilo.linea(g, new Color(0x9F, 0xB3, 0xC8), 1.3f);
        for (int i = 0; i < estudiantes.length; i++) {
            for (Estudiante.Practica p : estudiantes[i].getPractica()) {
                int j = indiceDeporte(p.getDeporte());
                if (j >= 0) {
                    g.draw(new Line2D.Double(posEstudiante[i][0], posEstudiante[i][1], posDeporte[j][0],
                            posDeporte[j][1]));
                }
            }
        }

        // estudiantes
        boolean conEtiquetas = estudiantes.length <= 32;
        double radio = estudiantes.length <= 16 ? 9 : estudiantes.length <= 32 ? 7 : 5;
        g.setFont(Estilo.PEQUENA);
        for (int i = 0; i < estudiantes.length; i++) {
            double x = posEstudiante[i][0];
            double y = posEstudiante[i][1];
            g.setColor(Estilo.AZUL);
            g.fill(new Ellipse2D.Double(x - radio, y - radio, 2 * radio, 2 * radio));
            if (conEtiquetas) {
                double dx = x - cx;
                double dy = y - cy;
                double largo = Math.max(1, Math.hypot(dx, dy));
                double ex = x + dx / largo * (radio + 26);
                double ey = y + dy / largo * (radio + 12);
                g.setColor(Estilo.TEXTO);
                Estilo.textoCentrado(g, Estilo.nombreCorto(estudiantes[i].getNombre()), ex, ey);
            }
        }

        // deportes encima de las líneas
        g.setFont(deportes.length > 12 ? Estilo.PEQUENA : Estilo.NEGRITA_PEQUENA);
        int maximoNombre = deportes.length > 12 ? (int) (radioX * 1.4 / columnasDeportes()) - 12 : 96;
        for (int i = 0; i < deportes.length; i++) {
            String nombre = Estilo.recortar(g, deportes[i].getNombreCurso(), maximoNombre);
            int ancho = g.getFontMetrics().stringWidth(nombre) + 14;
            RoundRectangle2D caja = new RoundRectangle2D.Double(posDeporte[i][0] - ancho / 2.0,
                    posDeporte[i][1] - 10, ancho, 20, 10, 10);
            g.setColor(Estilo.NARANJA_CLARO);
            g.fill(caja);
            Estilo.linea(g, Estilo.NARANJA, 1.2f);
            g.draw(caja);
            g.setColor(Estilo.NARANJA.darker());
            Estilo.textoCentrado(g, nombre, posDeporte[i][0], posDeporte[i][1]);
        }

        g.setFont(Estilo.PEQUENA);
        g.setColor(Estilo.GRIS_TEXTO);
        String pie = Textos.cantidad(total, "estudiante", "estudiantes") + " y "
                + Textos.cantidad(deportes.length, "deporte", "deportes");
        if (total > estudiantes.length) {
            pie = "Se dibujan los " + estudiantes.length + " estudiantes de menor ID (de " + total
                    + ") y los " + deportes.length + " deportes que practican";
        }
        g.drawString(pie, 10, getHeight() - 10);
        g.dispose();
    }

    private int columnasDeportes() {
        return Math.max(3, Math.min(5, (int) Math.ceil(Math.sqrt(deportes.length * 1.5))));
    }

    private int indiceDeporte(Deporte deporte) {
        for (int i = 0; i < deportes.length; i++) {
            if (deportes[i] == deporte) {
                return i;
            }
        }
        return -1;
    }
}
