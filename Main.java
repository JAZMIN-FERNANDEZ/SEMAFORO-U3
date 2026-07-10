import Modelo.Cruce;
import Vista.Ventana;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Cruce cruce = new Cruce();

        SwingUtilities.invokeLater(() -> {
            Ventana ventana = new Ventana(cruce);
            ventana.setVisible(true);
        });
    }
}
