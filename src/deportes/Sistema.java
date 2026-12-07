package deportes;

import estructuras.DLL;

// Operaciones del sistema (RF1 a RF7 y algunas consultas para la interfaz). Hay dos implementaciones:
// SistemaDeportes, de la Entrega 2 (AVL de estudiantes y recorridos sobre las listas), y SistemaDeportesFinal,
// de la entrega final (tabla hash, grafo, conjuntos disjuntos y montículo). Tener las dos con la misma
// interfaz permite medirlas con los mismos datos y comparar.
public interface Sistema {

    // RF1. Lanza IllegalArgumentException si el ID ya existe o el nombre está vacío
    Estudiante registrarEstudiante(int id, String nombre, String[] practica, String[] intereses);

    // RF2. null si no existe
    Estudiante buscarEstudiante(int id);

    // RF3. false si no existe
    boolean eliminarEstudiante(int id);

    // RF4. Solo grupos de dos o más estudiantes, ordenados por el menor ID de cada uno
    DLL<Comunidad> comunidades();

    // si los dos estudiantes están en la misma comunidad (directa o indirectamente conectados)
    boolean mismaComunidad(int idA, int idB);

    // RF5 y RF6. Camino del estudiante al contacto con menos intermediarios, o lista vacía si no hay conexión
    DLL<Estudiante> buscarConexion(int id);

    // deporte de interés del estudiante que practica el contacto encontrado por buscarConexion
    Deporte deporteDeInteresDe(int idOrigen, Estudiante contacto);

    // RF7. Deportes de más a menos practicantes; con empate, por nombre
    DLL<Deporte> deportesPorPracticantes();

    // copia de los practicantes de un deporte, o null si no existe
    DLL<Estudiante> practicantesDe(String nombreDeporte);

    // todos los estudiantes ordenados por ID
    DLL<Estudiante> estudiantesPorId();

    int cantidadEstudiantes();

    int cantidadDeportes();
}
