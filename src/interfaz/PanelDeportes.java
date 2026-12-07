package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.AbstractTableModel;

import deportes.ConteoDeporte;
import deportes.Deporte;
import deportes.Estudiante;
import deportes.SistemaDeportesFinal;
import estructuras.DLL;

// RF7: deportes de más a menos practicantes (AVL del ranking) y los deportes más pedidos como interés
// (montículo), con los practicantes del deporte elegido
class PanelDeportes extends JPanel implements Pantalla {
    private static final long serialVersionUID = 1L;
    private static final int BARRAS = 12;

    private final VentanaPrincipal ventana;
    private final ModeloRanking modelo = new ModeloRanking();
    private final JTable tabla = new JTable(modelo);
    private final JLabel pieTabla = new JLabel();
    private final JTextArea practicantes = new JTextArea(3, 20);
    private final GraficoBarras barrasPracticantes = new GraficoBarras(Estilo.AZUL, "Sin deportes registrados");
    private final GraficoBarras barrasPedidos = new GraficoBarras(Estilo.NARANJA, "Sin deportes registrados");
    private final JSpinner k = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
    private final JLabel piePedidos = new JLabel();

    PanelDeportes(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new GridLayout(1, 2, 12, 0));
        setBackground(Estilo.GRIS_FONDO);
        setBorder(Estilo.margen(12, 0, 12, 0));

        Estilo.prepararTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarPracticantes();
            }
        });
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createLineBorder(Estilo.GRIS_BORDE));
        practicantes.setEditable(false);
        practicantes.setLineWrap(true);
        practicantes.setWrapStyleWord(true);
        practicantes.setFont(Estilo.NORMAL);
        JScrollPane desplazamientoPracticantes = new JScrollPane(practicantes);
        desplazamientoPracticantes.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.GRIS_BORDE));
        pieTabla.setFont(Estilo.PEQUENA);
        pieTabla.setForeground(Estilo.GRIS_TEXTO);
        JPanel abajo = new JPanel(new BorderLayout(0, 6));
        abajo.setOpaque(false);
        abajo.add(pieTabla, BorderLayout.NORTH);
        abajo.add(desplazamientoPracticantes, BorderLayout.CENTER);
        JPanel izquierda = new JPanel(new BorderLayout(0, 8));
        izquierda.setOpaque(false);
        izquierda.add(desplazamiento, BorderLayout.CENTER);
        izquierda.add(abajo, BorderLayout.SOUTH);

        JPanel controlK = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        controlK.setOpaque(false);
        controlK.add(Estilo.etiqueta("Mostrar los"));
        controlK.add(k);
        controlK.add(Estilo.etiqueta("más pedidos"));
        k.addChangeListener(e -> actualizarPedidos());
        piePedidos.setFont(Estilo.PEQUENA);
        piePedidos.setForeground(Estilo.GRIS_TEXTO);
        JPanel pedidos = new JPanel(new BorderLayout(0, 6));
        pedidos.setOpaque(false);
        pedidos.add(controlK, BorderLayout.NORTH);
        pedidos.add(barrasPedidos, BorderLayout.CENTER);
        pedidos.add(piePedidos, BorderLayout.SOUTH);

        JPanel derecha = new JPanel(new GridLayout(2, 1, 0, 12));
        derecha.setOpaque(false);
        derecha.add(Estilo.tarjeta("Deportes con más practicantes", barrasPracticantes));
        derecha.add(Estilo.tarjeta("Deportes más pedidos como interés (montículo)", pedidos));

        add(Estilo.tarjeta("Ranking por practicantes (RF7)", izquierda));
        add(derecha);
    }

    private void mostrarPracticantes() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= modelo.filas.length) {
            practicantes.setText("Elija un deporte para ver quién lo practica.");
            return;
        }
        Deporte deporte = modelo.filas[fila];
        DLL<Estudiante> lista = ventana.sistema().practicantesDe(deporte.getNombreCurso());
        if (lista == null || lista.isEmpty()) {
            practicantes.setText(deporte.getNombreCurso() + ": nadie lo practica; está registrado porque a "
                    + "alguien le interesa.");
        } else {
            practicantes.setText(deporte.getNombreCurso() + ", " + Textos.cantidad(lista.size(), "practicante",
                    "practicantes") + ": " + Textos.nombres(lista, 60));
        }
        practicantes.setCaretPosition(0);
    }

    private void actualizarPedidos() {
        SistemaDeportesFinal sistema = ventana.sistema();
        int cuantos = (Integer) k.getValue();
        long inicio = System.nanoTime();
        DLL<ConteoDeporte> masPedidos = sistema.deportesMasPedidos(cuantos);
        long fin = System.nanoTime();
        String[] etiquetas = new String[masPedidos.size()];
        int[] valores = new int[masPedidos.size()];
        int i = 0;
        for (ConteoDeporte c : masPedidos) {
            etiquetas[i] = c.getDeporte().getNombreCurso();
            valores[i++] = c.getCantidad();
        }
        barrasPedidos.mostrar(etiquetas, valores);
        piePedidos.setText("Montículo armado con los " + sistema.cantidadDeportes() + " deportes en O(d) y "
                + Textos.cantidad(masPedidos.size(), "extracción", "extracciones") + ": "
                + Estilo.tiempo(fin - inicio) + ".");
    }

    @Override
    public void actualizar() {
        SistemaDeportesFinal sistema = ventana.sistema();
        long inicio = System.nanoTime();
        DLL<Deporte> orden = sistema.deportesPorPracticantes();
        long fin = System.nanoTime();
        Deporte[] filas = new Deporte[orden.size()];
        int i = 0;
        for (Deporte d : orden) {
            filas[i++] = d;
        }
        modelo.filas = filas;
        modelo.demanda = new int[filas.length];
        for (int j = 0; j < filas.length; j++) {
            modelo.demanda[j] = sistema.demandaDe(filas[j]);
        }
        modelo.fireTableDataChanged();
        pieTabla.setText("Recorrido inorden del AVL del ranking: " + Estilo.tiempo(fin - inicio)
                + ". Empates en orden alfabético.");

        int barras = Math.min(BARRAS, filas.length);
        String[] etiquetas = new String[barras];
        int[] valores = new int[barras];
        for (int j = 0; j < barras; j++) {
            etiquetas[j] = filas[j].getNombreCurso();
            valores[j] = filas[j].getCantidadPracticantes();
        }
        barrasPracticantes.mostrar(etiquetas, valores);
        actualizarPedidos();
        if (filas.length > 0) {
            tabla.setRowSelectionInterval(0, 0);
        } else {
            mostrarPracticantes();
        }
    }

    private static class ModeloRanking extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] COLUMNAS = { "#", "Deporte", "Practicantes", "Interesados" };
        private transient Deporte[] filas = new Deporte[0];
        private int[] demanda = new int[0];

        @Override
        public int getRowCount() {
            return filas.length;
        }

        @Override
        public int getColumnCount() {
            return COLUMNAS.length;
        }

        @Override
        public String getColumnName(int columna) {
            return COLUMNAS[columna];
        }

        @Override
        public Object getValueAt(int fila, int columna) {
            switch (columna) {
                case 0:
                    return fila + 1;
                case 1:
                    return filas[fila].getNombreCurso();
                case 2:
                    return filas[fila].getCantidadPracticantes();
                default:
                    return demanda[fila];
            }
        }
    }
}
