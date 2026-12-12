package cliente.vistas;

import com.google.gson.JsonObject;

import javax.swing.*;
import java.awt.GridLayout;

public class PanelLogin extends JPanel {
    private final VentanaPrincipal ventana;
    private final JTextField txtNombre = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel lblMensaje = new JLabel(" ");

    public PanelLogin(VentanaPrincipal ventana) {
        super(new GridLayout(0, 1, 5, 5));
        this.ventana = ventana;

        JButton btnLogin = new JButton("Iniciar sesión");
        JButton btnIrRegistro = new JButton("Registrarme");

        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(new JLabel("Usuario"));
        add(txtNombre);
        add(new JLabel("Contraseña"));
        add(txtPassword);
        add(btnLogin);
        add(btnIrRegistro);
        add(lblMensaje);

        btnLogin.addActionListener(e -> iniciarSesion());
        btnIrRegistro.addActionListener(e -> {
            lblMensaje.setText(" ");
            ventana.mostrar(VentanaPrincipal.REGISTRO);
        });
    }

    private void iniciarSesion() {
        JsonObject peticion = new JsonObject();
        peticion.addProperty("accion", "LOGIN");
        peticion.addProperty("nombre", txtNombre.getText().trim());
        peticion.addProperty("password", new String(txtPassword.getPassword()));

        ventana.enviar(peticion.toString());
    }

    // Respuesta del servidor al LOGIN
    public void recibir(JsonObject respuesta) {
        if (esOk(respuesta)) {
            // Sesión iniciada: se limpia el campo de contraseña y se pasa al menú
            txtPassword.setText("");
            lblMensaje.setText(" ");
            ventana.iniciarSesion(respuesta.get("nombre").getAsString());
        } else {
            lblMensaje.setText(traducirError(respuesta.get("codigo").getAsString()));
        }
    }

    public static boolean esOk(JsonObject respuesta) {
        return "OK".equals(respuesta.get("estado").getAsString());
    }

    public static String traducirError(String codigo) {
        return switch (codigo) {
            case "CREDENCIALES_INVALIDAS" -> "Usuario o contraseña incorrectos";
            case "SESION_YA_ACTIVA" -> "Ese usuario ya tiene una sesión abierta";
            case "NOMBRE_EXISTENTE" -> "Ese usuario ya está registrado";
            case "FORMATO_INVALIDO" -> "Datos inválidos";
            default -> "Error del servidor";
        };
    }
}
