package cliente.vistas;

import com.google.gson.JsonObject;

import javax.swing.*;
import java.awt.GridLayout;

// Pantalla que sigue al login: desde aquí se elige qué hacer
public class PanelMenu extends JPanel {
    private final VentanaPrincipal ventana; // Ahora también se usa fuera del constructor
    private final JLabel lblBienvenida = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblMensaje = new JLabel(" ", SwingConstants.CENTER);

    public PanelMenu(VentanaPrincipal ventana) {
        super(new GridLayout(0, 1, 5, 5));
        this.ventana = ventana;

        JButton btnCrearTrivia = new JButton("Crear trivia");
        JButton btnMisTrivias = new JButton("Mis trivias");
        JButton btnUnirse = new JButton("Unirme a una partida");

        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(lblBienvenida);
        add(btnCrearTrivia);
        add(btnMisTrivias);
        add(btnUnirse);
        add(lblMensaje);

        btnCrearTrivia.addActionListener(e -> ventana.mostrar(VentanaPrincipal.CREAR_TRIVIA));
        btnMisTrivias.addActionListener(e -> ventana.mostrar(VentanaPrincipal.MIS_TRIVIAS));
        btnUnirse.addActionListener(e -> unirse()); // NUEVO
    }

    // Pide el código y manda UNIRSE_PARTIDA; la respuesta llega a recibir()
    private void unirse() {
        String codigo = JOptionPane.showInputDialog(this, "Código de la partida:",
                "Unirme a una partida", JOptionPane.PLAIN_MESSAGE);
        if (codigo == null || codigo.isBlank()) {
            return; // canceló
        }

        JsonObject peticion = new JsonObject();
        peticion.addProperty("accion", "UNIRSE_PARTIDA");
        peticion.addProperty("codigo", codigo.trim());
        lblMensaje.setText("Uniéndome...");
        ventana.enviar(peticion.toString());
    }

    /*  El menú solo espera la respuesta a UNIRSE_PARTIDA.
        Un OK sin "codigoPartida" también llega, pero se ignora    */
    public void recibir(JsonObject respuesta) {
        if (!PanelLogin.esOk(respuesta)) {
            lblMensaje.setText(PanelLobby.traducirError(respuesta.get("codigo").getAsString()));
        } else if (respuesta.has("codigoPartida")) {
            lblMensaje.setText(" ");
            ventana.entrarLobby(respuesta.get("codigoPartida").getAsString(),
                    respuesta.get("grupo").getAsString(), false);
        }
    }

    // Se llama al iniciar sesión, antes de mostrar el menú
    public void setUsuario(String nombre) {
        lblBienvenida.setText("Bienvenido, " + nombre);
        lblMensaje.setText(" ");
    }
}
