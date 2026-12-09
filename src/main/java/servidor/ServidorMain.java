package servidor;

import config.Configuracion;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServidorMain {
    private static final Configuracion config = new Configuracion("config/server.properties");
    private static final int puertoServidor = Integer.parseInt(config.get("tcp.puerto"));
    private static final ExecutorService poolHilos = Executors.newFixedThreadPool(10);

    public static void main(String[] args) {
        System.out.println("INICIANDO SERVIDOR TCP");

        try (ServerSocket socketServidor = new ServerSocket(puertoServidor)) {
            System.out.println("Esperando a que un cliente se conecte al puerto " + puertoServidor + "...");

            while (true) {
                Socket socketCliente = socketServidor.accept();

                System.out.println("¡Cliente conectado desde la IP: " +
                        socketCliente.getInetAddress().getHostAddress() +
                        " y el puerto: " + socketCliente.getPort() + "!");

                poolHilos.execute(new ManejadorCliente(socketCliente));
            }
        } catch (IOException ioe) {
            System.err.println("Error del servidor " + ioe.getMessage());
        } finally {
            poolHilos.shutdown();
        }
    }

    public static class ManejadorCliente implements Runnable {
        Socket socket;

        public ManejadorCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (BufferedReader entrada = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter salida = new PrintWriter(
                    socket.getOutputStream(), true, StandardCharsets.UTF_8)
            ) {
                String mensajeRecibido;
                while((mensajeRecibido = entrada.readLine()) != null) {
                    System.out.println("Mensaje recibido del cliente: " + mensajeRecibido);

                    if (mensajeRecibido.equalsIgnoreCase("SALIR")) {
                        return;
                    }

                    //Respuesta
                    String respuesta = "ECO del servidor:" + mensajeRecibido.toUpperCase();
                    salida.println(respuesta);
                }
            } catch (IOException ioe) {
                System.err.println("Error del servidor " + ioe.getMessage());
            }
        }
    }
}
