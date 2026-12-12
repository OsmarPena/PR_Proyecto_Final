package cliente.vistas;

import cliente.protocolos.multicast.ReceptorMulticast;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import config.Configuracion;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

// Sala de espera: el anfitrión ve quién se une y pulsa Iniciar; los jugadores esperan
public class PanelLobby extends JPanel {
    private static final int INTERVALO_MS = 2000;

    private final VentanaPrincipal ventana;
    private final Configuracion config;
    private ReceptorMulticast receptor; // null mientras no se esté en una partida
    private final JLabel lblCodigo = new JLabel(" ", SwingConstants.CENTER);
    private final DefaultListModel<String> jugadores = new DefaultListModel<>();
    private final JLabel lblMensaje = new JLabel(" ", SwingConstants.CENTER);
    private final JButton btnIniciar = new JButton("Iniciar partida");
    private final JButton btnSalir = new JButton("Salir");
    private final Timer timer; // pide el estado de la partida cada 2 s mientras el panel está activo

    public PanelLobby(VentanaPrincipal ventana, Configuracion config) {
        super(new BorderLayout(5, 5));
        this.ventana = ventana;
        this.config = config;

        // Delay inicial 0: el primer sondeo sale en cuanto se abre el lobby
        timer = new Timer(INTERVALO_MS, e -> ventana.enviar("{\"accion\":\"ESTADO_PARTIDA\"}"));
        timer.setInitialDelay(0);

        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        lblCodigo.setFont(lblCodigo.getFont().deriveFont(Font.BOLD, 24f));

        JScrollPane scroll = new JScrollPane(new JList<>(jugadores));
        scroll.setBorder(BorderFactory.createTitledBorder("Jugadores"));

        JPanel inferior = new JPanel(new GridLayout(0, 1, 5, 5));
        inferior.add(lblMensaje);
        inferior.add(btnIniciar);
        inferior.add(btnSalir);

        add(lblCodigo, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);

        btnIniciar.addActionListener(e -> {
            lblMensaje.setText("Iniciando...");
            ventana.enviar("{\"accion\":\"INICIAR_PARTIDA\"}");
        });
        btnSalir.addActionListener(e -> salir());
    }

    // Lo llama VentanaPrincipal al entrar al lobby
    public void abrir(String codigo, String grupo, boolean esAnfitrion) {
        // Se une al grupo desde el lobby para no perder la primera pregunta
        receptor = new ReceptorMulticast(config, grupo, codigo, ventana);
        new Thread(receptor).start();

        lblCodigo.setText("Código: " + codigo);
        jugadores.clear();
        lblMensaje.setText(esAnfitrion ? "Comparte el código con los jugadores"
                : "Esperando a que el anfitrión inicie");
        btnIniciar.setVisible(esAnfitrion);
        btnIniciar.setEnabled(true);
        btnSalir.setText(esAnfitrion ? "Cancelar partida" : "Salir de la partida");
        timer.start();
    }

    // No espera respuesta. Manda SALIR_PARTIDA y vuelve al menú (el OK llega al menú y se ignora)
    private void salir() {
        timer.stop();
        dejarGrupo();
        ventana.enviar("{\"accion\":\"SALIR_PARTIDA\"}");
        ventana.mostrar(VentanaPrincipal.MENU);
    }

    // El hilo hace leaveGroup y termina
    private void dejarGrupo() {
        if (receptor != null) {
            receptor.detener();
            receptor = null;
        }
    }

    /*  Respuestas posibles:
        - error: se muestra; si la partida ya no existe se deja de sondear
        - con "jugadores": es el estado de la partida
        - OK sin "jugadores": respuesta a INICIAR_PARTIDA; el siguiente sondeo trae el nuevo estado    */
    public void recibir(JsonObject respuesta) {
        if (!PanelLogin.esOk(respuesta)) {
            String codigo = respuesta.get("codigo").getAsString();
            if (codigo.equals("PARTIDA_NO_ENCONTRADA") || codigo.equals("SIN_PARTIDA")) {
                timer.stop();
                dejarGrupo();
                btnIniciar.setEnabled(false);
            }
            lblMensaje.setText(traducirError(codigo));
        } else if (respuesta.has("jugadores")) {
            mostrarEstado(respuesta);
        }
    }

    private void mostrarEstado(JsonObject respuesta) {
        jugadores.clear();
        JsonArray nombres = respuesta.getAsJsonArray("jugadores");
        for (JsonElement nombre : nombres) {
            jugadores.addElement(nombre.getAsString());
        }

        switch (respuesta.get("estadoPartida").getAsString()) {
            case "EN_CURSO" -> {
                timer.stop();
                btnIniciar.setEnabled(false);
                lblMensaje.setText("¡La partida comenzó!"); // Pendiente: Aquí se abrirá la pantalla de juego
            }
            case "FINALIZADA" -> {
                timer.stop();
                dejarGrupo();
                btnIniciar.setEnabled(false);
                lblMensaje.setText("La partida terminó o fue cancelada");
            }
        }
    }

    // Errores del lobby, también los usa PanelMenu al unirse. El resto lo traduce PanelLogin
    public static String traducirError(String codigo) {
        return switch (codigo) {
            case "PARTIDA_NO_ENCONTRADA", "SIN_PARTIDA" -> "No existe esa partida";
            case "PARTIDA_NO_DISPONIBLE" -> "La partida ya no admite jugadores";
            case "ES_ANFITRION" -> "No puedes unirte a tu propia partida";
            case "NO_ES_ANFITRION" -> "Solo el anfitrión puede iniciar la partida";
            case "SIN_JUGADORES" -> "Aún no se ha unido ningún jugador";
            default -> PanelLogin.traducirError(codigo);
        };
    }
}
