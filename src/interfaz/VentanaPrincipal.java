package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;

import deportes.Comunidad;
import deportes.SistemaDeportesFinal;
import estructuras.DLL;

// Ventana principal: encabezado con los totales, barra de acciones, una pestaña por cada grupo de requisitos
// y una barra de estado abajo con el resultado y el tiempo de la última operación
public final class VentanaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;

    private transient SistemaDeportesFinal sistema = new SistemaDeportesFinal();
    private transient DLL<Comunidad> comunidades = new DLL<>();
    private final transient Pantalla[] pantallas;
    private final JLabel estado = new JLabel(" ");
    private final JLabel totalEstudiantes = new JLabel();
    private final JLabel totalDeportes = new JLabel();
    private final JLabel totalComunidades = new JLabel();
    private final JLabel totalAristas = new JLabel();

    public VentanaPrincipal() {
        super("Deportes UNAL");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setSize(1280, 820);
        setLocationRelativeTo(null);

        PanelEstudiantes estudiantes = new PanelEstudiantes(this);
        PanelComunidades comunidades = new PanelComunidades(this);
        PanelConexiones conexiones = new PanelConexiones(this);
        PanelDeportes deportesPanel = new PanelDeportes(this);
        PanelEstructuras estructuras = new PanelEstructuras(this);
        PanelRendimiento rendimiento = new PanelRendimiento(this);
        pantallas = new Pantalla[] { estudiantes, comunidades, conexiones, deportesPanel, estructuras, rendimiento };

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("SansSerif", Font.PLAIN, 13));
        pestanas.addTab("Estudiantes", estudiantes);
        pestanas.addTab("Comunidades", comunidades);
        pestanas.addTab("Conexiones", conexiones);
        pestanas.addTab("Deportes", deportesPanel);
        pestanas.addTab("Estructuras", estructuras);
        pestanas.addTab("Rendimiento", rendimiento);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(Estilo.GRIS_FONDO);
        centro.setBorder(Estilo.margen(8, 12, 0, 12));
        centro.add(barraDeAcciones(), BorderLayout.NORTH);
        centro.add(pestanas, BorderLayout.CENTER);

        JPanel barraEstado = new JPanel(new BorderLayout());
        barraEstado.setBackground(Color.WHITE);
        barraEstado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.GRIS_BORDE), Estilo.margen(6, 14, 6, 14)));
        estado.setFont(Estilo.PEQUENA);
        estado.setForeground(Estilo.GRIS_TEXTO);
        barraEstado.add(estado, BorderLayout.CENTER);

        getContentPane().setBackground(Estilo.GRIS_FONDO);
        add(encabezado(), BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(barraEstado, BorderLayout.SOUTH);
        datosCambiaron();
        mostrarEstado("Listo. Cargue los datos de ejemplo, un archivo o genere datos al azar para empezar.");
    }

    SistemaDeportesFinal sistema() {
        return sistema;
    }

    // las comunidades se calculan una vez por cada cambio y las comparten todas las pantallas
    DLL<Comunidad> comunidades() {
        return comunidades;
    }

    // las pantallas avisan cuando registran o eliminan; todas se vuelven a leer y se actualizan los totales
    void datosCambiaron() {
        comunidades = sistema.comunidades();
        totalEstudiantes.setText(String.valueOf(sistema.cantidadEstudiantes()));
        totalDeportes.setText(String.valueOf(sistema.cantidadDeportes()));
        totalComunidades.setText(String.valueOf(comunidades.size()));
        totalAristas.setText(String.valueOf(sistema.cantidadAristas()));
        for (Pantalla pantalla : pantallas) {
            pantalla.actualizar();
        }
    }

    void mostrarEstado(String mensaje) {
        estado.setText(mensaje);
    }

    void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Deportes UNAL", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel encabezado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Estilo.AZUL_OSCURO);
        panel.setBorder(Estilo.margen(14, 20, 14, 20));

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        JLabel titulo = new JLabel("Deportes UNAL");
        titulo.setFont(Estilo.TITULO);
        titulo.setForeground(Color.WHITE);
        JLabel subtitulo = new JLabel("Comunidades deportivas y conexiones entre estudiantes · Universidad Nacional "
                + "de Colombia");
        subtitulo.setFont(Estilo.NORMAL);
        subtitulo.setForeground(new Color(0xC9, 0xD6, 0xE6));
        textos.add(titulo);
        textos.add(subtitulo);
        panel.add(textos, BorderLayout.WEST);

        JPanel totales = new JPanel(new FlowLayout(FlowLayout.RIGHT, 22, 0));
        totales.setOpaque(false);
        totales.add(indicador(totalEstudiantes, "estudiantes"));
        totales.add(indicador(totalDeportes, "deportes"));
        totales.add(indicador(totalComunidades, "comunidades"));
        totales.add(indicador(totalAristas, "relaciones"));
        panel.add(totales, BorderLayout.EAST);
        return panel;
    }

    private JPanel indicador(JLabel valor, String nombre) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setOpaque(false);
        valor.setFont(new Font("SansSerif", Font.BOLD, 20));
        valor.setForeground(Color.WHITE);
        valor.setHorizontalAlignment(JLabel.CENTER);
        JLabel etiqueta = new JLabel(nombre);
        etiqueta.setFont(Estilo.PEQUENA);
        etiqueta.setForeground(new Color(0xC9, 0xD6, 0xE6));
        etiqueta.setHorizontalAlignment(JLabel.CENTER);
        panel.add(valor);
        panel.add(etiqueta);
        return panel;
    }

    private JPanel barraDeAcciones() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.setOpaque(false);
        barra.setBorder(Estilo.margen(0, 0, 8, 0));
        javax.swing.JButton ejemplo = Estilo.boton("Datos de ejemplo", true);
        javax.swing.JButton archivo = Estilo.boton("Cargar archivo…", false);
        javax.swing.JButton generar = Estilo.boton("Generar datos al azar…", false);
        javax.swing.JButton limpiar = Estilo.boton("Empezar de cero", false);
        ejemplo.addActionListener(e -> cargarEjemplo());
        archivo.addActionListener(e -> elegirArchivo());
        generar.addActionListener(e -> pedirDatosAlAzar());
        limpiar.addActionListener(e -> {
            sistema = new SistemaDeportesFinal();
            datosCambiaron();
            mostrarEstado("Sistema vacío.");
        });
        barra.add(ejemplo);
        barra.add(archivo);
        barra.add(generar);
        barra.add(limpiar);
        return barra;
    }

    private void cargarEjemplo() {
        File ejemplo = new File("datos/estudiantes.txt");
        if (!ejemplo.exists()) {
            mostrarError("No se encontró datos/estudiantes.txt. Abra el programa desde la carpeta del proyecto.");
            return;
        }
        cargar(ejemplo);
    }

    private void elegirArchivo() {
        JFileChooser selector = new JFileChooser(new File("datos").exists() ? new File("datos") : new File("."));
        selector.setDialogTitle("Archivo de estudiantes (id;nombre;practica;intereses)");
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            cargar(selector.getSelectedFile());
        }
    }

    // los datos se cargan en un sistema nuevo para que el archivo quede tal cual, sin mezclar con lo anterior
    public void cargar(File archivo) {
        SistemaDeportesFinal nuevo = new SistemaDeportesFinal();
        try {
            long inicio = System.nanoTime();
            String resumen = CargaDatos.cargarArchivo(nuevo, archivo.getPath());
            long fin = System.nanoTime();
            sistema = nuevo;
            datosCambiaron();
            mostrarEstado(archivo.getName() + ": " + resumen + " en " + Estilo.tiempo(fin - inicio) + ".");
        } catch (java.io.IOException e) {
            mostrarError("No se pudo leer el archivo: " + e.getMessage());
        }
    }

    private void pedirDatosAlAzar() {
        JSpinner cantidad = new JSpinner(new SpinnerNumberModel(2000, 10, 200_000, 1000));
        JSpinner deportes = new JSpinner(new SpinnerNumberModel(30, 5, 1000, 5));
        JSpinner semilla = new JSpinner(new SpinnerNumberModel(2026, 0, Integer.MAX_VALUE, 1));
        JPanel formulario = new JPanel(new GridLayout(3, 2, 8, 8));
        formulario.add(new JLabel("Estudiantes"));
        formulario.add(cantidad);
        formulario.add(new JLabel("Deportes"));
        formulario.add(deportes);
        formulario.add(new JLabel("Semilla"));
        formulario.add(semilla);
        int respuesta = JOptionPane.showConfirmDialog(this, formulario, "Generar datos al azar",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) {
            return;
        }
        int n = (Integer) cantidad.getValue();
        int d = (Integer) deportes.getValue();
        long s = ((Integer) semilla.getValue()).longValue();
        mostrarEstado("Generando " + n + " estudiantes…");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        // con muchos estudiantes tarda unos segundos: se hace fuera del hilo de la interfaz para que no se congele
        new SwingWorker<Long, Void>() {
            private final SistemaDeportesFinal nuevo = new SistemaDeportesFinal();

            @Override
            protected Long doInBackground() {
                long inicio = System.nanoTime();
                CargaDatos.generar(nuevo, n, d, s);
                return System.nanoTime() - inicio;
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    long nanos = get();
                    sistema = nuevo;
                    datosCambiaron();
                    mostrarEstado(n + " estudiantes con " + d + " deportes generados y registrados en "
                            + Estilo.tiempo(nanos) + ".");
                } catch (Exception e) {
                    mostrarError("No se pudieron generar los datos: " + e.getMessage());
                }
            }
        }.execute();
    }

}
