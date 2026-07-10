  import javax.swing.JFrame;

import java.awt.BorderLayout;

public class Ventana extends JFrame
{
    private Panel panel;

    public Ventana()
    {
        setTitle("Simulador de Semáforos");
        setSize(900,700);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        panel = new Panel();

        add(panel, BorderLayout.CENTER);

        setVisible(true);
    }

    public Panel getPanel()
    {
        return panel;
    }

    public void setPanel(Panel panel)
    {
        this.panel = panel;
    }
}
