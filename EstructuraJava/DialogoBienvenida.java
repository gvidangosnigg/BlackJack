import javax.swing.*;
import java.awt.*;

/** Mensaje de bienvenida: reglas la primera vez, estadísticas si ya se ha jugado antes. */
public class DialogoBienvenida {

    public static void mostrar(Component padre, Estadisticas stats) {
        String msg;
        if (!stats.hayHistorial()) {
            msg = "¡Bienvenido a Blackjack!\n\n"
                + "Reglas:\n"
                + "- Acércate a 21 sin pasarte.\n"
                + "- Las figuras valen 10 y el As vale 11 o 1.\n"
                + "- Blackjack (21 con dos cartas) paga 3:2.\n"
                + "- El crupier pide carta hasta llegar a su límite.\n"
                + "- Las habilidades te dan ventajas especiales durante la ronda.";
        } else {
            int g = stats.getGanadas(), p = stats.getPerdidas();
            int total = g + p;
            String pct = total == 0 ? "-" : Math.round(100.0 * g / total) + "%";
            msg = "¡Bienvenido de nuevo!\n\n"
                + "Partidas ganadas: " + g + "\n"
                + "Partidas perdidas: " + p + "\n"
                + "Porcentaje de victorias: " + pct;
        }
        JOptionPane.showMessageDialog(padre, msg, "Blackjack", JOptionPane.INFORMATION_MESSAGE);
    }
}
