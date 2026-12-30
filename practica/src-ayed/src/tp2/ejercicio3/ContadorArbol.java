package tp2.ejercicio3;
import tp2.ejercicio1y2.BinaryTree;
import java.util.ArrayList;
import java.util.List;
/***
Ejercicio 3
Defina una clase Java denominada ContadorArbol cuya función principal es proveer métodos de
validación sobre árboles binarios de enteros. Para ello la clase tiene como variable de instancia un
BinaryTree<Integer>. Implemente en dicha clase un método denominado numerosPares() que
devuelve en una estructura adecuada (sin ningún criterio de orden) todos los elementos pares del
árbol (divisibles por 2).
a) Implemente el método realizando un recorrido InOrden.
b) Implemente el método realizando un recorrido PostOrden.
 ***/
public class ContadorArbol {
	private BinaryTree<Integer> tree;
	
    public ContadorArbol(BinaryTree<Integer> tree) {
        this.tree = tree;
    }
//a
	public ArrayList<Integer> numerosParesInOrden(){
		ArrayList<Integer> listaNumerosPares = new ArrayList<>();
		if(!this.tree.isEmpty())
			numerosParesInOrdenAux(tree, listaNumerosPares);
		return listaNumerosPares;
	}
	
	public void numerosParesInOrdenAux(BinaryTree<Integer>tree, ArrayList<Integer>listaNumerosPares){
		if(tree.hasLeftChild()) {
			numerosParesInOrdenAux(tree.getLeftChild(),listaNumerosPares);
		}
		if(tree.getData() %2==0)
			listaNumerosPares.add(tree.getData());
		if(tree.hasRightChild()) {
			numerosParesInOrdenAux(tree.getRightChild(),listaNumerosPares);
		}
	}
	
//b
	public ArrayList<Integer> numerosParesPostOrden(){
		ArrayList<Integer> listaNumerosPares = new ArrayList<>();
		if(!tree.isEmpty())
			numerosParesPostOrdenAux(tree,listaNumerosPares);
		return listaNumerosPares;
	}
	
	public void numerosParesPostOrdenAux(BinaryTree<Integer> tree,ArrayList<Integer> listaNumerosPares) {
		if(tree.hasLeftChild()){
			numerosParesPostOrdenAux(tree.getLeftChild(),listaNumerosPares);
		}
		if(tree.hasRightChild()){
			numerosParesPostOrdenAux(tree.getRightChild(),listaNumerosPares);
		}
		
		if(tree.getData() % 2 == 0) {
			listaNumerosPares.add(tree.getData());
		}
	}
	public static void main (String[] args) {
        System.out.println("Test numeros Pares");
        BinaryTree<Integer> ab = new BinaryTree<Integer>(4);
        ab.addLeftChild(new BinaryTree<Integer>(2));
        ab.addRightChild(new BinaryTree<Integer>(6));
        ab.getLeftChild().addLeftChild(new BinaryTree<Integer>(1));
        ab.getLeftChild().addRightChild(new BinaryTree<Integer>(3));
        ab.getRightChild().addLeftChild(new BinaryTree<Integer>(5));
        ab.getRightChild().addRightChild(new BinaryTree<Integer>(8));
        
        ContadorArbol c = new ContadorArbol(ab);
        
        System.out.println("");
        List<Integer> lisIN = c.numerosParesInOrden();
        System.out.println("Los nodos pares del arbol en INORDER son: ");
        System.out.println(lisIN);
        
        List<Integer> lisPOST = c.numerosParesPostOrden();
        System.out.println("Los nodos pares del arbol en POSTORDER son: ");
        System.out.println(lisPOST);
    }
}
