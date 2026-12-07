package interfaz;

import deportes.Deporte;
import deportes.Estudiante;
import estructuras.DLL;

// Textos que se repiten en varias pantallas: listas de deportes, ficha de un estudiante, etc.
final class Textos {

    private Textos() {
    }

    static String practica(Estudiante e) {
        StringBuilder texto = new StringBuilder();
        for (Estudiante.Practica p : e.getPractica()) {
            agregar(texto, p.getDeporte().getNombreCurso());
        }
        return texto.length() == 0 ? "ninguno" : texto.toString();
    }

    static String intereses(Estudiante e) {
        return deportes(e.getIntereses());
    }

    static String deportes(DLL<Deporte> lista) {
        StringBuilder texto = new StringBuilder();
        for (Deporte d : lista) {
            agregar(texto, d.getNombreCurso());
        }
        return texto.length() == 0 ? "ninguno" : texto.toString();
    }

    static String nombres(DLL<Estudiante> lista, int maximo) {
        StringBuilder texto = new StringBuilder();
        int mostrados = 0;
        for (Estudiante e : lista) {
            if (mostrados == maximo) {
                texto.append(" y ").append(lista.size() - maximo).append(" más");
                break;
            }
            agregar(texto, e.getNombre());
            mostrados++;
        }
        return texto.toString();
    }

    // primer deporte que practican los dos; es el que los une en el camino de una conexión
    static Deporte deporteEnComun(Estudiante a, Estudiante b) {
        for (Estudiante.Practica pa : a.getPractica()) {
            for (Estudiante.Practica pb : b.getPractica()) {
                if (pa.getDeporte() == pb.getDeporte()) {
                    return pa.getDeporte();
                }
            }
        }
        return null;
    }

    static String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    static String[] separar(String texto) {
        return texto == null || texto.isBlank() ? new String[0] : texto.split(",");
    }

    static String cantidad(int n, String singular, String plural) {
        return n + " " + (n == 1 ? singular : plural);
    }

    private static void agregar(StringBuilder texto, String parte) {
        if (texto.length() > 0) {
            texto.append(", ");
        }
        texto.append(parte);
    }
}
