package tp5.ejercicio2;
import tp1.ejercicio8.Queue;
import tp5.ejercicio1.Edge;
import tp5.ejercicio1.Graph;
import tp5.ejercicio1.Vertex;
import tp5.ejercicio1.listaAdy.AdjListGraph;

import java.util.*;
public class Recorridos<T>{
	 public Recorridos() {
	    }
	    
	 public List<T> dfs(Graph<T> grafo) {
		 boolean[] marca = new boolean[grafo.getSize()]; //declaro el vector de marcas del tamanio del grafo que por default se hace en false
		 List<T> lista = new LinkedList<T>(); //inicializo la lista donde vamos a ir guardando el orden en el que visitamos los elementos.
		 for (int i = 0; i < grafo.getSize(); i++) { //Recorro TODOS los vértices del grafo uno por uno usando sus índices (de 0 a tamaño-1).
	            if (!marca[i]) { //4. Verificamos si el vértice actual (i) NO ha sido visitado todavía (!marca[i]).
	                dfs(i, grafo, lista, marca);//Si está sin visitar, llamamos al método DFS recursivo.
	                // Le pasamos el vértice actual, el grafo, la lista para guardar el camino y el array de marcas
	            }
	      }
	     return lista;
	    }
	
	 
	 
	// Retorna una lista con los datos de los vértices, con el recorrido en profundidad del grafo recibido como parámetro.
	private void dfs(int origen, Graph<T> grafo, List<T> lista, boolean[] marca) {
		
		Vertex<T> vertice = grafo.getVertex(origen);//obtengo el nodo/vertice
		lista.add(vertice.getData()); //lo guardo en el camino
		marca[origen] = true; //marco como visitado
		List<Edge<T>> adyacentes = grafo.getEdges(vertice);  //Obtenemos la lista de aristas (conexiones) que salen de este vértice.
		for (Edge<T> e: adyacentes){ //Recorremos cada una de las aristas (edges) para revisar a qué vecinos está conectado.
	           int ady = e.getTarget().getPosition();// Obtenemos la posición (el índice numérico) del vértice destino (target) de esa arista.
	           if (!marca[ady]) { //Si NO fue visitado, nos metemos de cabeza en él llamando recursivamente a dfs.
	               dfs(ady, grafo, lista, marca);
	            }
	        }
	 }
	//__________________________________________________________________________________________________________________________
	
	// Retorna una lista con los datos de vértices, con el recorrido en amplitud del grafo recibido como parámetro.

	public List<T> bfs(Graph<T> grafo){
		boolean[] marcas = new boolean [grafo.getSize()];
		List<T> lista = new LinkedList<T>();
		for(int i = 0; i<grafo.getSize();i++) {
			if(!marcas[i]) {
				bfs(i,grafo,lista,marcas);
			}
		}
		return lista;
	}
	
	private void bfs(int origen, Graph<T> grafo, List<T> lista, boolean[] marcas) {
		Queue<Vertex<T>> q = new Queue<Vertex<T>>(); //generamos la cola
		q.enqueue(grafo.getVertex(origen));//encolamos el nodo
		marcas[origen]=true; //marcamos como visitado
		
		while(!q.isEmpty()) { //mientras la cola no este vacia
			Vertex<T> vertice = q.dequeue(); //desencolo el siguiente nodo
			lista.add(vertice.getData()); //lo aniado a la lista del recorrido
			 
			List<Edge<T>> adyacentes = grafo.getEdges(vertice); //genero la lista con nodos adyacentes
	            for (Edge<T> e: adyacentes) { //recorro los adyacentes
	                
	            	int ady = e.getTarget().getPosition();//Obtenemos la posición (índice) del vértice vecino.
	                if (!marcas[ady]) { //si no fue visitado
	                    marcas[ady] = true;//lo marco visitado
	                    q.enqueue(e.getTarget());//Lo metemos en la cola para que, eventualmente, le toque el turno de explorar a sus propios vecinos.
	                }
	            }
		}
	 }
	   

	public static void main(String[] args) {
        Graph<String> ciudades = new AdjListGraph<String>();
        Recorridos<String> rec = new Recorridos<String>();
        Vertex<String> v1 = ciudades.createVertex("Buenos Aires");
        Vertex<String> v2 = ciudades.createVertex("Santiago");
        Vertex<String> v3 = ciudades.createVertex("Asunción");
        Vertex<String> v4 = ciudades.createVertex("Tokio");
        Vertex<String> v5 = ciudades.createVertex("Roma");
        Vertex<String> v6 = ciudades.createVertex("Paris");
        Vertex<String> v7 = ciudades.createVertex("Madrid");
        Vertex<String> v8 = ciudades.createVertex("Caracas");
        ciudades.connect(v1, v2);
        ciudades.connect(v1, v3);
        ciudades.connect(v2, v5);
        ciudades.connect(v3, v7);
        ciudades.connect(v3, v8);
        ciudades.connect(v8, v7);
        ciudades.connect(v8, v4);
        ciudades.connect(v5, v4);
        ciudades.connect(v7, v4);
        ciudades.connect(v6, v5);
        ciudades.connect(v6, v7);
        ciudades.connect(v6, v4);
        ciudades.connect(v4, v1);
        
        List<String> lisDFS = rec.dfs(ciudades);
        List<String> lisBFS = rec.bfs(ciudades);
        
        System.out.print("Lista DFS: ");
        for (String e: lisDFS){
            System.out.print(e + " ~ ");
        }
        
        System.out.println("");
        
        System.out.print("Lista BFS: ");
        for (String e: lisBFS){
            System.out.print(e + " ~ ");
        }
    }
}
