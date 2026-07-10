package Modelo;

public class Semaforo {

    private final Direccion direccion;
    // volatile: lo escriben los hilos de semáforo (NS/EO) y lo leen el hilo de Autos,
    // el hilo de Control de Tránsito y el hilo de repintado de la interfaz.
    private volatile EstadoSemaforo estado;

    
    private int tiempoVerde;
    private int tiempoAmarillo;
    private int tiempoRojo;

    public Semaforo(Direccion direccion) {
        this.direccion = direccion;
        this.estado = EstadoSemaforo.ROJO;
        this.tiempoVerde = 4000;
        this.tiempoAmarillo = 2000;
        this.tiempoRojo = 4000;
    }

   
    public Direccion getDireccion() {
        return direccion;
    }

    public EstadoSemaforo getEstado() {
        return estado;
    }

    public void setEstado(EstadoSemaforo estado) {
        this.estado = estado;
    }

    public int getTiempoVerde() {
        return tiempoVerde;
    }

    public void setTiempoVerde(int tiempoVerde) {
        this.tiempoVerde = tiempoVerde;
    }

    public int getTiempoAmarillo() {
        return tiempoAmarillo;
    }

    public void setTiempoAmarillo(int tiempoAmarillo) {
        this.tiempoAmarillo = tiempoAmarillo;
    }

    public int getTiempoRojo() {
        return tiempoRojo;
    }

    public void setTiempoRojo(int tiempoRojo) {
        this.tiempoRojo = tiempoRojo;
    }

    @Override
    public String toString() {
        return "Semaforo[" + direccion + " -> " + estado + "]";
    }
}