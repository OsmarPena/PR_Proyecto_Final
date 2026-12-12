package cliente.protocolos.multicast;

import cliente.vistas.VentanaPrincipal;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import config.Configuracion;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

// Tarea que escucha el grupo en su propio hilo mientras el jugador está en una partida
public class ReceptorMulticast implements Runnable {
    private final String ipGrupo;
    private final int puerto;

    private final String codigoPartida;
    private final VentanaPrincipal ventana;
    private volatile boolean activo = true; // volatile: lo cambia otro hilo

    public ReceptorMulticast(Configuracion config, String ipGrupo, String codigoPartida,
                             VentanaPrincipal ventana) {
        this.ipGrupo = ipGrupo; // lo manda el servidor por TLS al crear o unirse
        this.puerto = Integer.parseInt(config.get("multicast.puerto"));
        this.codigoPartida = codigoPartida;
        this.ventana = ventana;
    }

    public void detener() {
        activo = false;
    }

    @Override
    public void run() {
        try (MulticastSocket multicastSocket = new MulticastSocket(puerto)) {
            InetAddress grupo = InetAddress.getByName(ipGrupo);

            multicastSocket.joinGroup(grupo);
            multicastSocket.setSoTimeout(1000); // para que receive no bloquee para siempre

            System.out.println("Grupo: " + ipGrupo + ", Puerto: " + puerto);

            byte[] buffer = new byte[8192];
            DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);

            while (activo) {
                try {
                    multicastSocket.receive(paquete);

                    String mensaje = new String(
                            paquete.getData(),
                            paquete.getOffset(),
                            paquete.getLength(),
                            StandardCharsets.UTF_8
                    );

                    procesar(mensaje);

                    paquete.setLength(buffer.length);
                } catch (SocketTimeoutException e) {
                    // No llegó nada en 1 s: el while vuelve a revisar "activo"
                }
            }

            multicastSocket.leaveGroup(grupo);

            System.out.println("Terminado");
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // Solo pasa a la ventana los mensajes de esta partida
    private void procesar(String mensaje) {
        try {
            JsonObject json = JsonParser.parseString(mensaje).getAsJsonObject();
            if (json.has("partida") && codigoPartida.equals(json.get("partida").getAsString())) {
                SwingUtilities.invokeLater(() -> ventana.recibir(mensaje));
            }
        } catch (RuntimeException e) {
            System.err.println("Mensaje ignorado: formato inválido");
        }
    }
}
