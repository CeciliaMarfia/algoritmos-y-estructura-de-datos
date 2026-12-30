package tp5.ejercicio3;

import java.util.List;

public class ResultadoCargas {
    private int cargas;
    private List<String> camino;

    public ResultadoCargas(int cargas, List<String> camino) {
        this.cargas = cargas;
        this.camino = camino;
    }

    public int getCargas() {
        return cargas;
    }

    public void setCargas(int cargas) {
        this.cargas = cargas;
    }

    public List<String> getCamino() {
        return camino;
    }

    public void setCamino(List<String> camino) {
        this.camino = camino;
    }
}
