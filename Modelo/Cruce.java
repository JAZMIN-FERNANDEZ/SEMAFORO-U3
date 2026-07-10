package Modelo;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Cruce {

    private final Semaforo semaforoNorte;
    private final Semaforo semaforoSur;
    private final Semaforo semaforoEste;
    private final Semaforo semaforoOeste;
    private final ControladorCruce controladorCruce;

    // Listas thread-safe: el Hilo de Autos escribe, el Hilo de Control y la Vista solo leen.
    private final List<Auto> autos = new CopyOnWriteArrayList<>();
    private final List<Infraccion> infracciones = new CopyOnWriteArrayList<>();

    public Cruce() {
        this.semaforoNorte = new Semaforo(Direccion.NORTE);
        this.semaforoSur = new Semaforo(Direccion.SUR);
        this.semaforoEste = new Semaforo(Direccion.ESTE);
        this.semaforoOeste = new Semaforo(Direccion.OESTE);
        this.controladorCruce = new ControladorCruce();
    }

    public List<Auto> getAutos() {
        return autos;
    }

    public void agregarAuto(Auto auto) {
        autos.add(auto);
    }

    public void removerAuto(Auto auto) {
        autos.remove(auto);
    }

    public List<Infraccion> getInfracciones() {
        return infracciones;
    }

    public void agregarInfraccion(Infraccion infraccion) {
        infracciones.add(infraccion);
    }

    public Semaforo getSemaforoNorte() {
        return semaforoNorte;
    }

    public Semaforo getSemaforoSur() {
        return semaforoSur;
    }

    public Semaforo getSemaforoEste() {
        return semaforoEste;
    }

    public Semaforo getSemaforoOeste() {
        return semaforoOeste;
    }

    public ControladorCruce getControladorCruce() {
        return controladorCruce;
    }

    public Semaforo getSemaforoPorDireccion(Direccion direccion) {
    if (direccion == Direccion.NORTE)
    return semaforoNorte;
    if (direccion == Direccion.SUR) 
    return semaforoSur;
    if (direccion == Direccion.ESTE) 
    return semaforoEste;
    if (direccion == Direccion.OESTE) 
    return semaforoOeste;
    return null;
}
 }
