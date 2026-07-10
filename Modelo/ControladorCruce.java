package Modelo;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;

public class ControladorCruce {

    private final Semaphore permisoCruce = new Semaphore(1);
    private final AtomicBoolean emergenciaActiva = new AtomicBoolean(false);
    private Direccion direccionEmergencia;

    public void solicitarPaso() throws InterruptedException {
        permisoCruce.acquire();
    }

    public void liberarPaso() {
        permisoCruce.release();
    }

    public boolean isEmergenciaActiva() {
        return emergenciaActiva.get();
    }

    public void activarEmergencia(Direccion direccion) {
        this.direccionEmergencia = direccion;
        emergenciaActiva.set(true);
    }

    public void desactivarEmergencia() {
        emergenciaActiva.set(false);
        this.direccionEmergencia = null;
    }

    public Direccion getDireccionEmergencia() {
        return direccionEmergencia;
    }
}