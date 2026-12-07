package app;

import java.io.File;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import interfaz.VentanaPrincipal;

// Punto de entrada de la interfaz gráfica. Uso: java -cp out app.Aplicacion [archivo]
// Si no se pasa archivo, se cargan los datos de ejemplo de datos/estudiantes.txt cuando existen
public class Aplicacion {

    public static void main(String[] args) {
        System.setProperty("apple.awt.application.name", "Deportes UNAL");
        System.setProperty("awt.useSystemAAFontSettings", "on");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // si no se puede usar el aspecto del sistema operativo se queda el de Java
        }
        String ruta = args.length > 0 ? args[0] : "datos/estudiantes.txt";
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
            if (new File(ruta).exists()) {
                ventana.cargar(new File(ruta));
            }
        });
    }
}
