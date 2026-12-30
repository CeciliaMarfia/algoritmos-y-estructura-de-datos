package tp5.ejercicio3;
import tp5.ejercicio1.*;
import tp5.ejercicio1.listaAdy.AdjListGraph;
import java.util.*;
public class Mapa {
	private Graph<String> mapaCiudades;

	public Mapa(Graph<String> mapaCiudades) {
		this.mapaCiudades = mapaCiudades;
	}

	/*** 1. devolverCamino (String ciudad1, String ciudad2): List<String>
	Retorna la lista de ciudades que se deben atravesar para ir de ciudad1 a ciudad2 en caso
	de que se pueda llegar, si no retorna la lista vacía. (Sin tener en cuenta el combustible).***/
    public List<String> devolverCamino(String ciudad1, String ciudad2) {
        List<String> camino = new ArrayList<>();
        if (mapaCiudades != null && !mapaCiudades.isEmpty()) {
            Vertex<String> vCiudad1 = mapaCiudades.search(ciudad1);
            if (vCiudad1 != null) {
                Vertex<String> vCiudad2 = mapaCiudades.search(ciudad2);
                if (vCiudad2 != null) {
                    boolean[] marca = new boolean[mapaCiudades.getSize()];
                    devolverCaminoDFS(vCiudad1, mapaCiudades, marca, camino, vCiudad2);  
                
                }
            }
        }
        return camino;
    }

    private boolean devolverCaminoDFS(Vertex<String> actual, Graph<String> mapaCiudades, boolean [] marca, List<String>camino, Vertex<String> destino) {
        boolean encontre = false;
        marca[actual.getPosition()] = true;
        camino.add(actual.getData());
        if (actual == destino) {
            encontre = true;
        } else {
            for (Edge<String> arista : mapaCiudades.getEdges(actual)) {
                Vertex<String> adyacente = arista.getTarget();
                if (!marca[adyacente.getPosition()]&& (!encontre)) 
                    encontre = devolverCaminoDFS(adyacente, mapaCiudades, marca, camino, destino);
            }
        }
        if (!encontre) {
             marca[actual.getPosition()] = false;
            camino.remove(camino.size() - 1);
        }
        return encontre;      
    }

	/***2. devolverCaminoExceptuando (String ciudad1, String ciudad2, List<String>
	ciudades): List<String>
	Retorna la lista de ciudades que forman un camino desde ciudad1 a ciudad2, sin pasar por
	las ciudades que están contenidas en la lista ciudades pasada por parámetro, si no existe
	camino retorna la lista vacía. (Sin tener en cuenta el combustible).	***/
    public List<String> devolverCaminoExceptuando(String ciudad1, String ciudad2, List<String> ciudades) {
        List<String> camino = new ArrayList<>();
        if (mapaCiudades != null && !mapaCiudades.isEmpty() && !ciudades.contains(ciudad1)) {
            Vertex<String> vCiudad1 = mapaCiudades.search(ciudad1);
            if (vCiudad1 != null) {
                Vertex<String> vCiudad2 = mapaCiudades.search(ciudad2);
                if (vCiudad2 != null) {
                    boolean[] marca = new boolean[mapaCiudades.getSize()];
                    devolverCaminoExceptuandoDFS(vCiudad1, mapaCiudades, marca, camino, vCiudad2, ciudades);
                }
            }
        }
        return camino;
    }

    private boolean devolverCaminoExceptuandoDFS(Vertex<String> actual, Graph<String> grafo, boolean[] marca,
                        List<String> camino, Vertex<String> destino, List<String> ciudades) {
        boolean encontre = false;
        marca[actual.getPosition()] = true;
        camino.add(actual.getData());
        if (actual == destino) {
            encontre = true;
        } else {
            for (Edge<String> arista : grafo.getEdges(actual)) {
                Vertex<String> adyacente = arista.getTarget();
                if (!marca[adyacente.getPosition()] && !encontre
                        && !ciudades.contains(adyacente.getData())) {
                    encontre = devolverCaminoExceptuandoDFS(adyacente, grafo, marca, camino, destino, ciudades);
                }
            }
        }
        if (!encontre) {
            marca[actual.getPosition()] = false;
            camino.remove(camino.size() - 1);
        }
        return encontre;
    }

	/***3. caminoMasCorto(String ciudad1, String ciudad2): List<String>
	Retorna la lista de ciudades que forman el camino más corto para llegar de ciudad1 a
	ciudad2, si no existe camino retorna la lista vacía. (Las rutas poseen la distancia).***/
    public List<String> caminoMasCorto(String ciudad1, String ciudad2) { 
        ResultadoCamino caminoMejor = new ResultadoCamino(Integer.MAX_VALUE, new ArrayList<>());
        if (mapaCiudades != null && !mapaCiudades.isEmpty()) {
            Vertex<String> vCiudad1 = mapaCiudades.search(ciudad1);
            if (vCiudad1 != null) {
                Vertex<String> vCiudad2 = mapaCiudades.search(ciudad2);
                if (vCiudad2 != null) {
                    boolean[] marca = new boolean[mapaCiudades.getSize()];
                    List<String> caminoActual = new ArrayList<>();
                    caminoMasCortoDFS(vCiudad1, vCiudad2, mapaCiudades, marca, caminoActual, 0, caminoMejor);

                }
            }
        }
        return caminoMejor.getCamino();
    }

    private void caminoMasCortoDFS(Vertex<String> actual, Vertex<String> destino, Graph<String> grafo,
                     boolean[] marca, List<String> caminoActual, int costo, ResultadoCamino caminoMejor) {
        marca[actual.getPosition()] = true;
        caminoActual.add(actual.getData());
        if (actual == destino) {
            caminoMejor.setCamino(new ArrayList<>(caminoActual));
            caminoMejor.setCosto(costo);
        } else {
            for (Edge<String> arista : grafo.getEdges(actual)) {
                Vertex<String> adyacente = arista.getTarget();
                if (!marca[adyacente.getPosition()]
                        && costo + arista.getWeight() < caminoMejor.getCosto()) {
                    caminoMasCortoDFS(adyacente, destino, grafo, marca, caminoActual, costo + arista.getWeight(), caminoMejor);
                }
            }
        }
        marca[actual.getPosition()] = false;
        caminoActual.remove(caminoActual.size() - 1);
    }

	/***4. caminoSinCargarCombustible(String ciudad1, String ciudad2, int tanqueAuto):
	List<String>
	Retorna la lista de ciudades que forman un camino para llegar de ciudad1 a ciudad2. El
	auto no debe quedarse sin combustible y no puede cargar. Si no existe camino retorna la
	lista vacía.***/
    public List<String> caminoSinCargarCombustible(String ciudad1, String ciudad2, int tanqueAuto){
        List<String> camino = new ArrayList<>();
        if((mapaCiudades !=null) && (!mapaCiudades.isEmpty())){
            Vertex<String> origen = mapaCiudades.search(ciudad1);
            if(origen !=null) {
                Vertex<String> destino = mapaCiudades.search(ciudad2);
                if(destino !=null) {
                    boolean [] marcas = new boolean [mapaCiudades.getSize()];
                    caminoSinCargarCombustibleDFS(origen, mapaCiudades, marcas, destino, camino, 0 , tanqueAuto);
                }
            }
        }
            return camino;
        }

        private boolean caminoSinCargarCombustibleDFS(Vertex<String> actual, Graph<String> grafo, boolean [] marcas, Vertex<String> destino,List<String> camino, int combustibleActual , int tanqueAuto){
            boolean encontre = false;
            marcas[actual.getPosition()] = true;
            camino.add(actual.getData());
            if(actual == destino){
                encontre = true;
            }else{
                for(Edge<String> arista: grafo.getEdges(actual)){
                    Vertex<String>  ady = arista.getTarget();
                    if(!marcas[ady.getPosition()] && !encontre && (combustibleActual+arista.getWeight()<=tanqueAuto)){
                        encontre = caminoSinCargarCombustibleDFS(ady, grafo, marcas, destino, camino, combustibleActual+arista.getWeight(), tanqueAuto);
                    }
                }
            }
            if(!encontre){
                marcas[actual.getPosition()]=false;
                camino.remove(camino.size()-1);
            }
            return encontre;
        }

	/***5. caminoConMenorCargaDeCombustible (String ciudad1, String ciudad2, int
	tanqueAuto): List<String>	***/
    public List<String> caminoConMenorCargaDeCombustible (String ciudad1, String ciudad2, int tanqueAuto){
        ResultadoCargas mejor = new ResultadoCargas(Integer.MAX_VALUE, new ArrayList<>());
        if((mapaCiudades !=null) && (!mapaCiudades.isEmpty())){
            Vertex<String> vOrigen = mapaCiudades.search(ciudad1);
            if(vOrigen != null){
                Vertex<String> vDestino = mapaCiudades.search(ciudad2);
                if(vDestino != null){
                    boolean[] marca = new boolean[mapaCiudades.getSize()];
                    
                    List<String> caminoActual = new ArrayList<>();
                   caminoConMenorCargaDFS(vOrigen, mapaCiudades, marca, vDestino, caminoActual, mejor, tanqueAuto, 0, tanqueAuto);
                }
            }
        }
        return mejor.getCamino();
    }

    private void caminoConMenorCargaDFS(Vertex<String> vActual, Graph<String> grafo, boolean[] marca, Vertex<String> destino,
                 List<String> caminoActual, ResultadoCargas mejor, int combustible, int cargas, int tanqueAuto) {
    marca[vActual.getPosition()] = true;
    caminoActual.add(vActual.getData());
    if (vActual == destino) {
        if (cargas < mejor.getCargas()) {
            mejor.setCargas(cargas);
            mejor.setCamino(new ArrayList<>(caminoActual));
        }                                   
    } else {                                
        for (Edge<String> arista : grafo.getEdges(vActual)) {
            Vertex<String> ady = arista.getTarget();
            if (!marca[ady.getPosition()] && arista.getWeight() <= tanqueAuto) {
                if (combustible >= arista.getWeight()) {
                    // NO cargo
                    caminoConMenorCargaDFS(ady, grafo, marca, destino, caminoActual, mejor,
                        combustible - arista.getWeight(), cargas, tanqueAuto);
                } else {
                    // CARGO
                    caminoConMenorCargaDFS(ady, grafo, marca, destino, caminoActual, mejor,
                        tanqueAuto - arista.getWeight(), cargas + 1, tanqueAuto);
                }
            }                               
        }                                   
    }                                      
    marca[vActual.getPosition()] = false;   
    caminoActual.remove(caminoActual.size() - 1);
}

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
