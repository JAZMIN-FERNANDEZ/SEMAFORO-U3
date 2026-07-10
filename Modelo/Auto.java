package Modelo;

public class Auto {

    private static int contador = 0; 
    private final int id;

    // IMPORTANTE: estos campos los escribe el Hilo de Autos y los leen el Hilo de Control
    // de Tránsito y el Hilo de la interfaz gráfica (repintado). Sin "volatile", la JVM no
    // garantiza que un hilo vea de inmediato los cambios hechos por otro hilo: se podían
    // "congelar" autos (el hilo de control seguía viendo una posición vieja en caché).
    private volatile Direccion direccion;
    private volatile double posicionX;
    private volatile double posicionY;
    private volatile double velocidad;
    private volatile boolean detenido;
    private volatile boolean esAmbulancia;

    // --- Movimiento (hacia dónde avanza el auto en cada instante) ---
    private volatile double rumboX;
    private volatile double rumboY;
    private volatile boolean giroDecidido;

    // --- Datos que usa el Hilo de Control de Tránsito para detectar infracciones ---
    private volatile long instanteDetenido;
    private volatile boolean infraccionRojoRegistrada;
    private volatile boolean infraccionDetenidoRegistrada;
    private volatile boolean infraccionGiroRegistrada;
    private volatile boolean infraccionColisionRegistrada;
    private volatile String tipoGiro = "recto"; // "recto", "izquierda" o "derecha"
    private volatile boolean infractor;         // auto "rebelde" que no respeta el semáforo en rojo

    public Auto(Direccion direccion, double posicionX, double posicionY, double velocidad) {
        this.id = ++contador;
        this.direccion = direccion;
        this.posicionX = posicionX;
        this.posicionY = posicionY;
        this.velocidad = velocidad;
        this.detenido = false;
        this.esAmbulancia = false;
        this.giroDecidido = false;
        this.instanteDetenido = 0L;
        this.infraccionRojoRegistrada = false;
        this.infraccionDetenidoRegistrada = false;
    }

    public double getRumboX() {
        return rumboX;
    }

    public void setRumboX(double rumboX) {
        this.rumboX = rumboX;
    }

    public double getRumboY() {
        return rumboY;
    }

    public void setRumboY(double rumboY) {
        this.rumboY = rumboY;
    }

    public boolean isGiroDecidido() {
        return giroDecidido;
    }

    public void setGiroDecidido(boolean giroDecidido) {
        this.giroDecidido = giroDecidido;
    }

    public long getInstanteDetenido() {
        return instanteDetenido;
    }

    public void setInstanteDetenido(long instanteDetenido) {
        this.instanteDetenido = instanteDetenido;
    }

    public boolean isInfraccionRojoRegistrada() {
        return infraccionRojoRegistrada;
    }

    public void setInfraccionRojoRegistrada(boolean infraccionRojoRegistrada) {
        this.infraccionRojoRegistrada = infraccionRojoRegistrada;
    }

    public boolean isInfraccionDetenidoRegistrada() {
        return infraccionDetenidoRegistrada;
    }

    public void setInfraccionDetenidoRegistrada(boolean infraccionDetenidoRegistrada) {
        this.infraccionDetenidoRegistrada = infraccionDetenidoRegistrada;
    }

    public boolean isInfraccionGiroRegistrada() {
        return infraccionGiroRegistrada;
    }

    public void setInfraccionGiroRegistrada(boolean infraccionGiroRegistrada) {
        this.infraccionGiroRegistrada = infraccionGiroRegistrada;
    }

    public boolean isInfraccionColisionRegistrada() {
        return infraccionColisionRegistrada;
    }

    public void setInfraccionColisionRegistrada(boolean infraccionColisionRegistrada) {
        this.infraccionColisionRegistrada = infraccionColisionRegistrada;
    }

    public String getTipoGiro() {
        return tipoGiro;
    }

    public void setTipoGiro(String tipoGiro) {
        this.tipoGiro = tipoGiro;
    }

    public boolean isInfractor() {
        return infractor;
    }

    public void setInfractor(boolean infractor) {
        this.infractor = infractor;
    }

    public int getId() {
        return id;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public void setDireccion(Direccion direccion) {
        this.direccion = direccion;
    }

    public double getPosicionX() {
        return posicionX;
    }

    public void setPosicionX(double posicionX) {
        this.posicionX = posicionX;
    }

    public double getPosicionY() {
        return posicionY;
    }

    public void setPosicionY(double posicionY) {
        this.posicionY = posicionY;
    }

    public double getVelocidad() {
        return velocidad;
    }

    public void setVelocidad(double velocidad) {
        this.velocidad = velocidad;
    }

    public boolean isDetenido() {
        return detenido;
    }

    public void setDetenido(boolean detenido) {
        this.detenido = detenido;
    }

    public boolean isEsAmbulancia() {
        return esAmbulancia;
    }

    public void setEsAmbulancia(boolean esAmbulancia) {
        this.esAmbulancia = esAmbulancia;
    }

    @Override
    public String toString() {
        return "Auto[" + id + ", " + direccion + ", detenido=" + detenido +
               ", ambulancia=" + esAmbulancia + "]";
    }
}