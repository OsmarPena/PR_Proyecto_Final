package cliente.vistas;

import javax.swing.*;
import java.awt.GridLayout;

// Pantalla que sigue al login: desde aquí se elige qué hacer
public class PanelMenu extends JPanel {
    private final JLabel lblBienvenida = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblMensaje = new JLabel(" ", SwingConstants.CENTER);

    public PanelMenu(VentanaPrincipal ventana) {
        super(new GridLayout(0, 1, 5, 5));

        JButton btnCrearTrivia = new JButton("Crear trivia");
        JButton btnUnirse = new JButton("Unirme a una partida");

        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(lblBienvenida);
        add(btnCrearTrivia);
        add(btnUnirse);
        add(lblMensaje);

        btnCrearTrivia.addActionListener(e -> ventana.mostrar(VentanaPrincipal.CREAR_TRIVIA));
        // Pendiente: llevará a su pantalla cuando exista
        btnUnirse.addActionListener(e -> lblMensaje.setText("Aún no disponible"));
    }

    // Se llama al iniciar sesión, antes de mostrar el menú
    public void setUsuario(String nombre) {
        lblBienvenida.setText("Bienvenido, " + nombre);
        lblMensaje.setText(" ");
    }
}
