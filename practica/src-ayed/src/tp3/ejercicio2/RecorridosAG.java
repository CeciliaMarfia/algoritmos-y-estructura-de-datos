package tp3.ejercicio2;
import java.util.*;
import tp1.ejercicio8.Queue;
import tp3.ejercicio1.GeneralTree;
public class RecorridosAG {
	
	public List<Integer> numerosImparesMayoresQuePreOrden (GeneralTree <Integer> a,int n){
		LinkedList<Integer> lista = new LinkedList<>();
		if((a!=null) && (!a.isEmpty())){
			numerosImparesMayoresQuePreOrdenAux(a,lista,n);
		}
	return lista;
	}
//Método que retorna una lista con los elementos impares del árbol “a” que sean mayores al valor “n”
//pasados como parámetros, recorrido en preorden.
	private void numerosImparesMayoresQuePreOrdenAux(GeneralTree<Integer> a, LinkedList<Integer> lista, int n) {
	    // procesar el nodo actual 
	    if (a.getData() % 2 != 0 && a.getData() > n) {
	        lista.add(a.getData());
	    }
	    
	    // recorrer los hijos (si la lista está vacía, el for no se ejecuta)
	    List<GeneralTree<Integer>> children = a.getChildren();
	    for (GeneralTree<Integer> child : children) {
	        numerosImparesMayoresQuePreOrdenAux(child, lista, n);
	    }
	}
	
//Método que retorna una lista con los elementos impares del árbol “a” que sean mayores al valor “n”
	//pasados como parámetros, recorrido en inorden.

	public List<Integer> numerosImparesMayoresQueInOrden (GeneralTree <Integer> a,int n){
		
		LinkedList<Integer> listaIO = new LinkedList<>();
		if((a!=null) && (!a.isEmpty())){
			numerosImparesMayoresQueInOrdenAux(a,listaIO,n);
		}
		
		return listaIO;
	}
	
	private void numerosImparesMayoresQueInOrdenAux(GeneralTree <Integer> a,LinkedList<Integer>listaIO,int n) {
	//tengo que declarar la lista de los hijos!!!
		List<GeneralTree<Integer>> children = a.getChildren();
	//recorro "el izquierdo"
		if(a.hasChildren())
			numerosImparesMayoresQueInOrdenAux(children.get(0),listaIO,n);
		
		if((a.getData() % 2 != 0) && (a.getData() > n)) {
			listaIO.add(a.getData());
		}
		// debo recorrer el RESTO de los hijos (desde el índice 1 en adelante)
		for (int i = 1; i < children.size(); i++) {
		        numerosImparesMayoresQueInOrdenAux(children.get(i), listaIO, n);
		    }
	}
//Método que retorna una lista con los elementos impares del árbol “a” que sean mayores al valor “n”
//pasados como parámetros, recorrido en postorden.
		
	public List<Integer> numerosImparesMayoresQuePostOrden (GeneralTree <Integer> a,int n){
		LinkedList<Integer> listaPO = new LinkedList<>();
		if((a!=null) && (!a.isEmpty())){
			numerosImparesMayoresQuePostOrdenAux(a,listaPO,n);
		}
		
		return listaPO;
	}
	
	private void numerosImparesMayoresQuePostOrdenAux (GeneralTree <Integer> a,LinkedList<Integer> listaPO,int n){
		List<GeneralTree<Integer>> children = a.getChildren();
		for (GeneralTree<Integer> child : children) {
	        numerosImparesMayoresQuePostOrdenAux(child, listaPO, n);
	    }//aca no separo como en el inorden porque quiero procesar todos
		if((a.getData() % 2 != 0) && (a.getData() > n)) {
			listaPO.add(a.getData());
	}
		
		
	}

//Método que retorna una lista con los elementos impares del árbol “a” que sean mayores al valor “n”
//pasados como parámetros, recorrido por niveles.
		public List<Integer> numerosImparesMayoresQuePorNiveles(GeneralTree <Integer> a, Integer n) {
	        List<Integer> resultado = new LinkedList<Integer>();
	        if (a == null || a.isEmpty()) return resultado;
	        GeneralTree<Integer> aux;
	        Queue<GeneralTree<Integer>> queue = new Queue<GeneralTree<Integer>>();
	        queue.enqueue(a);
	        while(!queue.isEmpty()) {
	            aux = queue.dequeue();
	            if(!aux.isEmpty()) {
	                int dato = aux.getData();
	                if(dato %2 != 0 && dato > n) resultado.add(dato);
	            }
	            List<GeneralTree<Integer>> children = aux.getChildren();
	            for(GeneralTree<Integer> child: children) {
	                queue.enqueue(child);
	            }
	        }
	        return resultado;
	    }
}
