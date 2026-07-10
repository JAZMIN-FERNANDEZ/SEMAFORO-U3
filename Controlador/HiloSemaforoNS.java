package Controlador;
import Modelo.Semaforo;
import Modelo.EstadoSemaforo;
import Modelo.ControladorCruce;
import Modelo.Direccion;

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

                // Si hay una ambulancia en el eje Este-Oeste, este eje se mantiene en rojo
                // y espera (sin tomar el permiso de cruce) hasta que la emergencia termine.
                if (emergenciaDelOtroEje()) {
                    cambiarEstado(EstadoSemaforo.ROJO);
                    Thread.sleep(150);
                    continue;
                }

                controladorCruce.solicitarPaso();

                cambiarEstado(EstadoSemaforo.VERDE);
                esperarMientras(semaforoNorte.getTiempoVerde());

                // Si mientras estaba en verde llegó una ambulancia de este mismo eje,
                // se mantiene en verde fijo hasta que termine de pasar.
                while (emergenciaDeEsteEje()) {
                    Thread.sleep(150);
                }

                cambiarEstado(EstadoSemaforo.AMARILLO);
                Thread.sleep(semaforoNorte.getTiempoAmarillo());

                cambiarEstado(EstadoSemaforo.ROJO);

                controladorCruce.liberarPaso();

                esperarMientras(semaforoNorte.getTiempoRojo());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean emergenciaDelOtroEje() {
        return controladorCruce.isEmergenciaActiva()
                && controladorCruce.getDireccionEmergencia() != null
                && controladorCruce.getDireccionEmergencia().esEjeEsteOeste();
    }

    private boolean emergenciaDeEsteEje() {
        return controladorCruce.isEmergenciaActiva()
                && controladorCruce.getDireccionEmergencia() != null
                && controladorCruce.getDireccionEmergencia().esEjeNorteSur();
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
        semaforoNorte.setEstado(estado);
        semaforoSur.setEstado(estado);
    }

    public void detener() {
        activo = false;
    }
}