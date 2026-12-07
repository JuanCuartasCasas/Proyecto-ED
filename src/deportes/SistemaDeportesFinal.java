package deportes;

import estructuras.ArbolAVL;
import estructuras.ConjuntosDisjuntos;
import estructuras.DLL;
import estructuras.DLLNode;
import estructuras.Grafo;
import estructuras.Monticulo;
import estructuras.TablaHash;

// Sistema de la entrega final. Resuelve los mismos requisitos que SistemaDeportes (Entrega 2) con las
// estructuras del segundo corte:
// - tabla hash de estudiantes por ID y de deportes por nombre: buscar en O(1) en promedio;
// - grafo bipartito explícito (vértices para estudiantes y deportes, una arista por cada deporte que practica
//   un estudiante): la conexión es un recorrido por anchura sobre él;
// - conjuntos disjuntos sobre los vértices del grafo: cada comunidad es un conjunto, así que saber si dos
//   estudiantes están en la misma comunidad, o si existe conexión con un deporte, cuesta casi O(1);
// - montículo: los deportes más pedidos (por intereses) y el listado de estudiantes ordenado por ID;
// - árbol AVL: el ranking de deportes por practicantes, que cambia con cada registro y eliminación, y los
//   miembros de cada comunidad ordenados por ID.
// Notación: n estudiantes, d deportes, p e i los deportes que practica y que le interesan a un estudiante,
// m las parejas (estudiante, deporte que practica) y α(n) la inversa de Ackermann (menos de 5, casi constante).
public class SistemaDeportesFinal implements Sistema {

    private static final int SIN_LIMITE_DE_CUPOS = Integer.MAX_VALUE;

    private final TablaHash<Integer, Estudiante> estudiantes = new TablaHash<>();
    private final TablaHash<String, Deporte> deportes = new TablaHash<>();
    private final ArbolAVL<ClaveRanking, Deporte> ranking = new ArbolAVL<>();
    private final Grafo grafo = new Grafo();
    private final ConjuntosDisjuntos grupos = new ConjuntosDisjuntos();

    // Los conjuntos disjuntos no se pueden separar. Al eliminar un estudiante, una comunidad se puede partir en
    // dos, así que se marcan como desactualizados y se reconstruyen desde el grafo la próxima vez que se
    // necesiten, en O((n + m) α(n)). Mientras no haya eliminaciones, cada registro solo hace uniones
    private boolean gruposDesactualizados = false;

    // qué estudiante o deporte hay en cada vértice, y cuántos estudiantes tienen cada deporte como interés
    private Estudiante[] estudianteEn = new Estudiante[16];
    private Deporte[] deporteEn = new Deporte[16];
    private int[] demanda = new int[16];

    // marca de los deportes de interés de la búsqueda de conexión actual (ver buscarConexion)
    private int[] marcaInteres = new int[16];
    private int numeroBusqueda = 0;

    // RF1. Registrar: la tabla hash rechaza ID repetidos y encuentra o crea cada deporte; por cada deporte que
    // practica se agrega una arista al grafo, se unen los conjuntos del estudiante y del deporte, se agrega a
    // la lista de practicantes del deporte y se actualiza el ranking. Los intereses suman a la demanda
    @Override
    public Estudiante registrarEstudiante(int id, String nombre, String[] practica, String[] intereses) {
        // O(p log d + (p + i)²) en promedio; p e i son pocos, así que en la práctica es O(log d)
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del estudiante no puede estar vacío");
        }
        if (estudiantes.contiene(id)) {
            throw new IllegalArgumentException("Ya existe un estudiante con el ID " + id);
        }
        Estudiante estudiante = new Estudiante(nombre, id, 0, 0, "", "", "");
        estudiante.vertice = nuevoVertice();
        estudianteEn[estudiante.vertice] = estudiante;
        if (practica != null) {
            for (String nombreDeporte : practica) {
                if (nombreDeporte == null || nombreDeporte.isBlank()) {
                    continue;
                }
                Deporte deporte = obtenerOCrearDeporte(nombreDeporte);
                if (contienePractica(estudiante, deporte)) {
                    continue;
                }
                int cantidadAnterior = deporte.getCantidadPracticantes();
                DLLNode<Estudiante> nodo = deporte.getListaInscritos().pushBack(estudiante);
                estudiante.getPractica().pushBack(new Estudiante.Practica(deporte, nodo));
                actualizarRanking(deporte, cantidadAnterior);
                grafo.agregarArista(estudiante.vertice, deporte.vertice);
                if (!gruposDesactualizados) {
                    grupos.unir(estudiante.vertice, deporte.vertice);
                }
            }
        }
        if (intereses != null) {
            for (String nombreDeporte : intereses) {
                if (nombreDeporte == null || nombreDeporte.isBlank()) {
                    continue;
                }
                Deporte deporte = obtenerOCrearDeporte(nombreDeporte);
                if (!contienePractica(estudiante, deporte) && !contieneInteres(estudiante, deporte)) {
                    estudiante.getIntereses().pushBack(deporte);
                    demanda[deporte.vertice]++;
                }
            }
        }
        estudiantes.insertar(id, estudiante);
        return estudiante;
    }

    // RF2. Búsqueda en la tabla hash
    @Override
    public Estudiante buscarEstudiante(int id) { // O(1) en promedio
        return estudiantes.buscar(id);
    }

    // RF3. Eliminar: se quita de la tabla hash, de la lista de cada deporte (en O(1) con el nodo guardado) y
    // del grafo junto con sus aristas; se actualizan el ranking y la demanda, y los conjuntos quedan pendientes
    // de reconstruir
    @Override
    public boolean eliminarEstudiante(int id) { // O(p log d + i) en promedio
        Estudiante estudiante = estudiantes.eliminar(id);
        if (estudiante == null) {
            return false;
        }
        for (Estudiante.Practica practica : estudiante.getPractica()) {
            Deporte deporte = practica.getDeporte();
            int cantidadAnterior = deporte.getCantidadPracticantes();
            deporte.getListaInscritos().deleteNode(practica.getNodo());
            actualizarRanking(deporte, cantidadAnterior);
        }
        for (Deporte deporte : estudiante.getIntereses()) {
            demanda[deporte.vertice]--;
        }
        grafo.eliminarVertice(estudiante.vertice);
        estudianteEn[estudiante.vertice] = null;
        estudiante.vertice = -1;
        gruposDesactualizados = true;
        return true;
    }

    // RF4. Cada conjunto con dos o más estudiantes es una comunidad. Se agrupa a los estudiantes por el
    // representante de su conjunto; luego los grupos se ordenan por su menor ID con un AVL, para que salgan en
    // el mismo orden que en la Entrega 2, y los miembros de cada comunidad quedan en el AVL de la comunidad
    @Override
    public DLL<Comunidad> comunidades() { // O(n α(n) + n log n)
        actualizarGrupos();
        TablaHash<Integer, Grupo> porRepresentante = new TablaHash<>();
        for (Estudiante estudiante : estudiantes.valores()) {
            int representante = grupos.buscar(estudiante.vertice);
            Grupo grupo = porRepresentante.buscar(representante);
            if (grupo == null) {
                grupo = new Grupo();
                porRepresentante.insertar(representante, grupo);
            }
            grupo.miembros.pushBack(estudiante);
            grupo.menorId = Math.min(grupo.menorId, estudiante.getId());
        }
        ArbolAVL<Integer, Grupo> enOrden = new ArbolAVL<>();
        for (Grupo grupo : porRepresentante.valores()) {
            if (grupo.miembros.size() > 1) {
                enOrden.insertar(grupo.menorId, grupo);
            }
        }
        DLL<Comunidad> resultado = new DLL<>();
        int idComunidad = 1000;
        for (Grupo grupo : enOrden.valoresEnOrden()) {
            Comunidad comunidad = new Comunidad(idComunidad++);
            for (Estudiante estudiante : grupo.miembros) {
                comunidad.getEstudiantes().insertar(estudiante.getId(), estudiante);
            }
            resultado.pushBack(comunidad);
        }
        return resultado;
    }

    // estudiantes de un mismo conjunto mientras se arman las comunidades
    private static class Grupo {
        final DLL<Estudiante> miembros = new DLL<>();
        int menorId = Integer.MAX_VALUE;
    }

    // si dos estudiantes están en la misma comunidad: comparar los representantes de sus conjuntos
    @Override
    public boolean mismaComunidad(int idA, int idB) { // O(α(n)), más la reconstrucción si hubo eliminaciones
        Estudiante a = buscarObligatorio(idA);
        Estudiante b = buscarObligatorio(idB);
        actualizarGrupos();
        return grupos.mismoConjunto(a.vertice, b.vertice);
    }

    // cuántas comunidades hay, contando también a los estudiantes que no comparten deportes con nadie
    public int cantidadGrupos() { // O(n α(n))
        actualizarGrupos();
        TablaHash<Integer, Integer> representantes = new TablaHash<>();
        for (Estudiante estudiante : estudiantes.valores()) {
            representantes.insertar(grupos.buscar(estudiante.vertice), 1);
        }
        return representantes.size();
    }

    // RF5 y RF6. Primero los conjuntos disjuntos dicen si la conexión existe: existe si algún deporte de
    // interés está en el mismo conjunto que el estudiante (alguien de su comunidad lo practica). Si no existe,
    // se responde en O(i α(n)) sin recorrer nada. Si existe, un recorrido por anchura en el grafo busca el
    // estudiante más cercano que practique un deporte de interés. La condición se revisa en los vértices de
    // estudiantes al descubrirlos: así el recorrido se detiene en el primer contacto, sin tener que encolar a
    // todos los practicantes de un deporte popular antes de llegar al vértice del deporte de interés
    @Override
    public DLL<Estudiante> buscarConexion(int id) { // O(i α(n)) si no existe; O(i + n + m) si existe
        Estudiante origen = buscarObligatorio(id);
        DLL<Estudiante> camino = new DLL<>();
        if (origen.getIntereses().isEmpty()) {
            return camino;
        }
        actualizarGrupos();
        numeroBusqueda++;
        boolean alcanzable = false;
        for (Deporte interes : origen.getIntereses()) {
            marcaInteres[interes.vertice] = numeroBusqueda;
            alcanzable = alcanzable || grupos.mismoConjunto(origen.vertice, interes.vertice);
        }
        if (!alcanzable) {
            return camino;
        }
        int busqueda = numeroBusqueda;
        DLL<Integer> vertices = grafo.caminoMasCorto(origen.vertice, v -> practicaInteresMarcado(v, busqueda));
        // el camino alterna estudiante, deporte, estudiante...; termina en el contacto
        for (DLLNode<Integer> n = vertices.getHead(); n != null; n = n.getNext()) {
            Estudiante estudiante = estudianteEn[n.getData()];
            if (estudiante != null) {
                camino.pushBack(estudiante);
            }
        }
        return camino;
    }

    // si en el vértice v hay un estudiante que practica alguno de los deportes marcados en esta búsqueda
    private boolean practicaInteresMarcado(int v, int busqueda) { // O(p)
        Estudiante estudiante = estudianteEn[v];
        if (estudiante == null) {
            return false;
        }
        for (Estudiante.Practica practica : estudiante.getPractica()) {
            if (marcaInteres[practica.getDeporte().vertice] == busqueda) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Deporte deporteDeInteresDe(int idOrigen, Estudiante contacto) { // O(i · p)
        Estudiante origen = buscarObligatorio(idOrigen);
        for (Deporte interes : origen.getIntereses()) {
            if (contienePractica(contacto, interes)) {
                return interes;
            }
        }
        return null;
    }

    // RF7. Recorrido inorden del AVL del ranking
    @Override
    public DLL<Deporte> deportesPorPracticantes() { // O(d)
        return ranking.valoresEnOrden();
    }

    // Los k deportes que más estudiantes tienen como interés. Se arma un montículo con los d deportes de una
    // vez (heapify) y se sacan los k primeros. Ordenar todos costaría O(d log d)
    public DLL<ConteoDeporte> deportesMasPedidos(int k) { // O(d + k log d)
        Monticulo<ConteoDeporte> monticulo = monticuloDeDemanda();
        DLL<ConteoDeporte> resultado = new DLL<>();
        while (resultado.size() < k && !monticulo.isEmpty()) {
            resultado.pushBack(monticulo.extraerMaximo());
        }
        return resultado;
    }

    // montículo con todos los deportes y su demanda (también lo usa la interfaz para dibujarlo)
    public Monticulo<ConteoDeporte> monticuloDeDemanda() { // O(d)
        DLL<ConteoDeporte> conteos = new DLL<>();
        for (Deporte deporte : deportes.valores()) {
            conteos.pushBack(new ConteoDeporte(deporte, demanda[deporte.vertice]));
        }
        return Monticulo.construir(conteos, ConteoDeporte::compararPrioridad);
    }

    public int demandaDe(Deporte deporte) { // O(1)
        return deporte.vertice >= 0 ? demanda[deporte.vertice] : 0;
    }

    @Override
    public DLL<Estudiante> practicantesDe(String nombreDeporte) { // O(k) en promedio, con k los practicantes
        if (nombreDeporte == null || nombreDeporte.isBlank()) {
            return null;
        }
        Deporte deporte = deportes.buscar(NormalizadorNombre.normalizar(nombreDeporte));
        if (deporte == null) {
            return null;
        }
        DLL<Estudiante> copia = new DLL<>();
        for (Estudiante estudiante : deporte.getListaInscritos()) {
            copia.pushBack(estudiante);
        }
        return copia;
    }

    // La tabla hash no guarda orden, así que para listar por ID se ordena con el montículo (heapsort): se
    // construye en O(n) con el menor ID en la raíz y se extraen los n estudiantes
    @Override
    public DLL<Estudiante> estudiantesPorId() { // O(n log n)
        Monticulo<Estudiante> monticulo = Monticulo.construir(estudiantes.valores(),
                (a, b) -> Integer.compare(b.getId(), a.getId()));
        DLL<Estudiante> ordenados = new DLL<>();
        while (!monticulo.isEmpty()) {
            ordenados.pushBack(monticulo.extraerMaximo());
        }
        return ordenados;
    }

    @Override
    public int cantidadEstudiantes() { // O(1)
        return estudiantes.size();
    }

    @Override
    public int cantidadDeportes() { // O(1)
        return deportes.size();
    }

    public int cantidadVertices() { // O(1)
        return grafo.cantidadVertices();
    }

    public int cantidadAristas() { // O(1)
        return grafo.cantidadAristas();
    }

    // datos de la tabla hash de estudiantes, para dibujar qué tan llenas están las cubetas
    public int capacidadTablaEstudiantes() { // O(1)
        return estudiantes.capacidad();
    }

    public int longitudCubetaEstudiantes(int i) { // O(longitud de la cubeta)
        return estudiantes.longitudCubeta(i);
    }

    // forma del AVL del ranking, para dibujarlo
    public void dibujarRanking(ArbolAVL.VisitaDibujo<ClaveRanking> visita) { // O(d)
        ranking.recorrerParaDibujar(visita);
    }

    public int alturaRanking() { // O(1)
        return ranking.altura();
    }

    // Si hubo eliminaciones, se reinician los conjuntos y se vuelve a unir cada estudiante con sus deportes
    private void actualizarGrupos() { // O(1) si están al día; O((n + m) α(n)) si toca reconstruir
        if (!gruposDesactualizados) {
            return;
        }
        grupos.reiniciar();
        for (Estudiante estudiante : estudiantes.valores()) {
            for (Estudiante.Practica practica : estudiante.getPractica()) {
                grupos.unir(estudiante.vertice, practica.getDeporte().vertice);
            }
        }
        gruposDesactualizados = false;
    }

    // vértice nuevo en el grafo, con su elemento en los conjuntos y espacio en los arreglos por vértice
    private int nuevoVertice() { // O(1) amortizado
        int v = grafo.agregarVertice();
        grupos.asegurar(grafo.limiteVertices());
        if (v >= estudianteEn.length) {
            int nueva = Math.max(estudianteEn.length * 2, v + 1);
            Estudiante[] e = new Estudiante[nueva];
            System.arraycopy(estudianteEn, 0, e, 0, estudianteEn.length);
            estudianteEn = e;
            Deporte[] d = new Deporte[nueva];
            System.arraycopy(deporteEn, 0, d, 0, deporteEn.length);
            deporteEn = d;
            int[] dem = new int[nueva];
            System.arraycopy(demanda, 0, dem, 0, demanda.length);
            demanda = dem;
            int[] marca = new int[nueva];
            System.arraycopy(marcaInteres, 0, marca, 0, marcaInteres.length);
            marcaInteres = marca;
        }
        return v;
    }

    // Los deportes que llegan desde el registro se crean como recreativos y sin límite de cupos, como en la
    // Entrega 2. Cada deporte nuevo es un vértice del grafo y entra al ranking con 0 practicantes
    private Deporte obtenerOCrearDeporte(String nombre) { // O(log d) en promedio
        String clave = NormalizadorNombre.normalizar(nombre);
        Deporte deporte = deportes.buscar(clave);
        if (deporte != null) {
            return deporte;
        }
        deporte = new Recreativo(deportes.size() + 1, nombre.trim(), "", SIN_LIMITE_DE_CUPOS, "", 0.0, true);
        deporte.vertice = nuevoVertice();
        deporteEn[deporte.vertice] = deporte;
        deportes.insertar(clave, deporte);
        ranking.insertar(new ClaveRanking(0, deporte.getNombreCurso()), deporte);
        return deporte;
    }

    private void actualizarRanking(Deporte deporte, int cantidadAnterior) { // O(log d)
        ranking.eliminar(new ClaveRanking(cantidadAnterior, deporte.getNombreCurso()));
        ranking.insertar(new ClaveRanking(deporte.getCantidadPracticantes(), deporte.getNombreCurso()), deporte);
    }

    private static boolean contienePractica(Estudiante estudiante, Deporte deporte) { // O(p)
        for (Estudiante.Practica practica : estudiante.getPractica()) {
            if (practica.getDeporte() == deporte) {
                return true;
            }
        }
        return false;
    }

    private static boolean contieneInteres(Estudiante estudiante, Deporte deporte) { // O(i)
        for (Deporte interes : estudiante.getIntereses()) {
            if (interes == deporte) {
                return true;
            }
        }
        return false;
    }

    private Estudiante buscarObligatorio(int id) { // O(1) en promedio
        Estudiante estudiante = estudiantes.buscar(id);
        if (estudiante == null) {
            throw new IllegalArgumentException("No existe un estudiante con el ID " + id);
        }
        return estudiante;
    }
}
