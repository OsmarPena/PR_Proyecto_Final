package servidor.controladores;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import servidor.modelos.Partida;
import servidor.protocolos.tls.Sesion;
import servidor.servicios.PartidaService;

import java.sql.SQLException;

import static servidor.protocolos.tls.Respuestas.entero;
import static servidor.protocolos.tls.Respuestas.error;
import static servidor.protocolos.tls.Respuestas.ok;
import static servidor.protocolos.tls.Respuestas.texto;

// Acciones del lobby: crear, unirse, consultar el estado, iniciar y salir de una partida
public class PartidaControlador {
    private final Sesion sesion;
    private final PartidaService partidaService = new PartidaService();

    public PartidaControlador(Sesion sesion) {
        this.sesion = sesion;
    }

    // Petición: {"accion":"CREAR_PARTIDA","idTrivia":5}
    public String crear(JsonObject peticion) {
        if (!sesion.iniciada()) {
            return error("NO_AUTENTICADO");
        }

        Integer idTrivia = entero(peticion, "idTrivia");
        if (idTrivia == null) {
            return error("FORMATO_INVALIDO");
        }

        try {
            // El anfitrión es siempre el usuario de la sesión
            Partida partida = partidaService.crear(sesion.getUsuario().getIdUsuario(), idTrivia);
            sesion.setPartida(partida);
            return respuestaConCodigo(partida);

        } catch (IllegalStateException e) {
            return error(e.getMessage()); // el mensaje es el código de error
        } catch (SQLException e) {
            System.err.println("Error de BD al crear la partida: " + e.getMessage());
            return error("ERROR_INTERNO");
        }
    }

    // Petición: {"accion":"UNIRSE_PARTIDA","codigo":"K7M2QX"}
    public String unirse(JsonObject peticion) {
        if (!sesion.iniciada()) {
            return error("NO_AUTENTICADO");
        }

        String codigo = texto(peticion, "codigo");
        if (codigo == null || codigo.isBlank()) {
            return error("FORMATO_INVALIDO");
        }

        try {
            Partida partida = partidaService.unirse(sesion.getUsuario().getIdUsuario(),
                    codigo.trim().toUpperCase());
            sesion.setPartida(partida);
            return respuestaConCodigo(partida);

        } catch (IllegalStateException e) {
            return error(e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error de BD al unirse a la partida: " + e.getMessage());
            return error("ERROR_INTERNO");
        }
    }

    // Lo consulta cada cliente cada 2 s mientras está en el lobby
    public String estado() {
        if (!sesion.iniciada()) {
            return error("NO_AUTENTICADO");
        }
        if (sesion.getPartida() == null) {
            return error("SIN_PARTIDA");
        }

        try {
            // Se relee de la BD: el estado de la partida cambia mientras el cliente espera
            Partida partida = partidaService.buscar(sesion.getPartida().getCodigo());
            if (partida == null) {
                return error("PARTIDA_NO_ENCONTRADA");
            }

            JsonArray jugadores = new JsonArray();
            for (String nombre : partidaService.jugadores(partida.getIdPartida())) {
                jugadores.add(nombre);
            }

            JsonObject respuesta = new JsonObject();
            respuesta.addProperty("estado", "OK");
            respuesta.addProperty("estadoPartida", partida.getEstado());
            respuesta.add("jugadores", jugadores);
            return respuesta.toString();

        } catch (SQLException e) {
            System.err.println("Error de BD al consultar la partida: " + e.getMessage());
            return error("ERROR_INTERNO");
        }
    }

    // Solo el anfitrión de la partida de la sesión puede iniciarla
    public String iniciar() {
        if (!sesion.iniciada()) {
            return error("NO_AUTENTICADO");
        }

        Partida partida = sesion.getPartida();
        if (partida == null) {
            return error("SIN_PARTIDA");
        }
        if (partida.getIdAnfitrion() != sesion.getUsuario().getIdUsuario()) {
            return error("NO_ES_ANFITRION");
        }

        try {
            partidaService.iniciar(partida);
            return ok();

        } catch (IllegalStateException e) {
            return error(e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error de BD al iniciar la partida: " + e.getMessage());
            return error("ERROR_INTERNO");
        }
    }

    // Si no hay partida también responde OK: salir dos veces no es un error
    public String salir() {
        if (!sesion.iniciada()) {
            return error("NO_AUTENTICADO");
        }

        Partida partida = sesion.getPartida();
        if (partida == null) {
            return ok();
        }

        try {
            partidaService.salir(sesion.getUsuario().getIdUsuario(), partida);
            sesion.setPartida(null);
            return ok();

        } catch (SQLException e) {
            System.err.println("Error de BD al salir de la partida: " + e.getMessage());
            return error("ERROR_INTERNO");
        }
    }

    // IP multicast propia de cada partida, calculada a partir de su id
    public static String grupoDe(int idPartida) {
        return "225.4.6." + (1 + idPartida % 254);
    }

    // {"estado":"OK","codigoPartida":"K7M2QX","grupo":"225.4.6.2"}
    private static String respuestaConCodigo(Partida partida) {
        JsonObject respuesta = new JsonObject();
        respuesta.addProperty("estado", "OK");
        respuesta.addProperty("codigoPartida", partida.getCodigo());
        respuesta.addProperty("grupo", grupoDe(partida.getIdPartida()));
        return respuesta.toString();
    }
}
