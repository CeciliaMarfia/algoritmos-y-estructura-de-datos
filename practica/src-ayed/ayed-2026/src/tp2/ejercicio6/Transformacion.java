package tp2.ejercicio6;
import tp2.ejercicio1y2.*;

public class Transformacion {
	private BinaryTree<Integer> tree;

	public BinaryTree<Integer> suma(){
		BinaryTree<Integer> arbol = new BinaryTree<Integer>();
		if(!this.tree.isEmpty()) {
			return sumaAux(this.tree, arbol,0);
		}else
			return arbol;
	}
	
	/*** public int sumaAux(BinaryTree<Integer> tree ,BinaryTree<Integer> arbol,int suma){
		int valorOriginal = tree.getData(); //me guardo el valor del nodo original
		int sumaIzq = 0;
	    int sumaDer = 0;

	    	if(nodo.hasLeftChild()) { 
	    		sumaIzq = sumaAux(nodo.getLeftChild(),arbol, suma);
	    	}
	    	if(nodo.hasRightChild()) { 
	    		sumaDer = sumaAux(nodo.getRightChild(),arbol,suma);
	    	}
	    	tree.setData(sumaIzq+sumaDer);
	    	return valorOriginal+sumaIzq+sumaDer;
		}
		
	}
	***/
	public
	
	if(a==null)
		return null;
	
	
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
	        tras.suma();
	        System.out.println();
	        System.out.println("Arbol transformado");
	        tras.getAb().imprimirArbol();
	    }
	}