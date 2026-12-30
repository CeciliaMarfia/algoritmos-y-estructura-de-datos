package tp2.ejercicio4;
import tp2.ejercicio1y2.*;

public class RedBinariaLlena {
	 private BinaryTree<Integer> red;
	 
	 
	public RedBinariaLlena(BinaryTree<Integer> red) {
		super();
		this.red = red;
	}

	public int retardoReenvio(){
		
		if(!red.isEmpty()) {
			return retardoReenvioAux(this.red, 0);
		}else {
			return 0;
		}
	}
	
	public int retardoReenvioAux(BinaryTree<Integer> nodo, int sumaAcumulada) {
		sumaAcumulada = nodo.getData()+sumaAcumulada;
		
		// 2. CASO BASE: ya no hay mas recorrido, tengo que retornar el valor
		if(nodo.isLeaf()) {
			return sumaAcumulada;
		}else{ // 3. PASO RECURSIVO: Si no es hoja, calculamos los caminos de los hijos
		  int  maxIzq = 0;
		  int  maxDer = 0;
		  
		  if(nodo.hasLeftChild()) {
			  maxIzq = retardoReenvioAux(nodo.getLeftChild(),sumaAcumulada);
		  }
		  if(nodo.hasRightChild()) {
			  maxDer = retardoReenvioAux(nodo.getRightChild(),sumaAcumulada);
		  }
		  
		  if(maxIzq > maxDer) {
			  return maxIzq;
		  }else return maxDer;
			
		}
	}
	 
    public static void main (String[] args) {
        System.out.println("Test mayor retardo");
        BinaryTree<Integer> ab = new BinaryTree<Integer>(4);
        ab.addLeftChild(new BinaryTree<Integer>(2));
        ab.addRightChild(new BinaryTree<Integer>(6));
        ab.getLeftChild().addLeftChild(new BinaryTree<Integer>(1));
        ab.getLeftChild().addRightChild(new BinaryTree<Integer>(3));
        ab.getRightChild().addLeftChild(new BinaryTree<Integer>(5));
        ab.getRightChild().addRightChild(new BinaryTree<Integer>(8));
        
        RedBinariaLlena red = new RedBinariaLlena(ab);
        System.out.println("El mayor retardo posible es de: " + red.retardoReenvio() + " segundos");
    }
}
