package Vista;
import Modelo.Cruce;
import Modelo.Semaforo;
import Modelo.Cruce;
import Modelo.Semaforo;
import Modelo.EstadoSemaforo;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import java.awt.Image;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Dimension;

public class PanelCruce extends JPanel {

    private final Cruce cruce;

    private Image imgRojo;
    private Image imgAmarillo;
    private Image imgVerde;

    public PanelCruce(Cruce cruce) {
        this.cruce = cruce;
        setBackground(Color.DARK_GRAY);
        setPreferredSize(new Dimension(600, 600));
        cargarImagenes();
    }
     
    private void cargarImagenes() {
    imgRojo = new ImageIcon("imagenes/rojo.png").getImage();
    imgAmarillo = new ImageIcon("imagenes/amarillo.png").getImage();
    imgVerde = new ImageIcon("imagenes/verde.png").getImage();
}

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        dibujarCalles(g2);

        dibujarSemaforo(g2, cruce.getSemaforoNorte(), 270, 80);
        dibujarSemaforo(g2, cruce.getSemaforoSur(), 270, 460);
        dibujarSemaforo(g2, cruce.getSemaforoEste(), 460, 270);
        dibujarSemaforo(g2, cruce.getSemaforoOeste(), 80, 270);
    }

    private void dibujarCalles(Graphics2D g2) {
        g2.setColor(Color.GRAY);
        g2.fillRect(0, 250, 600, 100);
        g2.fillRect(250, 0, 100, 600);

        g2.setColor(Color.WHITE);
        g2.drawLine(0, 300, 600, 300);
        g2.drawLine(300, 0, 300, 600);
    }

    private void dibujarSemaforo(Graphics2D g2, Semaforo semaforo, int x, int y) {
        Image imagen = imagenDeEstado(semaforo.getEstado());
        g2.drawImage(imagen, x, y, 50, 50, this);
    }

    private Image imagenDeEstado(EstadoSemaforo estado) {
        if (estado.esVerde()) return imgVerde;
        if (estado.esAmarillo()) return imgAmarillo;
        return imgRojo;
    }
}
