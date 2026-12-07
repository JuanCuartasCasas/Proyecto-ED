package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import deportes.Comunidad;
import deportes.Estudiante;
import estructuras.DLL;

// RF4: las comunidades deportivas, el dibujo de la elegida y la consulta "¿están en la misma comunidad?",
// que responden los conjuntos disjuntos
class PanelComunidades extends JPanel implements Pantalla {
    private static final long serialVersionUID = 1L;

    private final VentanaPrincipal ventana;
    private final JList<String> lista = new JList<>();
    private transient Comunidad[] comunidades = new Comunidad[0];
    private final DibujoComunidad dibujo = new DibujoComunidad();
    private final JTextArea miembros = new JTextArea(4, 20);
    private final JLabel resumen = new JLabel();
    private final JTextField idA = new JTextField(7);
    private final JTextField idB = new JTextField(7);
    private final JLabel respuesta = new JLabel(" ");

    PanelComunidades(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(12, 12));
        setBackground(Estilo.GRIS_FONDO);
        setBorder(Estilo.margen(12, 0, 12, 0));

        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFont(Estilo.NORMAL);
        lista.setFixedCellHeight(26);
        lista.setSelectionBackground(Estilo.AZUL_CLARO);
        lista.setSelectionForeground(Estilo.AZUL_OSCURO);
        lista.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarElegida();
            }
        });
        JScrollPane desplazamiento = new JScrollPane(lista);
        desplazamiento.setBorder(BorderFactory.createLineBorder(Estilo.GRIS_BORDE));
        JPanel izquierda = new JPanel(new BorderLayout(0, 8));
        izquierda.setOpaque(false);
        resumen.setFont(Estilo.PEQUENA);
        resumen.setForeground(Estilo.GRIS_TEXTO);
        izquierda.add(desplazamiento, BorderLayout.CENTER);
        izquierda.add(resumen, BorderLayout.SOUTH);
        JPanel tarjetaLista = Estilo.tarjeta("Comunidades", izquierda);
        tarjetaLista.setPreferredSize(new java.awt.Dimension(280, 10));

        miembros.setEditable(false);
        miembros.setLineWrap(true);
        miembros.setWrapStyleWord(true);
        miembros.setFont(Estilo.NORMAL);
        miembros.setForeground(Estilo.TEXTO);
        JScrollPane desplazamientoMiembros = new JScrollPane(miembros);
        desplazamientoMiembros.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.GRIS_BORDE));
        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setOpaque(false);
        centro.add(dibujo, BorderLayout.CENTER);
        centro.add(desplazamientoMiembros, BorderLayout.SOUTH);

        add(tarjetaLista, BorderLayout.WEST);
        add(Estilo.tarjeta("Grafo de la comunidad: estudiantes y deportes que practican", centro),
                BorderLayout.CENTER);
        add(Estilo.tarjeta("¿Están en la misma comunidad?", consultaMismaComunidad()), BorderLayout.SOUTH);
    }

    private JPanel consultaMismaComunidad() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        JButton consultar = Estilo.boton("Consultar", true);
        consultar.addActionListener(e -> consultar());
        idB.addActionListener(e -> consultar());
        panel.add(Estilo.etiqueta("ID"));
        panel.add(idA);
        panel.add(Estilo.etiqueta("y ID"));
        panel.add(idB);
        panel.add(consultar);
        respuesta.setFont(Estilo.NORMAL);
        panel.add(javax.swing.Box.createHorizontalStrut(10));
        panel.add(respuesta);
        return panel;
    }

    private void consultar() {
        int a;
        int b;
        try {
            a = Integer.parseInt(idA.getText().trim());
            b = Integer.parseInt(idB.getText().trim());
        } catch (NumberFormatException e) {
            ventana.mostrarError("Escriba dos ID numéricos.");
            return;
        }
        Estudiante ea = ventana.sistema().buscarEstudiante(a);
        Estudiante eb = ventana.sistema().buscarEstudiante(b);
        if (ea == null || eb == null) {
            ventana.mostrarError("No existe un estudiante con el ID " + (ea == null ? a : b) + ".");
            return;
        }
        long inicio = System.nanoTime();
        boolean misma = ventana.sistema().mismaComunidad(a, b);
        long fin = System.nanoTime();
        respuesta.setForeground(misma ? Estilo.VERDE : Estilo.ROJO);
        respuesta.setText((misma ? "Sí: " : "No: ") + ea.getNombre() + " y " + eb.getNombre()
                + (misma ? " están en la misma comunidad." : " están en comunidades distintas."));
        ventana.mostrarEstado("Conjuntos disjuntos: se comparan los representantes de los dos conjuntos en "
                + Estilo.tiempo(fin - inicio) + ", sin recorrer el grafo.");
    }

    private void mostrarElegida() {
        int i = lista.getSelectedIndex();
        if (i < 0 || i >= comunidades.length) {
            dibujo.mostrar(comunidades.length == 0 ? null : comunidades[0]);
            miembros.setText("");
            return;
        }
        Comunidad comunidad = comunidades[i];
        dibujo.mostrar(comunidad);
        DLL<Estudiante> lista = comunidad.getEstudiantes().valoresEnOrden();
        StringBuilder texto = new StringBuilder("Miembros por ID: ");
        int mostrados = 0;
        for (Estudiante e : lista) {
            if (mostrados == 200) {
                texto.append(", … y ").append(lista.size() - 200).append(" más");
                break;
            }
            if (mostrados > 0) {
                texto.append(", ");
            }
            texto.append(e.getNombre()).append(" (").append(e.getId()).append(")");
            mostrados++;
        }
        miembros.setText(texto.toString());
        miembros.setCaretPosition(0);
    }

    @Override
    public void actualizar() {
        DLL<Comunidad> todas = ventana.comunidades();
        comunidades = new Comunidad[todas.size()];
        int enComunidad = 0;
        int i = 0;
        for (Comunidad c : todas) {
            comunidades[i++] = c;
            enComunidad += c.getEstudiantes().size();
        }
        // la lista se llena de una vez para no avisar a la interfaz por cada elemento
        DefaultListModel<String> nuevos = new DefaultListModel<>();
        for (int j = 0; j < comunidades.length; j++) {
            nuevos.addElement("Comunidad " + (j + 1) + "  ·  "
                    + Textos.cantidad(comunidades[j].getEstudiantes().size(), "estudiante", "estudiantes"));
        }
        lista.setModel(nuevos);
        int solos = ventana.sistema().cantidadEstudiantes() - enComunidad;
        resumen.setText("<html>" + Textos.cantidad(comunidades.length, "comunidad", "comunidades") + ". "
                + Textos.cantidad(solos, "estudiante no comparte", "estudiantes no comparten")
                + " deportes con nadie.</html>");
        if (comunidades.length > 0) {
            lista.setSelectedIndex(0);
        } else {
            mostrarElegida();
        }
        respuesta.setText(" ");
    }
}
