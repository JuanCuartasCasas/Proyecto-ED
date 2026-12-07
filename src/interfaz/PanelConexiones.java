package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import deportes.Deporte;
import deportes.Estudiante;
import deportes.SistemaDeportesFinal;
import estructuras.DLL;

// RF5 y RF6: si un estudiante está conectado con alguien que practica un deporte que le interesa, a través
// de quién y con cuántos intermediarios
class PanelConexiones extends JPanel implements Pantalla {
    private static final long serialVersionUID = 1L;

    private final VentanaPrincipal ventana;
    private final JTextField id = new JTextField(9);
    private final javax.swing.JLabel resultado = new javax.swing.JLabel();
    private final DibujoCamino dibujo = new DibujoCamino();
    private final JEditorPane explicacion = Estilo.textoConFormato();

    PanelConexiones(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(12, 12));
        setBackground(Estilo.GRIS_FONDO);
        setBorder(Estilo.margen(12, 0, 12, 0));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.setOpaque(false);
        JButton buscar = Estilo.boton("Buscar conexión", true);
        buscar.addActionListener(e -> buscar());
        id.addActionListener(e -> buscar());
        barra.add(Estilo.etiqueta("ID del estudiante"));
        barra.add(id);
        barra.add(buscar);
        barra.add(javax.swing.Box.createHorizontalStrut(12));
        barra.add(Estilo.etiqueta("Con los datos de ejemplo pruebe 1001, 1012 y 1004."));

        resultado.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 14));
        resultado.setForeground(Estilo.TEXTO);
        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);
        centro.add(resultado, BorderLayout.NORTH);
        centro.add(dibujo, BorderLayout.CENTER);

        JPanel arriba = new JPanel();
        arriba.setOpaque(false);
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
        arriba.add(Estilo.tarjeta("Buscar a quién acudir para aprender un deporte de interés", barra));

        add(arriba, BorderLayout.NORTH);
        add(Estilo.tarjeta("Resultado", centro), BorderLayout.CENTER);
        add(Estilo.tarjeta("Cómo se calcula", explicacion), BorderLayout.SOUTH);
        explicacion.setText(html("<b>1. Conjuntos disjuntos.</b> Si ningún deporte de interés está en el mismo "
                + "conjunto que el estudiante, nadie de su comunidad lo practica y se responde que no hay "
                + "conexión sin recorrer el grafo. "
                + "<b>2. Recorrido por anchura.</b> Si la conexión existe, se recorre el grafo bipartito por "
                + "niveles desde el estudiante; el primer deporte de interés que aparece da el camino con menos "
                + "intermediarios."));
    }

    private void buscar() {
        int numero;
        try {
            numero = Integer.parseInt(id.getText().trim());
        } catch (NumberFormatException e) {
            ventana.mostrarError("Escriba un ID numérico.");
            return;
        }
        SistemaDeportesFinal sistema = ventana.sistema();
        Estudiante origen = sistema.buscarEstudiante(numero);
        if (origen == null) {
            ventana.mostrarError("No existe un estudiante con el ID " + numero + ".");
            return;
        }
        long inicio = System.nanoTime();
        DLL<Estudiante> camino = sistema.buscarConexion(numero);
        long fin = System.nanoTime();
        String nombre = Textos.escapar(origen.getNombre());
        if (origen.getIntereses().isEmpty()) {
            resultado.setText(html("<b>" + nombre + "</b> no tiene deportes de interés registrados."));
            dibujo.limpiar();
            ventana.mostrarEstado("Sin deportes de interés: " + Estilo.tiempo(fin - inicio) + ".");
            return;
        }
        if (camino.isEmpty()) {
            resultado.setText(html("<span style='color:#B03A2E'><b>No existe conexión.</b></span> Ningún "
                    + "estudiante conectado con <b>" + nombre + "</b> practica "
                    + Textos.escapar(Textos.intereses(origen)) + "."));
            dibujo.limpiar();
            ventana.mostrarEstado("RF6 respondido con los conjuntos disjuntos, sin recorrer el grafo, en "
                    + Estilo.tiempo(fin - inicio) + ".");
            return;
        }
        Estudiante[] arreglo = new Estudiante[camino.size()];
        int i = 0;
        for (Estudiante e : camino) {
            arreglo[i++] = e;
        }
        Estudiante contacto = arreglo[arreglo.length - 1];
        Deporte interes = sistema.deporteDeInteresDe(numero, contacto);
        int intermediarios = arreglo.length - 2;
        String tipo = intermediarios == 0 ? "Conexión directa"
                : "Conexión indirecta, con " + Textos.cantidad(intermediarios, "intermediario", "intermediarios");
        resultado.setText(html("<span style='color:#3C8D5A'><b>" + tipo + ".</b></span> <b>" + nombre
                + "</b> puede contactar a <b>" + Textos.escapar(contacto.getNombre()) + "</b> (ID "
                + contacto.getId() + "), que practica <b>" + Textos.escapar(interes.getNombreCurso())
                + "</b>."));
        dibujo.mostrar(arreglo, interes);
        ventana.mostrarEstado("RF5: conjuntos disjuntos y recorrido por anchura en el grafo en "
                + Estilo.tiempo(fin - inicio) + ".");
    }

    private static String html(String cuerpo) {
        return Estilo.html(cuerpo);
    }

    @Override
    public void actualizar() {
        resultado.setText(html("<span style='color:#5F6B76'>Escriba el ID de un estudiante y presione "
                + "Buscar conexión.</span>"));
        dibujo.limpiar();
    }
}
