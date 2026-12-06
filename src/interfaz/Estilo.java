package interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;

// Colores, fuentes y pequeñas utilidades de dibujo que comparten todas las pantallas
final class Estilo {

    static final Color AZUL_OSCURO = new Color(0x1F, 0x3A, 0x5F);
    static final Color AZUL = new Color(0x2E, 0x5C, 0x8A);
    static final Color AZUL_CLARO = new Color(0xDC, 0xE6, 0xF2);
    static final Color VERDE = new Color(0x3C, 0x8D, 0x5A);
    static final Color VERDE_CLARO = new Color(0xE2, 0xEF, 0xDA);
    static final Color NARANJA = new Color(0xC0, 0x6A, 0x1E);
    static final Color NARANJA_CLARO = new Color(0xFC, 0xE9, 0xD9);
    static final Color ROJO = new Color(0xB0, 0x3A, 0x2E);
    static final Color GRIS_FONDO = new Color(0xF4, 0xF6, 0xF8);
    static final Color GRIS_BORDE = new Color(0xD5, 0xDB, 0xE1);
    static final Color GRIS_TEXTO = new Color(0x5F, 0x6B, 0x76);
    static final Color TEXTO = new Color(0x22, 0x2B, 0x33);

    static final Font TITULO = new Font("SansSerif", Font.BOLD, 20);
    static final Font SUBTITULO = new Font("SansSerif", Font.BOLD, 14);
    static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    static final Font PEQUENA = new Font("SansSerif", Font.PLAIN, 11);
    static final Font NEGRITA_PEQUENA = new Font("SansSerif", Font.BOLD, 11);

    private Estilo() {
    }

    // tarjeta blanca con borde suave y un título arriba
    static JPanel tarjeta(String titulo, JComponent contenido) {
        JPanel tarjeta = new JPanel(new java.awt.BorderLayout(0, 8));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GRIS_BORDE),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        if (titulo != null) {
            JLabel etiqueta = new JLabel(titulo);
            etiqueta.setFont(SUBTITULO);
            etiqueta.setForeground(AZUL_OSCURO);
            tarjeta.add(etiqueta, java.awt.BorderLayout.NORTH);
        }
        tarjeta.add(contenido, java.awt.BorderLayout.CENTER);
        return tarjeta;
    }

    static Border margen(int arriba, int izquierda, int abajo, int derecha) {
        return BorderFactory.createEmptyBorder(arriba, izquierda, abajo, derecha);
    }

    static JButton boton(String texto, boolean principal) {
        JButton boton = new JButton(texto);
        boton.setFont(NORMAL);
        boton.setFocusPainted(false);
        if (principal) {
            boton.setForeground(AZUL_OSCURO);
            boton.setFont(new Font("SansSerif", Font.BOLD, 13));
        }
        return boton;
    }

    static JLabel etiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(NORMAL);
        etiqueta.setForeground(GRIS_TEXTO);
        return etiqueta;
    }

    // tablas con filas más altas, filas alternas en gris y encabezado en negrita
    static void prepararTabla(JTable tabla) {
        tabla.setRowHeight(24);
        tabla.setFont(NORMAL);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(GRIS_BORDE);
        tabla.setSelectionBackground(AZUL_CLARO);
        tabla.setSelectionForeground(TEXTO);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada,
                                                           boolean foco, int fila, int columna) {
                Component c = super.getTableCellRendererComponent(t, valor, seleccionada, false, fila, columna);
                if (!seleccionada) {
                    c.setBackground(fila % 2 == 0 ? Color.WHITE : GRIS_FONDO);
                }
                setBorder(margen(0, 8, 0, 8));
                return c;
            }
        });
    }

    // panel de texto con formato (negrillas, colores) que usa la misma fuente del resto de la interfaz
    static javax.swing.JEditorPane textoConFormato() {
        javax.swing.JEditorPane panel = new javax.swing.JEditorPane("text/html", "");
        panel.putClientProperty(javax.swing.JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        panel.setFont(NORMAL);
        panel.setForeground(TEXTO);
        panel.setEditable(false);
        panel.setOpaque(false);
        return panel;
    }

    static String html(String cuerpo) {
        return "<html><body>" + cuerpo + "</body></html>";
    }

    static void suavizar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    static void textoCentrado(Graphics2D g, String texto, double x, double y) {
        FontMetrics m = g.getFontMetrics();
        g.drawString(texto, (float) (x - m.stringWidth(texto) / 2.0), (float) (y + m.getAscent() / 2.0 - 2));
    }

    static void linea(Graphics2D g, Color color, float grosor) {
        g.setColor(color);
        g.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    }

    // texto recortado con puntos suspensivos si no cabe en el ancho dado
    static String recortar(Graphics2D g, String texto, int ancho) {
        FontMetrics m = g.getFontMetrics();
        if (m.stringWidth(texto) <= ancho) {
            return texto;
        }
        String recortado = texto;
        while (recortado.length() > 1 && m.stringWidth(recortado + "…") > ancho) {
            recortado = recortado.substring(0, recortado.length() - 1);
        }
        return recortado + "…";
    }

    // nombre corto para etiquetas de dibujo: "Ana Torres" queda "Ana T."
    static String nombreCorto(String nombre) {
        String[] partes = nombre.trim().split("\\s+");
        if (partes.length == 1) {
            return partes[0];
        }
        return partes[0] + " " + partes[1].charAt(0) + ".";
    }

    // tiempo medido con nanoTime en una unidad legible
    static String tiempo(long nanos) {
        if (nanos < 1_000) {
            return nanos + " ns";
        }
        if (nanos < 1_000_000) {
            return String.format("%.1f µs", nanos / 1e3).replace('.', ',');
        }
        if (nanos < 1_000_000_000) {
            return String.format("%.1f ms", nanos / 1e6).replace('.', ',');
        }
        return String.format("%.2f s", nanos / 1e9).replace('.', ',');
    }
}
