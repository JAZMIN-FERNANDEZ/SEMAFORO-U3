package Modelo;

 

public class Direccion {

    
    public static final Direccion NORTE = new Direccion("Norte");
    public static final Direccion SUR = new Direccion("Sur");
    public static final Direccion ESTE = new Direccion("Este");
    public static final Direccion OESTE = new Direccion("Oeste");

    private final String nombre;

   
    private Direccion(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public Direccion getOpuesta() {
        if (this == NORTE) 
        return SUR;
        if (this == SUR) 
        return NORTE;
        if (this == ESTE) 
        return OESTE;
        if (this == OESTE)
        return ESTE;
        return null;
    }

    public boolean esEjeNorteSur() {
        return this == NORTE || this == SUR;
    }

    public boolean esEjeEsteOeste() {
        return this == ESTE || this == OESTE;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
