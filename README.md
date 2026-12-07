# Deportes UNAL: comunidades deportivas y conexiones entre estudiantes

Proyecto de clase de **Estructuras de Datos (2016699), 2026-2**  
Universidad Nacional de Colombia, Sede Bogotá, Facultad de Ingeniería

**Autores:** 
- Juan Diego Cuartas Casas 
- Laura Juliana Espinosa Muñoz
- Marco Antonio García Villamil
- Nicolás Hernández Cardona
- Santiago Neira Lamadrid
- Juan Pablo Sánchez Ibáñez.

---

## Descripción

La Universidad Nacional ofrece a sus estudiantes una gran variedad de deportes (convocatorias temporales, cursos intersemestrales, equipos representativos). El reto es que un estudiante encuentre a quién acudir para aprender un deporte que le interesa, aunque solo llegue a esa persona a través de compañeros con los que comparte otros deportes.

Este sistema agrupa a los estudiantes en **comunidades** según los deportes que practican y le indica a cada uno si está **conectado, directa o indirectamente**, con alguien que practica un deporte de su interés.

**Ejemplo:** si Ana y Luis juegan fútbol, y Luis y Marta juegan rugby, Ana está conectada con Marta a través de Luis. Si a Ana le interesa la natación y Marta la practica, Ana ya tiene a quién acudir.

## Datos de cada estudiante

- **ID:** identificador único.
- **Nombre.**
- **Deportes que practica.**
- **Deportes que le interesan.**
  
La clase `Estudiante` guarda además edad, teléfono, correo, facultad y carrera, y lleva una cola de solicitudes pendientes a deportes.

Dos estudiantes están conectados **directamente** si practican un mismo deporte, e **indirectamente** si hay una cadena de estudiantes que los une compartiendo deportes.

## Producto mínimo viable (MVP)

Aplicación de escritorio con interfaz gráfica (Java Swing, incluida en el JDK) y el menú de consola de la Entrega 2. Los estudiantes se registran desde la interfaz, se cargan desde un archivo de texto o se generan al azar para probar con muchos datos.

La interfaz tiene seis pestañas:

| Pestaña | Qué permite hacer |
|---------|-------------------|
| Estudiantes | Registrar, consultar y eliminar (RF1 a RF3); tabla de todos los estudiantes ordenados por ID y ficha de cada uno con su comunidad y su contacto |
| Comunidades | Lista de comunidades (RF4), dibujo del grafo de la comunidad elegida y la consulta "¿están en la misma comunidad?" |
| Conexiones | A quién acudir para aprender un deporte de interés (RF5 y RF6), con el camino dibujado y el deporte que une a cada pareja |
| Deportes | Ranking por practicantes (RF7), practicantes de cada deporte y los deportes más pedidos como interés |
| Estructuras | Dibujo del AVL del ranking, estado de la tabla hash, el montículo como árbol y como arreglo, y el resumen del grafo y los conjuntos disjuntos |
| Rendimiento | Mide cada operación en la versión de la Entrega 2 y en la final con los datos cargados y muestra la comparación |

| RF  | Requisito |
|-----|-----------|
| RF1 | Registrar un estudiante con su ID, su nombre, los deportes que practica y los que le interesan. |
| RF2 | Consultar los datos de un estudiante por su ID. |
| RF3 | Eliminar un estudiante. |
| RF4 | Agrupar en comunidades a los estudiantes que comparten al menos un deporte. |
| RF5 | Indicar si un estudiante está conectado, directa o indirectamente, con alguien que practica uno de sus deportes de interés, y a través de quién. |
| RF6 | Indicar cuándo esa conexión no existe. |
| RF7 | Contar los estudiantes de cada deporte y listar los deportes de más a menos practicantes. |

### Decisiones de diseño

- Una **comunidad** es un grupo de estudiantes unidos por cadenas de deportes compartidos; quien no comparte deportes con nadie no forma comunidad.
- Si hay varias conexiones posibles, se informa la de **menos intermediarios**.
- Un deporte que el estudiante ya practica no se cuenta entre sus intereses.
- Los nombres de los deportes se comparan **sin tildes ni mayúsculas**.
- Los deportes con la misma cantidad de practicantes se ordenan **alfabéticamente**.

## Diseño del sistema

Hay dos versiones del sistema y las dos implementan la interfaz `Sistema`, así que se pueden medir y probar con los mismos datos:

- **`SistemaDeportesFinal`** (entrega final, la que usa la interfaz gráfica): tabla hash, grafo bipartito explícito, conjuntos disjuntos, montículo y AVL.
- **`SistemaDeportes`** (Entrega 2): tres árboles AVL y las listas que unen estudiantes y deportes, que forman un grafo bipartito implícito recorrido por anchura con una cola. Se conserva para comparar.

`PruebasEntregaFinal` aplica las mismas operaciones al azar a las dos versiones y comprueba que den los mismos resultados.

Los deportes se clasifican en tres tipos mediante subclases de `Deporte` (intersemestral, representativo y recreativo). Los datos del curso (cupos, horario, entrenador) y los propios de cada tipo están en el código como base para entregas posteriores; los requisitos RF1 a RF7 no los usan.

### Estructuras de datos de la entrega final

En los costos, *n* es la cantidad de estudiantes, *d* la de deportes, *m* la de parejas (estudiante, deporte que practica), *i* los deportes de interés de un estudiante y α(n) la inversa de la función de Ackermann (menor que 5 para cualquier n práctico).

| Estructura | Uso | Requisitos | Costo |
|------------|-----|------------|-------|
| **Tabla hash de estudiantes** (clave: ID) | Registrar, consultar y eliminar por ID | RF1, RF2, RF3 | O(1) en promedio |
| **Tabla hash de deportes** (clave: nombre normalizado) | Encontrar o crear cada deporte al registrar | RF1 | O(1) en promedio |
| **Grafo bipartito** (listas de adyacencia) | Un vértice por estudiante y por deporte, una arista por cada deporte que practica un estudiante; la conexión es un recorrido por anchura sobre él | RF4, RF5 | Recorrido: O(n + d + m); eliminar un estudiante: O(grado) |
| **Conjuntos disjuntos** (unión por rango y compresión de caminos) | Cada conjunto es una comunidad; dicen al instante si dos estudiantes están en la misma comunidad o si la conexión no existe | RF4, RF5, RF6 | O(α(n)); tras una eliminación se reconstruyen una vez en O((n + m) α(n)) |
| **Montículo** (arreglo) | Deportes más pedidos como interés y listado de estudiantes por ID (heapsort) | RF7, listado | Construir: O(d); k más pedidos: O(d + k log d); listado: O(n log n) |
| **AVL del ranking** (clave: practicantes, nombre) | Deportes de más a menos practicantes; se actualiza con cada registro y eliminación | RF7 | Listar: O(d); actualizar: O(log d) |
| **AVL de cada comunidad** (clave: ID) | Miembros de cada comunidad ordenados por ID | RF4 | O(log n) por miembro |

**Por qué estas estructuras**

- **Tabla hash:** la consulta por ID es la operación más frecuente; la tabla la resuelve en O(1) en promedio, contra O(log n) del AVL. Usa encadenamiento y duplica su tamaño al pasar de 0,75 de carga, así que las listas de cada cubeta se mantienen cortas. A cambio pierde el orden, por eso el listado por ID se ordena con el montículo.
- **Grafo explícito:** separa la estructura del problema (quién practica qué) del recorrido. Cada arista guarda una referencia a su gemela en la lista del otro extremo, así que al eliminar a un estudiante sus aristas salen en O(1) cada una. El recorrido por anchura revisa a cada estudiante al descubrirlo y se detiene en el primer contacto, que es el de menos intermediarios.
- **Conjuntos disjuntos:** al registrar, el conjunto del estudiante se une con el de cada deporte que practica. Si ningún deporte de interés está en su conjunto, la respuesta "no hay conexión" sale sin recorrer el grafo; en la Entrega 2 ese era el peor caso, O(n + m). Un conjunto no se puede partir, así que después de eliminar a alguien se reconstruyen desde el grafo la próxima vez que se consultan.
- **Montículo:** para los k deportes más pedidos basta construirlo en O(d) y sacar k elementos; ordenar todos costaría O(d log d).
- **AVL del ranking:** el ranking cambia con cada registro y eliminación; el AVL lo mantiene ordenado con actualizaciones en O(log d) y lo lista en O(d). Un montículo no sirve aquí porque listar todos en orden costaría O(d log d) en cada consulta.

### Estructuras de datos de la Entrega 2

| Estructura | Uso | Requisitos | Costo |
|------------|-----|------------|-------|
| **AVL de estudiantes** (clave: ID) | Registrar, consultar y eliminar por ID | RF1, RF2, RF3 | O(log n)  |
| **AVL de cada comunidad** (clave: ID) | Guardar a los miembros de una comunidad ordenados por ID | RF4 | O(log n) por miembro |
| **AVL de deportes** (clave: nombre normalizado) | Buscar o crear cada deporte al registrar | RF1 | O(log d) |
| **Listas doblemente enlazadas (DLL)** | Relación entre estudiantes y deportes: cada estudiante tiene una DLL de deportes que practica y otra de los que le interesan; cada deporte tiene una DLL de practicantes | RF1, RF3, RF4, RF5 | Quitar un estudiante de la DLL de un deporte a partir de su referencia: O(1) |
| **Cola** | Recorrido por anchura del grafo bipartito | RF4, RF5, RF6 | O(V + E), con V = n + d y E = m; las comunidades cuestan O(n log n + m) porque cada miembro se inserta en el AVL de su comunidad |
| **AVL del ranking** (clave: número de practicantes, nombre) | Listar deportes de más a menos practicantes con un recorrido inorden | RF7 | Listar: O(d); actualizar un deporte: O(log d) |

La **cola** también se usa dentro de las clases: cada `Deporte` tiene una cola de solicitudes y otra de espera de inscripción, y cada `Estudiante` una de solicitudes pendientes. Es un arreglo circular que duplica su tamaño al llenarse, así que el número con que se crea es el tamaño inicial y no un límite.

**Justificación resumida**

- **AVL:** busca, inserta y elimina en O(log n) en el peor caso. Una lista costaría O(n) por búsqueda; un arreglo ordenado inserta y elimina en O(n); un árbol binario de búsqueda sin balancear se degenera en lista si los ID llegan en orden.
- **DLL:** cada estudiante guarda el nodo que ocupa en la DLL de cada deporte que practica, por lo que al eliminarlo se quita en O(1). Además hacen de listas de adyacencia, así que no hace falta un grafo aparte: unir a los estudiantes entre sí exigiría k(k−1)/2 aristas por deporte con k practicantes, en lugar de k.  Cada nodo recuerda a qué lista pertenece, de modo que borrar un nodo que ya fue borrado o que es de otra lista lanza una excepción en lugar de dañar la lista, y esa comprobación sigue siendo O(1).
- **Cola:** el recorrido por anchura visita a los estudiantes por niveles, así que el primero encontrado que practica un deporte de interés es el de menos intermediarios. Si la cola se vacía sin encontrarlo, la conexión no existe. Una pila daría un recorrido en profundidad y no aseguraría el camino más corto. Para saber si un estudiante o un deporte ya se visitó no se usan conjuntos de `java.util`: cada uno guarda el número del último recorrido que pasó por él, y comparar ese número cuesta O(1).
- **AVL del ranking:** al cambiar la cantidad de practicantes, el deporte se saca y se vuelve a insertar en O(log d). Un heap daría el deporte con más practicantes en O(1), pero listarlos todos en orden costaría O(d log d) en cada consulta.

## Flujo general (entrega final)

1. **Registrar (RF1):** la tabla hash rechaza un ID repetido y encuentra o crea cada deporte. Por cada deporte que practica se agrega una arista al grafo, se unen los conjuntos del estudiante y del deporte, se agrega a la lista de practicantes y se actualiza el AVL del ranking. Cada deporte de interés suma uno a su demanda.
2. **Consultar (RF2):** búsqueda en la tabla hash.
3. **Eliminar (RF3):** sale de la tabla hash, de la lista de practicantes de cada deporte, del grafo (con sus aristas) y del ranking; los conjuntos disjuntos quedan marcados para reconstruirse.
4. **Comunidades (RF4):** se agrupa a los estudiantes por el representante de su conjunto; los grupos de dos o más son comunidades, ordenadas por su menor ID.
5. **Conexión (RF5 y RF6):** si ningún deporte de interés está en el conjunto del estudiante, no hay conexión. Si lo está, el recorrido por anchura en el grafo encuentra el contacto con menos intermediarios y el camino.
6. **Ranking (RF7):** recorrido inorden del AVL del ranking. Los deportes más pedidos salen del montículo.


## Estructura del repositorio

```text
Proyecto-ED/
├── README.md
├── datos/
│   └── estudiantes.txt              16 estudiantes de ejemplo
├── resultados/
│   ├── graficar.py                  dibuja las gráficas a partir de tiempos.csv
│   ├── tiempos.csv                  mediciones de la Entrega 2
│   ├── tiempos_final.csv            mediciones de la entrega final (las dos versiones y las estructuras nuevas)
│   └── tiempos_*.png / *.csv        gráficas, comparación, tabla y razones de crecimiento
├── src/
│   ├── estructuras/
│   │   ├── DLL.java                 lista doblemente enlazada (iterable)
│   │   ├── DLLNode.java             nodo de la lista
│   │   ├── MyQueue.java             interfaz de cola
│   │   ├── Queue.java               cola con arreglo circular que crece
│   │   ├── ArbolAVL.java            árbol AVL de clave y valor
│   │   ├── TablaHash.java           tabla hash con encadenamiento que se duplica al pasar de 0,75 de carga
│   │   ├── Grafo.java               grafo con listas de adyacencia y camino más corto por anchura
│   │   ├── ConjuntosDisjuntos.java  unión por rango y compresión de caminos
│   │   └── Monticulo.java           montículo binario en arreglo con prioridad por comparador
│   ├── deportes/
│   │   ├── Sistema.java             operaciones comunes a las dos versiones
│   │   ├── SistemaDeportesFinal.java  versión final: hash, grafo, conjuntos disjuntos, montículo y AVL
│   │   ├── SistemaDeportes.java     versión de la Entrega 2: AVL, listas y cola
│   │   ├── ConteoDeporte.java       deporte con su demanda, para el montículo
│   │   ├── Estudiante.java          ID, nombre, datos de contacto, deportes que practica y de interés
│   │   ├── Deporte.java             nombre, tipo, horario, cupos, entrenador, practicantes y colas
│   │   ├── CursoIntersemestral.java, DeporteRepresentativo.java, Recreativo.java   tipos de deporte
│   │   ├── Comunidad.java           grupo de estudiantes que comparten deportes (AVL por ID)
│   │   ├── ClaveRanking.java        orden de los deportes por número de practicantes
│   │   ├── NormalizadorNombre.java  compara nombres sin tildes, mayúsculas ni espacios de más
│   │   └── Solicitud.java           solicitud de un estudiante a un deporte
│   ├── app/
│   │   ├── Aplicacion.java          abre la interfaz gráfica
│   │   └── Main.java                menú de consola
│   ├── interfaz/                    ventana, pestañas y dibujos de la interfaz gráfica (Swing)
│   └── analisis/
│       ├── GeneradorDatos.java      datos de prueba al azar con semilla
│       └── Analizador.java          mide los tiempos de cada operación
├── docs/
│   ├── manual_de_uso.md             cómo usar cada opción del menú
│   └── capturas/                    imágenes de la interfaz gráfica
└── test/
    ├── deportes/PruebasRF2RF7.java  pruebas de RF2 y RF7
    └── pruebas/
        ├── PruebasSistema.java      pruebas de las estructuras y de RF1 a RF7 (52 casos)
        └── PruebasGenerador.java    pruebas del generador de datos (misma semilla, mismos datos)
```

Las estructuras de datos están implementadas desde cero; no se usan las colecciones de `java.util`. El código del sistema solo usa de Java el `Scanner` y la lectura de archivos, `java.text.Normalizer` para quitar las tildes y `Comparator` para la prioridad del montículo. La interfaz usa Swing, que viene con el JDK. Las pruebas, el analizador y la generación de datos al azar usan `Random`.

## Requisitos, compilación y ejecución

Java 17 o superior; no se usa Maven ni Gradle, basta con el JDK. Las gráficas necesitan Python 3 con matplotlib (opcional).

```bash
git clone https://github.com/laurajespm/Proyecto-ED.git
cd Proyecto-ED
javac -encoding UTF-8 -d out $(find src test -name "*.java")
```

En Windows, con PowerShell, el último comando es:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src,test -Filter *.java).FullName
```

### Interfaz gráfica

```bash
java -cp out app.Aplicacion
```

![Pestaña de conexiones](docs/capturas/conexiones.png)

Abre la ventana con los 16 estudiantes de `datos/estudiantes.txt` (también se le puede pasar otro archivo). Los botones de arriba cargan otro archivo, generan hasta 200 000 estudiantes al azar con semilla o dejan el sistema vacío. En la pestaña Conexiones, los ID 1001, 1012 y 1004 muestran una conexión indirecta, una directa y una que no existe. Hay más capturas de [comunidades](docs/capturas/comunidades.png) y del [montículo](docs/capturas/estructuras-monticulo.png) en `docs/capturas`.

### Menú de consola

```bash
java -cp out app.Main datos/estudiantes.txt
```

El [manual de uso](docs/manual_de_uso.md) explica cada opción del menú con ejemplos de lo que muestra. El menú usa la versión de la Entrega 2. El archivo es opcional. Tiene una línea por estudiante con cuatro campos separados por punto y coma (`id;nombre;deportes que practica;deportes que le interesan`); los deportes de cada lista van separados por coma y cualquiera de las dos listas puede quedar vacía. Las líneas vacías y las que empiezan con `#` se ignoran. El archivo se lee en UTF-8.

Con los datos de ejemplo, la opción 4 muestra tres comunidades (de 8, 3 y 3 estudiantes); la opción 5 con el ID 1001 muestra que Ana Torres llega a Marta Díaz, que practica natación, a través de Luis Peña; con 1012 sale una conexión directa y con 1004 se informa que no existe conexión.

### Pruebas

```bash
java -cp out pruebas.PruebasSistema
java -cp out pruebas.PruebasNormalizacion
java -cp out pruebas.PruebasComunidades
java -cp out pruebas.PruebasEntregaFinal
java -cp out deportes.PruebasRF2RF7
java -cp out pruebas.PruebasGenerador
```

`PruebasSistema` imprime PASÓ o FALLÓ por cada caso y termina con código 1 si alguno falla. Incluye casos borde de la lista, la cola y el AVL (eliminar hojas, nodos con un hijo y con dos hijos, 20 000 operaciones al azar y la altura del AVL), cada requisito funcional y una prueba que compara 12 000 conexiones con un cálculo independiente de la distancia mínima. `PruebasRF2RF7` prueba RF2 y RF7 por separado. `PruebasGenerador` comprueba que `GeneradorDatos` da los mismos estudiantes con la misma semilla, que los IDs no se repiten y que ningún deporte sale dos veces en un mismo estudiante; sin eso las mediciones de dos corridas no se podrían comparar.
`PruebasSistema` imprime PASÓ o FALLÓ por cada caso y termina con código 1 si alguno falla. Incluye casos borde de la lista, la cola y el AVL (eliminar hojas, nodos con un hijo y con dos hijos, 20 000 operaciones al azar y la altura del AVL), cada requisito funcional y una prueba que compara 12 000 conexiones con un cálculo independiente de la distancia mínima. `PruebasNormalizacion` comprueba que un deporte escrito de formas distintas (con o sin tildes, mayúsculas o espacios de más) se reconozca como uno solo y el orden del ranking. `PruebasComunidades` comprueba cuándo se forma una comunidad, cómo se unen dos grupos al registrar a alguien que comparte deporte con ambos y cómo se separan al eliminarlo. `PruebasEntregaFinal` prueba la tabla hash (contra un arreglo como modelo, con colisiones y al crecer), el montículo (heapsort y operaciones mezcladas), los conjuntos disjuntos (contra etiquetas), el grafo (el camino más corto contra una matriz de distancias), el sistema final con los datos de ejemplo y la equivalencia: 12 000 operaciones al azar sobre las dos versiones, comparando los resultados después de cada lote. `PruebasRF2RF7` prueba RF2 y RF7 por separado.

### Mediciones

```bash
java -Xmx8g -cp out analisis.Analizador --salida=resultados/tiempos_final.csv
python3 resultados/graficar.py resultados/tiempos_final.csv
```

El analizador genera estudiantes al azar con semilla fija y mide cada operación con `System.nanoTime` para n = 1 000, 10 000, 100 000 y 1 000 000 (opciones al inicio de `Analizador.java`, por ejemplo `--tamanos=10000,100000 --vueltas=5`). Mide las estructuras por separado (lista, cola, tabla hash frente al AVL, montículo y conjuntos disjuntos) y las dos versiones del sistema con los mismos datos; `--sistema=entrega2` o `--sistema=final` mide solo una. `graficar.py` dibuja una gráfica por estructura con la curva teórica ajustada, la comparación de las dos versiones, una tabla y las razones de crecimiento entre tamaños.

`tiempos.csv` empieza con líneas que comienzan con `#`: la fecha, la versión de Java, el equipo, las opciones usadas y los datos de cada tamaño (cuántos deportes y cuántas comunidades salieron). Después viene una fila por operación y tamaño, con las columnas `estructura`, `operacion`, `n`, `d` (cantidad de deportes), `ops_por_vuelta` (operaciones que se miden en cada vuelta), `vueltas`, `mediana_ns_por_op`, `minimo_ns_por_op`, `maximo_ns_por_op` (todos en nanosegundos por operación) y `teorica` (el costo esperado). La tabla y las gráficas usan la mediana de las vueltas, y las barras de error van del mínimo al máximo; las vueltas de calentamiento no se guardan.

## Estado del proyecto

- **Entrega 1:** reporte con comprensión del problema, MVP, estructuras elegidas y flujo general, más las estructuras base y las plantillas del código.
- **Entrega 2:** sistema completo con RF1 a RF7, menú de consola, datos de ejemplo, pruebas y mediciones de tiempo con sus gráficas.
- **Entrega final:** tabla hash, grafo, conjuntos disjuntos y montículo; interfaz gráfica; comparación de rendimiento con la Entrega 2 de 1 000 a 1 000 000 de estudiantes.

## Referencias

1. N. Rhodes, "Basic Data Structures," Department of Computer Science and Engineering, University of California, San Diego.
2. M. A. Weiss, *Data Structures and Algorithm Analysis in Java*, 3.ª ed. Boston, MA, EE. UU.: Pearson, 2012.
3. T. H. Cormen, C. E. Leiserson, R. L. Rivest y C. Stein, *Introduction to Algorithms*, 4.ª ed. Cambridge, MA, EE. UU.: MIT Press, 2022.
4. R. E. Tarjan, "Efficiency of a good but not linear set union algorithm," *Journal of the ACM*, vol. 22, n.º 2, pp. 215-225, 1975.
5. Oracle, "Creating a GUI With Swing," *The Java Tutorials*.
