import java.sql.*;
import java.util.List;

/**
 * Acceso a MySQL con JDBC. Crea la base "blackjack" y sus tablas sola si no existen,
 * así que no hace falta ejecutar ningún script antes.
 * Necesita el driver mysql-connector-j (.jar) en el classpath.
 */
public class BaseDatos {
    // Cambia usuario y clave por los de tu MySQL local
    private static final String HOST = "localhost:3306";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";
    private static final String OPCIONES = "?useSSL=false&allowPublicKeyRetrieval=true";

    private static Connection con;
    private static String error = "";

    private BaseDatos() { }

    /** Conecta y crea las tablas. Se puede llamar muchas veces. Devuelve false si falla. */
    public static synchronized boolean conectar() {
        if (con != null) return true;
        try (Connection c = DriverManager.getConnection("jdbc:mysql://" + HOST + "/" + OPCIONES, USUARIO, CLAVE);
             Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS blackjack CHARACTER SET utf8mb4");
        } catch (SQLException e) {
            error = e.getMessage();
            return false;
        }
        try {
            con = DriverManager.getConnection("jdbc:mysql://" + HOST + "/blackjack" + OPCIONES, USUARIO, CLAVE);
            crearTablas();
            return true;
        } catch (SQLException e) {
            error = e.getMessage();
            con = null;
            return false;
        }
    }

    public static boolean disponible() { return con != null; }

    public static String getError() { return error; }

    private static void crearTablas() throws SQLException {
        try (Statement st = con.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS jugador ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "nombre VARCHAR(16) NOT NULL UNIQUE)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS partida ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "jugador_id INT NOT NULL, "
                    + "fichas_iniciales INT NOT NULL, "
                    + "limite_crupier INT NOT NULL DEFAULT 17, "
                    + "fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (jugador_id) REFERENCES jugador(id))");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS ronda ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "partida_id INT NOT NULL, "
                    + "apuesta INT NOT NULL, "
                    + "puntos_jugador INT NOT NULL, "
                    + "puntos_crupier INT NOT NULL, "
                    + "resultado TINYINT NOT NULL, "
                    + "cambio_fichas INT NOT NULL, "
                    + "FOREIGN KEY (partida_id) REFERENCES partida(id))");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS habilidad ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "nombre VARCHAR(40) NOT NULL UNIQUE)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS partida_habilidad ("
                    + "partida_id INT NOT NULL, "
                    + "habilidad_id INT NOT NULL, "
                    + "PRIMARY KEY (partida_id, habilidad_id), "
                    + "FOREIGN KEY (partida_id) REFERENCES partida(id), "
                    + "FOREIGN KEY (habilidad_id) REFERENCES habilidad(id))");
        }
    }

    /**
     * Registra una partida nueva (y el jugador si no existía) con sus habilidades.
     * Devuelve el id de la partida, o -1 si no hay base de datos.
     */
    public static int crearPartida(String nombre, int fichas, int limiteCrupier, List<Habilidad> habilidades) {
        if (!disponible()) return -1;
        try {
            try (PreparedStatement ps = con.prepareStatement("INSERT IGNORE INTO jugador (nombre) VALUES (?)")) {
                ps.setString(1, nombre);
                ps.executeUpdate();
            }
            int jugadorId;
            try (PreparedStatement ps = con.prepareStatement("SELECT id FROM jugador WHERE nombre = ?")) {
                ps.setString(1, nombre);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    jugadorId = rs.getInt(1);
                }
            }
            int partidaId;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO partida (jugador_id, fichas_iniciales, limite_crupier) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, jugadorId);
                ps.setInt(2, fichas);
                ps.setInt(3, limiteCrupier);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    partidaId = rs.getInt(1);
                }
            }
            for (Habilidad h : habilidades) {
                // "Seguro de Pasarse (2 usos)" se guarda como "Seguro de Pasarse"
                String base = h.getNombre().replaceAll("\\s*\\(.*\\)$", "");
                try (PreparedStatement ps = con.prepareStatement("INSERT IGNORE INTO habilidad (nombre) VALUES (?)")) {
                    ps.setString(1, base);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT IGNORE INTO partida_habilidad (partida_id, habilidad_id) "
                      + "SELECT ?, id FROM habilidad WHERE nombre = ?")) {
                    ps.setInt(1, partidaId);
                    ps.setString(2, base);
                    ps.executeUpdate();
                }
            }
            return partidaId;
        } catch (SQLException e) {
            error = e.getMessage();
            return -1;
        }
    }

    /** Guarda una ronda terminada. resultado: 1 gana, 0 empate, -1 pierde. */
    public static void guardarRonda(int partidaId, int apuesta, int puntosJugador, int puntosCrupier,
                                    int resultado, int cambioFichas) {
        if (!disponible() || partidaId < 0) return;
        String sql = "INSERT INTO ronda (partida_id, apuesta, puntos_jugador, puntos_crupier, resultado, cambio_fichas) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, partidaId);
            ps.setInt(2, apuesta);
            ps.setInt(3, puntosJugador);
            ps.setInt(4, puntosCrupier);
            ps.setInt(5, resultado);
            ps.setInt(6, cambioFichas);
            ps.executeUpdate();
        } catch (SQLException e) {
            error = e.getMessage();
        }
    }

    /** Devuelve {rondas ganadas, rondas perdidas, rondas totales} de todos los jugadores. */
    public static int[] contarRondas() {
        int[] r = {0, 0, 0};
        if (!disponible()) return r;
        String sql = "SELECT COALESCE(SUM(resultado = 1), 0), COALESCE(SUM(resultado = -1), 0), COUNT(*) FROM ronda";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) { r[0] = rs.getInt(1); r[1] = rs.getInt(2); r[2] = rs.getInt(3); }
        } catch (SQLException e) {
            error = e.getMessage();
        }
        return r;
    }
}
