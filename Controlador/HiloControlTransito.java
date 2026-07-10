package Controlador;


import Modelo.Auto;
import Modelo.Cruce;
import Modelo.Direccion;
import Modelo.Infraccion;
import Modelo.Semaforo;

import java.util.List;

/**
 * Hilo 4: Control de Tránsito.
 * No mueve autos ni cambia semáforos directamente (salvo la excepción de la ambulancia);
 * su trabajo es VIGILAR el cruce: detectar infracciones y dar prioridad a emergencias.
 */
public class HiloControlTransito implements Runnable {

    private static final int BOX_MIN = 250;
    private static final int BOX_MAX = 350;
    private static final int MS_MAXIMO_DETENIDO_EN_VERDE = 2500;
    private static final long CICLO_MS = 300;

    private final Cruce cruce;
    private volatile boolean activo = true;

    // Ambulancia a la que se le está dando prioridad actualmente (si hay alguna).
    private Auto ambulanciaEnCurso;

    public HiloControlTransito(Cruce cruce) {
        this.cruce = cruce;
    }

    @Override
    public void run() {
        try {
            while (activo) {
                List<Auto> autos = cruce.getAutos();

                administrarAmbulancia(autos);
                detectarInfraccionesDeRojo(autos);
                detectarAutosDetenidosEnVerde(autos);
                detectarGiroIndebido(autos);
                detectarDobleOcupacionDelCruce(autos);

                Thread.sleep(CICLO_MS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void detener() {
        activo = false;
    }

    // --- 1) Prioridad de ambulancia ---
    private void administrarAmbulancia(List<Auto> autos) {
        if (ambulanciaEnCurso != null) {
            boolean sigueEnElCruce = autos.contains(ambulanciaEnCurso) && dentroDeLaCaja(ambulanciaEnCurso);
            boolean salioDelTablero = !autos.contains(ambulanciaEnCurso);
            if (!sigueEnElCruce || salioDelTablero) {
                cruce.getControladorCruce().desactivarEmergencia();
                ambulanciaEnCurso = null;
            }
            return;
        }

        for (Auto auto : autos) {
            if (auto.isEsAmbulancia()) {
                ambulanciaEnCurso = auto;
                cruce.getControladorCruce().activarEmergencia(auto.getDireccion());
                break;
            }
        }
    }

    // --- 2) Se pasó el semáforo en rojo ---
    private void detectarInfraccionesDeRojo(List<Auto> autos) {
        for (Auto auto : autos) {
            if (auto.isEsAmbulancia() || auto.isInfraccionRojoRegistrada()) {
                continue;
            }
            if (!dentroDeLaCaja(auto)) {
                continue;
            }
            Semaforo semaforo = cruce.getSemaforoPorDireccion(auto.getDireccion());
            if (!semaforo.getEstado().esVerde()) {
                registrarInfraccion(auto, "Se pasó el semáforo en " + semaforo.getEstado());
                auto.setInfraccionRojoRegistrada(true);
            }
        }
    }

    // --- 3) Auto detenido aunque su semáforo está en verde (posible falla o bloqueo) ---
    private void detectarAutosDetenidosEnVerde(List<Auto> autos) {
        long ahora = System.currentTimeMillis();
        for (Auto auto : autos) {
            if (!auto.isDetenido() || auto.isInfraccionDetenidoRegistrada()) {
                continue;
            }
            Semaforo semaforo = cruce.getSemaforoPorDireccion(auto.getDireccion());
            long tiempoDetenido = ahora - auto.getInstanteDetenido();
            if (semaforo.getEstado().esVerde() && tiempoDetenido > MS_MAXIMO_DETENIDO_EN_VERDE) {
                registrarInfraccion(auto, "Permaneció detenido teniendo luz verde");
                auto.setInfraccionDetenidoRegistrada(true);
            }
        }
    }

    // --- 4) Giro a la izquierda indebido: cruza con un auto que viene de frente en línea recta ---
    private void detectarGiroIndebido(List<Auto> autos) {
        for (Auto auto : autos) {
            if (auto.isInfraccionGiroRegistrada() || !"izquierda".equals(auto.getTipoGiro())) {
                continue;
            }
            if (!dentroDeLaCaja(auto)) {
                continue;
            }
            Direccion opuesta = auto.getDireccion().getOpuesta();
            for (Auto otro : autos) {
                if (otro == auto || !dentroDeLaCaja(otro)) {
                    continue;
                }
                if (otro.getDireccion() == opuesta && "recto".equals(otro.getTipoGiro())) {
                    registrarInfraccion(auto, "Giro a la izquierda indebido: cruzó con tráfico de frente (auto " + otro.getId() + ")");
                    auto.setInfraccionGiroRegistrada(true);
                    break;
                }
            }
        }
    }

    // --- 5) Dos autos de ejes distintos ocupando el cruce al mismo tiempo ---
    private void detectarDobleOcupacionDelCruce(List<Auto> autos) {
        Auto autoEjeNS = null;
        Auto autoEjeEO = null;
        for (Auto auto : autos) {
            if (!dentroDeLaCaja(auto)) {
                continue;
            }
            if (auto.getDireccion().esEjeNorteSur()) {
                autoEjeNS = auto;
            } else {
                autoEjeEO = auto;
            }
        }
        if (autoEjeNS != null && autoEjeEO != null && !autoEjeNS.isInfraccionColisionRegistrada()) {
            registrarInfraccion(autoEjeNS,
                    "Posible colisión: ocupó el cruce junto con el auto " + autoEjeEO.getId() + " del otro eje");
            autoEjeNS.setInfraccionColisionRegistrada(true);
        }
    }

    private void registrarInfraccion(Auto auto, String descripcion) {
        cruce.agregarInfraccion(new Infraccion(auto.getId(), auto.getDireccion(), descripcion));
    }

    private boolean dentroDeLaCaja(Auto auto) {
        double x = auto.getPosicionX();
        double y = auto.getPosicionY();
        return x >= BOX_MIN && x <= BOX_MAX && y >= BOX_MIN && y <= BOX_MAX;
    }
}