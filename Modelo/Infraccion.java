package Modelo;
import java.time.LocalDateTime;

public class Infraccion {

    private final int idAuto;
    private final Direccion direccion;
    private final String descripcion;
    private final LocalDateTime fechaHora;

    public Infraccion(int idAuto, Direccion direccion, String descripcion) {
        this.idAuto = idAuto;
        this.direccion = direccion;
        this.descripcion = descripcion;
        this.fechaHora = LocalDateTime.now();
    }

    public int getIdAuto() {
        return idAuto;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    @Override
    public String toString() {
        return "[" + fechaHora + "] Auto " + idAuto + " (" + direccion + "): " + descripcion;
    }
}