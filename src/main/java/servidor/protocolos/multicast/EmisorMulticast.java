package servidor.protocolos.multicast;

import com.google.gson.JsonObject;
import config.Configuracion;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

// Difunde un mensaje JSON al grupo.
public class EmisorMulticast {
    private final String ipGrupo;
    private final int puerto;

    public EmisorMulticast(Configuracion config, String ipGrupo) {
        this.ipGrupo = ipGrupo; // cada partida tiene su grupo
        this.puerto = Integer.parseInt(config.get("multicast.puerto"));
    }

    public void enviar(String codigoPartida, JsonObject mensaje) {
        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress grupo = InetAddress.getByName(ipGrupo);

            mensaje.addProperty("estado", "OK"); // los paneles del cliente esperan este campo
            mensaje.addProperty("partida", codigoPartida); // filtro extra en el cliente

            byte[] datos = mensaje.toString().getBytes(StandardCharsets.UTF_8);
            DatagramPacket paquete = new DatagramPacket(datos, datos.length, grupo, puerto);

            socket.send(paquete);
        } catch (IOException e) {
            System.err.println("Error multicast al enviar: " + e.getMessage());
        }
    }
}
