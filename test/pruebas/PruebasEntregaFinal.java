package pruebas;

import java.util.Random;

import deportes.Comunidad;
import deportes.ConteoDeporte;
import deportes.Deporte;
import deportes.Estudiante;
import deportes.Sistema;
import deportes.SistemaDeportes;
import deportes.SistemaDeportesFinal;
import estructuras.ConjuntosDisjuntos;
import estructuras.DLL;
import estructuras.DLLNode;
import estructuras.Grafo;
import estructuras.Monticulo;
import estructuras.TablaHash;

// Pruebas de las estructuras de la entrega final (tabla hash, montículo, conjuntos disjuntos y grafo) y del
// sistema final. Cada estructura se compara con un modelo simple hecho con arreglos, y el sistema final se
// compara con el de la Entrega 2: con las mismas operaciones al azar, los dos deben dar los mismos resultados.
// java.util.Random solo se usa aquí para generar los datos. Uso: java -cp out pruebas.PruebasEntregaFinal
public class PruebasEntregaFinal {

    private static int pasaron = 0;
    private static int total = 0;

    public static void main(String[] args) {
        ejecutar("TablaHash", PruebasEntregaFinal::probarTablaHash);
        ejecutar("Monticulo", PruebasEntregaFinal::probarMonticulo);
        ejecutar("ConjuntosDisjuntos", PruebasEntregaFinal::probarConjuntos);
        ejecutar("Grafo", PruebasEntregaFinal::probarGrafo);
        ejecutar("SistemaDeportesFinal con los datos de ejemplo", PruebasEntregaFinal::probarEjemplo);
        ejecutar("SistemaDeportesFinal frente a la Entrega 2 (operaciones al azar)",
                PruebasEntregaFinal::probarEquivalencia);

        System.out.println();
        System.out.println(pasaron + " de " + total + " pruebas pasaron");
        if (pasaron != total) {
            System.exit(1);
        }
    }

    static void ejecutar(String nombre, Runnable casos) {
        System.out.println();
        System.out.println("== " + nombre + " ==");
        try {
            casos.run();
        } catch (RuntimeException e) {
            verificar("excepción inesperada: " + e, false);
        }
    }

    // ------------------------------------------------------------------ estructuras

    // clave cuyo hashCode es siempre el mismo: todas caen en la misma cubeta
    static class ClaveChocona {
        final int valor;

        ClaveChocona(int valor) {
            this.valor = valor;
        }

        @Override
        public int hashCode() {
            return 7;
        }

        @Override
        public boolean equals(Object otra) {
            return otra instanceof ClaveChocona && ((ClaveChocona) otra).valor == valor;
        }
    }

    static void probarTablaHash() {
        TablaHash<Integer, String> vacia = new TablaHash<>();
        verificar("tabla nueva vacía", vacia.isEmpty() && vacia.buscar(5) == null && vacia.eliminar(5) == null);
        verificar("un valor null lanza excepción", lanza(() -> vacia.insertar(1, null)));
        verificar("una clave null lanza excepción", lanza(() -> vacia.buscar(null)));

        TablaHash<Integer, Integer> tabla = new TablaHash<>();
        int[] modelo = new int[2000]; // 0 = no está; si no, valor + 1
        Random azar = new Random(11);
        boolean coincide = true;
        for (int paso = 0; paso < 50000; paso++) {
            int clave = azar.nextInt(2000);
            if (azar.nextInt(3) == 0) {
                Integer quitado = tabla.eliminar(clave);
                coincide &= (quitado == null) == (modelo[clave] == 0);
                modelo[clave] = 0;
            } else {
                int valor = azar.nextInt(1000);
                tabla.insertar(clave, valor);
                modelo[clave] = valor + 1;
            }
        }
        int enModelo = 0;
        for (int clave = 0; clave < 2000; clave++) {
            Integer valor = tabla.buscar(clave);
            coincide &= modelo[clave] == 0 ? valor == null : valor != null && valor == modelo[clave] - 1;
            if (modelo[clave] != 0) {
                enModelo++;
            }
        }
        verificar("50 000 inserciones, reemplazos y eliminaciones al azar coinciden con un arreglo",
                coincide && tabla.size() == enModelo && tabla.claves().size() == enModelo);

        TablaHash<Integer, Integer> grande = new TablaHash<>(4);
        for (int i = 0; i < 100000; i++) {
            grande.insertar(i, i);
        }
        int maxCubeta = 0;
        for (int i = 0; i < grande.capacidad(); i++) {
            maxCubeta = Math.max(maxCubeta, grande.longitudCubeta(i));
        }
        verificar("con 100 000 claves la tabla creció y la carga quedó por debajo de 0,75 (capacidad "
                + grande.capacidad() + ", cubeta más larga " + maxCubeta + ")",
                grande.size() == 100000 && grande.size() <= 0.75 * grande.capacidad() && grande.buscar(99999) == 99999);

        TablaHash<ClaveChocona, Integer> choques = new TablaHash<>();
        for (int i = 0; i < 300; i++) {
            choques.insertar(new ClaveChocona(i), i);
        }
        boolean bienConChoques = choques.size() == 300 && choques.buscar(new ClaveChocona(150)) == 150
                && choques.eliminar(new ClaveChocona(0)) == 0 && choques.buscar(new ClaveChocona(0)) == null
                && choques.buscar(new ClaveChocona(299)) == 299;
        verificar("300 claves con el mismo hashCode (todas en una cubeta) se buscan y eliminan bien", bienConChoques);
    }

    static void probarMonticulo() {
        Monticulo<Integer> vacio = new Monticulo<>(Integer::compare);
        verificar("montículo vacío: ver o extraer lanza excepción", lanza(vacio::verMaximo) && lanza(vacio::extraerMaximo));

        Random azar = new Random(5);
        DLL<Integer> valores = new DLL<>();
        int[] cuenta = new int[1000];
        for (int i = 0; i < 20000; i++) {
            int v = azar.nextInt(1000);
            valores.pushBack(v);
            cuenta[v]++;
        }
        Monticulo<Integer> construido = Monticulo.construir(valores, Integer::compare);
        boolean ordenado = construido.size() == 20000;
        for (int esperado = 999; esperado >= 0; esperado--) {
            for (int k = 0; k < cuenta[esperado]; k++) {
                ordenado &= construido.extraerMaximo() == esperado;
            }
        }
        verificar("construir con 20 000 valores y extraerlos todos los da de mayor a menor (heapsort)",
                ordenado && construido.isEmpty());

        Monticulo<Integer> mezcla = new Monticulo<>((a, b) -> Integer.compare(b, a)); // el menor sale primero
        int[] presentes = new int[500];
        boolean bien = true;
        for (int paso = 0; paso < 30000; paso++) {
            if (mezcla.isEmpty() || azar.nextInt(3) > 0) {
                int v = azar.nextInt(500);
                mezcla.insertar(v);
                presentes[v]++;
            } else {
                int menor = 0;
                while (presentes[menor] == 0) {
                    menor++;
                }
                bien &= mezcla.verMaximo() == menor && mezcla.extraerMaximo() == menor;
                presentes[menor]--;
            }
        }
        verificar("30 000 inserciones y extracciones mezcladas: siempre sale el de mayor prioridad", bien);
    }

    static void probarConjuntos() {
        ConjuntosDisjuntos conjuntos = new ConjuntosDisjuntos();
        conjuntos.asegurar(5);
        verificar("5 elementos nuevos son 5 conjuntos", conjuntos.cantidadConjuntos() == 5
                && !conjuntos.mismoConjunto(0, 1));
        verificar("unir 0 con 1 y 1 con 2 deja 0 y 2 juntos y 3 conjuntos",
                conjuntos.unir(0, 1) && conjuntos.unir(1, 2) && conjuntos.mismoConjunto(0, 2)
                        && conjuntos.cantidadConjuntos() == 3);
        verificar("unir dos que ya están juntos retorna false", !conjuntos.unir(2, 0));
        verificar("un elemento que no existe lanza excepción", lanza(() -> conjuntos.buscar(7)));
        conjuntos.reiniciar();
        verificar("reiniciar deja cada elemento solo otra vez", conjuntos.cantidadConjuntos() == 5
                && !conjuntos.mismoConjunto(0, 2));

        // modelo: cada elemento tiene una etiqueta y unir cambia todas las etiquetas de un grupo (lento pero obvio)
        int n = 2000;
        ConjuntosDisjuntos grande = new ConjuntosDisjuntos();
        grande.asegurar(n);
        int[] etiqueta = new int[n];
        for (int i = 0; i < n; i++) {
            etiqueta[i] = i;
        }
        Random azar = new Random(3);
        boolean coincide = true;
        int grupos = n;
        for (int paso = 0; paso < 3000; paso++) {
            int a = azar.nextInt(n), b = azar.nextInt(n);
            boolean unio = grande.unir(a, b);
            coincide &= unio == (etiqueta[a] != etiqueta[b]);
            if (etiqueta[a] != etiqueta[b]) {
                int vieja = etiqueta[b];
                for (int i = 0; i < n; i++) {
                    if (etiqueta[i] == vieja) {
                        etiqueta[i] = etiqueta[a];
                    }
                }
                grupos--;
            }
            int x = azar.nextInt(n), y = azar.nextInt(n);
            coincide &= grande.mismoConjunto(x, y) == (etiqueta[x] == etiqueta[y]);
        }
        verificar("3 000 uniones al azar sobre 2 000 elementos coinciden con el modelo de etiquetas",
                coincide && grande.cantidadConjuntos() == grupos);
    }

    static void probarGrafo() {
        Grafo g = new Grafo();
        int a = g.agregarVertice(), b = g.agregarVertice(), c = g.agregarVertice(), d = g.agregarVertice();
        g.agregarArista(a, b);
        g.agregarArista(b, c);
        g.agregarArista(c, d);
        g.agregarArista(a, c);
        verificar("4 vértices y 4 aristas, grado de c = 3", g.cantidadVertices() == 4 && g.cantidadAristas() == 4
                && g.grado(c) == 3 && g.existeArista(d, c));
        DLL<Integer> camino = g.caminoMasCorto(a, v -> v == d);
        verificar("camino más corto de a a d: a, c, d", camino.toString().equals("[" + a + ", " + c + ", " + d + "]"));
        g.eliminarVertice(c);
        verificar("al eliminar c se borran sus 3 aristas de las listas de los vecinos",
                g.cantidadAristas() == 1 && g.grado(a) == 1 && g.grado(d) == 0 && !g.esVertice(c));
        verificar("sin c, d ya no es alcanzable desde a", g.caminoMasCorto(a, v -> v == d).isEmpty());
        int nuevo = g.agregarVertice();
        verificar("el número de un vértice eliminado se reutiliza", nuevo == c && g.grado(nuevo) == 0);
        verificar("una arista de un vértice a sí mismo lanza excepción", lanza(() -> g.agregarArista(a, a)));

        // grafos al azar: la distancia del recorrido se compara con la de una matriz de adyacencia
        Random azar = new Random(17);
        boolean bien = true;
        for (int prueba = 0; prueba < 200; prueba++) {
            int n = 30;
            Grafo grafo = new Grafo();
            boolean[][] matriz = new boolean[n][n];
            for (int i = 0; i < n; i++) {
                grafo.agregarVertice();
            }
            for (int k = 0; k < 35; k++) {
                int u = azar.nextInt(n), v = azar.nextInt(n);
                if (u != v && !matriz[u][v]) {
                    grafo.agregarArista(u, v);
                    matriz[u][v] = matriz[v][u] = true;
                }
            }
            int origen = azar.nextInt(n), destino = azar.nextInt(n);
            if (origen == destino) {
                continue;
            }
            DLL<Integer> resultado = grafo.caminoMasCorto(origen, v -> v == destino);
            int esperado = distancia(matriz, origen, destino);
            bien &= esperado < 0 ? resultado.isEmpty() : resultado.size() - 1 == esperado
                    && caminoValido(resultado, matriz, origen, destino);
        }
        verificar("en 200 grafos al azar el camino tiene la menor cantidad de aristas posible", bien);
    }

    static int distancia(boolean[][] matriz, int origen, int destino) {
        int n = matriz.length;
        int[] dist = new int[n];
        java.util.Arrays.fill(dist, -1);
        int[] cola = new int[n];
        int frente = 0, fin = 0;
        dist[origen] = 0;
        cola[fin++] = origen;
        while (frente < fin) {
            int u = cola[frente++];
            for (int v = 0; v < n; v++) {
                if (matriz[u][v] && dist[v] < 0) {
                    dist[v] = dist[u] + 1;
                    cola[fin++] = v;
                }
            }
        }
        return dist[destino];
    }

    static boolean caminoValido(DLL<Integer> camino, boolean[][] matriz, int origen, int destino) {
        if (camino.getHead().getData() != origen || camino.getTail().getData() != destino) {
            return false;
        }
        for (DLLNode<Integer> n = camino.getHead(); n.getNext() != null; n = n.getNext()) {
            if (!matriz[n.getData()][n.getNext().getData()]) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------ sistema

    static void cargarEjemplo(Sistema s) {
        s.registrarEstudiante(1001, "Ana Torres", new String[] { "Fútbol", "Atletismo" }, new String[] { "Natación" });
        s.registrarEstudiante(1002, "Luis Peña", new String[] { "Fútbol", "Rugby" }, new String[] { "Voleibol" });
        s.registrarEstudiante(1003, "Marta Díaz", new String[] { "Rugby", "Natación" }, new String[] {});
        s.registrarEstudiante(1004, "Carlos Rojas", new String[] { "Natación", "Baloncesto" },
                new String[] { "Taekwondo" });
        s.registrarEstudiante(1005, "Sofía Gómez", new String[] { "Baloncesto", "Voleibol" }, new String[] { "Rugby" });
        s.registrarEstudiante(1006, "Andrés Castillo", new String[] { "Voleibol" }, new String[] { "Fútbol" });
        s.registrarEstudiante(1008, "Julián Moreno", new String[] { "Taekwondo", "Judo" }, new String[] { "Natación" });
        s.registrarEstudiante(1010, "Mateo Vargas", new String[] { "Taekwondo" }, new String[] { "Rugby" });
        s.registrarEstudiante(1016, "Felipe Ramírez", new String[] {}, new String[] { "Baloncesto" });
    }

    static void probarEjemplo() {
        SistemaDeportesFinal s = new SistemaDeportesFinal();
        cargarEjemplo(s);
        verificar("buscar por ID en la tabla hash", s.buscarEstudiante(1003).getNombre().equals("Marta Díaz")
                && s.buscarEstudiante(9999) == null);
        verificar("ID repetido lanza excepción", lanza(() -> s.registrarEstudiante(1001, "Otra", null, null)));
        verificar("dos comunidades: 6 y 2 estudiantes", s.comunidades().size() == 2
                && s.comunidades().getHead().getData().getEstudiantes().size() == 6);
        verificar("Ana y Andrés están en la misma comunidad; Ana y Julián no",
                s.mismaComunidad(1001, 1006) && !s.mismaComunidad(1001, 1008));
        verificar("Ana llega a Marta (natación) a través de Luis",
                nombres(s.buscarConexion(1001)).equals("Ana Torres, Luis Peña, Marta Díaz"));
        verificar("Andrés llega a Luis (fútbol) con 3 intermediarios", s.buscarConexion(1006).size() == 5);
        verificar("Carlos no tiene conexión (taekwondo está en otra comunidad)", s.buscarConexion(1004).isEmpty());
        verificar("Felipe no tiene conexión (no practica nada)", s.buscarConexion(1016).isEmpty());
        DLL<ConteoDeporte> pedidos = s.deportesMasPedidos(2);
        verificar("los dos deportes más pedidos son Natación (2) y Rugby (2)",
                pedidos.toString().equals("[Natación (2), Rugby (2)]"));
        s.eliminarEstudiante(1002);
        verificar("al eliminar a Luis la comunidad se parte y Ana pierde la conexión",
                !s.mismaComunidad(1001, 1003) && s.buscarConexion(1001).isEmpty() && s.comunidades().size() == 2);
        boolean voleibolEnCero = false;
        for (ConteoDeporte c : s.deportesMasPedidos(20)) {
            voleibolEnCero |= c.getDeporte().getNombreCurso().equals("Voleibol") && c.getCantidad() == 0;
        }
        verificar("la demanda de voleibol baja a 0 al eliminar a Luis, que era el único interesado", voleibolEnCero);
        verificar("estudiantes ordenados por ID con el montículo", ids(s.estudiantesPorId())
                .equals("1001 1003 1004 1005 1006 1008 1010 1016"));
    }

    // Las mismas operaciones al azar sobre los dos sistemas; después de cada lote se comparan los resultados
    static void probarEquivalencia() {
        Random azar = new Random(2026);
        boolean buscar = true, comunidades = true, misma = true, conexion = true, ranking = true, orden = true,
                practicantes = true;
        int lotes = 0;
        for (int prueba = 0; prueba < 20; prueba++) {
            SistemaDeportes viejo = new SistemaDeportes();
            SistemaDeportesFinal nuevo = new SistemaDeportesFinal();
            boolean[] registrado = new boolean[400];
            for (int paso = 0; paso < 600; paso++) {
                int id = azar.nextInt(400);
                if (registrado[id] && azar.nextInt(4) == 0) {
                    viejo.eliminarEstudiante(id);
                    nuevo.eliminarEstudiante(id);
                    registrado[id] = false;
                } else if (!registrado[id]) {
                    String[] p = deportes(azar, azar.nextInt(3));
                    String[] i = deportes(azar, azar.nextInt(3));
                    viejo.registrarEstudiante(id, "E" + id, p, i);
                    nuevo.registrarEstudiante(id, "E" + id, p, i);
                    registrado[id] = true;
                }
                if (paso % 100 == 99) {
                    lotes++;
                    comunidades &= textoComunidades(viejo).equals(textoComunidades(nuevo));
                    ranking &= textoRanking(viejo).equals(textoRanking(nuevo));
                    orden &= ids(viejo.estudiantesPorId()).equals(ids(nuevo.estudiantesPorId()));
                    for (int k = 0; k < 40; k++) {
                        int a = azar.nextInt(400), b = azar.nextInt(400);
                        buscar &= (viejo.buscarEstudiante(a) == null) == (nuevo.buscarEstudiante(a) == null);
                        if (registrado[a] && registrado[b]) {
                            misma &= viejo.mismaComunidad(a, b) == nuevo.mismaComunidad(a, b);
                        }
                        if (registrado[a]) {
                            conexion &= viejo.buscarConexion(a).size() == nuevo.buscarConexion(a).size();
                        }
                    }
                    String deporte = "D" + azar.nextInt(25);
                    DLL<Estudiante> pv = viejo.practicantesDe(deporte), pn = nuevo.practicantesDe(deporte);
                    practicantes &= pv == null ? pn == null : pn != null && pv.size() == pn.size();
                }
            }
        }
        verificar("buscar por ID da lo mismo (" + lotes + " lotes de comparación)", buscar);
        verificar("las comunidades son las mismas, con los mismos miembros y en el mismo orden", comunidades);
        verificar("mismaComunidad con conjuntos disjuntos coincide con el recorrido", misma);
        verificar("la conexión tiene la misma cantidad de intermediarios (o no existe en los dos)", conexion);
        verificar("el ranking de deportes es el mismo", ranking);
        verificar("el listado por ID (heapsort) es el mismo que el inorden del AVL", orden);
        verificar("los practicantes de cada deporte coinciden", practicantes);
    }

    static String[] deportes(Random azar, int cuantos) {
        String[] lista = new String[cuantos];
        for (int i = 0; i < cuantos; i++) {
            lista[i] = "D" + azar.nextInt(25);
        }
        return lista;
    }

    static String textoComunidades(Sistema s) {
        StringBuilder texto = new StringBuilder();
        for (Comunidad c : s.comunidades()) {
            texto.append(ids(c.getEstudiantes().valoresEnOrden())).append(" | ");
        }
        return texto.toString();
    }

    static String textoRanking(Sistema s) {
        StringBuilder texto = new StringBuilder();
        for (Deporte d : s.deportesPorPracticantes()) {
            texto.append(d.getNombreCurso()).append(':').append(d.getCantidadPracticantes()).append(' ');
        }
        return texto.toString();
    }

    static String ids(DLL<Estudiante> estudiantes) {
        StringBuilder texto = new StringBuilder();
        for (DLLNode<Estudiante> n = estudiantes.getHead(); n != null; n = n.getNext()) {
            texto.append(n.getData().getId());
            if (n.getNext() != null) {
                texto.append(' ');
            }
        }
        return texto.toString();
    }

    static String nombres(DLL<Estudiante> estudiantes) {
        StringBuilder texto = new StringBuilder();
        for (DLLNode<Estudiante> n = estudiantes.getHead(); n != null; n = n.getNext()) {
            texto.append(n.getData().getNombre());
            if (n.getNext() != null) {
                texto.append(", ");
            }
        }
        return texto.toString();
    }

    static boolean lanza(Runnable accion) {
        try {
            accion.run();
            return false;
        } catch (IllegalArgumentException | IllegalStateException e) {
            return true;
        }
    }

    static void verificar(String caso, boolean condicion) {
        total++;
        if (condicion) {
            pasaron++;
            System.out.println("  PASÓ   " + caso);
        } else {
            System.out.println("  FALLÓ  " + caso);
        }
    }
}
