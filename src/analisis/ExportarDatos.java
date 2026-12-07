package analisis;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

// Guarda en un archivo de texto estudiantes generados al azar con GeneradorDatos, en el mismo formato que leen
// el menú y la interfaz (id;nombre;deportes que practica;deportes que le interesan). Así los datos de prueba
// quedan persistidos y se pueden volver a cargar. Con la misma semilla siempre sale el mismo archivo.
// Uso: java -cp out analisis.ExportarDatos <cantidad> <deportes> <semilla> <archivo>
// Ejemplo: java -cp out analisis.ExportarDatos 1000 30 2026 datos/estudiantes_1000.txt
public class ExportarDatos {

    private static final String[] NOMBRES = { "Ana", "Luis", "Marta", "Carlos", "Sofía", "Andrés", "Valentina",
        "Julián", "Camila", "Mateo", "Laura", "Daniel", "Paula", "Sebastián", "Natalia", "Felipe", "Juliana",
        "Santiago", "Mariana", "Diego", "Isabella", "Tomás", "Gabriela", "Nicolás", "Daniela", "Samuel" };
    private static final String[] APELLIDOS = { "Torres", "Peña", "Díaz", "Rojas", "Gómez", "Castillo", "Ruiz",
        "Moreno", "Herrera", "Vargas", "Ortiz", "Suárez", "Jiménez", "León", "Cruz", "Ramírez", "Romero",
        "Castro", "Medina", "Rincón", "Pardo", "Salazar", "Cárdenas", "Silva", "Mejía", "Ospina", "Quintero" };

    public static void main(String[] args) throws IOException {
        if (args.length != 4) {
            System.err.println("Uso: java -cp out analisis.ExportarDatos <cantidad> <deportes> <semilla> <archivo>");
            System.exit(1);
        }
        int n = Integer.parseInt(args[0]);
        int deportes = Integer.parseInt(args[1]);
        long semilla = Long.parseLong(args[2]);
        GeneradorDatos.DatosPrueba datos = new GeneradorDatos(semilla, deportes, 3, 2).generar(n, false);
        try (PrintWriter salida = new PrintWriter(new FileWriter(args[3], StandardCharsets.UTF_8))) {
            salida.println("# " + n + " estudiantes generados con GeneradorDatos (semilla " + semilla + ", "
                    + deportes + " deportes)");
            salida.println("# id;nombre;deportes que practica;deportes que le interesan");
            for (int i = 0; i < n; i++) {
                salida.println(datos.ids[i] + ";" + nombre(datos.ids[i]) + ";" + String.join(",", datos.practica[i])
                        + ";" + String.join(",", datos.intereses[i]));
            }
        }
        System.out.println(n + " estudiantes guardados en " + args[3]);
    }

    // un nombre fijo para cada ID, para que los datos se lean como personas y no como "Estudiante 17"
    static String nombre(int id) {
        return NOMBRES[id % NOMBRES.length] + " " + APELLIDOS[(id * 7 + id / NOMBRES.length) % APELLIDOS.length];
    }
}
