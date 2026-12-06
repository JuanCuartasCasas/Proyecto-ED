package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.AbstractTableModel;

import deportes.Deporte;
import deportes.Estudiante;
import deportes.Sistema;
import deportes.SistemaDeportes;
import deportes.SistemaDeportesFinal;
import estructuras.DLL;

// Compara la Entrega 2 con la entrega final usando los datos cargados en ese momento: se copia a los
// estudiantes en un SistemaDeportes y se mide cada operación en las dos versiones (tiempo promedio por
// operación con System.nanoTime)
class PanelRendimiento extends JPanel implements Pantalla {
    private static final long serialVersionUID = 1L;
    private static final long PRESUPUESTO = 400_000_000L; // hasta 0,4 s por operación y versión

    private final VentanaPrincipal ventana;
    private final JButton medir = Estilo.boton("Medir con los datos cargados", true);
    private final JLabel avance = new JLabel(" ");
    private final ModeloResultados modelo = new ModeloResultados();
    private final GraficoComparacion grafico = new GraficoComparacion();
    private int sumidero; // evita que la máquina virtual descarte llamadas cuyo resultado no se usa

    PanelRendimiento(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(0, 12));
        setBackground(Estilo.GRIS_FONDO);
        setBorder(Estilo.margen(12, 0, 12, 0));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.setOpaque(false);
        medir.addActionListener(e -> medir());
        avance.setFont(Estilo.NORMAL);
        avance.setForeground(Estilo.GRIS_TEXTO);
        barra.add(medir);
        barra.add(avance);

        JTable tabla = new JTable(modelo);
        Estilo.prepararTabla(tabla);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(190);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(170);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(170);
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createLineBorder(Estilo.GRIS_BORDE));
        desplazamiento.setPreferredSize(new java.awt.Dimension(10, 230));

        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setOpaque(false);
        centro.add(Estilo.tarjeta("Tiempo promedio por operación", desplazamiento), BorderLayout.NORTH);
        centro.add(Estilo.tarjeta("Comparación en escala logarítmica", grafico), BorderLayout.CENTER);

        add(Estilo.tarjeta("Entrega 2 frente a la entrega final", barra), BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
    }

    private interface Operacion {
        void ejecutar(int i);
    }

    // promedio por llamada: unas llamadas de calentamiento y luego tantas como quepan en el presupuesto
    private long medir(Operacion operacion, int maximo) {
        int calentamiento = Math.min(maximo, maximo >= 100 ? 50 : 1);
        for (int i = 0; i < calentamiento; i++) {
            operacion.ejecutar(i);
        }
        int hechas = 0;
        long inicio = System.nanoTime();
        long transcurrido = 0;
        while (hechas < maximo && (hechas == 0 || transcurrido < PRESUPUESTO)) {
            operacion.ejecutar(hechas);
            hechas++;
            transcurrido = System.nanoTime() - inicio;
        }
        return Math.max(1, transcurrido / hechas);
    }

    private void medir() {
        SistemaDeportesFinal fin = ventana.sistema();
        if (fin.cantidadEstudiantes() < 2) {
            ventana.mostrarError("Cargue al menos dos estudiantes antes de medir.");
            return;
        }
        medir.setEnabled(false);
        new SwingWorker<Void, String>() {
            private final String[] nombres = { "Buscar por ID (RF2)", "¿Misma comunidad?", "Conexión (RF5 y RF6)",
                "Comunidades (RF4)", "Ranking (RF7)", "Listar por ID", "Registrar y eliminar (RF1, RF3)" };
            private final long[] tiempos2 = new long[nombres.length];
            private final long[] tiemposFinal = new long[nombres.length];

            @Override
            protected Void doInBackground() {
                publish("Copiando los datos a la versión de la Entrega 2…");
                Estudiante[] todos = arreglo(fin.estudiantesPorId());
                SistemaDeportes e2 = new SistemaDeportes();
                for (Estudiante e : todos) {
                    e2.registrarEstudiante(e.getId(), e.getNombre(), nombresPractica(e), nombres(e.getIntereses()));
                }
                int n = todos.length;
                int idNuevo = todos[n - 1].getId() + 1;
                String[] deportesNuevo = nombresPractica(todos[0]);
                Sistema[] versiones = { e2, fin };
                for (int v = 0; v < 2; v++) {
                    Sistema s = versiones[v];
                    long[] destino = v == 0 ? tiempos2 : tiemposFinal;
                    String etiqueta = v == 0 ? "Entrega 2" : "final";
                    Random azar = new Random(2026);
                    int[] ids = new int[4096];
                    for (int i = 0; i < ids.length; i++) {
                        ids[i] = todos[azar.nextInt(n)].getId();
                    }
                    publish("Midiendo la versión " + etiqueta + ": buscar…");
                    destino[0] = medir(i -> sumidero += s.buscarEstudiante(ids[i & 4095]).getId(), 100_000);
                    publish("Midiendo la versión " + etiqueta + ": misma comunidad…");
                    destino[1] = medir(i -> sumidero += s.mismaComunidad(ids[i & 4095], ids[(i + 1) & 4095]) ? 1
                            : 0, 20_000);
                    publish("Midiendo la versión " + etiqueta + ": conexión…");
                    destino[2] = medir(i -> sumidero += s.buscarConexion(ids[i & 4095]).size(), 5_000);
                    publish("Midiendo la versión " + etiqueta + ": comunidades…");
                    destino[3] = medir(i -> sumidero += s.comunidades().size(), 20);
                    publish("Midiendo la versión " + etiqueta + ": ranking…");
                    destino[4] = medir(i -> sumidero += s.deportesPorPracticantes().size(), 2_000);
                    publish("Midiendo la versión " + etiqueta + ": listar por ID…");
                    destino[5] = medir(i -> sumidero += s.estudiantesPorId().size(), 20);
                    publish("Midiendo la versión " + etiqueta + ": registrar y eliminar…");
                    destino[6] = medir(i -> {
                        s.registrarEstudiante(idNuevo, "Prueba", deportesNuevo, new String[0]);
                        s.eliminarEstudiante(idNuevo);
                    }, 20_000);
                }
                return null;
            }

            @Override
            protected void process(java.util.List<String> mensajes) {
                avance.setText(mensajes.get(mensajes.size() - 1));
            }

            @Override
            protected void done() {
                medir.setEnabled(true);
                try {
                    get();
                    modelo.mostrar(nombres, tiempos2, tiemposFinal);
                    grafico.mostrar(nombres, tiempos2, tiemposFinal);
                    avance.setText("Medido con " + fin.cantidadEstudiantes() + " estudiantes y "
                            + fin.cantidadDeportes() + " deportes. Promedio por operación.");
                    ventana.mostrarEstado("Comparación terminada. Los datos quedaron igual que antes de medir.");
                } catch (Exception e) {
                    avance.setText(" ");
                    ventana.mostrarError("No se pudo medir: " + e.getMessage());
                }
            }
        }.execute();
    }

    private static Estudiante[] arreglo(DLL<Estudiante> lista) {
        Estudiante[] arreglo = new Estudiante[lista.size()];
        int i = 0;
        for (Estudiante e : lista) {
            arreglo[i++] = e;
        }
        return arreglo;
    }

    private static String[] nombresPractica(Estudiante e) {
        String[] nombres = new String[e.getPractica().size()];
        int i = 0;
        for (Estudiante.Practica p : e.getPractica()) {
            nombres[i++] = p.getDeporte().getNombreCurso();
        }
        return nombres;
    }

    private static String[] nombres(DLL<Deporte> deportes) {
        String[] nombres = new String[deportes.size()];
        int i = 0;
        for (Deporte d : deportes) {
            nombres[i++] = d.getNombreCurso();
        }
        return nombres;
    }

    @Override
    public void actualizar() {
        // los resultados anteriores ya no corresponden a los datos cargados
        if (!medir.isEnabled()) {
            return;
        }
        modelo.mostrar(new String[0], new long[0], new long[0]);
        grafico.mostrar(new String[0], new long[0], new long[0]);
        avance.setText(" ");
    }

    private static class ModeloResultados extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] COLUMNAS = { "Operación", "Entrega 2", "Final", "Relación" };
        private String[] nombres = new String[0];
        private long[] tiempos2 = new long[0];
        private long[] tiemposFinal = new long[0];

        void mostrar(String[] nombres, long[] tiempos2, long[] tiemposFinal) {
            this.nombres = nombres;
            this.tiempos2 = tiempos2;
            this.tiemposFinal = tiemposFinal;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return nombres.length;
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
                    return nombres[fila];
                case 1:
                    return Estilo.tiempo(tiempos2[fila]);
                case 2:
                    return Estilo.tiempo(tiemposFinal[fila]);
                default:
                    double razon = tiempos2[fila] / (double) tiemposFinal[fila];
                    return razon >= 1 ? String.format("final %.1f veces más rápida", razon).replace('.', ',')
                            : String.format("Entrega 2 %.1f veces más rápida", 1 / razon).replace('.', ',');
            }
        }
    }
}
