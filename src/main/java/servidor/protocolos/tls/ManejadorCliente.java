package servidor.protocolos.tls;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import servidor.dao.UsuarioDAO;
import servidor.modelos.Usuario;

import javax.net.ssl.SSLException;
import javax.net.ssl.SSLSocket;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

/*
    Atiende a un cliente conectado por TLS. Cada línea recibida tiene el formato
    COMANDO "{json con los datos}" y cada respuesta es "OK {json}" o "ERROR CODIGO".
 */
public class ManejadorCliente implements Runnable {
    private static final int TIMEOUT_HANDSHAKE_MS = 1000; // 1 seg
    private static final int TIMEOUT_MS = 300000; // 5 min
    private static final int MAX_INTENTOS_FALLIDOS = 5;
    private static final int COSTO_BCRYPT = 12; // 250 ms aproximados
    private static final int PASSWORD_MIN = 4; // Longitud mínima del password de usuario registrado
    private static final int PASSWORD_MAX_BYTES = 72; // BCrypt ignora lo que pase de 72 bytes

    private final SSLSocket socket;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private Usuario usuarioActual; // null mientras no haya sesión iniciada
    private int intentosFallidos = 0;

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

                    if (intentosFallidos >= MAX_INTENTOS_FALLIDOS) {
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
            case "REGISTRO" -> registrar(texto(peticion, "nombre"), texto(peticion, "password"));
            case "LOGIN" -> login(texto(peticion, "nombre"), texto(peticion, "password"));
            case "SALIR" -> null;
            default -> error(usuarioActual == null ? "NO_AUTENTICADO" : "ACCION_DESCONOCIDA");
        };
    }

    private String registrar(String nombre, String password) {
        if (datosInvalidos(nombre, password) || !nombre.matches("[A-Za-z0-9_]{3,20}")) {
            return error("FORMATO_INVALIDO");
        }

        try {
            Usuario nuevo = new Usuario();
            nuevo.setNombre(nombre);
            nuevo.setPasswordHash(BCrypt.withDefaults().hashToString(COSTO_BCRYPT, password.toCharArray()));

            int id = usuarioDAO.insertar(nuevo);
            if (id == -1) {
                return error("NOMBRE_EXISTENTE");
            }
            return ok(id, nombre);

        } catch (SQLException e) {
            System.err.println("Error de BD durante el registro: " + e.getMessage());
            return error("ERROR_INTERNO");
        }
    }

    private String login(String nombre, String password) {
        if (datosInvalidos(nombre, password)) {
            return error("FORMATO_INVALIDO");
        }

        try {
            Usuario usuario = usuarioDAO.buscarPorNombre(nombre);

            // Mismo error si el usuario no existe o la contraseña es incorrecta
            if (usuario == null || !BCrypt.verifyer().verify(password.toCharArray(),
                    usuario.getPasswordHash()).verified) {
                intentosFallidos++;
                return error("CREDENCIALES_INVALIDAS");
            }

            intentosFallidos = 0;
            usuarioActual = usuario;
            return ok(usuario.getIdUsuario(), usuario.getNombre());

        } catch (SQLException e) {
            System.err.println("Error de BD en login: " + e.getMessage());
            return error("ERROR_INTERNO");
        }
    }

    private boolean datosInvalidos(String nombre, String password) {
        return nombre == null || password == null // Campos vacíos
               || password.length() < PASSWORD_MIN // Contraseña corta
               || password.getBytes(StandardCharsets.UTF_8).length > PASSWORD_MAX_BYTES; // Contraseña larga en bytes
    }

    // Lee un campo de texto del JSON; null en caso de no existir
    private static String texto(JsonObject json, String clave) {
        JsonElement valor = json.get(clave);

        if (valor == null || !valor.isJsonPrimitive())
            return null;

        return valor.getAsString();
    }

    // Respuesta exitosa: {"estado":"OK","idUsuario":3,"nombre":"ana"}
    private static String ok(int idUsuario, String nombre) {
        JsonObject respuesta = new JsonObject();
        respuesta.addProperty("estado", "OK");
        respuesta.addProperty("idUsuario", idUsuario);
        respuesta.addProperty("nombre", nombre);
        return respuesta.toString();
    }

    // Respuesta con error: {"estado":"ERROR","codigo":"NOMBRE_EXISTENTE"}
    private static String error(String codigo) {
        JsonObject respuesta = new JsonObject();
        respuesta.addProperty("estado", "ERROR");
        respuesta.addProperty("codigo", codigo);
        return respuesta.toString();
    }
}