package tp5.ejercicio6;
import tp5.ejercicio1.*;
import tp5.ejercicio1.listaAdy.AdjListGraph;
import java.util.*;

public class BuscadorDeCaminos {
    private Graph<String> bosque;

    public BuscadorDeCaminos(Graph<String> bosque) {
        this.bosque = bosque;
    }

    public List<List<String>> recorridosMasSeguro() {
       List<List<String>> caminos = new ArrayList<>();
       if (bosque != null && !bosque.isEmpty()) {
            Vertex<String> vCaperucita = bosque.search("Casa Caperucita");
            if (vCaperucita != null) {
                Vertex<String> vAbuelita = bosque.search("Casa Abuelita");
                if (vAbuelita != null) {
                    boolean[] marca = new boolean[bosque.getSize()];
                    List<String> caminoActual = new ArrayList<>();
                    dfs(vCaperucita, bosque, marca, caminoActual, vAbuelita, caminos);
                }
            }
       } return caminos;
    }

    private void dfs(Vertex<String> actual, Graph<String> bosque, boolean[] marca, List<String> caminoActual, Vertex<String> destino, List<List<String>> caminos) {
        marca[actual.getPosition()] = true;
        caminoActual.add(actual.getData());
        if (actual == destino) {
            caminos.add(new ArrayList<>(caminoActual));
        } else {
            for (Edge<String> arista : bosque.getEdges(actual)) {
                Vertex<String> ady = arista.getTarget();
                if ((!marca[ady.getPosition()]) && (arista.getWeight() < 5)) {
                    dfs(ady, bosque, marca, caminoActual, destino, caminos);
                }
            }
        }
        marca[actual.getPosition()] = false;
        caminoActual.remove(caminoActual.size() - 1);
    }

	public static void main (String[] args) {
	       Graph<String> bosque = new AdjListGraph<String>();
	       Vertex<String> v1 = bosque.createVertex("Casa Caperucita");
	       Vertex<String> v2 = bosque.createVertex("Claro 3");
	       Vertex<String> v3 = bosque.createVertex("Claro 1");
	       Vertex<String> v4 = bosque.createVertex("Claro 2");
	       Vertex<String> v5 = bosque.createVertex("Claro 5");
	       Vertex<String> v6 = bosque.createVertex("Claro 4");
	       Vertex<String> v7 = bosque.createVertex("Casa Abuelita");
	       bosque.connect(v1, v2, 4);
	       bosque.connect(v2, v1, 4);
	       bosque.connect(v1, v3, 3);
	       bosque.connect(v3, v1, 3);
	       bosque.connect(v1, v4, 4);
	       bosque.connect(v4, v1, 4);
	       bosque.connect(v2, v5, 15);
	       bosque.connect(v5, v2, 15);
	       bosque.connect(v3, v5, 3);
	       bosque.connect(v5, v3, 3);
	       bosque.connect(v4, v3, 4);
	       bosque.connect(v3, v4, 4);
	       bosque.connect(v4, v5, 11);
	       bosque.connect(v5, v4, 11);
	       bosque.connect(v4, v6, 10);
	       bosque.connect(v6, v4, 10);
	       bosque.connect(v4, v3, 4);
	       bosque.connect(v3, v4, 4);
	       bosque.connect(v5, v7, 4);
	       bosque.connect(v7, v5, 4);
	       bosque.connect(v6, v7, 9);
	       bosque.connect(v7, v6, 9);
	       BuscadorDeCaminos bosquecito = new BuscadorDeCaminos(bosque);
	       
	       
	       System.out.println(bosquecito.recorridosMasSeguro());
}
}
