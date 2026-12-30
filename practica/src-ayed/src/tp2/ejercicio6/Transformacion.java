package tp2.ejercicio6;

import tp2.ejercicio1y2.BinaryTree;

/*
 Cree una clase Java llamada Transformacion que tenga como variable de instancia un árbol
binario de números enteros y un método de instancia suma (): BinaryTree<Integer> el cuál
devuelve el árbol en el que se reemplazó el valor de cada nodo por la suma de todos los
elementos presentes en su subárbol izquierdo y derecho. Asuma que los valores de los subárboles
vacíos son ceros.*/

// Recorre una única vez cada subárbol
public class Transformacion {
	private BinaryTree<Integer> tree;
	
	public Transformacion(BinaryTree<Integer> tree) {
		this.tree = tree;
	}
	
	public BinaryTree<Integer> getTree() {
		return tree;
	}

	public void setTree(BinaryTree<Integer> tree) {
		this.tree = tree;
	}

	private int sum(BinaryTree<Integer> a) {
		int suma = 0;
		if (a.isLeaf()) { //si está en la hoja, en suma me guardo el valor del nodo y le asigna el valor 0
			suma = a.getData();
			a.setData(0);
			return suma;
		} else { //sino, si tiene HI hago lo mismo pero recorriendo la rama izq
			if (a.hasLeftChild()) {
				suma += (this.sum(a.getLeftChild()));
			}
			if (a.hasRightChild()) { //si tiene HD hago lo mismo pero recorriendo la rama der
				suma += (this.sum(a.getRightChild()));
			}
			int x = a.getData();
			a.setData(suma);
			return (suma + x);
		}
	}

	public BinaryTree<Integer> suma() {
		if (this.getTree() != null && !this.getTree().isEmpty())
			this.sum(this.getTree());
		return (this.getTree());
	}

	 public static void main (String[] args) {
	        System.out.println("Test Transformacion");
	        BinaryTree<Integer> ab = new BinaryTree<Integer>(4);
	        ab.addLeftChild(new BinaryTree<Integer>(2));
	        ab.addRightChild(new BinaryTree<Integer>(6));
	        ab.getLeftChild().addLeftChild(new BinaryTree<Integer>(1));
	        ab.getLeftChild().addRightChild(new BinaryTree<Integer>(3));
	        ab.getRightChild().addLeftChild(new BinaryTree<Integer>(5));
	        ab.getRightChild().addRightChild(new BinaryTree<Integer>(8));
	        
	        ab.imprimirArbol();
	        Transformacion tras = new Transformacion(ab);
	        System.out.println();
	        System.out.println("Arbol transformado");
	        tras.suma().imprimirArbol();
	    }
}
