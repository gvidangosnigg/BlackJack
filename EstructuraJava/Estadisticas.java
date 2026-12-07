/** Victorias y derrotas de todas las rondas jugadas, leídas de la base de datos MySQL. */
public class Estadisticas {
    private int ganadas;
    private int perdidas;
    private boolean existia;

    public Estadisticas() {
        BaseDatos.conectar();
        int[] r = BaseDatos.contarRondas(); // {ganadas, perdidas, total}
        ganadas = r[0];
        perdidas = r[1];
        existia = r[2] > 0;
    }

    // Las rondas ya se guardan en la BD con BaseDatos.guardarRonda; aquí solo se actualiza el contador.
    public void registrarVictoria() { ganadas++; }

    public void registrarDerrota() { perdidas++; }

    public boolean hayHistorial() { return existia; }

    public int getGanadas() { return ganadas; }

    public int getPerdidas() { return perdidas; }
}
