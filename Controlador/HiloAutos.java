package Controlador;
import Modelo.Auto;
import Modelo.Cruce;
import Modelo.Direccion;
import Modelo.EstadoSemaforo;
import Modelo.Semaforo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
public class HiloAutos implements Runnable {

    // Límites del área de intersección (coinciden con lo dibujado en PanelCruce: calles 250-350).
    private static final int BOX_MIN = 250;
    private static final int BOX_MAX = 350;
    private static final int CANVAS = 600;

    // Líneas de "alto": qué tan cerca de la caja se debe frenar un auto si el semáforo está en rojo.
    private static final int STOP_NORTE = BOX_MIN - 35;   // y <= 240
    private static final int STOP_SUR = BOX_MAX + 35;      // y >= 360
    private static final int STOP_ESTE = BOX_MAX + 35;     // x >= 360
    private static final int STOP_OESTE = BOX_MIN - 35;    // x <= 240

    private static final int TICK_MS = 50;

    // Distancia mínima (en px) que debe guardar un auto respecto al que tiene enfrente,
    // en su mismo carril, para no encimarse mientras esperan o avanzan.
    private static final double SEPARACION_MINIMA = 60.0;

    // Tolerancia (en px) para considerar que dos autos van en el mismo carril
    // (misma coordenada perpendicular a su sentido de avance).
    private static final double TOLERANCIA_CARRIL = 15.0;

    // Máximo de autos "en fila" (aún sin decidir su giro) permitidos por dirección al
    // mismo tiempo, para no saturar visualmente cada entrada del cruce.
    private static final int MAX_AUTOS_POR_DIRECCION = 3;

    private final Cruce cruce;
    private final Random random = new Random();
    private volatile boolean activo = true;

    // Controla cada cuántos ticks aparece un auto nuevo (se reinicia con valor aleatorio).
    private int ticksParaSiguienteAuto;

    public HiloAutos(Cruce cruce) {
        this.cruce = cruce;
        reiniciarContadorGeneracion();
    }

    @Override
    public void run() {
        try {
            while (activo) {
                generarAutoSiCorresponde();
                moverAutos();
                Thread.sleep(TICK_MS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void detener() {
        activo = false;
    }

    /** Permite generar una ambulancia manualmente (por ejemplo, desde un botón de la interfaz). */
    public void generarAmbulancia() {
        Direccion direccion = direccionAleatoria();
        Auto ambulancia = crearAuto(direccion, 3.0);
        ambulancia.setEsAmbulancia(true);
        cruce.agregarAuto(ambulancia);
    }

    private void generarAutoSiCorresponde() {
        ticksParaSiguienteAuto--;
        if (ticksParaSiguienteAuto <= 0) {
            Direccion direccion = direccionConEspacioDisponible();
            if (direccion != null) {
                double velocidad = 2.0 + random.nextDouble() * 1.5;
                cruce.agregarAuto(crearAuto(direccion, velocidad));
            }
            // Si las 4 direcciones ya están al tope, simplemente no se genera auto este
            // ciclo; se vuelve a intentar en el siguiente.
            reiniciarContadorGeneracion();
        }
    }

    private void reiniciarContadorGeneracion() {
        // Un auto nuevo aproximadamente cada 1 a 2.5 segundos.
        ticksParaSiguienteAuto = 20 + random.nextInt(30);
    }

    private Direccion direccionConEspacioDisponible() {
        List<Direccion> direcciones = new ArrayList<>(Arrays.asList(
                Direccion.NORTE, Direccion.SUR, Direccion.ESTE, Direccion.OESTE));
        Collections.shuffle(direcciones, random);
        for (Direccion direccion : direcciones) {
            if (contarAutosEnDireccion(direccion) < MAX_AUTOS_POR_DIRECCION) {
                return direccion;
            }
        }
        return null;
    }

    /** Cuenta los autos que van en esa dirección y aún no han decidido su giro (es
     *  decir, siguen "en fila" antes o dentro de la caja del cruce). */
    private int contarAutosEnDireccion(Direccion direccion) {
        int contador = 0;
        for (Auto auto : cruce.getAutos()) {
            if (auto.getDireccion() == direccion && !auto.isGiroDecidido()) {
                contador++;
            }
        }
        return contador;
    }

    /** Dirección totalmente al azar, sin importar el tope de la fila (la usa la
     *  ambulancia, que tiene prioridad y puede aparecer en cualquier entrada). */
    private Direccion direccionAleatoria() {
        Direccion[] direcciones = { Direccion.NORTE, Direccion.SUR, Direccion.ESTE, Direccion.OESTE };
        return direcciones[random.nextInt(direcciones.length)];
    }

    private Auto crearAuto(Direccion direccion, double velocidad) {
        double x;
        double y;
        double rumboX = 0;
        double rumboY = 0;

        if (direccion == Direccion.NORTE) {       // entra por arriba, avanza hacia abajo
            x = 275;
            y = -20;
            rumboY = 1;
        } else if (direccion == Direccion.SUR) {  // entra por abajo, avanza hacia arriba
            x = 325;
            y = CANVAS + 20;
            rumboY = -1;
        } else if (direccion == Direccion.ESTE) { // entra por la derecha, avanza hacia la izquierda
            x = CANVAS + 20;
            y = 275;
            rumboX = -1;
        } else {                                   // OESTE: entra por la izquierda, avanza hacia la derecha
            x = -20;
            y = 325;
            rumboX = 1;
        }

        Auto auto = new Auto(direccion, x, y, velocidad);
        auto.setRumboX(rumboX);
        auto.setRumboY(rumboY);
        // ~10% de los autos son "infractores": no respetan el semáforo en rojo.
        // Esto le da trabajo real al Hilo de Control de Tránsito para detectar infracciones.
        auto.setInfractor(random.nextInt(100) < 10);
        return auto;
    }

    private void moverAutos() {
        List<Auto> autos = cruce.getAutos();
        for (Auto auto : autos) {
            actualizarAuto(auto);
        }
    }

    private void actualizarAuto(Auto auto) {
        // 1) ¿Debe frenar por un semáforo en rojo/amarillo antes de entrar a la caja?
        if (debeFrenar(auto)) {
            if (!auto.isDetenido()) {
                auto.setDetenido(true);
                auto.setInstanteDetenido(System.currentTimeMillis());
            }
            return; // se queda quieto este tick
        }

        if (auto.isDetenido()) {
            auto.setDetenido(false);
            auto.setInstanteDetenido(0L);
        }

        // 2) ¿Ya está dentro de la caja y no ha decidido su giro? Decide una vez: recto, izquierda o derecha.
        if (!auto.isGiroDecidido() && dentroDeLaCaja(auto)) {
            decidirGiro(auto);
            auto.setGiroDecidido(true);
        }

        // 3) Chequeo de cercanía con el auto de enfrente EN SU CARRIL ACTUAL (ya
        //    considerando el giro recién decidido, si lo hubo). Esto evita que dos
        //    autos que confluyen en el mismo carril tras un giro se encimen.
        if (hayAutoDelanteMuyCerca(auto)) {
            if (!auto.isDetenido()) {
                auto.setDetenido(true);
                auto.setInstanteDetenido(System.currentTimeMillis());
            }
            return;
        }

        if (auto.isDetenido()) {
            auto.setDetenido(false);
            auto.setInstanteDetenido(0L);
        }

        // 4) Avanzar según su rumbo actual.
        auto.setPosicionX(auto.getPosicionX() + auto.getRumboX() * auto.getVelocidad());
        auto.setPosicionY(auto.getPosicionY() + auto.getRumboY() * auto.getVelocidad());

        // 5) Si salió del área visible, se elimina del cruce.
        if (fueraDelCanvas(auto)) {
            cruce.removerAuto(auto);
        }
    }

    private boolean debeFrenar(Auto auto) {
        // Las ambulancias no se detienen en rojo: tienen prioridad (el Hilo de Control les da vía libre).
        // Los autos "infractores" tampoco se detienen: el Hilo de Control los detecta y los reporta.
        if (auto.isEsAmbulancia() || auto.isInfractor()) {
            return false;
        }

        
        if (auto.isGiroDecidido()) {
            return false;
        }

        // Primero: si hay un auto justo delante (mismo carril) muy cerca, se guarda
        // distancia sin importar el semáforo. Esto evita que los autos se encimen en la fila.
        if (hayAutoDelanteMuyCerca(auto)) {
            return true;
        }

        Direccion direccion = auto.getDireccion();
        Semaforo semaforo = cruce.getSemaforoPorDireccion(direccion);
        boolean puedeAvanzar = semaforo.getEstado().esVerde();

        if (direccion == Direccion.NORTE) {
            return !puedeAvanzar && auto.getPosicionY() >= STOP_NORTE;
        } else if (direccion == Direccion.SUR) {
            return !puedeAvanzar && auto.getPosicionY() <= STOP_SUR;
        } else if (direccion == Direccion.ESTE) {
            return !puedeAvanzar && auto.getPosicionX() <= STOP_ESTE;
        } else {
            return !puedeAvanzar && auto.getPosicionX() >= STOP_OESTE;
        }
    }

    private boolean hayAutoDelanteMuyCerca(Auto auto) {
        for (Auto otro : cruce.getAutos()) {
            if (otro == auto) {
                continue;
            }
            if (!mismoCarril(auto, otro)) {
                continue;
            }
            Double distancia = distanciaSiEstaAdelante(auto, otro);
            if (distancia != null && distancia < SEPARACION_MINIMA) {
                return true;
            }
        }
        return false;
    }

    private boolean mismoCarril(Auto a, Auto b) {
        if (Double.compare(a.getRumboX(), b.getRumboX()) != 0
                || Double.compare(a.getRumboY(), b.getRumboY()) != 0) {
            return false;
        }
        if (a.getRumboY() != 0) {
            // Movimiento vertical: el carril lo define X.
            return Math.abs(a.getPosicionX() - b.getPosicionX()) < TOLERANCIA_CARRIL;
        } else {
            // Movimiento horizontal (o auto aún sin rumbo definido): el carril lo define Y.
            return Math.abs(a.getPosicionY() - b.getPosicionY()) < TOLERANCIA_CARRIL;
        }
    }

    private Double distanciaSiEstaAdelante(Auto auto, Auto otro) {
        if (auto.getRumboY() > 0) {        // avanza hacia abajo (y creciente)
            double diferencia = otro.getPosicionY() - auto.getPosicionY();
            return diferencia > 0 ? diferencia : null;
        } else if (auto.getRumboY() < 0) { // avanza hacia arriba (y decreciente)
            double diferencia = auto.getPosicionY() - otro.getPosicionY();
            return diferencia > 0 ? diferencia : null;
        } else if (auto.getRumboX() < 0) { // avanza hacia la izquierda (x decreciente)
            double diferencia = auto.getPosicionX() - otro.getPosicionX();
            return diferencia > 0 ? diferencia : null;
        } else if (auto.getRumboX() > 0) { // avanza hacia la derecha (x creciente)
            double diferencia = otro.getPosicionX() - auto.getPosicionX();
            return diferencia > 0 ? diferencia : null;
        }
        return null; // sin rumbo definido todavía
    }

    private boolean dentroDeLaCaja(Auto auto) {
        double x = auto.getPosicionX();
        double y = auto.getPosicionY();
        return x >= BOX_MIN && x <= BOX_MAX && y >= BOX_MIN && y <= BOX_MAX;
    }

    private void decidirGiro(Auto auto) {
        int opcion = random.nextInt(2); // 0 = de frente (50%), 1 = derecha (50%)
        if (opcion == 1) {
            girarDerecha(auto);
            auto.setTipoGiro("derecha");
        } else {
            auto.setTipoGiro("recto");
        }
    }

    // Rotación de 90° del vector de movimiento (coordenadas de pantalla, y hacia abajo).
    private void girarDerecha(Auto auto) {
        double nuevoRumboX = -auto.getRumboY();
        double nuevoRumboY = auto.getRumboX();
        auto.setRumboX(nuevoRumboX);
        auto.setRumboY(nuevoRumboY);
        if (auto.getDireccion() == Direccion.NORTE) {
            auto.setPosicionY(275);
        }

        if (auto.getDireccion() == Direccion.SUR) {
            auto.setPosicionY(325);
        }

        if (auto.getDireccion() == Direccion.ESTE) {
            auto.setPosicionX(325);
        }

        if (auto.getDireccion() == Direccion.OESTE) {
            auto.setPosicionX(275);
        }
    }

    private boolean fueraDelCanvas(Auto auto) {
        double x = auto.getPosicionX();
        double y = auto.getPosicionY();
        return x < -30 || x > CANVAS + 30 || y < -30 || y > CANVAS + 30;
    }
}