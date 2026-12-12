package cliente.vistas;

import cliente.protocolos.tls.ClienteTLS;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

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

    private static final Dimension TAM_FORMULARIO = new Dimension(340, 400);
    private static final Dimension TAM_CREAR_TRIVIA = new Dimension(620, 700);

    private final ClienteTLS conexion;
    private final CardLayout cartas = new CardLayout();
    private final JPanel contenedor = new JPanel(cartas);
    private final PanelLogin panelLogin;
    private final PanelRegistro panelRegistro;
    private final PanelMenu panelMenu;
    private final PanelCrearTrivia panelCrearTrivia;
    private String pantallaActual = LOGIN;

    public VentanaPrincipal(ClienteTLS conexion) {
        super("Trivia");
        this.conexion = conexion;

        panelLogin = new PanelLogin(this);
        panelRegistro = new PanelRegistro(this);
        panelMenu = new PanelMenu(this);
        panelCrearTrivia = new PanelCrearTrivia(this);
        contenedor.add(panelLogin, LOGIN);
        contenedor.add(panelRegistro, REGISTRO);
        contenedor.add(panelMenu, MENU);
        contenedor.add(panelCrearTrivia, CREAR_TRIVIA);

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

    // Muestra el panel registrado con ese nombre
    public void mostrar(String pantalla) {
        cartas.show(contenedor, pantalla);
        pantallaActual = pantalla;

        // El formulario de crear trivia necesita más espacio que las demás pantallas
        setSize(pantalla.equals(CREAR_TRIVIA) ? TAM_CREAR_TRIVIA : TAM_FORMULARIO);
        setLocationRelativeTo(null);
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
            case CREAR_TRIVIA -> panelCrearTrivia.recibir(json);
        }
    }
}