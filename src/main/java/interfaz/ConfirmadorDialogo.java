package interfaz;

import java.awt.Component;
import javax.swing.JOptionPane;

/**
 * Implementación real del confirmador mediante cuadro de diálogo modal de Swing.
 */
public class ConfirmadorDialogo implements Confirmador {

    private final Component parent;

    public ConfirmadorDialogo() {
        this(null);
    }

    public ConfirmadorDialogo(Component parent) {
        this.parent = parent;
    }

    @Override
    public boolean confirmar(String mensaje) {
        int opcion = JOptionPane.showConfirmDialog(
                parent,
                mensaje,
                "Confirmar acción",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        return opcion == JOptionPane.YES_OPTION;
    }
}