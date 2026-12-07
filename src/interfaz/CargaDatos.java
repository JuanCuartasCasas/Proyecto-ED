package interfaz;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import analisis.GeneradorDatos;
import deportes.Sistema;

// Formas de llenar el sistema desde la interfaz: un archivo de texto o datos generados al azar
final class CargaDatos {

    private CargaDatos() {
    }

    // Lee un archivo en UTF-8 con una línea por estudiante: id;nombre;deportes que practica;deportes que le
    // interesan. Las líneas vacías o que empiezan con # se ignoran. Retorna un resumen para mostrar
    static String cargarArchivo(Sistema sistema, String ruta) throws IOException {
        int cargados = 0;
        int ignoradas = 0;
        int numeroLinea = 0;
        StringBuilder errores = new StringBuilder();
        try (BufferedReader lector = new BufferedReader(new FileReader(ruta, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                if (numeroLinea == 1 && linea.startsWith("﻿")) {
                    linea = linea.substring(1);
                }
                if (linea.isBlank() || linea.trim().startsWith("#")) {
                    continue;
                }
                String[] partes = linea.split(";", -1);
                try {
                    if (partes.length != 4) {
                        throw new IllegalArgumentException("se esperaban 4 campos separados por ;");
                    }
                    sistema.registrarEstudiante(Integer.parseInt(partes[0].trim()), partes[1],
                            partes[2].split(","), partes[3].split(","));
                    cargados++;
                } catch (NumberFormatException e) {
                    ignoradas++;
                    anotar(errores, numeroLinea, "el ID debe ser un número entero");
                } catch (IllegalArgumentException e) {
                    ignoradas++;
                    anotar(errores, numeroLinea, e.getMessage());
                }
            }
        }
        String resumen = cargados + (cargados == 1 ? " estudiante cargado" : " estudiantes cargados");
        if (ignoradas > 0) {
            resumen += ", " + ignoradas + (ignoradas == 1 ? " línea ignorada" : " líneas ignoradas") + errores;
        }
        return resumen;
    }

    private static void anotar(StringBuilder errores, int linea, String motivo) {
        if (errores.length() < 300) {
            errores.append(" · línea ").append(linea).append(": ").append(motivo);
        }
    }

    // n estudiantes al azar con el generador de las mediciones (cada uno practica de 1 a 3 deportes y le
    // interesan 1 o 2); con la misma semilla siempre salen los mismos datos
    static void generar(Sistema sistema, int n, int deportes, long semilla) {
        GeneradorDatos generador = new GeneradorDatos(semilla, deportes, 3, 2);
        GeneradorDatos.DatosPrueba datos = generador.generar(n, false);
        for (int i = 0; i < n; i++) {
            sistema.registrarEstudiante(datos.ids[i], nombrePara(datos.ids[i]), datos.practica[i], datos.intereses[i]);
        }
    }

    private static final String[] NOMBRES = { "Ana", "Luis", "Marta", "Carlos", "Sofía", "Andrés", "Valentina",
        "Julián", "Camila", "Mateo", "Laura", "Daniel", "Paula", "Sebastián", "Natalia", "Felipe", "Juliana",
        "Santiago", "Mariana", "Diego", "Isabella", "Tomás", "Gabriela", "Nicolás", "Daniela", "Samuel" };
    private static final String[] APELLIDOS = { "Torres", "Peña", "Díaz", "Rojas", "Gómez", "Castillo", "Ruiz",
        "Moreno", "Herrera", "Vargas", "Ortiz", "Suárez", "Jiménez", "León", "Cruz", "Ramírez", "Romero",
        "Castro", "Medina", "Rincón", "Pardo", "Salazar", "Cárdenas", "Silva", "Mejía", "Ospina", "Quintero" };

    // nombre fijo para cada ID, para que los datos generados se vean como personas y no como "Estudiante 17"
    private static String nombrePara(int id) {
        return NOMBRES[id % NOMBRES.length] + " " + APELLIDOS[(id * 7 + id / NOMBRES.length) % APELLIDOS.length];
    }
}
