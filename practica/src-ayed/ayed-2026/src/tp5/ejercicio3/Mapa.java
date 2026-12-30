package tp5.ejercicio3;
import tp5.ejercicio2.*;
import tp5.ejercicio1.*;
import java.util.*;
public class Mapa {
	private Graph<String> mapaCiudades;

	public Mapa(Graph<String> mapaCiudades) {
		this.mapaCiudades = mapaCiudades;
	}
	
	 public Graph<String> getMapaCiudades() {
	 return mapaCiudades;
	 }

	 public void setMapaCiudades(Graph<String> mapaCiudades) {
		 this.mapaCiudades = mapaCiudades;
	 }
	    
	/*** 1. devolverCamino (String ciudad1, String ciudad2): List<String>
	Retorna la lista de ciudades que se deben atravesar para ir de ciudad1 a ciudad2 en caso
	de que se pueda llegar, si no retorna la lista vacía. (Sin tener en cuenta el combustible).***/
	
	public List<String> devolverCamino (String ciudad1, String ciudad2) {
		List<String> lista = new LinkedList<String>();
		if(mapaCiudades != null && !mapaCiudades.isEmpty()) { //si el grafo no es null y no esta vacio
			 Vertex<String> c1 = mapaCiudades.search(ciudad1);//busco si existe la primer ciudad
			 Vertex<String> c2 = mapaCiudades.search(ciudad2);//busco si existe la ciudad destino
	            if(c1 != null && c2 != null) {//si no son nulas
	                boolean[] visitados = new boolean[mapaCiudades.getSize()]; //genero el array de visitados
	                devolverCamino(c1, c2, ret, visitados); //llamo al metodo privado
	            }
		}
		return lista;
	}
	
	private boolean devolverCamino(Vertex<String>  origen,Vertex<String> destino, List<T> lista, boolean[] marca) {
		boolean encontre = false;
		lista.add(origen.getData()); //lo guardo en el camino
		marca[origen.getPosition()] = true; //marco como visitado
		if(origen==destino) {
			return true;
		}else {
			
		}
		List<Edge<T>> adyacentes = grafo.getEdges(vertice);  //Obtenemos la lista de aristas (conexiones) que salen de este vértice.
		for (Edge<T> e: adyacentes){ //Recorremos cada una de las aristas (edges) para revisar a qué vecinos está conectado.
	           int ady = e.getTarget().getPosition();// Obtenemos la posición (el índice numérico) del vértice destino (target) de esa arista.
	           if (!marca[ady]) { //Si NO fue visitado, nos metemos de cabeza en él llamando recursivamente a dfs.
	        	   devolverCamino(ady, destino, lista, marca);
	            }
	        }
	 }
	
	
	
	/***2. devolverCaminoExceptuando (String ciudad1, String ciudad2, List<String>
	ciudades): List<String>
	Retorna la lista de ciudades que forman un camino desde ciudad1 a ciudad2, sin pasar por
	las ciudades que están contenidas en la lista ciudades pasada por parámetro, si no existe
	camino retorna la lista vacía. (Sin tener en cuenta el combustible).	***/
	
	
	/***3. caminoMasCorto(String ciudad1, String ciudad2): List<String>
	Retorna la lista de ciudades que forman el camino más corto para llegar de ciudad1 a
	ciudad2, si no existe camino retorna la lista vacía. (Las rutas poseen la distancia).
	
	
	/***4. caminoSinCargarCombustible(String ciudad1, String ciudad2, int tanqueAuto):
	List<String>
	Retorna la lista de ciudades que forman un camino para llegar de ciudad1 a ciudad2. El
	auto no debe quedarse sin combustible y no puede cargar. Si no existe camino retorna la
	lista vacía.***/
	
	
	/***5. caminoConMenorCargaDeCombustible (String ciudad1, String ciudad2, int
	tanqueAuto): List<String>	***/
	
	
	
	 public static void main(String[] args) {
	        Graph<String> mapaCiudades = new AdjListGraph<>();
	        Vertex<String> v1 = mapaCiudades.createVertex("Londres");
	        Vertex<String> v2 = mapaCiudades.createVertex("Paris");
	        Vertex<String> v3 = mapaCiudades.createVertex("Roma");
	        Vertex<String> v4 = mapaCiudades.createVertex("Berlin");
	        Vertex<String> v5 = mapaCiudades.createVertex("Madrid");
	        Vertex<String> v6 = mapaCiudades.createVertex("Lisboa");
	        Vertex<String> v7 = mapaCiudades.createVertex("Atenas");

	        // Conexiones entre las nuevas ciudades
	        mapaCiudades.connect(v1, v2, 4); // Londres - Paris
	        mapaCiudades.connect(v2, v1, 4); // Paris - Londres
	        mapaCiudades.connect(v1, v3, 3); // Londres - Roma
	        mapaCiudades.connect(v3, v1, 3); // Roma - Londres
	        mapaCiudades.connect(v1, v4, 4); // Londres - Berlin
	        mapaCiudades.connect(v4, v1, 4); // Berlin - Londres
	        mapaCiudades.connect(v2, v5, 15); // Paris - Madrid
	        mapaCiudades.connect(v5, v2, 15); // Madrid - Paris
	        mapaCiudades.connect(v3, v5, 3);  // Roma - Madrid
	        mapaCiudades.connect(v5, v3, 3);  // Madrid - Roma
	        mapaCiudades.connect(v4, v3, 4);  // Berlin - Roma
	        mapaCiudades.connect(v3, v4, 4);  // Roma - Berlin
	        mapaCiudades.connect(v4, v5, 11); // Berlin - Madrid
	        mapaCiudades.connect(v5, v4, 11); // Madrid - Berlin
	        mapaCiudades.connect(v4, v6, 10); // Berlin - Lisboa
	        mapaCiudades.connect(v6, v4, 10); // Lisboa - Berlin
	        mapaCiudades.connect(v5, v7, 4);  // Madrid - Atenas
	        mapaCiudades.connect(v7, v5, 4);  // Atenas - Madrid
	        mapaCiudades.connect(v6, v7, 9);  // Lisboa - Atenas
	        mapaCiudades.connect(v7, v6, 9);  // Atenas - Lisboa

	        Mapa mapa = new Mapa(mapaCiudades);

	        System.out.print("LISTA DEVOLVER CAMINO: ");
	        System.out.print(mapa.devolverCamino("Londres", "Atenas"));

	        System.out.println();

	        System.out.print("LISTA DEVOLVER CAMINO EXCEPTUANDO LUGARES:");
	        List<String> restringidos = new LinkedList<>();
	        restringidos.add("Roma");
	        restringidos.add("Lisboa");
	        System.out.print(mapa.devolverCaminoExceptuando("Londres", "Atenas", restringidos));

	        System.out.println();

	        System.out.print("LISTA CAMINO MAS CORTO (SEGUN DISTANCIA): ");
	        System.out.print(mapa.caminoMasCorto("Londres", "Atenas"));

	        System.out.println();

	        System.out.print("LISTA CAMINO SIN CARGAR COMBUSTIBLE: ");
	        System.out.print(mapa.caminoSinCargarCombustible("Londres", "Atenas", 30));

	        System.out.println();

	        System.out.print("LISTA CAMINO CON MENOR CARGAS DE COMBUSTIBLE: ");
	        System.out.print(mapa.caminoConMenorCargaDeCombustible("Londres", "Atenas", 10));

	        System.out.println();
	    }
	}
