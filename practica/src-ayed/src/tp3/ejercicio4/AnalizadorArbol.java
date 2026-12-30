package tp3.ejercicio4;
import tp3.ejercicio1.GeneralTree;
import tp1.ejercicio8.Queue;
public class AnalizadorArbol {
	
	public double devolverMaximoPromedio (GeneralTree<AreaEmpresa>arbol) {
		double promMax = 0;
		if((arbol !=null) && (!arbol.isEmpty()))
			promMax = devolverMaximoPromedioXNivel(arbol);
		return promMax;
	}
	
	private static double devolverMaximoPromedioXNivel(GeneralTree<AreaEmpresa> arbol) {
		double promMax = 0;
		int total = 0; //suma de tardanzas del nivel
		int cantNodos = 0; //cantidad de nodos del nivel
		Queue<GeneralTree<AreaEmpresa>> cola = new Queue<GeneralTree<AreaEmpresa>>();
		GeneralTree<AreaEmpresa> aux;
		cola.enqueue(arbol);
		cola.enqueue(null);
		
		while(!cola.isEmpty()) {
			aux = cola.dequeue();
			if(aux !=null) {
				total+= aux.getData().getTardanza();
				cantNodos++;
				for(GeneralTree<AreaEmpresa> child: aux.getChildren()){
					cola.enqueue(child);
				}
			}else { //terminó el nivel
				promMax = Math.max(promMax, (double) total / cantNodos);
				total = 0;
				cantNodos = 0;
				if(!cola.isEmpty()){
					cola.enqueue(null);
				}
			}
		}
		return promMax;
	}
	
}
