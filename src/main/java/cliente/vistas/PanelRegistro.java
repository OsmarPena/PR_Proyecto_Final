package cliente.vistas;

import com.google.gson.JsonObject;
import javax.swing.*;
import java.awt.GridLayout;

public class PanelRegistro extends JPanel {
    private final VentanaPrincipal ventana;
    private final JTextField txtNombre = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel lblMensaje = new JLabel(" ");

    public PanelRegistro(VentanaPrincipal ventana) {
        super(new GridLayout(0, 1, 5, 5));
        this.ventana = ventana;

        JButton btnRegistrar = new JButton("Registrar");
        JButton btnVolver = new JButton("Ya tengo cuenta");

        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(new JLabel("Usuario (3-20 letras, números o _)"));
        add(txtNombre);
        add(new JLabel("Contraseña (mínimo 4 caracteres)"));
        add(txtPassword);
        add(btnRegistrar);
        add(btnVolver);
        add(lblMensaje);

        btnRegistrar.addActionListener(e -> registrar());
        btnVolver.addActionListener(e -> {
            lblMensaje.setText(" ");
            ventana.mostrar(VentanaPrincipal.LOGIN);
        });
    }

    private void registrar() {
        JsonObject peticion = new JsonObject();
        peticion.addProperty("accion", "REGISTRO");
        peticion.addProperty("nombre", txtNombre.getText().trim());
        peticion.addProperty("password", new String(txtPassword.getPassword()));

        ventana.enviar(peticion.toString());
    }

    // Respuesta del servidor al REGISTRO
    public void recibir(JsonObject respuesta) {
        if (PanelLogin.esOk(respuesta)) {
            txtNombre.setText("");
            txtPassword.setText("");
            lblMensaje.setText(" ");
            JOptionPane.showMessageDialog(this, "Registro exitoso. Ya puedes iniciar sesión");
            ventana.mostrar(VentanaPrincipal.LOGIN);
        } else {
            lblMensaje.setText(PanelLogin.traducirError(respuesta.get("codigo").getAsString()));
        }
    }
}