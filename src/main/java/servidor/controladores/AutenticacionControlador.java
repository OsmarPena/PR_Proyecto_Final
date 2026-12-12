package servidor.controladores;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.google.gson.JsonObject;
import servidor.dao.UsuarioDAO;
import servidor.modelos.Usuario;
import servidor.protocolos.tls.Sesion;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import static servidor.protocolos.tls.Respuestas.error;
import static servidor.protocolos.tls.Respuestas.ok;
import static servidor.protocolos.tls.Respuestas.texto;

// Registro de usuarios e inicio de sesión
public class AutenticacionControlador {
    private static final int COSTO_BCRYPT = 12; // 250 ms aproximados
    private static final int PASSWORD_MIN = 4; // Longitud mínima del password de usuario registrado
    private static final int PASSWORD_MAX_BYTES = 72; // BCrypt ignora lo que pase de 72 bytes

    private final Sesion sesion;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public AutenticacionControlador(Sesion sesion) {
        this.sesion = sesion;
    }

    public String registrar(JsonObject peticion) {
        String nombre = texto(peticion, "nombre");
        String password = texto(peticion, "password");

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

    public String login(JsonObject peticion) {
        String nombre = texto(peticion, "nombre");
        String password = texto(peticion, "password");

        if (datosInvalidos(nombre, password)) {
            return error("FORMATO_INVALIDO");
        }

        try {
            Usuario usuario = usuarioDAO.buscarPorNombre(nombre);

            // Mismo error si el usuario no existe o la contraseña es incorrecta
            if (usuario == null || !BCrypt.verifyer().verify(password.toCharArray(),
                    usuario.getPasswordHash()).verified) {
                sesion.registrarFallo();
                return error("CREDENCIALES_INVALIDAS");
            }

            // La contraseña es correcta, pero el usuario ya está dentro desde otra conexión
            if (!sesion.iniciar(usuario)) {
                return error("SESION_YA_ACTIVA");
            }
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
}
