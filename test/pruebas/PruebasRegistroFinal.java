package pruebas;

import deportes.Deporte;
import deportes.Estudiante;
import deportes.SistemaDeportesFinal;
import estructuras.DLL;

// Pruebas del registro (RF1), la consulta (RF2) y la eliminación (RF3) en el sistema final, que guarda a los
// estudiantes y a los deportes en tablas hash. Uso: java -cp out pruebas.PruebasRegistroFinal
public class PruebasRegistroFinal {

    private static int pasaron = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("== Registro, consulta y eliminación en SistemaDeportesFinal ==");
        registroBasico();
        datosInvalidos();
        nombresDeDeportes();
        interesesRepetidos();
        sinDeportes();
        eliminarYVolverARegistrar();

        System.out.println();
        System.out.println(pasaron + " de " + total + " pruebas pasaron");
        if (pasaron != total) {
            System.exit(1);
        }
    }

    static void registroBasico() {
        SistemaDeportesFinal s = new SistemaDeportesFinal();
        Estudiante ana = s.registrarEstudiante(1001, "  Ana Torres ", new String[] {"Fútbol", "Atletismo"},
                new String[] {"Natación"});
        verificar("registrar devuelve al estudiante con el nombre sin espacios de más",
                ana != null && ana.getNombre().equals("Ana Torres"));
        verificar("buscar por ID encuentra al mismo estudiante", s.buscarEstudiante(1001) == ana);
        verificar("hay 1 estudiante y 3 deportes (también se registra el deporte de interés)",
                s.cantidadEstudiantes() == 1 && s.cantidadDeportes() == 3);
        verificar("buscar un ID que no existe devuelve null", s.buscarEstudiante(9999) == null);
    }

    static void datosInvalidos() {
        SistemaDeportesFinal s = new SistemaDeportesFinal();
        s.registrarEstudiante(1001, "Ana Torres", new String[] {"Fútbol"}, new String[0]);
        verificar("un ID repetido se rechaza", lanza(() -> s.registrarEstudiante(1001, "Otra persona",
                new String[] {"Rugby"}, new String[0])));
        verificar("después del rechazo sigue habiendo 1 estudiante y el nombre no cambió",
                s.cantidadEstudiantes() == 1 && s.buscarEstudiante(1001).getNombre().equals("Ana Torres"));
        verificar("un nombre vacío se rechaza", lanza(() -> s.registrarEstudiante(1002, "   ",
                new String[] {"Rugby"}, new String[0])));
        verificar("el rechazo por nombre vacío no deja deportes a medio crear", s.cantidadDeportes() == 1);
    }

    static void nombresDeDeportes() {
        SistemaDeportesFinal s = new SistemaDeportesFinal();
        s.registrarEstudiante(1, "Ana Torres", new String[] {"Fútbol"}, new String[0]);
        s.registrarEstudiante(2, "Luis Peña", new String[] {"futbol"}, new String[0]);
        s.registrarEstudiante(3, "Marta Díaz", new String[] {"  FÚTBOL  "}, new String[0]);
        verificar("Fútbol, futbol y FÚTBOL son el mismo deporte en la tabla hash", s.cantidadDeportes() == 1);
        DLL<Estudiante> practicantes = s.practicantesDe("FUTBOL");
        verificar("el deporte tiene los 3 practicantes", practicantes != null && practicantes.size() == 3);
        Deporte futbol = s.deportesPorPracticantes().topFront();
        verificar("el deporte conserva el nombre con que se registró primero",
                futbol.getNombreCurso().equals("Fútbol"));
        verificar("un deporte que nadie registró devuelve null", s.practicantesDe("Esgrima") == null);
        verificar("un nombre vacío de deporte devuelve null", s.practicantesDe("  ") == null);
    }

    static void interesesRepetidos() {
        SistemaDeportesFinal s = new SistemaDeportesFinal();
        Estudiante e = s.registrarEstudiante(1, "Ana Torres", new String[] {"Rugby", "rugby"},
                new String[] {"RUGBY", "Natación", "natacion", ""});
        verificar("un deporte escrito dos veces se practica una sola vez", e.getPractica().size() == 1);
        verificar("un deporte que ya practica no queda como interés, y los repetidos tampoco",
                e.getIntereses().size() == 1 && e.getIntereses().topFront().getNombreCurso().equals("Natación"));
        verificar("los nombres vacíos se ignoran", s.cantidadDeportes() == 2);
    }

    static void sinDeportes() {
        SistemaDeportesFinal s = new SistemaDeportesFinal();
        Estudiante e = s.registrarEstudiante(1, "Felipe Ramírez", new String[0], null);
        verificar("se puede registrar a alguien sin deportes", e != null && e.getPractica().isEmpty()
                && e.getIntereses().isEmpty());
        verificar("quien no practica nada no forma comunidad", s.comunidades().isEmpty());
        verificar("sin intereses no hay conexión que buscar", s.buscarConexion(1).isEmpty());
    }

    static void eliminarYVolverARegistrar() {
        SistemaDeportesFinal s = new SistemaDeportesFinal();
        s.registrarEstudiante(1, "Ana Torres", new String[] {"Fútbol"}, new String[] {"Natación"});
        s.registrarEstudiante(2, "Luis Peña", new String[] {"Fútbol"}, new String[0]);
        verificar("eliminar a alguien que existe devuelve true", s.eliminarEstudiante(1));
        verificar("eliminar otra vez devuelve false", !s.eliminarEstudiante(1));
        verificar("eliminar un ID que nunca existió devuelve false", !s.eliminarEstudiante(77));
        verificar("ya no se encuentra y el deporte queda con 1 practicante",
                s.buscarEstudiante(1) == null && s.practicantesDe("Fútbol").size() == 1);
        Estudiante otra = s.registrarEstudiante(1, "Ana Torres", new String[] {"Natación"}, new String[0]);
        verificar("el ID eliminado se puede volver a usar", s.buscarEstudiante(1) == otra
                && s.cantidadEstudiantes() == 2);
        verificar("al volver con otros deportes ya no está en la comunidad de Luis", !s.mismaComunidad(1, 2));
    }

    static boolean lanza(Runnable accion) {
        try {
            accion.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    static void verificar(String descripcion, boolean ok) {
        total++;
        if (ok) {
            pasaron++;
        }
        System.out.println((ok ? "PASÓ  " : "FALLÓ ") + descripcion);
    }
}
