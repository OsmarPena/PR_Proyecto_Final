package servidor.servicios;

import servidor.conexion.Conexion;
import servidor.dao.PartidaDAO;
import servidor.dao.ParticipanteDAO;
import servidor.dao.TriviaDAO;
import servidor.modelos.Participante;
import servidor.modelos.Partida;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/*  Lógica del lobby. Cuando una regla no se cumple lanza IllegalStateException cuyo mensaje
    es el código de error del protocolo; el controlador solo lo manda al cliente. */
public class PartidaService {
    // Sin 0/O ni 1/I para que el código sea fácil de dictar
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LARGO_CODIGO = 6;
    private static final int MAX_REINTENTOS = 5;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final TriviaDAO triviaDAO = new TriviaDAO();
    private final PartidaDAO partidaDAO = new PartidaDAO();
    private final ParticipanteDAO participanteDAO = new ParticipanteDAO();

    // Crea una partida en ESPERA con una trivia que pertenezca al usuario
    public Partida crear(int idUsuario, int idTrivia) throws SQLException {
        try (Connection con = Conexion.getConexion()) {
            if (triviaDAO.esDueno(idTrivia, idUsuario, con)) {
                throw new IllegalStateException("TRIVIA_NO_ENCONTRADA");
            }
        }

        Partida partida = new Partida();
        partida.setIdTrivia(idTrivia);
        partida.setIdAnfitrion(idUsuario);
        partida.setEstado("ESPERA");

        // El código es UNIQUE en la BD: si ya existía, se genera otro y se reintenta
        for (int intento = 0; intento < MAX_REINTENTOS; intento++) {
            partida.setCodigo(generarCodigo());
            try {
                partida.setIdPartida(partidaDAO.insertar(partida));
                return partida;
            } catch (SQLException e) {
                if (!"23505".equals(e.getSQLState())) {
                    throw e; // otro error de BD: no tiene caso reintentar
                }
            }
        }
        throw new SQLException("No se pudo generar un código de partida único");
    }

    // Registra al usuario como jugador de la partida con ese código
    public Partida unirse(int idUsuario, String codigo) throws SQLException {
        Partida partida = partidaDAO.buscarPorCodigo(codigo);
        if (partida == null) {
            throw new IllegalStateException("PARTIDA_NO_ENCONTRADA");
        }
        if (partida.getIdAnfitrion() == idUsuario) {
            throw new IllegalStateException("ES_ANFITRION");
        }
        if (!"ESPERA".equals(partida.getEstado())) {
            throw new IllegalStateException("PARTIDA_NO_DISPONIBLE");
        }

        Participante participante = new Participante();
        participante.setIdPartida(partida.getIdPartida());
        participante.setIdUsuario(idUsuario);
        try {
            participanteDAO.insertar(participante);
        } catch (SQLException e) {
            // 23505 = UNIQUE(partida, usuario): ya estaba unido, se deja entrar de nuevo
            if (!"23505".equals(e.getSQLState())) {
                throw e;
            }
        }
        return partida;
    }

    public Partida buscar(String codigo) throws SQLException {
        return partidaDAO.buscarPorCodigo(codigo);
    }

    public List<String> jugadores(int idPartida) throws SQLException {
        return participanteDAO.listarNombres(idPartida);
    }

    // Pasa la partida a EN_CURSO. Más adelante aquí arrancará el hilo que lleva el ritmo del juego
    public void iniciar(Partida partida) throws SQLException {
        if (participanteDAO.listarNombres(partida.getIdPartida()).isEmpty()) {
            throw new IllegalStateException("SIN_JUGADORES");
        }
        if (!partidaDAO.iniciarPartida(partida.getIdPartida())) {
            throw new IllegalStateException("PARTIDA_NO_DISPONIBLE");
        }
    }

    // El anfitrión cancela la partida; un jugador simplemente se sale
    public void salir(int idUsuario, Partida partida) throws SQLException {
        if (partida.getIdAnfitrion() == idUsuario) {
            partidaDAO.cancelar(partida.getIdPartida());
        } else {
            participanteDAO.borrarEnEspera(partida.getIdPartida(), idUsuario);
        }
    }

    private static String generarCodigo() {
        StringBuilder codigo = new StringBuilder(LARGO_CODIGO);
        for (int i = 0; i < LARGO_CODIGO; i++) {
            codigo.append(ALFABETO.charAt(ALEATORIO.nextInt(ALFABETO.length())));
        }
        return codigo.toString();
    }
}
