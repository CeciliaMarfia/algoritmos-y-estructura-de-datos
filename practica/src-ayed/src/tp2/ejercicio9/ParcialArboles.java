package tp2.ejercicio9;

import tp2.ejercicio1y2.BinaryTree;

public class ParcialArboles {

	public BinaryTree <SumaResta> sumAndDif(BinaryTree<Integer> arbol){
		BinaryTree <SumaResta> nuevoArbol= new BinaryTree<SumaResta>();
		if (arbol != null && !arbol.isEmpty()) {
			sumAndDifRec(arbol, nuevoArbol,0,0); //le paso 0 porque si declaro int suma = 0 no tien sentido porque no lo voy a usar acá
		}
		return nuevoArbol;
	}
	private void sumAndDifRec(BinaryTree<Integer> arbol, BinaryTree<SumaResta> nuevoArbol, int suma, int padre) {
		SumaResta objetoNodo = new SumaResta(suma+arbol.getData(), arbol.getData()-padre);
		nuevoArbol.setData(objetoNodo);
		if(arbol.hasLeftChild()) {
			BinaryTree <SumaResta> hijoIzquierdo= new BinaryTree<SumaResta>();
			nuevoArbol.addLeftChild(hijoIzquierdo);
			sumAndDifRec(arbol.getLeftChild(),nuevoArbol.getLeftChild(),suma+arbol.getData(),arbol.getData());
		}
		if(arbol.hasRightChild()) {
			BinaryTree <SumaResta> hijoDerecho= new BinaryTree<SumaResta>();
			nuevoArbol.addRightChild(hijoDerecho);
			sumAndDifRec(arbol.getRightChild(),nuevoArbol.getRightChild(),suma+arbol.getData(),arbol.getData());
		}
	}
	
}
