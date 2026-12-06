package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;

import deportes.Comunidad;
import deportes.SistemaDeportesFinal;
import estructuras.DLL;

// Las cinco estructuras por dentro, con los datos cargados: el AVL del ranking, la tabla hash de estudiantes,
// el montículo de demanda, y el grafo con los conjuntos disjuntos
class PanelEstructuras extends JPanel implements Pantalla {
    private static final long serialVersionUID = 1L;

    private final VentanaPrincipal ventana;
    private final DibujoAVL avl = new DibujoAVL();
    private final JLabel pieAVL = new JLabel();
    private final DibujoHash hash = new DibujoHash();
    private final DibujoMonticulo monticulo = new DibujoMonticulo();
    private final JLabel vertices = new JLabel();
    private final JLabel aristas = new JLabel();
    private final JLabel conjuntos = new JLabel();
    private final JLabel comunidades = new JLabel();
    private final GraficoBarras tamanos = new GraficoBarras(Estilo.VERDE, "No hay comunidades");

    PanelEstructuras(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout());
        setBackground(Estilo.GRIS_FONDO);
        setBorder(Estilo.margen(12, 0, 12, 0));

        JTabbedPane pestanas = new JTabbedPane();
        JScrollPane desplazamientoAVL = new JScrollPane(avl);
        desplazamientoAVL.setBorder(BorderFactory.createEmptyBorder());
        JPanel panelAVL = new JPanel(new BorderLayout(0, 6));
        panelAVL.setOpaque(false);
        panelAVL.add(desplazamientoAVL, BorderLayout.CENTER);
        pieAVL.setFont(Estilo.PEQUENA);
        pieAVL.setForeground(Estilo.GRIS_TEXTO);
        panelAVL.add(pieAVL, BorderLayout.SOUTH);
        pestanas.addTab("Árbol AVL del ranking", Estilo.tarjeta(null, panelAVL));
        pestanas.addTab("Tabla hash de estudiantes", Estilo.tarjeta(null, hash));
        JPanel panelMonticulo = new JPanel(new BorderLayout(0, 6));
        panelMonticulo.setOpaque(false);
        panelMonticulo.add(monticulo, BorderLayout.CENTER);
        JLabel pieMonticulo = new JLabel("Montículo de máximos por demanda (estudiantes interesados). Cada padre "
                + "tiene una demanda mayor o igual que la de sus hijos; la raíz es el deporte más pedido.");
        pieMonticulo.setFont(Estilo.PEQUENA);
        pieMonticulo.setForeground(Estilo.GRIS_TEXTO);
        panelMonticulo.add(pieMonticulo, BorderLayout.SOUTH);
        pestanas.addTab("Montículo de demanda", Estilo.tarjeta(null, panelMonticulo));
        pestanas.addTab("Grafo y conjuntos disjuntos", grafoYConjuntos());
        add(pestanas, BorderLayout.CENTER);
    }

    private JPanel grafoYConjuntos() {
        JPanel indicadores = new JPanel(new GridLayout(1, 4, 12, 0));
        indicadores.setOpaque(false);
        indicadores.add(indicador(vertices, "vértices del grafo", "un vértice por estudiante y por deporte"));
        indicadores.add(indicador(aristas, "aristas", "una por cada deporte que practica un estudiante"));
        indicadores.add(indicador(conjuntos, "conjuntos de estudiantes", "incluye a quienes están solos"));
        indicadores.add(indicador(comunidades, "comunidades", "conjuntos con dos o más estudiantes"));

        JEditorPane explicacion = Estilo.textoConFormato();
        explicacion.setText("<html><body><p><b>Grafo bipartito.</b> Los estudiantes y los deportes son vértices; cada arista une a un "
                + "estudiante con un deporte que practica. Un deporte con k practicantes aporta k aristas, no "
                + "k(k − 1)/2 como si se unieran los estudiantes entre sí. Las listas de adyacencia guardan la "
                + "arista gemela, así que eliminar un estudiante cuesta O(grado).</p>"
                + "<p><b>Conjuntos disjuntos.</b> Al registrar a un estudiante se une su conjunto con el de cada "
                + "deporte que practica (unión por rango y compresión de caminos). Cada conjunto es una "
                + "comunidad: preguntar si dos estudiantes están en la misma comunidad, o si existe conexión con "
                + "un deporte, cuesta O(α(n)). Como un conjunto no se puede partir, después de eliminar a "
                + "alguien los conjuntos se reconstruyen una vez desde el grafo, en O((n + m) α(n)), la "
                + "próxima vez que se consultan.</p></body></html>");

        JPanel abajo = new JPanel(new GridLayout(1, 2, 12, 0));
        abajo.setOpaque(false);
        abajo.add(Estilo.tarjeta("Cómo funcionan juntos", explicacion));
        abajo.add(Estilo.tarjeta("Las comunidades más grandes", tamanos));

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Estilo.GRIS_FONDO);
        panel.setBorder(Estilo.margen(10, 0, 0, 0));
        panel.add(indicadores, BorderLayout.NORTH);
        panel.add(abajo, BorderLayout.CENTER);
        return panel;
    }

    private static JPanel indicador(JLabel valor, String nombre, String detalle) {
        JPanel panel = new JPanel(new GridLayout(3, 1));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Estilo.GRIS_BORDE),
                Estilo.margen(10, 14, 10, 14)));
        valor.setFont(new Font("SansSerif", Font.BOLD, 24));
        valor.setForeground(Estilo.AZUL_OSCURO);
        JLabel etiqueta = new JLabel(nombre);
        etiqueta.setFont(Estilo.SUBTITULO);
        etiqueta.setForeground(Estilo.TEXTO);
        JLabel pie = new JLabel(detalle);
        pie.setFont(Estilo.PEQUENA);
        pie.setForeground(Estilo.GRIS_TEXTO);
        panel.add(valor);
        panel.add(etiqueta);
        panel.add(pie);
        return panel;
    }

    @Override
    public void actualizar() {
        SistemaDeportesFinal sistema = ventana.sistema();
        avl.mostrar(sistema);
        pieAVL.setText(Textos.cantidad(sistema.cantidadDeportes(), "deporte", "deportes") + ", altura "
                + sistema.alturaRanking() + ". La clave es (practicantes, nombre): de izquierda a derecha se lee "
                + "el ranking. h es la altura de cada nodo; la de sus dos hijos nunca difiere en más de uno.");
        hash.mostrar(sistema);
        monticulo.mostrar(sistema.monticuloDeDemanda());

        vertices.setText(String.valueOf(sistema.cantidadVertices()));
        aristas.setText(String.valueOf(sistema.cantidadAristas()));
        conjuntos.setText(String.valueOf(sistema.cantidadGrupos()));
        DLL<Comunidad> todas = ventana.comunidades();
        comunidades.setText(String.valueOf(todas.size()));

        // las 10 comunidades más grandes, con una selección simple sobre un arreglo
        int n = todas.size();
        int[] tamanosTodas = new int[n];
        int i = 0;
        for (Comunidad c : todas) {
            tamanosTodas[i++] = c.getEstudiantes().size();
        }
        int mostrar = Math.min(10, n);
        int[] valores = new int[mostrar];
        String[] etiquetas = new String[mostrar];
        boolean[] usada = new boolean[n];
        for (int j = 0; j < mostrar; j++) {
            int mejor = -1;
            for (int t = 0; t < n; t++) {
                if (!usada[t] && (mejor < 0 || tamanosTodas[t] > tamanosTodas[mejor])) {
                    mejor = t;
                }
            }
            usada[mejor] = true;
            valores[j] = tamanosTodas[mejor];
            etiquetas[j] = "Comunidad " + (mejor + 1);
        }
        tamanos.mostrar(etiquetas, valores);
    }
}
