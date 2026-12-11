package cliente.vistas;

import cliente.protocolos.tls.ClienteTLS;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// Única ventana de la aplicación; reparte las respuestas del servidor al panel visible
public class VentanaPrincipal extends JFrame {
    public static final String LOGIN = "login";
    public static final String REGISTRO = "registro";

    private final ClienteTLS conexion;
    private final CardLayout cartas = new CardLayout();
    private final JPanel contenedor = new JPanel(cartas);
    private final PanelLogin panelLogin;
    private final PanelRegistro panelRegistro;
    private String pantallaActual = LOGIN;

    public VentanaPrincipal(ClienteTLS conexion) {
        super("Trivia");
        this.conexion = conexion;

        panelLogin = new PanelLogin(this);
        panelRegistro = new PanelRegistro(this);
        contenedor.add(panelLogin, LOGIN);
        contenedor.add(panelRegistro, REGISTRO);

        setContentPane(contenedor);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                conexion.recibir("{\"accion\":\"SALIR\"}");
            }
        });
        setSize(340, 400);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    // Muestra el panel registrado con ese nombre
    public void mostrar(String pantalla) {
        cartas.show(contenedor, pantalla);
        pantallaActual = pantalla;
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
        }
    }
}
