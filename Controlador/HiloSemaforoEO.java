package Controlador;
import Modelo.Semaforo;
import Modelo.EstadoSemaforo;
import Modelo.ControladorCruce;
import Modelo.Direccion;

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

                // Si hay una ambulancia en el eje Norte-Sur, este eje se queda en rojo
                // esperando (sin pedir el permiso de cruce) hasta que termine la emergencia.
                if (emergenciaDelOtroEje()) {
                    cambiarEstado(EstadoSemaforo.ROJO);
                    Thread.sleep(150);
                    continue;
                }

                controladorCruce.solicitarPaso();

                cambiarEstado(EstadoSemaforo.VERDE);
                esperarMientras(semaforoEste.getTiempoVerde());

                // Si llegó una ambulancia de este mismo eje mientras estaba en verde,
                // se mantiene en verde fijo hasta que termine de pasar.
                while (emergenciaDeEsteEje()) {
                    Thread.sleep(150);
                }

                cambiarEstado(EstadoSemaforo.AMARILLO);
                Thread.sleep(semaforoEste.getTiempoAmarillo());

                cambiarEstado(EstadoSemaforo.ROJO);

                controladorCruce.liberarPaso();

                esperarMientras(semaforoEste.getTiempoRojo());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean emergenciaDelOtroEje() {
        return controladorCruce.isEmergenciaActiva()
                && controladorCruce.getDireccionEmergencia() != null
                && controladorCruce.getDireccionEmergencia().esEjeNorteSur();
    }

    private boolean emergenciaDeEsteEje() {
        return controladorCruce.isEmergenciaActiva()
                && controladorCruce.getDireccionEmergencia() != null
                && controladorCruce.getDireccionEmergencia().esEjeEsteOeste();
    }

    // Duerme por tramos cortos para poder reaccionar rápido si aparece una ambulancia.
    private void esperarMientras(int milisegundos) throws InterruptedException {
        int restante = milisegundos;
        while (restante > 0 && activo) {
            int paso = Math.min(150, restante);
            Thread.sleep(paso);
            restante -= paso;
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
