package Modelo;

public class Auto {

    private static int contador = 0; 
    private final int id;
    private Direccion direccion;      
    private double posicionX;
    private double posicionY;
    private double velocidad;
    private boolean detenido;
    private boolean esAmbulancia;

    public Auto(Direccion direccion, double posicionX, double posicionY, double velocidad) {
        this.id = ++contador;
        this.direccion = direccion;
        this.posicionX = posicionX;
        this.posicionY = posicionY;
        this.velocidad = velocidad;
        this.detenido = false;
        this.esAmbulancia = false;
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
