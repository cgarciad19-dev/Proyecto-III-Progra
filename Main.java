import src.VentanaPrincipal;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada principal de la aplicación.
 *
 * <p>Configura el Look &amp; Feel nativo del sistema operativo antes de
 * lanzar la ventana principal en el Event Dispatch Thread (EDT) de Swing.</p>
 */
public class Main {

    public static void main(String[] args) {
        // Usar L&F nativo para mejor integración con el SO
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { /* mantener L&F por defecto si falla */ }

        // Toda interacción con Swing debe ocurrir en el EDT
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}
