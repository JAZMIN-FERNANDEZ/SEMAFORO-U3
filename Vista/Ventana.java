package Vista;
import Modelo.Cruce;
import Modelo.Infraccion;
import Controlador.HiloSemaforoNS;
import Controlador.HiloSemaforoEO;
import Controlador.HiloAutos;
import Controlador.HiloControlTransito;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;


public class Ventana extends JFrame implements ActionListener {

    private final Cruce cruce;
    private final PanelCruce panelCruce;
    private final JButton botonIniciar;
    private final JButton botonAmbulancia;
    private final JTextArea areaInfracciones;

    private HiloSemaforoNS hiloSemaforoNS;
    private HiloSemaforoEO hiloSemaforoEO;
    private HiloAutos hiloAutos;
    private HiloControlTransito hiloControlTransito;

    private Thread hiloNS;
    private Thread hiloEO;
    private Thread hiloAutosThread;
    private Thread hiloControlThread;

    private boolean simulacionIniciada = false;
    private int infraccionesMostradas = 0;

    public Ventana(Cruce cruce) {
        this.cruce = cruce;

        setTitle("Simulador de Semáforo");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        panelCruce = new PanelCruce(cruce);
        add(panelCruce, BorderLayout.CENTER);

        JPanel panelControles = new JPanel(new FlowLayout());
        botonIniciar = new JButton("Iniciar simulación");
        botonIniciar.addActionListener(this);
        panelControles.add(botonIniciar);

        botonAmbulancia = new JButton("Enviar ambulancia");
        botonAmbulancia.addActionListener(this);
        botonAmbulancia.setEnabled(false);
        panelControles.add(botonAmbulancia);

        add(panelControles, BorderLayout.SOUTH);

        areaInfracciones = new JTextArea();
        areaInfracciones.setEditable(false);
        JScrollPane scrollInfracciones = new JScrollPane(areaInfracciones);
        scrollInfracciones.setPreferredSize(new Dimension(260, 600));
        scrollInfracciones.setBorder(javax.swing.BorderFactory.createTitledBorder("Infracciones detectadas"));
        add(scrollInfracciones, BorderLayout.EAST);

        pack();
        setMinimumSize(new Dimension(900, 700));
        setLocationRelativeTo(null);
        setResizable(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        Timer timerRefresco = new Timer(100, e -> {
            panelCruce.repaint();
            actualizarInfracciones();
        });
        timerRefresco.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                detenerSimulacion();
                dispose();
                System.exit(0);
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == botonIniciar) {
            if (!simulacionIniciada) {
                iniciarSimulacion();
                botonIniciar.setText("Simulación en curso...");
                botonIniciar.setEnabled(false);
                botonAmbulancia.setEnabled(true);
                simulacionIniciada = true;
            }
        } else if (e.getSource() == botonAmbulancia) {
            hiloAutos.generarAmbulancia();
        }
    }

    private void iniciarSimulacion() {
        hiloSemaforoNS = new HiloSemaforoNS(
                cruce.getSemaforoNorte(),
                cruce.getSemaforoSur(),
                cruce.getControladorCruce()
        );
        hiloSemaforoEO = new HiloSemaforoEO(
                cruce.getSemaforoEste(),
                cruce.getSemaforoOeste(),
                cruce.getControladorCruce()
        );
        hiloAutos = new HiloAutos(cruce);
        hiloControlTransito = new HiloControlTransito(cruce);

        hiloNS = new Thread(hiloSemaforoNS, "Hilo-Semaforo-NS");
        hiloEO = new Thread(hiloSemaforoEO, "Hilo-Semaforo-EO");
        hiloAutosThread = new Thread(hiloAutos, "Hilo-Autos");
        hiloControlThread = new Thread(hiloControlTransito, "Hilo-Control-Transito");

        hiloNS.start();
        hiloEO.start();
        hiloAutosThread.start();
        hiloControlThread.start();
    }

    private void detenerSimulacion() {
        if (hiloSemaforoNS != null) hiloSemaforoNS.detener();
        if (hiloSemaforoEO != null) hiloSemaforoEO.detener();
        if (hiloAutos != null) hiloAutos.detener();
        if (hiloControlTransito != null) hiloControlTransito.detener();

        if (hiloNS != null) hiloNS.interrupt();
        if (hiloEO != null) hiloEO.interrupt();
        if (hiloAutosThread != null) hiloAutosThread.interrupt();
        if (hiloControlThread != null) hiloControlThread.interrupt();
    }

    private void actualizarInfracciones() {
        List<Infraccion> infracciones = cruce.getInfracciones();
        if (infracciones.size() == infraccionesMostradas) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Infraccion infraccion : infracciones) {
            sb.append(infraccion.toString()).append("\n");
        }
        areaInfracciones.setText(sb.toString());
        areaInfracciones.setCaretPosition(areaInfracciones.getDocument().getLength());
        infraccionesMostradas = infracciones.size();
    }
}