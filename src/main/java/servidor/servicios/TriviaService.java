package servidor.servicios;

import servidor.conexion.Conexion;
import servidor.dao.OpcionDAO;
import servidor.dao.PreguntaDAO;
import servidor.dao.TriviaDAO;
import servidor.modelos.Opcion;
import servidor.modelos.Pregunta;
import servidor.modelos.Trivia;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class TriviaService {
    private final TriviaDAO triviaDAO = new TriviaDAO();
    private final PreguntaDAO preguntaDAO = new PreguntaDAO();
    private final OpcionDAO opcionDAO = new OpcionDAO();

    // Lista de pares que conserva el orden de las preguntas; un Map las insertaría revueltas
    public record PreguntaConOpciones (Pregunta pregunta, List<Opcion> opciones) {
    }

    /*  Guarda la trivia con sus preguntas y opciones en una sola transacción.
        El dueño es idUsuario (el de la sesión); se ignora el que traiga el objeto Trivia.

        @throws IllegalArgumentException es por si falta algún dato obligatorio.
        @throws SQLException por si la BD rechaza algo (con la transacción ya revertida).   */
    public int crearTriviaCompleta(int idUsuario, Trivia trivia, List<PreguntaConOpciones> preguntas) throws SQLException {
        if (!datosValidos(trivia, preguntas))
            throw new IllegalArgumentException("Datos de la trivia incompletos o inválidos");
        trivia.setIdUsuario(idUsuario);

        try (Connection con = Conexion.getConexion()) {
            con.setAutoCommit(false);

            try {
                int idTrivia = triviaDAO.insertar(trivia, con);

                for (PreguntaConOpciones pco : preguntas) {
                    pco.pregunta().setIdTrivia(idTrivia);
                    int idPregunta = preguntaDAO.insertar(pco.pregunta(), con);

                    pco.opciones().forEach(o -> o.setIdPregunta(idPregunta));
                    opcionDAO.insertar(pco.opciones(), con);
                }

                con.commit();
                return idTrivia;

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public List<Trivia> listarTrivias(int idUsuario) throws SQLException {
        return triviaDAO.listarPorUsuario(idUsuario);
    }

    // true si se borró; false si no existe o no es del usuario
    public boolean borrarTrivia(int idUsuario, int idTrivia) throws SQLException {
        try (Connection con = Conexion.getConexion()) {
            con.setAutoCommit(false);
            try {
                if (triviaDAO.esDueno(idTrivia, idUsuario, con)) {
                    con.rollback();
                    return false;
                }
                opcionDAO.borrarPorTrivia(idTrivia, con);
                preguntaDAO.borrarPorTrivia(idTrivia, con);
                triviaDAO.borrar(idTrivia, con);
                con.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /*  Para lo que el esquema no puede garantizar. Longitudes, tiempo y puntos son rechaza la
        BD, los límites de uso (como el número de preguntas, por ejemplo) los impone la vista.   */
    private static boolean datosValidos(Trivia trivia, List<PreguntaConOpciones> preguntas) {
        return trivia != null && !vacio(trivia.getTitulo()) && !vacio(trivia.getTema())
                && preguntas != null && !preguntas.isEmpty()
                && preguntas.stream().allMatch(TriviaService::preguntaValida);
    }

    private static boolean preguntaValida(PreguntaConOpciones par) {
        if (par == null || par.pregunta() == null || par.opciones() == null
                || vacio(par.pregunta().getPregunta())) {
            return false;
        }

        List<Opcion> opciones = par.opciones();
        return opciones.size() >= 2
                && opciones.stream().allMatch(o -> o != null && !vacio(o.getOpcion()))
                && opciones.stream().filter(Opcion::isEsCorrecta).count() == 1;
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
