# Checklist parcial de grafos

> Material de estudio armado con ayuda de Claude.

## 1. Antes de escribir una línea de código

Anotá en el margen:

| Pregunta | Ejemplo (Oslo) |
| --- | --- |
| ¿Qué tiene cada **vértice**? ¿Uno o varios datos? | Un nombre (String) |
| ¿Qué tiene cada **arista**? | Minutos |
| ¿El grafo llega por parámetro o es variable de instancia? | Por parámetro: `lugares` |
| ¿Cuál es el **origen**? ¿Es fijo o parámetro? | Fijo: "Ayuntamiento" |
| ¿Hay **destino**? | Sí, parámetro |
| ¿Qué **restricciones** hay? ¿Están en vértices o en aristas? | Tiempo total ≤ max (aristas) · lugares prohibidos (vértices) |
| ¿Qué hay que **devolver** exactamente? | El primer camino: `List<String>` |
| ¿Qué pasa si **no hay solución**? | Lista vacía |

- Subrayá en el enunciado **la palabra después de "un", "todos", "menor" o "mayor": eso decide el patrón y qué se minimiza.**
- Nombrá las variables según **este** problema (`tiempoActual`, `cargas`, `fase`).
- Leé las notas del final: "no se pueden agregar variables de instancia", "recorrer una única vez", "cortar la ejecución", "verificar origen y destino". Cada una es puntaje.

## 2. Identificar el patrón

El patrón lo decide **qué pide el enunciado**, no si hay pesos: los pesos aparecen en cualquiera. Hacete estas preguntas en orden y pará en la primera que dé sí:

1. ¿Importa la **distancia en saltos** ("a distancia k", "grado de separación", "en cuánto tiempo se propaga", "priorizando los más cercanos")? → **E: BFS por niveles**.
2. ¿Pide **visitar todos** los vértices / decir si es alcanzable recorrer todo ("todos los recintos")? → **D: cubrir todo** (un camino que llega a `size == getSize()`).
3. ¿Pide **un** camino cualquiera que cumpla ("un camino", "el primero que encuentre")? → **A**.
4. ¿Pide **todos** los caminos que cumplan? → **B**.
5. ¿Pide **el mejor** (menor / mayor / máximo / mínimo) o un **número** que sale del mejor camino ("cantidad máxima de recintos")? → **C**.

| Patrón | Privado devuelve | Al llegar al destino | Backtracking | ¿Copia? | Ejercicios |
| --- | --- | --- | --- | --- | --- |
| **A** un camino | `boolean` | `encontre = true;` | solo `if (!encontre)` | No: devuelvo `camino` directo | 3.1, 3.2, 3.4, Oslo, Extra 1, peajes 2022, Mendoza |
| **B** todos | `void` | `resultados.add(new ArrayList<>(camino));` | SIEMPRE | **Sí** | Caperucita, Sub-20 2023 |
| **C** el mejor | `void` | comparar con el mejor → setters con copia | SIEMPRE | **Sí** | 3.3, 3.5, Qatar, Temaikèn T1, simulacro, 2025 |
| **D** cubrir todo | `boolean` | si `camino.size() == grafo.getSize()` → `true` | solo si no encontré | No | Temaikèn T2 |
| **E** BFS niveles | — (iterativo con cola) | — | No se desmarca | — | Masterclass, Popularidad, MirrorBank |

**¿Desmarco o no?** Preguntate: *¿me importa POR DÓNDE llegué a un vértice?* Sí (caminos, costos, cantidad de lugares) → desmarco. No (recorrer, contar alcanzables, distancia BFS) → no desmarco. Las marcas van **siempre**: evitan los ciclos infinitos.

## 3. Plantilla del método público

El público **no recorre**: verifica, prepara y llama. Es casi igual en todos los patrones; cambia solo lo marcado con `←`.

```java
public class Parcial {

    public List<String> resolver(Graph<String> grafo, String origen, String destino /* ← + parámetros del enunciado */) {
        List<String> camino = new ArrayList<>();                 // A: es el resultado | B: también List<List<String>> resultados | C: ResultadoCamino mejor
        if (grafo != null && !grafo.isEmpty()) {
            Vertex<String> vOrigen = grafo.search(origen);        // ← si el vértice es un objeto: buscar(grafo, origen)
            if (vOrigen != null /* ← && el origen cumple la restricción */) {
                Vertex<String> vDestino = grafo.search(destino);
                if (vDestino != null) {
                    boolean[] marca = new boolean[grafo.getSize()];
                    dfs(vOrigen, vDestino, grafo, marca, camino /* ← + acumulados iniciales + resultado */);
                }
            }
        }
        return camino;                                            // ← B: resultados | C: mejor.getCamino() / mejor.getCosto()
    }
}
```

- **Firma:** completar los `???`. Lo que pongas en el tipo de retorno tiene que coincidir con lo que devolvés en el `return`.
- **Valores iniciales** de los acumulados: ¿cuánto valen **antes del primer paso**? Distancia 0 · cargas 0 · combustible = tanque lleno · tiempo = el del origen si los vértices tienen tiempo (Temaikèn).
- **Origen fijo** ("Entrada", "Ayuntamiento", "Casa Caperucita"): se busca con el String literal.
- **Grafo de instancia** (`private Graph<String> mapaCiudades;`): solo si el enunciado lo da. Si dice "no se pueden agregar variables de instancia", todo viaja por parámetro.

## 4. Plantillas del método privado

Las tres comparten el mismo esqueleto: **entrar → ¿llegué? → si no, recorrer adyacentes → salir**. Lo que cambia entre patrones está en tres lugares: qué devuelve, qué hace al llegar y cuándo deshace. Armá primero las llaves vacías (`if {} else { for {} }` + backtracking afuera) y después rellená.

### Patrón A: un camino (corta al encontrar)

```java
private boolean dfs(Vertex<String> actual, Vertex<String> destino, Graph<String> grafo,
                    boolean[] marca, List<String> camino, int acum, int max) {
    boolean encontre = false;                          // antes de buscar, no encontré
    marca[actual.getPosition()] = true;
    camino.add(actual.getData());
    if (actual == destino) {
        encontre = true;
    } else {
        for (Edge<String> arista : grafo.getEdges(actual)) {
            Vertex<String> ady = arista.getTarget();
            if (!marca[ady.getPosition()] && !encontre
                    && acum + arista.getWeight() <= max) {           // ← restricciones
                encontre = dfs(ady, destino, grafo, marca, camino, acum + arista.getWeight(), max);
            }
        }
    }
    if (!encontre) {                                   // solo deshago si NO encontré
        marca[actual.getPosition()] = false;
        camino.remove(camino.size() - 1);
    }
    return encontre;
}
```

### Patrón B: todos los caminos

```java
private void dfs(Vertex<String> actual, Vertex<String> destino, Graph<String> grafo,
                 boolean[] marca, List<String> camino, List<List<String>> resultados) {
    marca[actual.getPosition()] = true;
    camino.add(actual.getData());
    if (actual == destino) {
        resultados.add(new ArrayList<>(camino));       // COPIA: sigo buscando y camino se va a modificar
    } else {
        for (Edge<String> arista : grafo.getEdges(actual)) {
            Vertex<String> ady = arista.getTarget();
            if (!marca[ady.getPosition()] /* ← && restricciones */) {
                dfs(ady, destino, grafo, marca, camino, resultados);
            }
        }
    }
    marca[actual.getPosition()] = false;               // SIEMPRE
    camino.remove(camino.size() - 1);
}
```

### Patrón C: el mejor camino

```java
private void dfs(Vertex<String> actual, Vertex<String> destino, Graph<String> grafo,
                 boolean[] marca, List<String> camino, int costo, ResultadoCamino mejor) {
    marca[actual.getPosition()] = true;
    camino.add(actual.getData());
    if (actual == destino) {
        if (costo < mejor.getCosto()) {                // ← > si se busca el máximo
            mejor.setCosto(costo);
            mejor.setCamino(camino);                // el setter vacía y copia (ver la clase)
        }
    } else {
        for (Edge<String> arista : grafo.getEdges(actual)) {
            Vertex<String> ady = arista.getTarget();
            if (!marca[ady.getPosition()]
                    && costo + arista.getWeight() < mejor.getCosto()) {   // poda (solo para mínimo)
                dfs(ady, destino, grafo, marca, camino, costo + arista.getWeight(), mejor);
            }
        }
    }
    marca[actual.getPosition()] = false;               // SIEMPRE
    camino.remove(camino.size() - 1);
}
```

Clase auxiliar (en papel alcanza con esto):

```java
public class ResultadoCamino {
    private int costo;
    private List<String> camino;

    public ResultadoCamino(int costo, List<String> camino) {
        this.costo = costo;
        this.camino = camino;
    }
    public void setCamino(List<String> camino) {   // este SÍ se escribe
        this.camino.clear();
        this.camino.addAll(camino);
    }
    // Resto de setters y getters necesarios.
}
```

**Corrección de la cátedra (consulta 10/11):** el `clear()` + `addAll()` va **dentro del setter `setCamino` de la clase auxiliar**, que en este caso sí hay que escribir; en el privado se llama `mejor.setCamino(caminoActual)`, sin `new`. En general, para guardar el mejor camino, no crear una lista nueva con `new ArrayList<>(camino)`, sino **vaciar la lista del mejor y copiarle los elementos**: `mejorCamino.clear(); mejorCamino.addAll(caminoActual);`. Si el mejor se mide por **cantidad de lugares**, alcanza con una `List<String> mejorCamino` por parámetro y comparar `caminoActual.size() > mejorCamino.size()`, sin clase auxiliar. Ojo: nunca `mejorCamino = caminoActual;` ni `mejorCamino = new ArrayList<>(...)` dentro del privado, porque reasignar un parámetro no cambia nada en el público.

Se crea en el público como `new ResultadoCamino(Integer.MAX_VALUE, new ArrayList<>())` para mínimo, o con `-1` / `0` para máximo. Va en un objeto porque los `int` se pasan **por valor**: si el mejor costo fuera un `int` suelto, el público nunca vería los cambios.

## 5. Cómo adaptar la plantilla

| Lo que dice el enunciado | Dónde va | Código |
| --- | --- | --- |
| Sin pasar por ciertos vértices (lista) | `if` del `for` | `&& !prohibidos.contains(ady.getData())` |
| … y el **origen** está prohibido | **público** (el `for` nunca ve al origen) | `&& !prohibidos.contains(origen)` |
| Cada arista con peso ≤ X | `if` del `for` | `&& arista.getWeight() <= X` |
| Total acumulado ≤ X | parámetro `int acum` + `if` del `for` | `&& acum + arista.getWeight() <= X` y llamar con `acum + arista.getWeight()` |
| Total exactamente X / al menos X | **al llegar** | `if (acum == X)` antes de guardar |
| Contar algo (cargas, lugares) | parámetro `int` | sumar **1**, no el peso |
| Peso en los vértices (minutos en cada recinto) | sumar al entrar al adyacente | `acum + arista.getWeight() + ady.getData().getTiempo()` |
| Pasar sí o sí por ciertos vértices | **al llegar** | `if (camino.containsAll(obligatorios))` |
| Sin destino fijo (Mendoza) | el caso base cambia | `if (camino.size() >= cantMin)` en vez de `actual == destino` |

### Vértices que son objetos (`Graph<Ciudad>`, `Graph<Sitio>`)

- `search("La Plata")` **no sirve**: compara un `Ciudad` con un `String` y siempre devuelve `null`. Hay que buscar a mano:

```java
private Vertex<Ciudad> buscar(Graph<Ciudad> grafo, String nombre) {
    for (Vertex<Ciudad> v : grafo.getVertices()) {
        if (v.getData().getNombre().equals(nombre)) {
            return v;
        }
    }
    return null;
}
```

- Para llegar a un dato, la cadena es siempre la misma: **vértice → `getData()` → `getAtributo()`**. Ejemplo: `ady.getData().getFase() != 1`.
- Si devolvés `List<String>`, agregás `actual.getData().getNombre()`, no `actual.getData()`.
- Los atributos de la clase son **los datos de este enunciado** (nombre y fase; nombre y tiempo), no los de otro ejercicio.
- Strings se comparan con `.equals`, nunca con `==`. Vértices sí con `==`.
- En un `&&`, el `!= null` va **primero**: si es `null`, Java no evalúa lo que sigue.

## 6. Lo que no me puedo olvidar

Estos son mis errores reales de la práctica. Revisalos al terminar de escribir, antes de entregar.

### Estructura

- [ ] El método recursivo es **`private`**; el que pide el enunciado es **`public`**.
- [ ] El público tiene **`return`** y devuelve el tipo de la firma (no `void` si pide una lista).
- [ ] El privado `boolean` (patrón A) termina con **`return encontre;`**.
- [ ] `boolean encontre = false;` está **declarado** y arranca en **false**.
- [ ] Al llegar al destino hago lo que corresponde a **este** patrón (A: `encontre = true` · B: add copia · C: comparar + setters). Nunca un `println`.
- [ ] El backtracking está **fuera** del `if/else` (contar las llaves).
- [ ] Si guardo un camino y sigo buscando, guardo una **copia** (`new ArrayList<>(camino)`).
- [ ] Lo que tiene que sobrevivir a la recursión (el mejor costo) está **dentro de un objeto**.
- [ ] Verifiqué que el origen (y el destino) existan, y que el **origen** cumpla las restricciones.
- [ ] El caso "no hay solución" devuelve lo que pide el enunciado (lista vacía, 0, null, "No Alcanzable").
- [ ] No agregué variables de instancia si el enunciado lo prohíbe.
- [ ] Los `???` de la firma están completos.

### Las 6 pasadas finales (30 segundos cada una)

- [ ] **Llamadas:** contá los argumentos de **cada** llamada al `dfs` (la del público **y** la recursiva) y comparalos con la firma, en orden y tipo. Si toqué la firma o el constructor, reviso todas.
- [ ] **Variables:** cada nombre que uso, ¿existe en **este** método? ¿Es parámetro o está declarado? ¿Es de **este** ejercicio o lo traje de otro?
- [ ] **Métodos:** en cada `x.metodo()`, ¿de qué tipo es `x`? ¿Tiene ese método? (ver la ficha de API)
- [ ] **Tipos:** los índices del vector son `int` (`getPosition()`, nunca `getData()`); los parámetros tienen tipo; las variables están declaradas.
- [ ] **Sintaxis:** `;` al final de cada sentencia, mayúsculas (`getSize`, `getWeight`, `new`), llaves cerradas, sin `;` después de la firma.
- [ ] **Return:** cada método no-`void` devuelve algo en todos los caminos.

Al corregir, cambiá **solo lo que está mal**: no reemplaces todas las apariciones parecidas sin mirar de qué tipo es cada objeto.

## 7. Ficha de API

El grafo sabe quién está conectado con quién; el vértice sabe quién es él; la arista sabe adónde va y cuánto cuesta.

| Objeto | Método | Devuelve | Para qué |
| --- | --- | --- | --- |
| `Graph<T>` | `search(T dato)` | `Vertex<T>` o `null` | buscar por dato (solo si el dato es String) |
| `Graph<T>` | `getEdges(Vertex<T> v)` | `List<Edge<T>>` | **los adyacentes de v** |
| `Graph<T>` | `getVertices()` | `List<Vertex<T>>` | recorrer todos (para `buscar` a mano) |
| `Graph<T>` | `getVertex(int i)` | `Vertex<T>` | vértice en la posición i |
| `Graph<T>` | `getSize()` | `int` | cantidad de vértices (tamaño de `marca`) |
| `Graph<T>` | `isEmpty()` | `boolean` |  |
| `Vertex<T>` | `getData()` | `T` | el dato (String u objeto) |
| `Vertex<T>` | `getPosition()` | `int` | índice en `marca` |
| `Edge<T>` | `getTarget()` | `Vertex<T>` | el vértice destino de la arista |
| `Edge<T>` | `getWeight()` | `int` | el peso (km, minutos, $, frutales) |
| `List<E>` | `add(e)` · `remove(int i)` · `size()` · `contains(o)` · `get(i)` |  | `size()`, **no** `getSize()` |
| `Queue<E>` (cátedra, BFS) | `enqueue(e)` · `dequeue()` · `isEmpty()` · `size()` |  |  |

Lo que **no existe** y ya usé por error: `vertice.getEdges()` · `vertice.getWeight()` · `grafo.getData()` · `lista.getSize()` · `resultado.add(...)` en una clase propia (son setters) · `unString.getNombre()` · `Clase.getAtributo()` sin un objeto.

## 8. Plantilla BFS (patrón E)

BFS se usa cuando importa la **distancia en saltos**: "a distancia k", "grados de separación", "los más cercanos primero". Es **iterativo con una cola**: no hay recursión ni backtracking.

**Tres reglas:** se marca **al encolar**, no al desencolar · **nunca** se desmarca · el nivel es la distancia en saltos desde el origen.

### Recorrido BFS básico

```java
private void bfs(Vertex<String> origen, Graph<String> grafo, List<String> resultado) {
    boolean[] marca = new boolean[grafo.getSize()];
    Queue<Vertex<String>> cola = new Queue<>();
    cola.enqueue(origen);
    marca[origen.getPosition()] = true;              // marco al encolar
    while (!cola.isEmpty()) {
        Vertex<String> actual = cola.dequeue();
        resultado.add(actual.getData());             // proceso el actual
        for (Edge<String> arista : grafo.getEdges(actual)) {
            Vertex<String> ady = arista.getTarget();
            if (!marca[ady.getPosition()]) {
                marca[ady.getPosition()] = true;     // marco al encolar
                cola.enqueue(ady);
            }
        }
    }
}
```

### BFS por niveles (hasta distancia k)

Antes de procesar cada nivel, `cola.size()` dice cuántos vértices tiene ese nivel.

```java
private void bfsNiveles(Vertex<String> origen, Graph<String> grafo, int k, List<String> resultado) {
    boolean[] marca = new boolean[grafo.getSize()];
    Queue<Vertex<String>> cola = new Queue<>();
    cola.enqueue(origen);
    marca[origen.getPosition()] = true;
    int nivel = 0;
    while (!cola.isEmpty() && nivel <= k) {
        int cantNivel = cola.size();                 // cuántos hay en este nivel
        for (int i = 0; i < cantNivel; i++) {
            Vertex<String> actual = cola.dequeue();
            resultado.add(actual.getData());         // ← actual está a distancia "nivel"
            for (Edge<String> arista : grafo.getEdges(actual)) {
                Vertex<String> ady = arista.getTarget();
                if (!marca[ady.getPosition()]) {
                    marca[ady.getPosition()] = true;
                    cola.enqueue(ady);
                }
            }
        }
        nivel++;                                     // terminé un nivel entero
    }
}
```

**Cómo adaptarla:** "contar" → un `int` en lugar de la lista · "excluir al origen" → agregar solo si `nivel > 0` · "la distancia a un destino" → cuando `actual == destino`, devolver `nivel` · "con condición" → sumarla al `if` del `for` · la `Queue` es la de la cátedra (`enqueue`, `dequeue`, `isEmpty`, `size`): está en la sinopsis.
