package tp5.ejercicio3;

import java.util.List;

public class ResultadoCamino {
    private int costo;
    private List<String> camino;

    public ResultadoCamino(int costo, List<String> camino) {
        this.costo = costo;
        this.camino = camino;
    }

    public int getCosto() {
        return costo;
    }

    public void setCosto(int costo) {
        this.costo = costo;
    }

    public List<String> getCamino() {
        return camino;
    }

    public void setCamino(List<String> camino) {
        this.camino = camino;
    }
}
