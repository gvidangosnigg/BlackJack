import javax.swing.*;
import java.awt.*;

/** Mensajes al terminar una ronda (victoria, derrota o empate) y al quedarse sin fichas. */
public class DialogoResultado {

    public static void mostrarRonda(Component padre, int resultado, String detalle,
                                    int puntosJugador, int puntosCrupier, double cambio, double saldo) {
        String titulo;
        int tipo;
        if (resultado > 0)      { titulo = "¡Ganaste!"; tipo = JOptionPane.INFORMATION_MESSAGE; }
        else if (resultado < 0) { titulo = "Perdiste";  tipo = JOptionPane.ERROR_MESSAGE; }
        else                    { titulo = "Empate";    tipo = JOptionPane.PLAIN_MESSAGE; }

        String msg = titulo + "\n" + detalle + "\n\n"
                + "Tus puntos: " + puntosJugador + "\n"
                + "Puntos del crupier: " + puntosCrupier + "\n\n"
                + String.format("Fichas: %s%.0f%nSaldo: %.0f", cambio > 0 ? "+" : "", cambio, saldo);
        JOptionPane.showMessageDialog(padre, msg, "Resultado de la ronda", tipo);
    }

    /** Devuelve true si el jugador quiere empezar una nueva partida. */
    public static boolean mostrarSinFichas(Component padre, String nombre) {
        Object[] opciones = {"Nueva partida", "Salir"};
        int op = JOptionPane.showOptionDialog(padre,
                nombre + ", te quedaste sin fichas.", "Fin de la partida",
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, opciones, opciones[0]);
        return op == 0;
    }
}
