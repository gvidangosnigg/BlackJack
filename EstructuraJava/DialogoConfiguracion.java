import javax.swing.*;
import java.awt.*;

/** Configuración de la partida antes de empezar: nombre, fichas iniciales y dificultad del crupier. */
public class DialogoConfiguracion {

    /** Datos elegidos en la ventana. */
    public static class Configuracion {
        public final String nombre;
        public final int fichas;
        public final int limiteCrupier; // el crupier se planta al llegar a este valor

        Configuracion(String nombre, int fichas, int limiteCrupier) {
            this.nombre = nombre;
            this.fichas = fichas;
            this.limiteCrupier = limiteCrupier;
        }
    }

    private static final String[] DIFICULTADES = {
            "Fácil (el crupier se planta con 16)",
            "Normal (el crupier se planta con 17)",
            "Difícil (el crupier se planta con 18)"
    };
    private static final int[] LIMITES = {16, 17, 18};

    /** Muestra el formulario. Devuelve null si el jugador cancela. */
    public static Configuracion mostrar(Component padre, Configuracion anterior) {
        JTextField txtNombre = new JTextField(anterior != null ? anterior.nombre : "Jugador", 15);
        JSpinner spFichas = new JSpinner(new SpinnerNumberModel(
                anterior != null ? anterior.fichas : 500, 100, 5000, 100));
        JComboBox<String> cbDificultad = new JComboBox<>(DIFICULTADES);
        cbDificultad.setSelectedIndex(1);
        if (anterior != null)
            for (int i = 0; i < LIMITES.length; i++)
                if (LIMITES[i] == anterior.limiteCrupier) cbDificultad.setSelectedIndex(i);

        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.add(new JLabel("Nombre:"));
        form.add(txtNombre);
        form.add(new JLabel("Fichas iniciales:"));
        form.add(spFichas);
        form.add(new JLabel("Dificultad:"));
        form.add(cbDificultad);

        while (true) {
            int op = JOptionPane.showConfirmDialog(padre, form, "Configurar partida",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (op != JOptionPane.OK_OPTION) return null;

            String nombre = txtNombre.getText().trim();
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(padre, "Escribe un nombre.");
                continue;
            }
            int fichas = ((Number) spFichas.getValue()).intValue();
            return new Configuracion(nombre, fichas, LIMITES[cbDificultad.getSelectedIndex()]);
        }
    }
}
