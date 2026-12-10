package servidor.dao;

import java.util.Random;
import servidor.modelos.*;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class PruebaDAO {
    public static void main(String[] args) {
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        TriviaDAO triviaDAO = new TriviaDAO();
        PreguntaDAO preguntaDAO = new PreguntaDAO();
        OpcionDAO opcionDAO = new OpcionDAO();
        PartidaDAO partidaDAO = new PartidaDAO();
        ParticipanteDAO participanteDAO = new ParticipanteDAO();
        RespuestaDAO respuestaDAO = new RespuestaDAO();
        String prueba = UUID.randomUUID().toString();
        try {
            Usuario anfitrion = new Usuario();
            anfitrion.setNombre("Anfitrion de prueba");
            anfitrion.setCorreo("anfitrion_" + prueba + "@example.com");
            anfitrion.setPasswordHash("CUENTA_SOLO_PRUEBAS");
            Usuario jugador = new Usuario();
            jugador.setNombre("Jugador de prueba");
            jugador.setCorreo("jugador_" + prueba + "@example.com");
            jugador.setPasswordHash("CUENTA_SOLO_PRUEBAS");
            comprobar(usuarioDAO.insertar(anfitrion), "Registro del anfitrion");
            comprobar(usuarioDAO.insertar(jugador), "Registro del jugador");
            anfitrion = usuarioDAO.buscarPorCorreo(anfitrion.getCorreo());
            jugador = usuarioDAO.buscarPorCorreo(jugador.getCorreo());
            comprobar(anfitrion != null && jugador != null, "Consulta de usuarios");
            Trivia trivia = new Trivia();
            trivia.setIdUsuario(anfitrion.getIdUsuario());
            trivia.setTitulo("Trivia de prueba");
            trivia.setTema("Programacion de Redes");
            trivia.setDescripcion("Prueba de los DAO");
            int idTrivia = triviaDAO.insertar(trivia);
            comprobar(idTrivia > 0, "Registro de trivia");
            comprobar(triviaDAO.listarPorUsuario(anfitrion.getIdUsuario()).stream().anyMatch(t -> t.getIdTrivia() == idTrivia), "Consulta de trivia");

            Pregunta pregunta = new Pregunta();
            pregunta.setIdTrivia(idTrivia);
            pregunta.setPregunta("Que protocolo utiliza ServerSocket?");
            pregunta.setTiempoLimite(20);
            pregunta.setPuntos(100);
            int idPregunta = preguntaDAO.insertar(pregunta);
            comprobar(idPregunta > 0, "Registro de pregunta");
            comprobar(preguntaDAO.listarPorTrivia(idTrivia).size() == 1, "Consulta de preguntas");

            Opcion opcion1 = new Opcion();
            opcion1.setIdPregunta(idPregunta);
            opcion1.setOpcion("TCP");
            opcion1.setEsCorrecta(true);

            Opcion opcion2 = new Opcion();
            opcion2.setIdPregunta(idPregunta);
            opcion2.setOpcion("UDP");
            opcion2.setEsCorrecta(false);

            comprobar(opcionDAO.insertar(opcion1), "Registro de opcion correcta");

            comprobar(opcionDAO.insertar(opcion2), "Registro de opcion incorrecta");

            List<Opcion> opciones = opcionDAO.listarPorPregunta(idPregunta);

            comprobar(opciones.size() == 2, "Consulta de opciones");

            int idOpcion = -1;
            for (Opcion opcion : opciones) {
                boolean correcta = opcionDAO.verificarRespuesta(idPregunta, opcion.getIdOpcion());
                comprobar(correcta == opcion.isEsCorrecta(), "Verificacion de opcion: " + opcion.getOpcion());

                if (correcta) {
                    idOpcion = opcion.getIdOpcion();
                }
            }
            comprobar(idOpcion > 0, "Identificacion de respuesta correcta");

            Random r = new Random();
            String codigo = String.valueOf(100000 + r.nextInt(900000));
            Partida partida = new Partida();
            partida.setIdTrivia(idTrivia);
            partida.setIdAnfitrion(anfitrion.getIdUsuario());
            partida.setCodigo(codigo);
            partida.setEstado("ESPERA");
            int idPartida = partidaDAO.insertar(partida);
            comprobar(idPartida > 0, "Registro de partida");
            Partida partidaRegistrada = partidaDAO.buscarPorCodigo(codigo);
            comprobar(partidaRegistrada != null && partidaRegistrada.getIdPartida() == idPartida, "Busqueda de partida por codigo");
            Participante participante = new Participante();
            participante.setIdPartida(idPartida);
            participante.setIdUsuario(jugador.getIdUsuario());
            participante.setPuntaje(0);

            int idParticipante = participanteDAO.insertar(participante);
            comprobar(idParticipante > 0, "Registro de participante");
            comprobar(participanteDAO.listarPorPartida(idPartida).size() == 1, "Consulta de participantes");
            comprobar(partidaDAO.iniciarPartida(idPartida), "Inicio de partida");

            Respuesta respuesta = new Respuesta();
            respuesta.setIdParticipante(idParticipante);
            respuesta.setIdPregunta(idPregunta);
            respuesta.setIdOpcion(idOpcion);
            respuesta.setEsCorrecta(true);
            respuesta.setTiempoRespuesta(5);
            respuesta.setPuntosObtenidos(100);

            comprobar(respuestaDAO.insertar(respuesta), "Registro de respuesta");
            List<Participante> participantes = participanteDAO.listarPorPartida(idPartida);
            int puntaje = participantes.get(0).getPuntaje();
            comprobar(puntaje == 100, "Actualizacion del puntaje");

            System.out.println("Puntaje obtenido: " + puntaje);
            comprobar(partidaDAO.finalizarPartida(idPartida), "Finalizacion de partida");
            partidaRegistrada = partidaDAO.buscarPorCodigo(codigo);
            comprobar(partidaRegistrada != null && "FINALIZADA".equals(partidaRegistrada.getEstado()), "Verificacion del estado final");
            System.out.println();
            System.out.println("Todas las pruebas fueron exitosas");
        } catch (SQLException | RuntimeException e) {
            System.out.println("Error durante las pruebas");
            e.printStackTrace();
        }
    }

    private static void comprobar(boolean resultado, String mensaje) {
        if (!resultado) {
            throw new IllegalStateException("FALLO: " + mensaje);
        }
        System.out.println("OK: " + mensaje);
    }
}