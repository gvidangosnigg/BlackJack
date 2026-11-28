public class Crupier extends Jugador {
    private boolean ocultaCarta = true;
    private final int limite; // se planta al llegar a este valor

    public Crupier() { this(17); }

    public Crupier(int limite) {
        super("Crupier", 0);
        this.limite = limite;
    }

    /** El crupier pide carta mientras esté por debajo de su límite (17 por defecto). */
    @Override
    public boolean decidirJugada() { return getMano().calcularValor() < limite; }

    public void revelarCarta() { ocultaCarta = false; }

    public boolean isOcultaCarta() { return ocultaCarta; }

    public int getLimite() { return limite; }

    @Override
    public void reiniciarRonda() {
        super.reiniciarRonda();
        ocultaCarta = true;
    }
}
