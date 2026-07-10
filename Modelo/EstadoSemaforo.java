package Modelo;

public class EstadoSemaforo {

    public static final EstadoSemaforo VERDE = new EstadoSemaforo("Verde");
    public static final EstadoSemaforo AMARILLO = new EstadoSemaforo("Amarillo");
    public static final EstadoSemaforo ROJO = new EstadoSemaforo("Rojo");

    private final String nombre;

    private EstadoSemaforo(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean esVerde() {
        return this == VERDE;
    }

    public boolean esAmarillo() {
        return this == AMARILLO;
    }

    public boolean esRojo() {
        return this == ROJO;
    }

    @Override
    public String toString() {
        return nombre;
    }
}