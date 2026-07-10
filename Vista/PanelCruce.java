package Vista;

import Modelo.Auto;
import Modelo.Cruce;
import Modelo.Semaforo;
import Modelo.EstadoSemaforo;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Dimension;

public class PanelCruce extends JPanel {

    private final Cruce cruce;

    // --- Geometría del cruce (debe coincidir con las coordenadas que usa HiloAutos) ---
    private static final int CANVAS = 600;
    private static final int BOX_MIN = 250;
    private static final int BOX_MAX = 350;
    private static final int CENTRO = 300;

    // Colores del "césped"
    private static final Color CESPED_CLARO = new Color(96, 168, 74);
    private static final Color CESPED_OSCURO = new Color(84, 152, 64);
    private static final Color ASFALTO = new Color(64, 64, 68);
    private static final Color GUARNICION = new Color(214, 214, 208);

    // Colores de las luces del semáforo cuando están apagadas
    private static final Color ROJO_OFF = new Color(75, 25, 25);
    private static final Color AMARILLO_ON = new Color(255, 214, 0);
    private static final Color AMARILLO_OFF = new Color(80, 68, 10);
    private static final Color VERDE_OFF = new Color(20, 60, 32);

    // Imágenes reales de las luces encendidas (se conservan del proyecto original).
    private Image imgRojo;
    private Image imgAmarillo;
    private Image imgVerde;

    public PanelCruce(Cruce cruce) {
        this.cruce = cruce;
        setBackground(CESPED_CLARO);
        setPreferredSize(new Dimension(CANVAS, CANVAS));
        setMinimumSize(new Dimension(300, 300));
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
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Todo el cruce se dibuja internamente en un "lienzo" fijo de 600x600 (las mismas
        // coordenadas que usa HiloAutos para mover los autos). Aquí solo escalamos y
        // centramos ese lienzo para que llene el panel, sea cual sea el tamaño real de
        // la ventana (por ejemplo, al maximizarla).
        int anchoPanel = getWidth();
        int altoPanel = getHeight();
        double escala = Math.min(anchoPanel / (double) CANVAS, altoPanel / (double) CANVAS);
        double offsetX = (anchoPanel - CANVAS * escala) / 2.0;
        double offsetY = (altoPanel - CANVAS * escala) / 2.0;

        // Relleno del sobrante (si la ventana no queda perfectamente cuadrada) con césped.
        g2.setColor(CESPED_CLARO);
        g2.fillRect(0, 0, anchoPanel, altoPanel);

        g2.translate(offsetX, offsetY);
        g2.scale(escala, escala);

        dibujarCesped(g2);
        dibujarCalles(g2);
        dibujarCrucesPeatonales(g2);

        // Semáforos colocados alrededor del cruce, con poste y caja de 3 luces.
        dibujarSemaforo(g2, cruce.getSemaforoNorte(), 380, 140);
        dibujarSemaforo(g2, cruce.getSemaforoOeste(), 170, 140);
        dibujarSemaforo(g2, cruce.getSemaforoSur(), 220, 400);
        dibujarSemaforo(g2, cruce.getSemaforoEste(), 430, 400);

        dibujarAutos(g2);
        g2.dispose();
    }

    // ---------------------------------------------------------------------
    // Césped de fondo
    // ---------------------------------------------------------------------
    private void dibujarCesped(Graphics2D g2) {
        g2.setColor(CESPED_CLARO);
        g2.fillRect(0, 0, CANVAS, CANVAS);

        // Un patrón sutil tipo "franjas de podado" para que no se vea plano.
        g2.setColor(CESPED_OSCURO);
        int franja = 40;
        for (int i = 0; i < CANVAS; i += franja * 2) {
            g2.fillRect(0, i, CANVAS, franja);
        }
        // Se re-dibujan las calles encima, así que esto solo afecta al césped visible.
    }

    // ---------------------------------------------------------------------
    // Calles: asfalto + guarniciones + líneas centrales dobles amarillas
    // ---------------------------------------------------------------------
    private void dibujarCalles(Graphics2D g2) {
        // Asfalto en cruz
        g2.setColor(ASFALTO);
        g2.fillRect(0, BOX_MIN, CANVAS, BOX_MAX - BOX_MIN);
        g2.fillRect(BOX_MIN, 0, BOX_MAX - BOX_MIN, CANVAS);

        // Guarniciones (bordes claros de la calle)
        g2.setColor(GUARNICION);
        g2.setStroke(new BasicStroke(3f));
        g2.drawLine(0, BOX_MIN, CANVAS, BOX_MIN);
        g2.drawLine(0, BOX_MAX, CANVAS, BOX_MAX);
        g2.drawLine(BOX_MIN, 0, BOX_MIN, CANVAS);
        g2.drawLine(BOX_MAX, 0, BOX_MAX, CANVAS);

        // Líneas centrales dobles amarillas punteadas (solo fuera de la intersección)
        dibujarLineaDobleVertical(g2, 0, BOX_MIN);
        dibujarLineaDobleVertical(g2, BOX_MAX, CANVAS);
        dibujarLineaDobleHorizontal(g2, 0, BOX_MIN);
        dibujarLineaDobleHorizontal(g2, BOX_MAX, CANVAS);
    }

    private void dibujarLineaDobleVertical(Graphics2D g2, int yDesde, int yHasta) {
        g2.setColor(AMARILLO_ON);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{14f, 10f}, 0f));
        g2.drawLine(CENTRO - 4, yDesde, CENTRO - 4, yHasta);
        g2.drawLine(CENTRO + 4, yDesde, CENTRO + 4, yHasta);
    }

    private void dibujarLineaDobleHorizontal(Graphics2D g2, int xDesde, int xHasta) {
        g2.setColor(AMARILLO_ON);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{14f, 10f}, 0f));
        g2.drawLine(xDesde, CENTRO - 4, xHasta, CENTRO - 4);
        g2.drawLine(xDesde, CENTRO + 4, xHasta, CENTRO + 4);
    }

    // ---------------------------------------------------------------------
    // Cruces peatonales (cebras) justo antes de entrar a la intersección
    // ---------------------------------------------------------------------
    private void dibujarCrucesPeatonales(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        int franjaAncho = 8;
        int espacio = 8;

        // Norte (arriba de la caja) y Sur (debajo de la caja): franjas horizontales
        for (int x = BOX_MIN + 4; x < BOX_MAX - 4; x += franjaAncho + espacio) {
            g2.fillRect(x, BOX_MIN - 22, franjaAncho, 18);
            g2.fillRect(x, BOX_MAX + 4, franjaAncho, 18);
        }
        // Este y Oeste (a los lados de la caja): franjas verticales
        for (int y = BOX_MIN + 4; y < BOX_MAX - 4; y += franjaAncho + espacio) {
            g2.fillRect(BOX_MIN - 22, y, 18, franjaAncho);
            g2.fillRect(BOX_MAX + 4, y, 18, franjaAncho);
        }
    }

    // ---------------------------------------------------------------------
    // Semáforo: poste + caja negra con 3 luces (roja/amarilla/verde)
    // ---------------------------------------------------------------------
    private void dibujarSemaforo(Graphics2D g2, Semaforo semaforo, int centroX, int topeCajaY) {
        int anchoCaja = 30;
        int altoCaja = 74;
        int cajaX = centroX - anchoCaja / 2;

        int altoPoste = 34;
        int posteY1 = topeCajaY + altoCaja;
        int posteY2 = posteY1 + altoPoste;

        // Base y poste
        g2.setColor(new Color(70, 70, 70));
        g2.fillOval(centroX - 10, posteY2 - 6, 20, 12);
        g2.setStroke(new BasicStroke(6f));
        g2.drawLine(centroX, posteY1, centroX, posteY2);

        // Caja del semáforo
        g2.setColor(new Color(25, 25, 25));
        g2.fillRoundRect(cajaX, topeCajaY, anchoCaja, altoCaja, 12, 12);
        g2.setColor(new Color(90, 70, 20));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(cajaX, topeCajaY, anchoCaja, altoCaja, 12, 12);

        EstadoSemaforo estado = semaforo.getEstado();
        int diametro = 20;
        int margenX = centroX - diametro / 2;

        dibujarLuz(g2, margenX, topeCajaY + 6, diametro, imgRojo, ROJO_OFF, estado.esRojo());
        dibujarLuz(g2, margenX, topeCajaY + 6 + 24, diametro, imgAmarillo, AMARILLO_OFF, estado.esAmarillo());
        dibujarLuz(g2, margenX, topeCajaY + 6 + 48, diametro, imgVerde, VERDE_OFF, estado.esVerde());
    }

    private void dibujarLuz(Graphics2D g2, int x, int y, int diametro, Image imagenEncendida, Color colorOff, boolean encendida) {
        if (encendida) {
            // Halo de brillo detrás de la imagen real de la luz encendida
            g2.setColor(new Color(255, 255, 255, 90));
            g2.fillOval(x - 6, y - 6, diametro + 12, diametro + 12);
            g2.drawImage(imagenEncendida, x, y, diametro, diametro, this);
        } else {
            g2.setColor(colorOff);
            g2.fillOval(x, y, diametro, diametro);
        }
        g2.setColor(Color.BLACK);
        g2.drawOval(x, y, diametro, diametro);
    }

    // ---------------------------------------------------------------------
    // Autos
    // ---------------------------------------------------------------------
    private static final Color[] PALETA_AUTOS = {
            new Color(230, 126, 34),   // naranja
            new Color(52, 152, 219),   // azul
            new Color(155, 89, 182),   // morado
            new Color(241, 196, 15),   // amarillo
            new Color(46, 204, 113),   // verde
            new Color(231, 76, 60)     // rojo (autos normales, no confundir con infractor)
    };

    private void dibujarAutos(Graphics2D g2) {
        for (Auto auto : cruce.getAutos()) {
            boolean vertical = auto.getRumboY() != 0;
            int ancho = vertical ? 14 : 22;
            int alto = vertical ? 22 : 14;

            double px = auto.getPosicionX();
            double py = auto.getPosicionY();
            int x = (int) px - ancho / 2;
            int y = (int) py - alto / 2;

            // Sombra
            g2.setColor(new Color(0, 0, 0, 70));
            g2.fillOval(x + 1, y + alto - 4, ancho - 2, 6);

            Color colorCuerpo;
            if (auto.isEsAmbulancia()) {
                colorCuerpo = Color.WHITE;
            } else if (auto.isInfractor()) {
                colorCuerpo = new Color(192, 30, 30);
            } else {
                colorCuerpo = PALETA_AUTOS[Math.abs(auto.getId()) % PALETA_AUTOS.length];
            }

            g2.setColor(colorCuerpo);
            g2.fillRoundRect(x, y, ancho, alto, 6, 6);
            g2.setColor(new Color(0, 0, 0, 160));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, ancho, alto, 6, 6);

            // Parabrisas: rectángulo claro hacia el frente del auto (según rumbo)
            g2.setColor(new Color(190, 220, 235, 210));
            if (vertical) {
                int wsAlto = alto / 3;
                int wsY = auto.getRumboY() > 0 ? y + 2 : y + alto - wsAlto - 2;
                g2.fillRoundRect(x + 2, wsY, ancho - 4, wsAlto, 3, 3);
            } else {
                int wsAncho = ancho / 3;
                int wsX = auto.getRumboX() > 0 ? x + ancho - wsAncho - 2 : x + 2;
                g2.fillRoundRect(wsX, y + 2, wsAncho, alto - 4, 3, 3);
            }

            if (auto.isEsAmbulancia()) {
                g2.setColor(Color.RED);
                g2.setFont(new Font("SansSerif", Font.BOLD, 10));
                g2.drawString("+", (int) px - 3, (int) py + 4);
            } else if (auto.isInfractor()) {
                // Pequeño indicador visual de infractor (no confundirlo con una ambulancia)
                g2.setColor(Color.YELLOW);
                g2.fillOval((int) px + ancho / 2 - 2, (int) py - alto / 2 - 6, 4, 4);
            }
        }
    }
}