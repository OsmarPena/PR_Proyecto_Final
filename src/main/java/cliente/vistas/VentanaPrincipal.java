package cliente.vistas;

import cliente.protocolos.tls.ClienteTLS;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import config.Configuracion;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// Única ventana de la aplicación; reparte las respuestas del servidor al panel visible
public class VentanaPrincipal extends JFrame {
    public static final String LOGIN = "login";
    public static final String REGISTRO = "registro";
    public static final String MENU = "menu";
    public static final String CREAR_TRIVIA = "crearTrivia";
    public static final String MIS_TRIVIAS = "misTrivias";
    public static final String LOBBY = "lobby"; // NUEVO

    private static final Dimension TAM_FORMULARIO = new Dimension(340, 400);
    private static final Dimension TAM_CREAR_TRIVIA = new Dimension(620, 700);
    private static final Dimension TAM_MIS_TRIVIAS = new Dimension(620, 500); // NUEVO: 500 por el botón extra
    private static final Dimension TAM_LOBBY = new Dimension(340, 450);       // NUEVO

    private final ClienteTLS conexion;
    private final CardLayout cartas = new CardLayout();
    private final JPanel contenedor = new JPanel(cartas);
    private final PanelLogin panelLogin;
    private final PanelRegistro panelRegistro;
    private final PanelMenu panelMenu;
    private final PanelCrearTrivia panelCrearTrivia;
    private final PanelMisTrivias panelMisTrivias;
    private final PanelLobby panelLobby; // NUEVO
    private String pantallaActual = LOGIN;

    public VentanaPrincipal(ClienteTLS conexion, Configuracion config) {
        super("Trivia");
        this.conexion = conexion;

        panelLogin = new PanelLogin(this);
        panelRegistro = new PanelRegistro(this);
        panelMenu = new PanelMenu(this);
        panelCrearTrivia = new PanelCrearTrivia(this);
        panelMisTrivias = new PanelMisTrivias(this);
        panelLobby = new PanelLobby(this, config);
        contenedor.add(panelLogin, LOGIN);
        contenedor.add(panelRegistro, REGISTRO);
        contenedor.add(panelMenu, MENU);
        contenedor.add(panelCrearTrivia, CREAR_TRIVIA);
        contenedor.add(panelMisTrivias, MIS_TRIVIAS);
        contenedor.add(panelLobby, LOBBY); // NUEVO

        setContentPane(contenedor);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                conexion.recibir("{\"accion\":\"SALIR\"}");
            }
        });
        setSize(TAM_FORMULARIO);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    // Lo llama PanelLogin cuando el servidor acepta las credenciales
    public void iniciarSesion(String nombre) {
        panelMenu.setUsuario(nombre);
        mostrar(MENU);
    }

    // Lo llaman PanelMenu (jugador) y PanelMisTrivias (anfitrión) cuando el servidor acepta
    public void entrarLobby(String codigoPartida, String grupo, boolean esAnfitrion) {
        panelLobby.abrir(codigoPartida, grupo, esAnfitrion);
        mostrar(LOBBY);
    }

    // Muestra el panel registrado con ese nombre
    public void mostrar(String pantalla) {
        cartas.show(contenedor, pantalla);
        pantallaActual = pantalla;

        // Las pantallas con tablas o formularios largos necesitan más espacio
        setSize(switch (pantalla) {
            case CREAR_TRIVIA -> TAM_CREAR_TRIVIA;
            case MIS_TRIVIAS -> TAM_MIS_TRIVIAS;
            case LOBBY -> TAM_LOBBY;
            default -> TAM_FORMULARIO;
        });
        setLocationRelativeTo(null);

        if (pantalla.equals(MIS_TRIVIAS)) { // pide la lista cada vez que se abre
            panelMisTrivias.cargar();
        }
    }

    // Los paneles mandan sus mensajes por aquí hacia el cliente TLS
    public void enviar(String mensaje) {
        conexion.recibir(mensaje);
    }

    // El cliente TLS entrega aquí lo que responda el servidor
    public void recibir(String respuesta) {
        JsonObject json = JsonParser.parseString(respuesta).getAsJsonObject();
        switch (pantallaActual) {
            case LOGIN -> panelLogin.recibir(json);
            case REGISTRO -> panelRegistro.recibir(json);
            case MENU -> panelMenu.recibir(json);
            case CREAR_TRIVIA -> panelCrearTrivia.recibir(json);
            case MIS_TRIVIAS -> panelMisTrivias.recibir(json);
            case LOBBY -> panelLobby.recibir(json);
        }
    }
}
