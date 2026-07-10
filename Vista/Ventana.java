package Vista;
import Modelo.Cruce;
import Controlador.HiloSemaforoNS;
import Controlador.HiloSemaforoEO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class Ventana extends JFrame implements ActionListener {

    private final Cruce cruce;
    private final PanelCruce panelCruce;
    private final JButton botonIniciar;

    private Thread hiloNS;
    private Thread hiloEO;
    private boolean simulacionIniciada = false;

    public Ventana(Cruce cruce) {
        this.cruce = cruce;

        setTitle("Simulador de Semáforo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        panelCruce = new PanelCruce(cruce);
        add(panelCruce, BorderLayout.CENTER);

        JPanel panelControles = new JPanel(new FlowLayout());
        botonIniciar = new JButton("Iniciar simulación");
        botonIniciar.addActionListener(this);
        panelControles.add(botonIniciar);
        add(panelControles, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setResizable(false);

        Timer timerRefresco = new Timer(200, e -> panelCruce.repaint());
        timerRefresco.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == botonIniciar) {
            if (!simulacionIniciada) {
                iniciarSimulacion();
                botonIniciar.setText("Simulación en curso...");
                botonIniciar.setEnabled(false);
                simulacionIniciada = true;
            }
        }
    }

    private void iniciarSimulacion() {
        HiloSemaforoNS ns = new HiloSemaforoNS(
                cruce.getSemaforoNorte(),
                cruce.getSemaforoSur(),
                cruce.getControladorCruce()
        );
        HiloSemaforoEO eo = new HiloSemaforoEO(
                cruce.getSemaforoEste(),
                cruce.getSemaforoOeste(),
                cruce.getControladorCruce()
        );

        hiloNS = new Thread(ns);
        hiloEO = new Thread(eo);

        hiloNS.start();
        hiloEO.start();
    }
}
