###### Definición:
Un árbol binario es una colección de nodos, tal que: 
- Puede estar vacía 
- Puede estar formada por un nodo distinguido R, llamado **raíz** y **dos sub-árboles T1 y T2** , donde la raíz de cada subárbol Ti está conectado a R por medio de una *arista*

###### Descripción y terminología 
- Cada nodo puede tener **a lo sumo dos nodos hijos.**
- Cuando un nodo no tiene ningún hijo se denomina **hoja**. 
- Los nodos que tienen el mismo nodo padre se denominan hermanos.

###### Conceptos a usar: 
- **Camino**: desde $n_1$ hasta $n_k$ , **es una secuencia de nodos** $n_1$ , $n_2$ , ….,$n_k$ tal que $n_i$ es el padre de $n_i+1$, para 1 ≤ i < k. 
- La **longitud del camino** **es el número de aristas, es decir k-1.** 
- Existe un **camino de longitud cero desde cada nodo a sí mismo**.
- **Existe un único camino desde la raíz a cada nodo.** 
- **Profundidad**: **de $n_i$ es la longitud del único camino desde la raíz hasta $n_i$ .**
- **La raíz tiene profundidad cero.**
- **Grado** de $n_i$ **es el número de hijos del nodo $n_i$** . 
- **Altura de $n_i$ es la longitud del camino más largo desde $n_i$ hasta una hoja.** 
- **Las hojas tienen altura cero.** 
- **La altura de un árbol es la altura del nodo raíz.** 
- **Ancestro/Descendiente:** si existe un camino desde $n_1$ a $n_2$ , se dice que $n_1$ es ancestro de $n_2$ y $n_2$ es descendiente de $n_1$ .

	- **Árbol binario lleno:** Dado un árbol binario T de altura h, **diremos que T es lleno si cada nodo interno tiene grado 2 y todas las hojas están en el mismo nivel (h).**
	- Es decir, recursivamente, T es lleno si : 
	  1) T es un nodo simple (árbol binario lleno de altura 0), o 
	  2) T es de altura h y sus sub-árboles son llenos de altura h-1
	  
	- **Cantidad de nodos en un árbol binario lleno:** Sea T un árbol binario lleno de altura **h**, **la cantidad de nodos N es (2<sup>h+1</sup> - 1)**

	- **Árbol binario completo:** Dado un árbol binario T de altura h, diremos que **T es completo si es lleno de altura h-1 y el nivel h se completa de izquierda a derecha.** 
	- **Cantidad de nodos en un árbol binario completo:** Sea T un árbol binario completo de altura h, la cantidad de nodos N varía entre (2 <sup>h</sup> ) y (2 <sup>h+1</sup> – 1)

#### Recorridos 
→ **Preorden** 
	Se procesa primero la raíz y luego sus hijos, izquierdo y derecho.
	```
	public void preorden() { 
		imprimir (dato);
		 si (tiene hijo_izquierdo) 
			 hijoIzquierdo.preorden(); 
		 si (tiene hijo_derecho) 
			 hijoDerecho.preorden(); 
	}
	```
	
→ **Inorden** 
	Se procesa el hijo izquierdo, luego la raíz y último el hijo derecho
	
→ **Postorden** 
	Se procesan primero los hijos, izquierdo y derecho, y luego la raíz
→ **Por niveles** 
	Se procesan los nodos teniendo en cuenta sus niveles, primero la raíz, luego los hijos, los hijos de éstos, etc.
	
```
public void porNiveles() { 
encolar(raíz); 
mientras (cola no se vacíe) { 
	desencolar(v); 
	imprimir (dato de v); 
	si (tiene hijo_izquierdo) 
		encolar(hijo_izquierdo); 
	si (tiene hijo_derecho) 
		encolar(hijo_derecho); } }
```

