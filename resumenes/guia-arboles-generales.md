# Árboles generales y recursión: guía para el recuperatorio

> Material de estudio armado con ayuda de Claude.

## Cómo usar esta guía

La guía se estudia en seis bloques. Cada bloque termina con preguntas de control: si alguna sale mal, no se pasa al siguiente.

El Ejercicio 1 (5 puntos) casi siempre es un método sobre `GeneralTree`, y esta guía está hecha para ese ejercicio. Heap (ejercicio 3) no está incluido.

| Bloque | Contenido | Se termina cuando… |
| --- | --- | --- |
| 1 | Parte 0, Parte 1 y Parte 2: la API, pensar recursivamente, recorrer | Hacés una traza a mano sin errores |
| 2 | Patrones A y B: local y sube | Distinguís "hijos" de "descendientes" sin dudar |
| 3 | Patrones C y D: baja, y sube + baja | Escribís habitaciones embrujadas sin ayuda |
| 4 | Patrón E: caminos | Escribís mejor camino y primer camino con corte |
| 5 | Patrones F, G y H: niveles, corte, dos árboles | Resolvés el Tesoro |
| 6 | Reconocimiento y simulacro de Ejercicio 1 | Resolvés un enunciado nuevo sin consultar |

Cómo leer cada patrón: primero las preguntas que te hacés **antes** de escribir código, después el pseudocódigo, después la traza. La traza no es opcional: es donde se entiende la recursión.

Las soluciones respetan el estilo de las Clases 4 y 6 de la cátedra:

- método público que llama a un privado recursivo;
- lista resultado pasada por parámetro;
- `while` con `Iterator` cuando hay que cortar;
- `null` como separador de niveles.

La clasificación en patrones es propia, armada sobre los ejercicios del material.

## Parte 0: la herramienta y el molde de la respuesta

Un árbol general es un nodo con un dato y una **lista de hijos**, y cada hijo es a su vez un árbol general. Esa última frase es la razón por la que todo se resuelve con recursión: el problema sobre el árbol es el mismo problema sobre cada hijo.

### Lo que ofrece `GeneralTree<T>` (Clase 6)

| Método | Qué devuelve | Para qué lo usás |
| --- | --- | --- |
| `getData()` | el dato del nodo | leer el valor o el objeto (`Sucursal`, `Habitacion`) |
| `getChildren()` | `List<GeneralTree<T>>` | recorrer los hijos **directos** |
| `hasChildren()` | `true` si la lista de hijos no es `null` ni está vacía | saber si sigue habiendo árbol abajo |
| `isLeaf()` | `!hasChildren()` | caso base de casi todo |
| `isEmpty()` | `data == null && !hasChildren()` | caso del árbol vacío, en el método público |
| `addChild(hijo)` / `removeChild(hijo)` | — | solo si hay que construir o modificar |

No existe `getParent()`. Un nodo **no conoce a su padre**: si necesitás un dato del padre, el padre te lo tiene que pasar por parámetro (Patrón C).

### Tres formas de recorrer los hijos

```java
// 1) for-each: cuando hay que visitar a TODOS los hijos
for (GeneralTree<Integer> hijo : a.getChildren()) { ... }

// 2) while + Iterator: cuando hay que CORTAR (estilo cátedra, Clase 6)
Iterator<GeneralTree<Integer>> it = a.getChildren().iterator();
while (it.hasNext() && !encontre) {
    GeneralTree<Integer> hijo = it.next();
    ...
}

// 3) por índice: cuando hay que emparejar con otro árbol (Patrón H)
for (int i = 0; i < a.getChildren().size(); i++) { ... a.getChildren().get(i) ... }
```

En la Clase 6, para "Princesa", la cátedra escribe: *"Como al encontrar un camino hay que terminar, mejor con while"*.

### El molde de toda respuesta

```java
public class ParcialArboles {

    public static List<String> nombreDelEnunciado(GeneralTree<X> arbol) {
        List<String> res = new LinkedList<>();
        if (arbol != null && !arbol.isEmpty())
            auxiliar(arbol, res /*, valores iniciales */);
        return res;
    }

    private static TIPO auxiliar(GeneralTree<X> a, List<String> res /*, ... */) {
        // la recursión vive acá
    }
}
// + las clases que pida el enunciado (Sucursal, Habitacion...) con constructor y getters
```

El **público** respeta la firma, controla el vacío y prepara lo que hace falta. El **privado** recibe lo que necesita y hace el trabajo. El `TIPO` que devuelve el privado lo elegís vos según el patrón: `void` si no hay nada que subir, `int` si sube una suma, `boolean` si sube "encontré".

### Por qué la lista se pasa por parámetro y los números se devuelven

En Java todo se pasa por copia:

- **Un `int`:** se copia el número. Lo que el método le haga no lo ve nadie más.
- **Una `List`:** se copia la **referencia**. Todas las llamadas apuntan a **la misma lista**, así que un `add` hecho en cualquier llamada lo ven todas.

Por eso la lista de resultados viaja por parámetro, y una suma o un máximo **vuelve con `return`**.

Un `int` pasado por parámetro sirve para mandar información **hacia abajo** (Patrón C), nunca para juntarla hacia arriba.

## Parte 1: pensar recursivamente desde cero

Para escribir una función recursiva sobre un árbol no hay que imaginar el recorrido entero. Alcanza con resolver **un solo nodo**, suponiendo que la llamada sobre cada hijo ya funciona.

### La idea central: delegar en los hijos

Pensá que cada nodo es un jefe con empleados, que son sus hijos. El jefe no recorre la empresa entera: le pregunta algo a cada empleado, espera las respuestas, las combina con su propio dato y le contesta a **su** jefe. Cada empleado hace exactamente lo mismo con los suyos.

Esto se llama a veces "salto de fe": cuando escribís `auxiliar(hijo)`, suponés que ya devuelve la respuesta correcta **para el subárbol de ese hijo**. Tu único trabajo es decidir qué hacés con esas respuestas.

### Las 4 preguntas de diseño (siempre en este orden)

1. **¿Qué significa `f(n)`?** Escribilo en una frase que hable del **subárbol** de n. Por ejemplo: "`f(n)` = cantidad de nodos del subárbol que cuelga de n". Si no podés escribir esta frase, todavía no podés escribir código.
2. **Caso base:** ¿en qué árbol la respuesta es obvia sin preguntarle a nadie? Casi siempre es la hoja.
3. **Caso recursivo:** si ya tengo `f(hijo)` para cada hijo, ¿cómo armo `f(n)`? Esto es elegir **cómo combinar**: sumar, quedarse con el máximo, contar, "todos cumplen", "alguno cumple".
4. **¿Qué devuelvo?** Lo que la frase del paso 1 dice que vale `f(n)`. Es lo que necesita **el padre**, que no siempre coincide con la respuesta final del ejercicio.

### Ejemplo 1: contar nodos, con traza completa

1. `f(n)` = cantidad de nodos del subárbol de n.
2. Caso base: una hoja tiene 1 nodo, ella misma.
3. Caso recursivo: `f(n) = 1 + f(hijo1) + f(hijo2) + …`
4. Devuelvo esa suma.

```java
private static int contarNodos(GeneralTree<Integer> a) {
    int total = 1;                                   // yo
    for (GeneralTree<Integer> hijo : a.getChildren())
        total += contarNodos(hijo);                  // lo que me devuelve cada hijo
    return total;
}
```

No hace falta un `if (a.isLeaf())` aparte. Si el nodo es hoja, el `for` no se ejecuta ninguna vez y devuelve 1. **La lista de hijos vacía funciona como caso base.**

Traza sobre este árbol:

```
        A
      /   \
     B     C
    / \
   D   E
```

Cada fila es un momento. Cada columna `total` es una variable **distinta**, porque cada llamada tiene la suya.

| Paso | Qué pasa | total de A | total de B | Pila de llamadas (la de arriba se está ejecutando) |
| --- | --- | --- | --- | --- |
| 1 | entra A, `total = 1`, llama a B | 1 | — | A |
| 2 | entra B, `total = 1`, llama a D | 1 (espera) | 1 | B → A |
| 3 | D es hoja: devuelve 1 | 1 (espera) | 1 | D → B → A |
| 4 | B suma lo de D, llama a E | 1 (espera) | 2 | B → A |
| 5 | E es hoja: devuelve 1 | 1 (espera) | 2 | E → B → A |
| 6 | B suma lo de E y **devuelve 3**; su variable desaparece | 4 | — | A |
| 7 | A llama a C, que es hoja y devuelve 1 | 5 | — | C → A |
| 8 | A **devuelve 5** | — | — | (vacía) |

En el paso 2, mientras se ejecuta B, el `total` de A vale 1 y **está congelado esperando**. Las variables no se "resetean": cada llamada crea la suya, y la entrega con `return` antes de desaparecer.

### Ejemplo 2: el máximo del árbol

1. `f(n)` = el mayor valor del subárbol de n.
2. Caso base: en una hoja, su propio dato.
3. Caso recursivo: el mayor entre mi dato y lo que devuelve cada hijo.
4. Devuelvo ese mayor.

```java
private static int maximo(GeneralTree<Integer> a) {
    int max = a.getData();                           // arranco con mi dato
    for (GeneralTree<Integer> hijo : a.getChildren()) {
        int maxHijo = maximo(hijo);
        if (maxHijo > max) max = maxHijo;
    }
    return max;
}
```

Cambió solo la **forma de combinar**: antes `+=`, ahora "me quedo con el mayor". El esqueleto es idéntico.

### Ejemplo 3: la altura

1. `f(n)` = longitud (en aristas) del camino más largo de n a una hoja.
2. Caso base: una hoja tiene altura 0.
3. Caso recursivo: `1 + la mayor altura entre los hijos`.
4. Devuelvo eso.

```java
private static int altura(GeneralTree<Integer> a) {
    if (a.isLeaf()) return 0;
    int max = -1;
    for (GeneralTree<Integer> hijo : a.getChildren()) {
        int h = altura(hijo);
        if (h > max) max = h;
    }
    return max + 1;
}
```

Acá sí hace falta el `if (a.isLeaf())`. Sin él, una hoja devolvería `-1 + 1 = 0`, que da bien, pero la versión con el caso base explícito se lee mejor y no depende de ese truco.

### El valor inicial según cómo combinás

| Combinación | Valor inicial | Por qué |
| --- | --- | --- |
| Sumar o contar | `0` (o tu propio dato, si te incluye) | sumar 0 no cambia nada |
| Máximo | tu propio dato, o `Integer.MIN_VALUE` | cualquier valor real le gana |
| Mínimo | tu propio dato, o `Integer.MAX_VALUE` | ídem al revés |
| "Todos cumplen" | `true` | basta un hijo que no cumpla para que pase a `false` |
| "Alguno cumple" | `false` | basta un hijo que cumpla para que pase a `true` |

### Control del Bloque 1, parte A

1. Escribí la frase del paso 1 y el caso base para `f(n)` = "cantidad de hojas del subárbol de n". ¿Qué devuelve una hoja? ¿Y un nodo interno?
2. En la traza de `contarNodos`, ¿cuántas variables `total` existen a la vez en el paso 5? ¿De qué nodos son?
3. Si `total` fuera una variable `static` de la clase en vez de local, ¿qué devolvería B en el paso 6?

## Parte 2: recorrer, mirar, acumular, devolver

Adentro del `for` sobre los hijos se pueden hacer dos cosas muy distintas: **mirar** al hijo o **delegarle** el problema. Saber cuál de las dos necesitás es la mitad del ejercicio.

### Mirar a un hijo vs delegarle

| Lo que escribís | Qué es | Qué información te da |
| --- | --- | --- |
| `hijo.getData()`, `hijo.isLeaf()`, `hijo.getChildren().size()` | **mirar**: no hay recursión | solo ese hijo, un nivel abajo |
| `auxiliar(hijo, ...)` | **delegar**: llamada recursiva | lo que la llamada devuelva sobre **todo** el subárbol del hijo |

Esta es la diferencia entre **hijos** y **descendientes**. "Sumar los hijos" se resuelve mirando. "Sumar los descendientes" necesita delegar y recibir un `return`.

En un mismo `for` podés hacer las dos cosas: mirar al hijo para decidir algo **y** delegarle para que el recorrido siga.

### Recorrer todos los nodos

Si la función se llama a sí misma sobre cada hijo, el recorrido visita todos los nodos una vez. Lo que cambia es **en qué momento** procesás al nodo:

```java
private static void recorrer(GeneralTree<Integer> a, List<Integer> res) {
    // (1) PREORDEN: proceso antes de bajar
    for (GeneralTree<Integer> hijo : a.getChildren())
        recorrer(hijo, res);
    // (2) POSTORDEN: proceso después de que volvieron todos los hijos
}
```

| Dónde procesás | Qué información tenés en ese momento | Orden en que quedan en la lista |
| --- | --- | --- |
| (1) antes del `for` | tu dato, tus hijos (mirando) y lo que te pasaron por parámetro | padre antes que hijos |
| (2) después del `for` | todo lo anterior **más lo que devolvieron los hijos** | hijos antes que padre |

Regla práctica: si la decisión sobre el nodo necesita algo que viene de abajo, la decisión va **después** del `for`. No es una elección de estilo: antes del `for` esa información todavía no existe.

Eso también explica el orden de las listas de resultado en los enunciados. En *sucursales autosuficientes* el ejemplo devuelve `NorteA, NorteB, Norte, …`: los hijos aparecen antes que el padre porque la decisión se toma en postorden.

El **inorden** de un árbol general, para el multiple choice, es: primer hijo, después la raíz, después el resto de los hijos (Clase 5).

### Acumular vs devolver

Hay dos maneras de juntar el resultado, y se pueden usar juntas en un mismo método:

- **Acumular en una lista** pasada por parámetro (`res.add(...)`): para la **respuesta** del ejercicio. Todas las llamadas comparten la misma lista.
- **Devolver con `return`**: para la información que **necesita el padre** para decidir sobre sí mismo.

En *sucursales autosuficientes* el método hace las dos cosas: agrega nombres a `res` y devuelve una suma. La lista es la respuesta del ejercicio; el `int` que devuelve **no aparece en la respuesta**, solo lo usa cada padre.

### Información de varios subárboles

Cuando la decisión depende de **todos** los hijos a la vez (sumarlos, comparar al mayor con el resto, ver si todos cumplen), necesitás guardar lo que devuelve cada uno **antes** de decidir:

```java
int sumaTotal = 0, mayor = Integer.MIN_VALUE;
for (GeneralTree<Integer> hijo : a.getChildren()) {
    int r = auxiliar(hijo, res);   // UNA sola llamada por hijo: guardá el resultado
    sumaTotal += r;
    if (r > mayor) mayor = r;
}
// acá tenés la información de todos los subárboles a la vez
```

Nunca llames dos veces `auxiliar(hijo)` para el mismo hijo (una para sumar y otra para comparar). Recorrés ese subárbol dos veces, y si el método agrega a una lista, agrega los elementos duplicados. Además, los enunciados exigen recorrer la estructura una sola vez.

### Control del Bloque 1, parte B

Para cada caso, ¿mirás o delegás? ¿La decisión va antes o después del `for`?

1. Nodos con al menos un hijo par.
2. Nodos cuyo dato es mayor que la cantidad de hojas que tienen debajo.
3. Nodos que tienen más hijos que su padre (pista: ¿quién sabe cuántos hijos tiene el padre?).
4. Nodos donde **todos** los subárboles de sus hijos tienen la misma altura.

## Patrón A: local (acumular con condición)

Se recorre todo el árbol y, en cada nodo, se decide **solo con lo que se ve desde ahí**: el dato del nodo y sus hijos directos. La recursión sirve únicamente para llegar a todos los nodos y juntar el resultado.

**Cómo reconocerlo.** La condición habla del nodo y, como mucho, de sus **hijos**: "nodos pares con dos hijos", "nodos con exactamente un hijo hoja", "mayor que la suma de sus hijos". No aparecen "descendientes", "subárbol", "padre" ni "camino".

**Ejemplos del material:** contarHojas, numerosPares, diferenciaParesImpares (2026, 1ª fecha, en versión binaria).

### Razonamiento previo

Ejercicio: *devolver la lista de los nodos cuyo dato es mayor que la suma de los datos de sus hijos. Las hojas no se consideran.*

1. ¿Qué devuelve? Una lista de enteros, así que va por parámetro y el privado es `void`.
2. ¿Qué información necesito para decidir? Mi dato y los datos de mis hijos directos. Los **miro**, no delego.
3. ¿Recorro todo? Sí, no hay nada que cortar.
4. ¿Dónde decido? Puede ser antes del `for`, porque no necesito nada que venga de abajo.

### Pseudocódigo

```
procesar(nodo, res):
    si nodo no es hoja:
        suma = 0
        para cada hijo: suma += dato del hijo        ← mirar
        si dato del nodo > suma: agregar a res
    para cada hijo: procesar(hijo, res)              ← delegar (solo para seguir recorriendo)
```

### Java

```java
private static void mayoresQueSusHijos(GeneralTree<Integer> a, List<Integer> res) {
    if (!a.isLeaf()) {
        int suma = 0;
        for (GeneralTree<Integer> hijo : a.getChildren())
            suma += hijo.getData();                       // miro
        if (a.getData() > suma) res.add(a.getData());
    }
    for (GeneralTree<Integer> hijo : a.getChildren())
        mayoresQueSusHijos(hijo, res);                   // delego
}
```

Se puede hacer con un solo `for`, mirando y delegando a la vez. Pero entonces el `add` tiene que ir después del `for` y el orden de la lista cambia a postorden. Si el enunciado no fija el orden, cualquiera de las dos versiones es correcta.

### Análisis de la recursión

- **Caso base:** implícito. En una hoja no hay hijos, el `if` no entra y el `for` no itera, así que la llamada termina sin hacer nada.
- **Qué viaja:** solo la referencia a `res`. Nada sube ni baja.
- **Cómo se construye el resultado:** por efecto, con `add` sobre la lista compartida.

Traza corta:

```
        10
      /    \
     4      9
    / \      \
   1   2      12
```

- **10:** sus hijos suman 4 + 9 = 13, y 10 > 13 es falso.
- **4:** sus hijos suman 1 + 2 = 3, y 4 > 3 es verdadero, así que entra.
- **1 y 2:** son hojas.
- **9:** su hijo suma 12, y 9 > 12 es falso.
- **12:** es hoja.

Resultado: `[4]`.

### Si el resultado es un número

En vez de lista, el privado devuelve `int` y junta lo de cada hijo, igual que `contarNodos`:

```java
int total = (condición) ? a.getData() : 0;
for (GeneralTree<Integer> hijo : a.getChildren())
    total += auxiliar(hijo);
return total;
```

Este `return` **no** convierte el ejercicio en "sube". Solo transporta el total: ningún nodo decide usando lo que le devuelven los hijos.

### Casos borde

- Árbol vacío o `null`: lo resuelve el método público.
- "Las hojas no se consideran": ponelo explícito con `!a.isLeaf()`. Una hoja suma 0 de hijos, y 5 > 0 la haría entrar por error.
- Paridad con negativos: `-3 % 2` da `-1` en Java. Usá `x % 2 == 0` para par y `x % 2 != 0` para impar, nunca `x % 2 == 1`.
- "Un solo hijo" en general es `a.getChildren().size() == 1`. En binario es `a.hasLeftChild() != a.hasRightChild()`.

### Control

Escribí el privado para: *contar los nodos que tienen exactamente un hijo hoja*. Antes del código, respondé las 4 preguntas del razonamiento previo.

## Patrón B: sube (devolver información del subárbol)

Para decidir sobre un nodo hace falta algo de **todo su subárbol**: una suma, una altura, una cantidad. Desde el nodo eso no se ve, así que cada hijo tiene que calcularlo y **devolverlo con `return`**. El nodo decide **después** del `for`, y después le devuelve a su padre lo que el padre necesita.

**Cómo reconocerlo:** "todos sus descendientes", "su subárbol", "altura", "cantidad de hojas que tiene debajo", "profundidad del subárbol".

**Ejemplos del material:** sucursales autosuficientes (2026, 2ª fecha), padre menor (Clase 6), Simular costos (Clase 6), altura (TP3).

### Razonamiento previo, con sucursales autosuficientes

*Una sucursal es autosuficiente si sus paquetes son estrictamente mayores a la suma de los de todos sus descendientes. Las hojas siempre lo son. Devolver los nombres.*

1. **Respuesta del ejercicio:** una lista de nombres. Va por parámetro.
2. **Qué necesito para decidir:** la suma de los descendientes. Viene de abajo, así que tiene que **subir**.
3. **Frase de `f(n)`:** "`f(n)` = total de paquetes del subárbol de n, **incluyendo a n**". Esa frase define el `return`.
4. **Cuándo decido:** después del `for`, cuando ya volvieron todos los hijos.

El punto 3 es donde se cometen la mayoría de los errores. Hay **dos números distintos**:

| Número | Qué es | Para qué se usa |
| --- | --- | --- |
| `sumaDesc` | lo que devolvieron los hijos, sumado | para **decidir** sobre mí |
| `sumaDesc + mis paquetes` | el total de mi subárbol | para **devolverle a mi padre** |

Regla: **se decide con lo de abajo; se devuelve lo de abajo más lo propio.**

### Pseudocódigo

```
f(nodo, res):
    sumaDesc = 0
    para cada hijo: sumaDesc += f(hijo, res)          ← delego y junto
    si nodo es hoja o paquetes(nodo) > sumaDesc: agregar nombre a res
    retornar sumaDesc + paquetes(nodo)                ← lo que necesita mi padre
```

### Java

```java
private static int sumarYDetectar(GeneralTree<Sucursal> a, List<String> res) {
    int sumaDesc = 0;
    for (GeneralTree<Sucursal> hijo : a.getChildren())
        sumaDesc += sumarYDetectar(hijo, res);
    if (a.isLeaf() || a.getData().getPaquetes() > sumaDesc)
        res.add(a.getData().getNombre());
    return sumaDesc + a.getData().getPaquetes();
}
```

`a.isLeaf()` cubre una hoja con 0 paquetes, porque `0 > 0` es falso y el enunciado dice que las hojas siempre son autosuficientes.

### Traza

```
                 Central(50)
              /      |      \
        Norte(30)  Sur(20)  Este(5)
        /      \       \
  NorteA(10) NorteB(15) SurA(60)
```

| Orden | Nodo | `sumaDesc` | ¿Decide que sí? | Devuelve | `res` después |
| --- | --- | --- | --- | --- | --- |
| 1 | NorteA | 0 | hoja → sí | 0 + 10 = 10 | \[NorteA\] |
| 2 | NorteB | 0 | hoja → sí | 15 | \[NorteA, NorteB\] |
| 3 | Norte | 10 + 15 = 25 | 30 > 25 → sí | 25 + 30 = 55 | \[…, Norte\] |
| 4 | SurA | 0 | hoja → sí | 60 | \[…, SurA\] |
| 5 | Sur | 60 | 20 > 60 → no | 60 + 20 = 80 | sin cambios |
| 6 | Este | 0 | hoja → sí | 5 | \[…, Este\] |
| 7 | Central | 55 + 80 + 5 = 140 | 50 > 140 → no | 190 (nadie lo usa) | final |

El orden de las filas es el orden en que **terminan** las llamadas: postorden. Por eso el resultado sale `[NorteA, NorteB, Norte, SurA, Este]`, igual que en el enunciado.

### Información de varios subárboles: cuando hay que combinar distinto

La misma estructura sirve para otras combinaciones. Lo único que cambia es la línea del `for`, la condición y el `return`:

| Necesito | En el `for` | Devuelvo |
| --- | --- | --- |
| suma de descendientes | `s += f(hijo)` | `s + miDato` |
| altura | `max = mayor(max, f(hijo))` | `max + 1` (y 0 en las hojas) |
| hojas debajo | `h += f(hijo)` | `h`, o `1` si soy hoja |
| mínimo del subárbol | `min = menor(min, f(hijo))` | `menor(min, miDato)` |

Si el padre necesita **dos** datos a la vez (por ejemplo, suma y cantidad, para un promedio), un `int` no alcanza. En Java lo directo es devolver un objeto de una clase con dos atributos. Eso **no aparece en el material**; antes de usarlo en el parcial, consultá si lo aceptan.

### Casos borde y errores típicos

- Devolver solo `sumaDesc`, sin el dato propio. Entonces las hojas devuelven 0, todo el árbol devuelve 0, y Sur y Central entran a la lista.
- Sumar el dato propio **adentro** del `for`. Se suma una vez por cada hijo, nunca en las hojas, y además contamina la comparación.
- Decidir antes del `for`. En ese momento `sumaDesc` todavía vale 0.
- Poner el acumulador como parámetro `int`. El padre nunca ve lo que el hijo le sumó.

### Control

1. Con el árbol de la traza, ¿qué devuelve Norte si el `return` fuera `return sumaDesc;`? ¿Qué sucursales quedarían en la lista?
2. Escribí el privado para: *devolver los nodos cuyo dato es igual a la altura de su subárbol*. Primero escribí la frase de `f(n)`.

## Patrón C: baja (información de los ancestros por parámetro)

Un nodo no conoce a su padre ni a sus ancestros. Si la condición los menciona, el padre le tiene que **pasar** esa información al hijo cuando lo llama. El dato viaja hacia abajo como parámetro, y cada llamada recibe su propia copia.

**Cómo reconocerlo:** "mayor que su padre", "suma de sus ancestros", "acumulado desde la raíz", "profundidad" o "nivel" del nodo, "lo que queda" de un valor inicial.

**Ejemplos del material:** Gematría (Clase 6, donde cada llamada le pasa a sus hijos el valor menos su dato), sumAndDif (TP2), y la parte "mayor que su padre" de habitaciones embrujadas.

### Razonamiento previo

Ejercicio: *devolver los nodos cuyo dato es mayor que la suma de todos sus ancestros. La raíz no tiene ancestros: su suma es 0.*

1. **Qué necesito para decidir:** la suma de mis ancestros. Viene de arriba, así que **baja**.
2. **Qué recibo:** `sumaAnc`, la suma de los ancestros **sin incluirme**.
3. **Qué les paso a mis hijos:** para ellos, yo soy un ancestro más. Les paso `sumaAnc + miDato`.
4. **Cuándo decido:** puede ser antes del `for`, porque ya tengo todo lo que necesito al entrar.
5. **Valor inicial:** lo pone el método público en la primera llamada. Acá es 0.

Como en el Patrón B, hay dos números distintos: **lo que recibí** (para decidir sobre mí) y **lo que paso** (para que decidan mis hijos).

### Pseudocódigo y Java

```
f(nodo, sumaAnc, res):
    si dato(nodo) > sumaAnc: agregar a res
    para cada hijo: f(hijo, sumaAnc + dato(nodo), res)
```

```java
private static void mayoresQueAncestros(GeneralTree<Integer> a, int sumaAnc, List<Integer> res) {
    if (a.getData() > sumaAnc) res.add(a.getData());
    for (GeneralTree<Integer> hijo : a.getChildren())
        mayoresQueAncestros(hijo, sumaAnc + a.getData(), res);
}
// llamada inicial, en el público: mayoresQueAncestros(arbol, 0, res);
```

### Traza

```
          3
        /   \
       5     1
      / \     \
     9   7     2
```

| Nodo | Recibe `sumaAnc` | ¿dato > sumaAnc? | Les pasa a sus hijos |
| --- | --- | --- | --- |
| 3 | 0 | 3 > 0 → entra | 3 |
| 5 | 3 | 5 > 3 → entra | 8 |
| 9 | 8 | 9 > 8 → entra | (hoja) |
| 7 | 8 | 7 > 8 → no | (hoja) |
| 1 | 3 | 1 > 3 → no | 4 |
| 2 | 4 | 2 > 4 → no | (hoja) |

Resultado: `[3, 5, 9]`.

Cuando 9 termina y se ejecuta 7, el 7 recibe **8**, no 17. Cada llamada recibe su propia copia del valor, así que lo que hizo el hermano no la afecta. Por eso, con primitivos que bajan, **no hay que deshacer nada al volver**.

### Variante: la profundidad baja

La profundidad de un nodo es la de su padre más 1. Por eso es un dato que baja:

```java
private static void f(GeneralTree<Integer> a, int prof, List<Integer> res) {
    if (a.getData() == prof) res.add(a.getData());
    for (GeneralTree<Integer> hijo : a.getChildren())
        f(hijo, prof + 1, res);
}
// inicial: f(arbol, 0, res)
```

Compará con la altura, que **sube**: la profundidad mira hacia arriba, la altura mira hacia abajo.

### Casos borde y errores típicos

- Pasarle al hijo `sumaAnc` sin sumar el propio dato. Los nietos pierden un ancestro.
- Incluirse en la comparación. Si comparo contra `sumaAnc + miDato`, me estoy contando como ancestro de mí mismo.
- Elegir mal el valor inicial. Para "mayor que su padre", la raíz no tiene padre: decidí qué hacer con ella según el enunciado. En habitaciones embrujadas la raíz no se considera.
- Hacer `sumaAnc += a.getData()` antes del `if` y después pasar `sumaAnc`. Funciona, pero comparás contra un valor que ya te incluye. Calculá lo que pasás **en la llamada**, no modificando lo que recibiste.

### Control

1. En la traza, ¿qué le llega a 2 si en el código se pasa `sumaAnc` en vez de `sumaAnc + a.getData()`? ¿Cambia el resultado?
2. Escribí el privado para: *devolver los nodos cuyo dato es mayor que el de su padre*. ¿Qué parámetro baja y qué valor inicial le ponés para que la raíz no entre?

## Patrón D: sube y baja combinados

Hay condiciones que miran hacia arriba **y** hacia abajo a la vez. Se resuelven con los dos mecanismos en el mismo método:

- lo que viene de arriba entra como **parámetro**;
- lo que viene de abajo vuelve con **`return`**;
- lo de los hijos directos se **mira**.

Cada parte de la condición se clasifica por separado.

**Ejemplo del material:** habitaciones embrujadas (2026, flotante), que combina baja con local. La versión de esta sección cambia "hijas" por "descendientes", así que combina baja con sube.

### Cómo descomponer la condición

Ejercicio: *devolver los nodos (que no sean raíz ni hoja) cuyo dato es mayor que el de su padre y menor que la suma de **todos sus descendientes**.*

| Parte de la condición | ¿De dónde viene? | Mecanismo |
| --- | --- | --- |
| no es raíz | de arriba (¿tengo padre?) | parámetro, o valor inicial especial |
| no es hoja | del nodo | mirar: `!a.isLeaf()` |
| mayor que su padre | de arriba | parámetro `datoPadre` |
| menor que la suma de descendientes | de abajo | `return` de los hijos |

Con la tabla armada, el método sale casi solo:

- **Firma:** recibe `datoPadre` y devuelve `int`, la suma de su subárbol.
- **A cada hijo le pasa** su propio dato.
- **Decide después del `for`**, porque necesita la suma de abajo.

### Java

```java
private static int embrujadosDesc(GeneralTree<Integer> a, int datoPadre, List<Integer> res) {
    int sumaDesc = 0;
    for (GeneralTree<Integer> hijo : a.getChildren())
        sumaDesc += embrujadosDesc(hijo, a.getData(), res);   // bajo mi dato, junto lo que sube
    if (!a.isLeaf() && a.getData() > datoPadre && a.getData() < sumaDesc)
        res.add(a.getData());
    return sumaDesc + a.getData();                              // el total de mi subárbol
}
// inicial: embrujadosDesc(arbol, Integer.MAX_VALUE, res);
```

El `Integer.MAX_VALUE` inicial hace que la raíz nunca cumpla "mayor que su padre", y así queda excluida sin un parámetro extra. Si preferís algo más explícito, pasá un `boolean esRaiz`. Las dos opciones son correctas; lo importante es que la decisión sea visible para quien corrige.

### Traza

```
            5
          /   \
        12     9
       /  \     \
      4    10    2
```

| Nodo | Recibe `datoPadre` | `sumaDesc` | ¿Cumple? | Devuelve |
| --- | --- | --- | --- | --- |
| 4 | 12 | 0 | hoja → no | 4 |
| 10 | 12 | 0 | hoja → no | 10 |
| 12 | 5 | 14 | 12 > 5 y 12 < 14 → **sí** | 26 |
| 2 | 9 | 0 | hoja → no | 2 |
| 9 | 5 | 2 | 9 < 2 falso → no | 11 |
| 5 | MAX\_VALUE | 37 | 5 > MAX falso → no | 42 |

Resultado: `[12]`.

Fijate que en la tabla aparece primero 4 y no 5. Las filas están en el orden en que cada llamada **decide**, que es después de que volvieron sus hijos. Las llamadas **empiezan** en preorden (5, 12, 4…) pero **deciden** en postorden.

### Cuándo la parte de abajo no necesita `return`

En habitaciones embrujadas la condición es "menor que la suma de sus habitaciones **hijas**". Esa suma se arma **mirando** los hijos, sin delegar. El `return` no hace falta y el privado puede ser `void`. Es justamente lo que vas a escribir en el control.

### Casos borde y errores típicos

- Olvidar excluir la raíz o las hojas cuando el enunciado lo pide.
- Pasarle al hijo el `datoPadre` que recibiste en lugar de **tu** dato. El hijo terminaría comparando contra su abuelo.
- Mezclar las dos direcciones en una sola variable. Lo que bajó y lo que subió son cosas distintas: usá dos nombres.

### Control

Escribí completo, con la clase `Habitacion`, el ejercicio de **habitaciones embrujadas**:

> no es raíz; no es hoja; tiene más fantasmas que su habitación padre; y tiene menos que la suma de los fantasmas de sus habitaciones **hijas**. Devolver los nombres.

Antes del código, armá la tabla de descomposición de la condición.

## Patrón E: caminos de la raíz a una hoja

La respuesta es un **camino**: la lista ordenada de los nodos desde la raíz hasta una hoja. Se lleva una lista `actual` con el camino que se está recorriendo. Al entrar a un nodo se le hace `add`; al salir, `remove(size-1)`. Eso es el **backtracking**: deshacer el paso para probar el hermano siguiente.

Hay dos variantes, y el enunciado dice cuál es:

| El enunciado dice… | Variante | Recorrido | Estructura |
| --- | --- | --- | --- |
| "el más largo", "el de mayor costo" | **el mejor camino** | todo el árbol | `for` + guardar el mejor |
| "el primero", "terminar apenas encuentre" | **el primer camino** | se corta | `while` + bandera |

**Ejemplos del material:** caminoAHojaMasLejana (TP3), camino filtrado de 0/1 (TP3), Princesa (Clase 6), caminos alternantes (2025, temas 1 a 4).

### Por qué la lista sí hay que deshacerla

Con un `int` que baja no hay que deshacer nada, porque cada llamada tiene su copia. Con la lista `actual` es al revés: **todas las llamadas comparten la misma lista**. Si al terminar de recorrer el subárbol de B no sacás a B, cuando entres a su hermano C la lista va a decir `[A, B, C]`, que no es un camino.

### Variante 1: el mejor camino

Ejercicio (2025, tema 1): *devolver el camino raíz–hoja más largo en el que los valores alternan paridad (par, impar, par… o al revés). Si hay empate, el primero de izquierda a derecha.*

Razonamiento previo:

1. **Respuesta:** una lista, el mejor camino. Va por parámetro (`mejor`).
2. **Estado de trabajo:** `actual`, compartida y con backtracking.
3. **Filtro:** solo bajo a un hijo si su paridad es distinta de la mía. Eso se mira antes de llamar.
4. **Cuándo evalúo:** al llegar a una **hoja**, que es donde termina un camino completo.
5. **Empate:** "el primero" se resuelve con `>` estricto, así un camino igual de largo no reemplaza al anterior.

```java
private static void buscar(GeneralTree<Integer> a, List<Integer> actual, List<Integer> mejor) {
    actual.add(a.getData());                                  // entro
    if (a.isLeaf()) {
        if (actual.size() > mejor.size()) {                   // > estricto: gana el primero
            mejor.clear();
            mejor.addAll(actual);                             // COPIO, no asigno
        }
    } else {
        for (GeneralTree<Integer> hijo : a.getChildren())
            if ((hijo.getData() % 2 == 0) != (a.getData() % 2 == 0))  // miro antes de delegar
                buscar(hijo, actual, mejor);
    }
    actual.remove(actual.size() - 1);                         // salgo: backtracking
}
```

La condición compara si cada uno **es par**, no los restos. Comparar `hijo.getData() % 2 != a.getData() % 2` falla con negativos: `-3 % 2` da `-1` y `3 % 2` da `1`, así que dos impares parecerían alternar.

#### Traza

```
          2
        /   \
       3     5
      / \     \
     4   7     8
     |
     9
```

| Paso | Acción | `actual` | `mejor` |
| --- | --- | --- | --- |
| 1 | entro a 2 | \[2\] | \[\] |
| 2 | 3 es impar y 2 par: entro | \[2, 3\] | \[\] |
| 3 | 4 alterna: entro | \[2, 3, 4\] | \[\] |
| 4 | 9 alterna: entro; es hoja y 4 > 0, copio | \[2, 3, 4, 9\] | \[2, 3, 4, 9\] |
| 5 | salgo de 9, salgo de 4 | \[2, 3\] | igual |
| 6 | 7 es impar como 3: **no entro** | \[2, 3\] | igual |
| 7 | salgo de 3 | \[2\] | igual |
| 8 | 5 alterna: entro; 8 alterna: entro; es hoja, 3 > 4 falso | \[2, 5, 8\] | igual |
| 9 | salgo de 8, de 5, de 2 | \[\] | **\[2, 3, 4, 9\]** |

En el paso 5, si no existiera el `remove`, `actual` seguiría siendo `[2, 3, 4, 9]` al probar el 7, y después el 5 se agregaría detrás del 9.

#### Si el criterio es un costo y no la longitud

Con "mayor costo" (2025, tema 2) hay que comparar sumas. El costo del camino actual se puede **bajar** como parámetro `int`, que no hace falta deshacer. Pero el **mejor costo encontrado** tiene que sobrevivir entre ramas, y un `int` parámetro no lo logra. Hay dos opciones:

- **Devolverlo y reasignarlo:** `max = buscar(hijo, actual, mejor, suma, max);` y al final `return max;`. Es lo que hizo la resolución de alumno del tema 2.
- **Recalcularlo:** sumar los elementos de `mejor` cuando hace falta comparar. Es más lento, pero sigue siendo un solo recorrido del árbol.

### Variante 2: el primer camino que cumple (con corte)

Ejercicio: *devolver el primer camino raíz–hoja, de izquierda a derecha, en el que todos los valores son pares. Terminar apenas se encuentre.*

El privado devuelve `boolean`: "encontré un camino válido por acá". Ese `true` sube y frena el `while` de cada ancestro.

```java
private static boolean primerCamino(GeneralTree<Integer> a, List<Integer> camino) {
    camino.add(a.getData());
    if (a.isLeaf()) return true;                     // llegué a una hoja: camino completo
    boolean encontre = false;
    Iterator<GeneralTree<Integer>> it = a.getChildren().iterator();
    while (it.hasNext() && !encontre) {              // estilo cátedra: while, no break
        GeneralTree<Integer> hijo = it.next();
        if (hijo.getData() % 2 == 0)
            encontre = primerCamino(hijo, camino);
    }
    if (!encontre) camino.remove(camino.size() - 1); // solo deshago si fracasé
    return encontre;
}
// en el público: si la raíz cumple, llamo; si devuelve false, la lista ya quedó vacía
```

Diferencias con la variante 1:

- **Se deshace solo si fracasé.** Si encontré, el camino tiene que quedar armado en la lista.
- **Una sola lista.** No hay `mejor`, porque el primero que se encuentra es la respuesta.
- **Callejón sin salida.** Un nodo interno cuyos hijos no cumplen ninguno devuelve `false`. No es un camino válido porque no llegó a una hoja.

En la Clase 6, la cátedra resuelve Princesa (v1) con `while (it.hasNext() && camino.isEmpty())`: usa la propia lista resultado como bandera de "ya encontré". Es la misma idea con otra forma.

### Casos borde y errores típicos

- **`mejor = actual;` en vez de `mejor.addAll(actual)`.** Las dos variables quedan apuntando a la misma lista, y los `remove` siguientes vacían la respuesta. Además, asignar un parámetro no cambia la lista del que llamó.
- **Evaluar en cualquier nodo y no solo en las hojas.** Eso considera caminos que no terminan en una hoja.
- **`remove` de un dato y no de una posición.** Con `List<Integer>`, `camino.remove(a.getData())` con un `int` borra **por posición**. Usá siempre `camino.remove(camino.size() - 1)`.
- **La raíz no cumple la condición.** Decidí en el público qué se devuelve (normalmente, la lista vacía).
- **Empate:** `>` se queda con el primero; `>=` se queda con el último.

### Control

1. En la traza, ¿qué tendría `mejor` al final si la comparación fuera `>=` y el árbol tuviera otro camino válido de largo 4 a la derecha?
2. En la variante 2, ¿por qué el `remove` va dentro de `if (!encontre)`? ¿Qué se devolvería si estuviera afuera, siempre?
3. Clasificá el tema 4 de 2025 (*primer camino alternante "termina en 0 / no termina en 0"*): ¿variante 1 o 2? ¿Cuál es el filtro que mirás antes de bajar a un hijo?

## Patrón F: recorrido por niveles

Cuando la respuesta depende del **nivel** (la profundidad) de los nodos, o pide "el más cercano a la raíz", se recorre por capas con una **cola**. No es recursivo: la cola reemplaza a la pila de llamadas. La cátedra marca el fin de cada nivel encolando un `null` (Clase 6, imágenes de un nivel).

**Cómo reconocerlo:** "nivel", "por niveles", "ancho", "el nivel con…", "el más cercano a la raíz o a la entrada".

**Ejemplos del material:** imágenes de un nivel y Tesoro (Clase 6), entreNiveles, ancho y promedio por nivel (TP3), primer nivel donde todos tienen al menos `num` hijos (2024, tema 2), Tesoro más cercano (2025, Programación III).

### Por qué "el más cercano" es por niveles

En preorden, el primer nodo que aparece es el **más a la izquierda**, aunque esté muy abajo. Por niveles se visita completa la profundidad 0, después la 1, y así. El primero que cumple la condición es seguro el de **menor profundidad**.

### El esqueleto con `null` separador

```java
Queue<GeneralTree<Integer>> cola = new Queue<>();
cola.enqueue(arbol);
cola.enqueue(null);                       // fin del nivel 0
int nivel = 0;
while (!cola.isEmpty() /* && !corte */) {
    GeneralTree<Integer> a = cola.dequeue();
    if (a != null) {
        // (1) proceso el nodo a, que está en "nivel"
        for (GeneralTree<Integer> hijo : a.getChildren())
            cola.enqueue(hijo);             // los hijos van al nivel siguiente
    } else {
        // (2) terminó el nivel: evalúo lo acumulado y lo reinicio
        if (!cola.isEmpty()) {              // si quedan nodos, son todos del nivel siguiente
            cola.enqueue(null);
            nivel++;
        }
    }
}
```

Cuando sale un `null`, todos los nodos de ese nivel ya salieron y todos sus hijos ya entraron. Por eso, si la cola no está vacía, lo que queda es exactamente el nivel siguiente, y se le pone su propio `null` al final.

El `if (!cola.isEmpty())` evita un bucle infinito. Sin él, el último `null` encolaría otro `null` para siempre.

### Ejemplo: el nivel con mayor suma

```java
public static int nivelMayorSuma(GeneralTree<Integer> arbol) {
    if (arbol == null || arbol.isEmpty()) return -1;
    Queue<GeneralTree<Integer>> cola = new Queue<>();
    cola.enqueue(arbol);
    cola.enqueue(null);
    int nivel = 0, suma = 0, mejorSuma = Integer.MIN_VALUE, mejorNivel = -1;
    while (!cola.isEmpty()) {
        GeneralTree<Integer> a = cola.dequeue();
        if (a != null) {
            suma += a.getData();
            for (GeneralTree<Integer> hijo : a.getChildren())
                cola.enqueue(hijo);
        } else {
            if (suma > mejorSuma) { mejorSuma = suma; mejorNivel = nivel; }
            suma = 0;                                       // reinicio para el nivel siguiente
            if (!cola.isEmpty()) { cola.enqueue(null); nivel++; }
        }
    }
    return mejorNivel;
}
```

Traza sobre este árbol:

```
          1
       /  |  \
      2   3   4
     / \       \
    5   6       7
```

| Sale de la cola | Qué se hace | Cola después (frente a la izquierda) | `suma` | `nivel` |
| --- | --- | --- | --- | --- |
| — | inicio | 1, null | 0 | 0 |
| 1 | suma 1, encola 2, 3, 4 | null, 2, 3, 4 | 1 | 0 |
| null | 1 es la mejor; reinicia; encola null | 2, 3, 4, null | 0 | 1 |
| 2 | suma 2, encola 5, 6 | 3, 4, null, 5, 6 | 2 | 1 |
| 3 | suma 3 | 4, null, 5, 6 | 5 | 1 |
| 4 | suma 4, encola 7 | null, 5, 6, 7 | 9 | 1 |
| null | 9 > 1: mejor nivel 1; reinicia; encola null | 5, 6, 7, null | 0 | 2 |
| 5, 6, 7 | suman | null | 18 | 2 |
| null | 18 > 9: mejor nivel 2; la cola quedó vacía | (vacía) | 0 | 2 |

Resultado: nivel 2.

### Con corte: el primer nivel que cumple

Si el enunciado pide "el primer nivel donde…" o "el más cercano", se agrega una bandera a la condición del `while`:

```java
boolean encontre = false, todosCumplen = true;
while (!cola.isEmpty() && !encontre) {
    GeneralTree<Integer> a = cola.dequeue();
    if (a != null) {
        if (/* a NO cumple */) todosCumplen = false;
        for (GeneralTree<Integer> hijo : a.getChildren()) cola.enqueue(hijo);
    } else {
        if (todosCumplen) encontre = true;   // "nivel" es la respuesta
        else {
            todosCumplen = true;              // reinicio para el nivel siguiente
            if (!cola.isEmpty()) { cola.enqueue(null); nivel++; }
        }
    }
}
```

Para "el primer nodo más cercano que cumple" ni siquiera hace falta el `null`: el primero que sale de la cola y cumple es la respuesta. El `null` solo hace falta cuando necesitás saber **en qué nivel** estás o cerrar una cuenta por nivel.

**Bloqueos** (Tesoro): si un nodo no deja pasar, **no se encolan sus hijos**. Así nunca se visitan.

### Casos borde y errores típicos

- Olvidar el `if (!cola.isEmpty())` antes de encolar el `null`: bucle infinito.
- Olvidar reiniciar el acumulador del nivel (`suma = 0`, `todosCumplen = true`) al procesar el `null`.
- Evaluar el nivel cuando sale un nodo y no cuando sale el `null`. Se evalúa con el nivel a medio procesar.
- Usar preorden para "el más cercano". Encuentra el de más a la izquierda, que puede estar más abajo.
- Pedir `dequeue` sin comprobar que la cola no esté vacía: lo hace la condición del `while`.

### Control

1. En la traza, ¿qué pasaría si al procesar el `null` no se hiciera `suma = 0`? ¿Qué nivel devolvería?
2. Escribí el esqueleto (sin la clase) para el Tesoro de 2025: *el "Tesoro" más cercano a la "Entrada"; las cámaras "Bloqueo" no dejan avanzar; terminar apenas se encuentre*. ¿Necesitás el `null`?

## Patrón G: búsqueda y verificación con corte

Son recorridos que pueden **terminar antes** de visitar todo el árbol. La respuesta es un `boolean` o un nodo, y sube con `return`. El corte se hace con un `while` cuya condición incluye "todavía no tengo la respuesta".

| Forma | Pregunta | Valor inicial | Corta cuando… |
| --- | --- | --- | --- |
| Verificación | ¿**todos** los nodos cumplen? | `true` | uno no cumple |
| Búsqueda | ¿**existe** uno que cumple? ¿cuál es? | `false` o `null` | lo encuentra |

**Cómo reconocerlo:** "verificar si", "determinar si el árbol es…", "es ancestro", "buscar", "una vez encontrado no debe continuar".

**Ejemplos del material:** esAncestro, esDeSeleccion y creciente (TP3), abeto navideño (Clase 5), Simular costos y Princesa (Clase 6).

### Verificación: "todos cumplen"

Ejercicio: *verificar que todo nodo interno sea mayor que cada uno de sus hijos.*

Razonamiento previo:

- **`f(n)`** = "el subárbol de n cumple la propiedad".
- **Caso base:** una hoja cumple, porque no tiene hijos con quién compararse.
- **Caso recursivo:** n cumple si se cumple su relación con cada hijo (eso se mira) **y** cada subárbol hijo cumple (eso se delega).
- **Corte:** apenas algo falla, no hace falta mirar más.

```java
private static boolean esDecreciente(GeneralTree<Integer> a) {
    boolean ok = true;
    Iterator<GeneralTree<Integer>> it = a.getChildren().iterator();
    while (it.hasNext() && ok) {
        GeneralTree<Integer> hijo = it.next();
        ok = a.getData() > hijo.getData()      // miro la relación con el hijo
             && esDecreciente(hijo);            // delego: ¿el subárbol del hijo cumple?
    }
    return ok;
}
```

El `&&` de Java también corta: si `a.getData() > hijo.getData()` es falso, `esDecreciente(hijo)` **no se llama**. Ese subárbol no se recorre.

Traza con un fallo:

```
          9
        /   \
       5     8
      / \     \
     3   6     2
```

1. 9 > 5, así que delega en 5.
2. 5 > 3, delega en 3, que es hoja y devuelve `true`.
3. 5 > 6 es falso: `ok = false`, el `while` de 5 corta y **5 devuelve `false`**.
4. En 9, `ok` queda `false` y el `while` corta: **8 y 2 nunca se visitan**.
5. Resultado: `false`.

### Búsqueda: devolver lo que se encontró

```java
private static GeneralTree<Integer> buscar(GeneralTree<Integer> a, int x) {
    if (a.getData() == x) return a;                   // lo encontré: corto acá
    GeneralTree<Integer> res = null;
    Iterator<GeneralTree<Integer>> it = a.getChildren().iterator();
    while (it.hasNext() && res == null)               // sigo mientras no lo encuentre
        res = buscar(it.next(), x);
    return res;                                       // el nodo, o null si no está en este subárbol
}
```

Con esto, *esAncestro(x, y)* se arma componiendo dos búsquedas: primero se busca el nodo x; después se busca y **dentro de los subárboles de los hijos de x** (no en x mismo, porque un nodo no es ancestro propio de sí mismo).

### Casos borde y errores típicos

- **Recorrer todo aunque ya se sepa la respuesta.** Con `for` no hay corte; si el enunciado lo pide, pierde puntos.
- **Usar `return` adentro de un `for` en vez de `while`.** Funciona en Java, pero la cátedra pide `while` con la condición de corte (Clase 6).
- **Pisar un `true` con el resultado del hermano siguiente:** `encontre = buscar(hijo)` en un `for` sin corte hace que un `false` posterior borre un `true` anterior.
- **Comparar dos `Integer` con `==`.** Si los dos lados son `Integer` (por ejemplo, `a.getData() == hijo.getData()`), se comparan referencias y puede fallar con valores fuera de -128 a 127. Usá `equals`, o asegurate de que un lado sea `int`.
- **Elegir mal el caso base de la verificación.** Una hoja suele cumplir "todos"; un árbol vacío depende del enunciado.

### Control

1. En la traza, ¿cuántos nodos se visitan en total? ¿Qué nodos se visitarían si el `while` fuera un `for` (y la línea fuera `ok = ok && …`)?
2. Escribí `esAncestro(GeneralTree<Integer> arbol, int x, int y)` usando `buscar`, con corte.

## Patrón H: dos árboles en paralelo

Cuando hay que comparar dos árboles **nodo por nodo en la misma posición**, la función recibe un nodo de cada uno y baja por los dos a la vez: el hijo i de uno con el hijo i del otro. Casi siempre es una verificación con corte (Patrón G) que se hace sobre dos árboles.

**Cómo reconocerlo:** el método recibe **dos** árboles: "es prefijo de", "tienen la misma forma", "es inferior a".

**Ejemplos del material:** esPrefijo (TP2, binario) y esInferiorProfundo (2024, 16/11, sobre árboles generales).

### Razonamiento previo

Ejercicio: *determinar si dos árboles generales tienen exactamente la misma forma (sin mirar los datos).*

- **`f(a, b)`** = "los subárboles de a y b tienen la misma forma".
- **Lo que se mira en el momento:** que tengan la misma cantidad de hijos.
- **Caso recursivo:** cada par de hijos en la misma posición tiene que tener la misma forma.
- **Corte:** apenas un par falla.

### Java

```java
private static boolean mismaForma(GeneralTree<Integer> a, GeneralTree<Integer> b) {
    List<GeneralTree<Integer>> ha = a.getChildren();
    List<GeneralTree<Integer>> hb = b.getChildren();
    if (ha.size() != hb.size()) return false;          // miro: distinta cantidad de hijos
    boolean ok = true;
    int i = 0;
    while (ok && i < ha.size()) {                      // recorro los dos a la par, con corte
        ok = mismaForma(ha.get(i), hb.get(i));
        i++;
    }
    return ok;
}
```

Se recorre por índice porque hay que emparejar posiciones. Un for-each sobre los hijos de uno no te da el hijo correspondiente del otro.

### Variantes

- **"Es prefijo" o "está contenido en":** el primero puede tener **menos** hijos que el segundo. Se cambia `!=` por `>` y se recorre hasta la cantidad del más chico.
- **Comparar datos:** se agrega `a.getData()` contra `b.getData()` en la parte que se mira, antes del `while`. Con `Integer` en los dos lados, usá `equals` o la comparación `<` o `>`, nunca `==`.

### Casos borde

- Uno de los dos es `null` o vacío. Decidilo en el método público, según lo que diga el enunciado.
- `get(i)` sobre una lista más corta lanza una excepción. Controlá los tamaños **antes** de indexar.

### Control

¿Qué cambiás en `mismaForma` para responder *"todo nodo de a es menor que el nodo de b en la misma posición, y a tiene la misma forma que b"*?

## Patrón I: construir un árbol nuevo

Es un Patrón B en el que lo que sube es un **árbol**: cada llamada devuelve la versión nueva de su subárbol, y el nodo arma su copia colgándole las copias de sus hijos.

**Cómo reconocerlo:** "devuelva un nuevo árbol", "con la misma estructura", "no modificar el árbol original".

**Ejemplos del material:** espejo, sumAndDif y Transformación (TP2); árbol de nietos (2025, 2ª fecha); hijo izquierdo con la suma del padre (2024, 2ª fecha). Los dos de parcial fueron binarios.

```java
private static BinaryTree<Integer> copiar(BinaryTree<Integer> a) {
    BinaryTree<Integer> nuevo = new BinaryTree<>(/* valor nuevo del nodo */);
    if (a.hasLeftChild())  nuevo.addLeftChild(copiar(a.getLeftChild()));
    if (a.hasRightChild()) nuevo.addRightChild(copiar(a.getRightChild()));
    return nuevo;                                  // le devuelvo a mi padre MI árbol nuevo
}
```

El valor nuevo de cada nodo sale de algún otro patrón:

- **Nietos** (2025): se **mira** a los hijos de los hijos. Es local.
- **Suma con el padre** (2024): el dato del padre **baja** por parámetro.

Errores típicos:

- Modificar el árbol original en vez de crear nodos con `new`.
- Colgar el hijo viejo (`addLeftChild(a.getLeftChild())`) en vez de su copia.
- Romper la estructura: el nuevo árbol tiene que tener un hijo exactamente donde el original lo tiene.

## De árbol general a binario

Los patrones son los mismos. Solo cambia cómo se recorre a los hijos.

| En árbol general | En árbol binario |
| --- | --- |
| `for (GeneralTree<T> hijo : a.getChildren())` | `if (a.hasLeftChild()) …` y `if (a.hasRightChild()) …` |
| `a.getChildren().size() == 2` | `a.hasLeftChild() && a.hasRightChild()` |
| `a.getChildren().size() == 1` | `a.hasLeftChild() != a.hasRightChild()` |
| corte con `while` + `Iterator` | `if (!encontre && a.hasRightChild())` después de probar la izquierda |
| encolar los hijos (niveles) | encolar el izquierdo y el derecho, si existen |
| dos árboles: hijo i con hijo i | izquierdo con izquierdo, derecho con derecho |

La cátedra pregunta siempre `hasLeftChild()` antes de `getLeftChild()` (Clase 4).

## Cómo reconocer el patrón en un enunciado nuevo

Antes de escribir una línea de código, el enunciado se recorre con cuatro preguntas en este orden. La última es la que más se equivoca: dónde está la información que hace falta para decidir sobre un nodo.

*Diagram: Lo primero que define el patrón es de dónde viene la información (elegir el patrón · 4 preguntas, 8 patrones)*

sí\
sí\
sí\
no\
no\
no\
¿Recibe dos árboles?\
¿Pide un nivel o «el más cercano»?\
¿La respuesta es un camino raíz–hoja?\
Para decidir sobre un nodo, ¿qué necesitás?\
H · Dos árboles en paralelo · hijos por índice; while para cortar\
F · Por niveles · cola con null; while si hay que cortar\
E · Caminos con backtracking · el mejor → for · el primero → while\
A · Local · solo el nodo · y sus hijos directos\
B · Sube (return) · todos sus · descendientes\
C · Baja (parámetro) · datos de · sus ancestros\
D · Sube + baja · ancestros · y descendientes\
Siempre, además: ¿se puede cortar antes de recorrer todo? → while con bandera (Patrón G). · ¿Hay que elegir entre candidatos? → guardar el mejor; empate «el primero» → comparar con >.

Las tres primeras preguntas miran la **forma** del enunciado. La cuarta mira la **condición**, y conviene descomponerla parte por parte, como en el Patrón D: una condición puede tener una parte local, otra que baja y otra que sube.

### El procedimiento completo, en el parcial

1. **Subrayá qué devuelve:** número, boolean, lista de datos, camino o nodo.
2. **Recorré el diagrama** y anotá el patrón.
3. **Descomponé la condición** en una tabla: cada parte, de dónde viene y con qué mecanismo se obtiene.
4. **Respondé corte y empate:** ¿se puede terminar antes? ¿qué pasa si hay dos candidatos iguales?
5. **Escribí la frase de `f(n)`** y el caso base. Recién ahí, el código.
6. **Verificá con el ejemplo del enunciado** haciendo la traza a mano. Los ejemplos de la cátedra están pensados para detectar errores de orden y de empate.

### Frases que delatan el patrón

| Frase del enunciado | Patrón |
| --- | --- |
| "nodos con dos hijos", "hojas", "par/impar", "suma de sus **hijos**" | A · local |
| "todos sus **descendientes**", "su subárbol", "altura", "hojas que tiene debajo" | B · sube |
| "mayor que su **padre**", "suma de sus ancestros", "acumulado desde la raíz", "profundidad" | C · baja |
| una condición que mira al padre **y** a los descendientes | D · sube + baja |
| "camino desde la raíz hasta una hoja", "devuelva el camino" | E · caminos |
| "nivel", "ancho", "por niveles", "más cercano" | F · niveles |
| "verificar si", "determinar si", "una vez encontrado no debe continuar" | G · corte |
| el método recibe dos árboles | H · dos árboles |

### Los Ejercicios 1 de los parciales, clasificados

| Parcial | Árbol | Qué pide | Patrón |
| --- | --- | --- | --- |
| **2026, redictado, 1ª fecha (10/10)** | **binario** | **estaciones críticas: no raíz, no hoja, un solo hijo y caudal mayor que el acumulado desde la Central** | **C + A** |
| 2026, flotante (08/08) | general | habitaciones embrujadas (más que su padre, menos que la suma de sus hijas) | C + A |
| 2026, 2ª fecha (11/07) | general | sucursales autosuficientes (más que todos sus descendientes) | B |
| 2026, 1ª fecha, tema 2 (09/05) | binario | pares en hojas − impares internos con dos hijos | A |
| 2026, 1ª fecha, tema 1 (09/05) | binario | pares con dos hijos − impares con un hijo | A |
| 2025, 3ª fecha (07/08) | general | buscar un panel, repartir la energía entre los hijos y devolver la mínima que llega a una hoja, descartando ramas inactivas | G + C + B |
| 2025, 2ª fecha (05/07) | binario | nuevo árbol con la cantidad de nietos de cada nodo | I + A |
| 2025, 1ª fecha, temas 1, 2 y 4 (10/05) | general | caminos alternantes (más largo, mayor costo, primero) | E |
| 2025, Programación III (28/04) | general | Tesoro más cercano y accesible | F con corte |
| 2024, recuperatorio (07/12) | general | estrategia de neumáticos: la rama de menor tiempo | E · mejor (costo) |
| 2024, 16/11 | dos generales | esInferiorProfundo | H |
| 2024, 2ª fecha (29/06) | binario | nuevo árbol: cada hijo izquierdo vale lo suyo más lo del padre | I + C |
| 2024, 1ª fecha, temas 1 y 2 (15/06) | general | primer camino / primer nivel donde todos tienen al menos `num` hijos | E / F |
| 2023, recuperatorio (28/10) | binario | sumAndDif: nuevo árbol con la suma desde la raíz y la diferencia con el padre | I + C |
| 2023, 1ª fecha, tema 2 (06/05) | binario | isTwoTree: buscar `num` y comparar cuántos nodos con dos hijos hay en cada rama | G + B |
| 2022, redictado (15/10) | binario | primer camino con al menos `min` pares | E · primero |

Entre 2023 y 2026 hubo 18 Ejercicios 1 de árboles: 11 sobre árbol general y 7 sobre binario. Tres fechas de recuperación seguidas (recuperatorio 2023, 2ª fecha 2024 y 2ª fecha 2025) pidieron construir un árbol binario nuevo (Patrón I); en 2026 la 2ª fecha pasó a árbol general (Patrón B). Las demás fechas de recuperación fueron generales con patrones combinados (C + A, G + C + B, E con costo). Para el recuperatorio hay que tener firmes **A, B, C, E e I**.

## Errores frecuentes y cómo detectarlos

Los cuatro primeros son los que más hay que vigilar.

| Síntoma | Causa | Cómo detectarlo antes de entregar |
| --- | --- | --- |
| Pensás que hay **un solo acumulador** compartido por todo el recorrido | cada llamada crea sus propias variables locales | en la traza, anotá una columna por llamada, no una sola |
| El `return` devuelve solo lo de los hijos | se confunde "con qué decido" con "qué necesita mi padre" | probá con una hoja: si devuelve 0, a nadie le llega su dato |
| Clasificás "hijos" como "descendientes", o al revés | no te preguntaste hasta dónde hay que mirar | ¿se resuelve con `hijo.getData()`, sin llamar a la recursión? Entonces es local |
| Copiás la plantilla sin adaptarla (`metodo`, `X`, `combinar`) | la plantilla tiene huecos a completar | releé la firma del enunciado y buscá nombres que no existen |
| Un `int` acumulador como parámetro | los primitivos se copian | un `int` parámetro solo puede **bajar** información |
| El dato propio se suma adentro del `for` | se mezclan lo que se junta y lo que se devuelve | el dato propio va **una** vez, fuera del `for` |
| Se decide antes del `for` con información de abajo | en ese momento la suma todavía vale 0 | si la condición usa algo que viene de los hijos, va después del `for` |
| `mejor = actual` en un camino | se copia la referencia, no la lista | siempre `mejor.clear(); mejor.addAll(actual);` |
| Falta el `remove(size-1)` | la lista del camino es compartida | en la traza, el segundo camino tiene nodos del primero |
| `for` cuando el enunciado pide cortar | el `for` no se detiene | buscá en el enunciado "primero" o "no debe continuar" |
| `x % 2 == 1` para impar | con negativos da -1 | usá `x % 2 != 0` |
| `==` entre dos `Integer` | compara referencias | usá `equals` o asegurate de que un lado sea `int` |
| No se trata el árbol vacío o `null` | el público llama directo al privado | primera línea del público: `if (arbol != null && !arbol.isEmpty())` |
| Falta la clase auxiliar (`Sucursal`, `Habitacion`) | se olvida que el enunciado la pide | "Deberá definir e implementar la clase…" vale puntos |
| El orden de la lista no coincide con el ejemplo | el `add` está en preorden y el ejemplo está en postorden, o al revés | compará tu traza con el resultado del ejemplo |

### La traza de 2 minutos antes de entregar

1. Dibujá el árbol del ejemplo del enunciado.
2. Escribí en cada nodo lo que **recibe** (si baja algo) y lo que **devuelve** (si sube algo).
3. Marcá qué nodos entran a la respuesta y en qué orden.
4. Compará con el resultado del enunciado. Si no coincide, el error casi siempre está en el `return` o en dónde va el `add`.

## Ejercicios graduados y autoevaluación

Los ejercicios van de menor a mayor dificultad. No pases de nivel si fallaste uno del nivel anterior. Cada uno se resuelve en papel, con la traza, antes de mirar el desplegable. El desplegable dice **qué tiene que tener** la solución, no la solución.

### Nivel 1: recursión pura

- [ ] 1\. Sumar todos los valores del árbol.
- [ ] 2\. Contar los nodos que tienen exactamente dos hijos.
- [ ] 3\. Calcular la altura.

* Qué tiene que tener (nivel 1)

  Un privado que devuelve `int`, un `for` que junta lo de cada hijo y un `return` que incluye al nodo. En la altura, caso base `0` en la hoja y `1 + máximo` en los demás. En el 2, la condición es `a.getChildren().size() == 2`, que es local.

### Nivel 2: local o sube

- [ ] 4\. Contar los nodos que tienen exactamente un hijo hoja.
- [ ] 5\. Devolver los nodos cuyo dato es igual a la cantidad de hojas que tienen debajo.
- [ ] 6\. Devolver los nodos cuyo dato es mayor que la altura de su subárbol.

* Qué tiene que tener (nivel 2)
  - **4 es local:** se cuentan los hijos con `hijo.isLeaf()` sin usar el resultado de la recursión.
  - **5 sube:** cada llamada devuelve las hojas de su subárbol (una hoja devuelve 1) y la decisión va después del `for`. Decidí si una hoja cuenta como "hoja debajo de sí misma" según cómo lo escribas, y que sea coherente.
  - **6 sube:** la altura vuelve con `return` y la lista va por parámetro.

### Nivel 3: baja y combinados

- [ ] 7\. Devolver los nodos cuyo dato es mayor que el de su padre.
- [ ] 8\. Devolver los nodos cuyo dato es igual a su profundidad.
- [ ] 9\. Habitaciones embrujadas (2026, flotante), completo, con la clase `Habitacion`.

* Qué tiene que tener (nivel 3)
  - **7:** un parámetro `datoPadre`, a cada hijo se le pasa el dato propio y la raíz se excluye con el valor inicial o un `boolean`.
  - **8:** un parámetro `prof` que arranca en 0 y a los hijos se les pasa `prof + 1`.
  - **9:** `datoPadre` que baja, la suma de las hijas por **mirar** (sin `return`), y la exclusión de raíz y hojas. El privado puede ser `void`. Lleva la clase `Habitacion` con nombre, fantasmas, constructor y getters.

### Nivel 4: caminos y niveles (ejercicios de parcial)

- [ ] 10\. Camino más largo con paridad alternante (2025, tema 1).
- [ ] 11\. Primer camino alternante "termina en 0 / no termina en 0" (2025, tema 4).
- [ ] 12\. Tesoro más cercano y accesible (2025, Programación III).
- [ ] 13\. Primer nivel donde todos los nodos tienen al menos `num` hijos (2024, tema 2).

* Qué tiene que tener (nivel 4)
  - **10:** `actual` y `mejor` como listas, evaluación en las hojas, `>` estricto, `addAll`, `remove(size-1)` y la comparación de paridad segura con negativos.
  - **11:** un privado `boolean`, `while` con `Iterator`, `remove` solo si fracasó. "Termina en 0" es `x % 10 == 0`, que con negativos también funciona.
  - **12:** una cola. Los hijos de un "Bloqueo" no se encolan; corte apenas sale un "Tesoro". No necesita el `null`. Si el árbol está vacío o no hay tesoro accesible, devuelve lo que indique el enunciado (`null` es lo esperable para un `GeneralTree`).
  - **13:** una cola con `null`, una bandera por nivel que se reinicia al sacar el `null`, y corte con el primer nivel que cumple.

### Nivel 5: integradores nuevos

- [ ] 14\. **Supervisores eficientes.** Una empresa organiza a sus empleados en un árbol general (cada `Empleado` tiene nombre y ventas). Un empleado es supervisor eficiente si no es hoja, si sus ventas son mayores que las de su jefe directo (la raíz no tiene jefe, así que no se considera) y si la suma de las ventas de **todo su equipo** (todos sus descendientes) es al menos el doble de sus propias ventas. Devolver los nombres.
- [ ] 15\. **Ruta de evacuación.** Un edificio es un árbol general de `Sala` (nombre, capacidad, si tiene salida). Devolver el **primer** camino desde la raíz hasta una hoja, de izquierda a derecha, en el que la capacidad nunca disminuye y que pasa por al menos una sala con salida. Terminar apenas se encuentre.

* Qué tiene que tener (nivel 5)
  - **14 es D:** las ventas del jefe bajan por parámetro, la suma del equipo sube con `return` (que incluye las ventas propias) y la decisión va después del `for`. Hay que implementar la clase `Empleado`.
  - **15 es E primero, con información que baja:** un `boolean` "ya pasé por una salida" baja como parámetro. En la hoja se acepta solo si ese `boolean` (actualizado con la hoja) es verdadero. A un hijo se baja solo si su capacidad es mayor o igual. Lleva `while` con corte y `remove` solo al fracasar.

### Simulacro

Cuando los niveles 1 a 4 salgan sin consultar, se hace un simulacro: un Ejercicio 1 nuevo, con tiempo y sin ayuda. La corrección sigue las reglas de "Tenga en cuenta":

- firma exacta;
- sin variables de instancia ni de clase;
- clases auxiliares implementadas;
- árbol vacío contemplado;
- una sola pasada;
- corte si lo pide el enunciado;
- resultado igual al del ejemplo.
