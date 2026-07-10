package Modelo;
 public class Cruce {

    private final Semaforo semaforoNorte;
    private final Semaforo semaforoSur;
    private final Semaforo semaforoEste;
    private final Semaforo semaforoOeste;
    private final ControladorCruce controladorCruce;

    public Cruce() {
        this.semaforoNorte = new Semaforo(Direccion.NORTE);
        this.semaforoSur = new Semaforo(Direccion.SUR);
        this.semaforoEste = new Semaforo(Direccion.ESTE);
        this.semaforoOeste = new Semaforo(Direccion.OESTE);
        this.controladorCruce = new ControladorCruce();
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
