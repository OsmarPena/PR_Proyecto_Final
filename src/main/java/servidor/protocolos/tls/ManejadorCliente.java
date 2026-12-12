package servidor.protocolos.tls;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import servidor.controladores.AutenticacionControlador;
import servidor.controladores.PartidaControlador;   // NUEVO
import servidor.controladores.TriviaControlador;

import javax.net.ssl.SSLException;
import javax.net.ssl.SSLSocket;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

import static servidor.protocolos.tls.Respuestas.error;
import static servidor.protocolos.tls.Respuestas.texto;

/*
    Atiende a un cliente conectado por TLS. Cada línea recibida es un JSON con el campo
    "accion" y los datos de la petición; cada respuesta es otro JSON con "estado" OK o ERROR.
 */
public class ManejadorCliente implements Runnable {
    private static final int TIMEOUT_HANDSHAKE_MS = 5000; // 5 seg
    private static final int TIMEOUT_MS = 300000; // 5 min
    private static final int MAX_INTENTOS_FALLIDOS = 5;

    private final SSLSocket socket;
    private final Sesion sesion = new Sesion();
    private final AutenticacionControlador autenticacion = new AutenticacionControlador(sesion);
    private final TriviaControlador trivias = new TriviaControlador(sesion);
    private final PartidaControlador partidas = new PartidaControlador(sesion); // NUEVO

    public ManejadorCliente(SSLSocket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        String origen = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();

        try {
            socket.setSoTimeout(TIMEOUT_HANDSHAKE_MS);
            socket.startHandshake();
            socket.setSoTimeout(TIMEOUT_MS); // Timeout adicional para clientes inactivos

            try (socket; // Se incluye al SSLSocket aquí debido al timeout tras el handshake
                 BufferedReader in = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true, StandardCharsets.UTF_8)
            ) {
                String mensaje;
                while ((mensaje = in.readLine()) != null) {
                    String respuesta = procesarComando(mensaje);
                    // Salida de un cliente
                    if (respuesta == null) {
                        break;
                    }

                    out.println(respuesta);

                    if (sesion.getIntentosFallidos() >= MAX_INTENTOS_FALLIDOS) {
                        System.err.println("Demasiados intentos fallidos desde " + origen);
                        break;
                    }
                }
            }
        } catch (IOException e) {
            String mensaje = switch (e) {
                case SocketTimeoutException t -> "Cliente inactivo, conexión cerrada";
                case SSLException s -> "Error TLS: " + s.getMessage();
                default -> "Error de comunicación: " + e.getMessage();
            };
            System.err.println(mensaje + " (" + origen + ")");
        } finally {
            partidas.salir(); // Al salir, ahora se deben cerrar las posibles partidas abiertas.
            sesion.cerrar();  // Así como la sesión, que ahora solo puede tener 1 abierta a la vez.
        }
        System.out.println("Cliente desconectado: " + origen);
    }

    // Devuelve la respuesta en JSON; null es igual a "cerrar conexión"
    private String procesarComando(String linea) {
        JsonObject peticion;
        try {
            peticion = JsonParser.parseString(linea).getAsJsonObject();
        } catch (JsonSyntaxException | IllegalStateException e) {
            return error("FORMATO_INVALIDO");
        }

        String accion = texto(peticion, "accion");
        // Solo se registra la acción: la petición trae la contraseña
        System.out.println("Acción recibida: " + accion);

        return switch (accion == null ? "" : accion) {
            case "REGISTRO" -> autenticacion.registrar(peticion);
            case "LOGIN" -> autenticacion.login(peticion);
            case "CREAR_TRIVIA" -> trivias.crear(peticion);
            case "LISTAR_TRIVIAS" -> trivias.listar();
            case "BORRAR_TRIVIA" -> trivias.borrar(peticion);
            case "CREAR_PARTIDA" -> partidas.crear(peticion);   // NUEVO
            case "UNIRSE_PARTIDA" -> partidas.unirse(peticion); // NUEVO
            case "ESTADO_PARTIDA" -> partidas.estado();         // NUEVO
            case "INICIAR_PARTIDA" -> partidas.iniciar();       // NUEVO
            case "SALIR_PARTIDA" -> partidas.salir();           // NUEVO
            case "SALIR" -> null;
            default -> error(sesion.iniciada() ? "ACCION_DESCONOCIDA" : "NO_AUTENTICADO");
        };
    }
}