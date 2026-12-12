package cliente.protocolos.tls;

import cliente.vistas.VentanaPrincipal;
import config.Configuracion;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ClienteTLS {
    private final Configuracion config;
    private final BlockingQueue<String> mensajes = new LinkedBlockingQueue<>();
    private VentanaPrincipal ventana;

    public ClienteTLS(Configuracion config) {
        this.config = config;
    }

    // Lo llaman las vistas. Deja el mensaje para que el ciclo lo mande
    public void recibir(String mensaje) {
        mensajes.add(mensaje);
    }

    public void iniciar() {
        System.setProperty("javax.net.ssl.trustStore", config.get("tls.truststore"));
        System.setProperty("javax.net.ssl.trustStorePassword", config.get("tls.truststore.password"));

        String servidorIP = config.get("servidor.host");
        int puerto = Integer.parseInt(config.get("tls.servidor.puerto"));

        try {
            SSLSocketFactory ssf = (SSLSocketFactory) SSLSocketFactory.getDefault();

            try (SSLSocket socket = (SSLSocket) ssf.createSocket(servidorIP, puerto);
                 PrintWriter out = new PrintWriter(
                         socket.getOutputStream(), true, StandardCharsets.UTF_8);
                 BufferedReader in = new BufferedReader(new InputStreamReader(
                         socket.getInputStream(), StandardCharsets.UTF_8))) {

                System.out.println("Cifrado usado: " + socket.getSession().getCipherSuite());

                // La aplicación empieza aquí, tras un handshake correcto
                SwingUtilities.invokeLater(() -> {
                    ventana = new VentanaPrincipal(this, config);
                    ventana.setVisible(true);
                });

                while (true) {
                    String mensaje = mensajes.take();
                    out.println(mensaje);

                    String respuesta = in.readLine();
                    if (respuesta == null) {
                        break;   // el servidor cerró la conexión
                    }
                    SwingUtilities.invokeLater(() -> ventana.recibir(respuesta));
                }
            } catch (IOException ioe) {
                avisarError("Error de comunicación segura: " + ioe.getMessage());
            }
        } catch (Exception e) {
            avisarError("Error inesperado: " + e.getMessage());
        }

        System.exit(0); // La aplicación se cierra tras el cierre del socket seguro
    }

    private void avisarError(String texto) {
        System.err.println(texto);
        JOptionPane.showMessageDialog(null, texto, "Error de conexión", JOptionPane.ERROR_MESSAGE);
    }
}
