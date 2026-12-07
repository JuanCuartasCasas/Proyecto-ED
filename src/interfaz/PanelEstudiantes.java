package interfaz;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;

import deportes.Estudiante;
import deportes.SistemaDeportesFinal;
import estructuras.DLL;

// RF1, RF2 y RF3: registrar, consultar y eliminar estudiantes, y la tabla de todos ordenados por ID
class PanelEstudiantes extends JPanel implements Pantalla {
    private static final long serialVersionUID = 1L;

    private final VentanaPrincipal ventana;
    private final JTextField id = new JTextField(10);
    private final JTextField nombre = new JTextField(18);
    private final JTextField practica = new JTextField(18);
    private final JTextField intereses = new JTextField(18);
    private final JTextField idConsulta = new JTextField(10);
    private final JEditorPane ficha = Estilo.textoConFormato();
    private final ModeloEstudiantes modelo = new ModeloEstudiantes();
    private final JTable tabla = new JTable(modelo);
    private final JLabel tituloTabla = new JLabel();

    PanelEstudiantes(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(12, 0));
        setBackground(Estilo.GRIS_FONDO);
        setBorder(Estilo.margen(12, 0, 12, 0));

        JPanel izquierda = new JPanel();
        izquierda.setOpaque(false);
        izquierda.setLayout(new BoxLayout(izquierda, BoxLayout.Y_AXIS));
        JPanel registro = new JPanel(new BorderLayout());
        registro.setOpaque(false);
        registro.add(formularioRegistro(), BorderLayout.NORTH);
        izquierda.add(Estilo.tarjeta("Registrar estudiante", registro));
        izquierda.add(javax.swing.Box.createVerticalStrut(12));
        izquierda.add(Estilo.tarjeta("Consultar o eliminar por ID", consulta()));
        izquierda.setPreferredSize(new java.awt.Dimension(380, 10));

        Estilo.prepararTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(70);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(170);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(220);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(200);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                Estudiante elegido = modelo.filas[fila];
                idConsulta.setText(String.valueOf(elegido.getId()));
                mostrarFicha(elegido);
            }
        });
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(javax.swing.BorderFactory.createLineBorder(Estilo.GRIS_BORDE));
        JPanel derecha = new JPanel(new BorderLayout(0, 6));
        derecha.setOpaque(false);
        tituloTabla.setFont(Estilo.PEQUENA);
        tituloTabla.setForeground(Estilo.GRIS_TEXTO);
        derecha.add(desplazamiento, BorderLayout.CENTER);
        derecha.add(tituloTabla, BorderLayout.SOUTH);

        add(izquierda, BorderLayout.WEST);
        add(Estilo.tarjeta("Estudiantes registrados", derecha), BorderLayout.CENTER);
    }

    private JPanel formularioRegistro() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        fila(panel, 0, "ID", id);
        fila(panel, 1, "Nombre", nombre);
        fila(panel, 2, "Practica", practica);
        fila(panel, 3, "Le interesa", intereses);
        JLabel ayuda = Estilo.etiqueta("<html>Deportes separados por coma. \"Fútbol\" y \"futbol\" son el mismo "
                + "deporte.</html>");
        ayuda.setFont(Estilo.PEQUENA);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = 4;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(2, 0, 8, 0);
        panel.add(ayuda, c);
        JButton registrar = Estilo.boton("Registrar", true);
        registrar.addActionListener(e -> registrar());
        c.gridy = 5;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.EAST;
        panel.add(registrar, c);
        return panel;
    }

    private JPanel consulta() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        JPanel barra = new JPanel(new GridBagLayout());
        barra.setOpaque(false);
        JButton buscar = Estilo.boton("Consultar", true);
        JButton eliminar = Estilo.boton("Eliminar", false);
        buscar.addActionListener(e -> consultar());
        idConsulta.addActionListener(e -> consultar());
        eliminar.addActionListener(e -> eliminar());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 0, 0, 6);
        barra.add(Estilo.etiqueta("ID"), c);
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        barra.add(idConsulta, c);
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        barra.add(buscar, c);
        c.insets = new Insets(0, 0, 0, 0);
        barra.add(eliminar, c);
        panel.add(barra, BorderLayout.NORTH);
        panel.add(ficha, BorderLayout.CENTER);
        return panel;
    }

    private static void fila(JPanel panel, int y, String texto, JTextField campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = y;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 0, 4, 10);
        panel.add(Estilo.etiqueta(texto), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        panel.add(campo, c);
    }

    private void registrar() {
        int numero;
        try {
            numero = Integer.parseInt(id.getText().trim());
        } catch (NumberFormatException e) {
            ventana.mostrarError("El ID debe ser un número entero.");
            return;
        }
        try {
            long inicio = System.nanoTime();
            Estudiante nuevo = ventana.sistema().registrarEstudiante(numero, nombre.getText().trim(),
                    Textos.separar(practica.getText()), Textos.separar(intereses.getText()));
            long fin = System.nanoTime();
            id.setText("");
            nombre.setText("");
            practica.setText("");
            intereses.setText("");
            ventana.datosCambiaron();
            idConsulta.setText(String.valueOf(numero));
            mostrarFicha(nuevo);
            ventana.mostrarEstado("Registrado " + nuevo.getNombre() + " (ID " + numero + ") en "
                    + Estilo.tiempo(fin - inicio) + ": tabla hash, grafo, conjuntos disjuntos y ranking AVL.");
        } catch (IllegalArgumentException e) {
            ventana.mostrarError(e.getMessage());
        }
    }

    private Integer idPedido() {
        try {
            return Integer.parseInt(idConsulta.getText().trim());
        } catch (NumberFormatException e) {
            ventana.mostrarError("Escriba un ID numérico.");
            return null;
        }
    }

    private void consultar() {
        Integer numero = idPedido();
        if (numero == null) {
            return;
        }
        long inicio = System.nanoTime();
        Estudiante encontrado = ventana.sistema().buscarEstudiante(numero);
        long fin = System.nanoTime();
        if (encontrado == null) {
            ficha.setText(html("<span style='color:#B03A2E'>No existe un estudiante con el ID " + numero
                    + ".</span>"));
        } else {
            mostrarFicha(encontrado);
            seleccionarEnTabla(encontrado);
        }
        ventana.mostrarEstado("Consulta del ID " + numero + " en la tabla hash: " + Estilo.tiempo(fin - inicio)
                + ".");
    }

    private void eliminar() {
        Integer numero = idPedido();
        if (numero == null) {
            return;
        }
        Estudiante estudiante = ventana.sistema().buscarEstudiante(numero);
        if (estudiante == null) {
            ventana.mostrarError("No existe un estudiante con el ID " + numero + ".");
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Eliminar a " + estudiante.getNombre() + " (ID "
                + numero + ")?", "Eliminar estudiante", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        long inicio = System.nanoTime();
        ventana.sistema().eliminarEstudiante(numero);
        long fin = System.nanoTime();
        ficha.setText(html("Se eliminó a <b>" + Textos.escapar(estudiante.getNombre()) + "</b>. Salió de la "
                + "lista de cada deporte, del grafo y del ranking."));
        ventana.datosCambiaron();
        ventana.mostrarEstado("Eliminado el ID " + numero + " en " + Estilo.tiempo(fin - inicio) + ".");
    }

    private void mostrarFicha(Estudiante e) {
        SistemaDeportesFinal sistema = ventana.sistema();
        String comunidad = "no comparte deportes con nadie";
        for (deportes.Comunidad c : ventana.comunidades()) {
            if (c.getEstudiantes().contiene(e.getId())) {
                comunidad = "comunidad " + (c.getId() - 999) + ", con " + c.getEstudiantes().size()
                        + " estudiantes";
                break;
            }
        }
        DLL<Estudiante> camino = sistema.buscarConexion(e.getId());
        String conexion;
        if (e.getIntereses().isEmpty()) {
            conexion = "no tiene deportes de interés";
        } else if (camino.isEmpty()) {
            conexion = "ningún estudiante conectado practica " + Textos.escapar(Textos.intereses(e));
        } else {
            Estudiante contacto = camino.topBack();
            conexion = Textos.escapar(contacto.getNombre()) + " ("
                    + Textos.escapar(sistema.deporteDeInteresDe(e.getId(), contacto).getNombreCurso()) + "), con "
                    + Textos.cantidad(camino.size() - 2, "intermediario", "intermediarios");
        }
        ficha.setText(html("<div style='color:#1F3A5F'><b>" + Textos.escapar(e.getNombre())
                + "</b></div><div style='color:#5F6B76'>ID " + e.getId() + "</div><br>"
                + "<b>Practica:</b> " + Textos.escapar(Textos.practica(e)) + "<br>"
                + "<b>Le interesa:</b> " + Textos.escapar(Textos.intereses(e)) + "<br>"
                + "<b>Comunidad:</b> " + comunidad + "<br>"
                + "<b>Contacto:</b> " + conexion));
    }

    private void seleccionarEnTabla(Estudiante e) {
        for (int i = 0; i < modelo.filas.length; i++) {
            if (modelo.filas[i] == e) {
                tabla.setRowSelectionInterval(i, i);
                tabla.scrollRectToVisible(tabla.getCellRect(i, 0, true));
                return;
            }
        }
    }

    private static String html(String cuerpo) {
        return Estilo.html(cuerpo);
    }

    @Override
    public void actualizar() {
        long inicio = System.nanoTime();
        DLL<Estudiante> ordenados = ventana.sistema().estudiantesPorId();
        long fin = System.nanoTime();
        Estudiante[] filas = new Estudiante[ordenados.size()];
        int i = 0;
        for (Estudiante e : ordenados) {
            filas[i++] = e;
        }
        modelo.filas = filas;
        modelo.fireTableDataChanged();
        tituloTabla.setText(Textos.cantidad(filas.length, "estudiante", "estudiantes")
                + " ordenados por ID con el montículo (heapsort) en " + Estilo.tiempo(fin - inicio)
                + ". Haga clic en uno para ver su ficha.");
        if (filas.length == 0) {
            ficha.setText(html("<span style='color:#5F6B76'>Escriba un ID o elija un estudiante de la tabla."
                    + "</span>"));
        }
    }

    private static class ModeloEstudiantes extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] COLUMNAS = { "ID", "Nombre", "Practica", "Le interesa" };
        private transient Estudiante[] filas = new Estudiante[0];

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
            Estudiante e = filas[fila];
            switch (columna) {
                case 0:
                    return e.getId();
                case 1:
                    return e.getNombre();
                case 2:
                    return Textos.practica(e);
                default:
                    return Textos.intereses(e);
            }
        }
    }
}
