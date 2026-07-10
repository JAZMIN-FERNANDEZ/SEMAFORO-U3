package Controlador;
import Modelo.Semaforo;
import Modelo.EstadoSemaforo;
import Modelo.ControladorCruce;

public class HiloSemaforoNS implements Runnable {

    private final Semaforo semaforoNorte;
    private final Semaforo semaforoSur;
    private final ControladorCruce controladorCruce;
    private volatile boolean activo = true;

    public HiloSemaforoNS(Semaforo semaforoNorte, Semaforo semaforoSur, ControladorCruce controladorCruce) {
        this.semaforoNorte = semaforoNorte;
        this.semaforoSur = semaforoSur;
        this.controladorCruce = controladorCruce;
    }

    @Override
    public void run() {
        try {
            while (activo) {
                controladorCruce.solicitarPaso();

                cambiarEstado(EstadoSemaforo.VERDE);
                Thread.sleep(semaforoNorte.getTiempoVerde());

                cambiarEstado(EstadoSemaforo.AMARILLO);
                Thread.sleep(semaforoNorte.getTiempoAmarillo());

                cambiarEstado(EstadoSemaforo.ROJO);

                controladorCruce.liberarPaso();

                Thread.sleep(semaforoNorte.getTiempoRojo());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void cambiarEstado(EstadoSemaforo estado) {
        semaforoNorte.setEstado(estado);
        semaforoSur.setEstado(estado);
    }

    public void detener() {
        activo = false;
    }
}