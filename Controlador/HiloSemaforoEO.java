package Controlador;
import Modelo.Semaforo;
import Modelo.EstadoSemaforo;
import Modelo.ControladorCruce;
public class HiloSemaforoEO implements Runnable {

    private final Semaforo semaforoEste;
    private final Semaforo semaforoOeste;
    private final ControladorCruce controladorCruce;
    private volatile boolean activo = true;

    public HiloSemaforoEO(Semaforo semaforoEste, Semaforo semaforoOeste, ControladorCruce controladorCruce) {
        this.semaforoEste = semaforoEste;
        this.semaforoOeste = semaforoOeste;
        this.controladorCruce = controladorCruce;
    }

    @Override
    public void run() {
        try {
            while (activo) {
                controladorCruce.solicitarPaso();

                cambiarEstado(EstadoSemaforo.VERDE);
                Thread.sleep(semaforoEste.getTiempoVerde());

                cambiarEstado(EstadoSemaforo.AMARILLO);
                Thread.sleep(semaforoEste.getTiempoAmarillo());

                cambiarEstado(EstadoSemaforo.ROJO);

                controladorCruce.liberarPaso();

                Thread.sleep(semaforoEste.getTiempoRojo());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void cambiarEstado(EstadoSemaforo estado) {
        semaforoEste.setEstado(estado);
        semaforoOeste.setEstado(estado);
    }

    public void detener() {
        activo = false;
    }
}
