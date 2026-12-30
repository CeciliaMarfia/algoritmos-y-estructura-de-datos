package tp2.ejercicio5;
import tp2.ejercicio1y2.*;
/* Ejercicio 5
Implemente una clase Java llamada ProfundidadDeArbolBinario que tiene como variable de
instancia un árbol binario de números enteros y un método de instancia
sumaElementosProfundidad (int p):int el cuál devuelve la suma de todos los nodos del árbol
que se encuentren a la profundidad pasada como argumento */

public class ProfundidadDeArbolBinario {
	private BinaryTree<Integer> tree;

    public ProfundidadDeArbolBinario(BinaryTree<Integer> tree) {
		super();
		this.tree = tree;
	}

    public int sumaElementosProfundidad(int p) {
    	if(!tree.isEmpty()) {
    		return sumaElementosProfundidadAux(tree,p,0);
    	}else
    		return 0;
    }
    
    public int sumaElementosProfundidadAux(BinaryTree<Integer>  nodo, int p, int nivelActual) {
    if (p==nivelActual) {
    	return nodo.getData();
    }else {
    	int sumaIzq = 0;
        int sumaDer = 0;

    	if(nodo.hasLeftChild()) { 
    		sumaIzq = sumaElementosProfundidadAux(nodo.getLeftChild(), p, nivelActual+1);
    	}
    	if(nodo.hasRightChild()) { 
    		sumaDer = sumaElementosProfundidadAux(nodo.getRightChild(), p, nivelActual+1);
    	}
	
    	// retornamos la suma de lo que acumularon ambas ramas
        return sumaIzq + sumaDer;
		}
    }


	public static void main (String[] args) {
        System.out.println("Test Profundidad");
        BinaryTree<Integer> ab = new BinaryTree<Integer>(4);
        ab.addLeftChild(new BinaryTree<Integer>(2));
        ab.addRightChild(new BinaryTree<Integer>(6));
        ab.getLeftChild().addLeftChild(new BinaryTree<Integer>(1));
        ab.getLeftChild().addRightChild(new BinaryTree<Integer>(3));
        ab.getRightChild().addLeftChild(new BinaryTree<Integer>(5));
        ab.getRightChild().addRightChild(new BinaryTree<Integer>(8));
        
        ProfundidadDeArbolBinario prof = new ProfundidadDeArbolBinario(ab);
        System.out.println(prof.sumaElementosProfundidad(2));
        
    }
}
