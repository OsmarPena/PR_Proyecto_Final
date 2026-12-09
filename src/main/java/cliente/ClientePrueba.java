package cliente;

import config.Configuracion;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClientePrueba {
    private static final Scanner scan = new Scanner(System.in);

    public static void main(String[] args) {
        Configuracion config = new Configuracion("config/client.properties");
        String hostServidor = config.get("servidor.host");
        int puertoServidor = Integer.parseInt(config.get("servidor.puerto"));

        try (
             Socket socket = new Socket(hostServidor, puertoServidor);
             PrintWriter salida = new PrintWriter(
                    socket.getOutputStream(), true, StandardCharsets.UTF_8);
             BufferedReader entrada = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8))
        ) {
            System.out.println("Conexión establecida con el servidor");

            while (true) {
                String mensaje = scan.nextLine();
                salida.println(mensaje);

                if (mensaje.equalsIgnoreCase("SALIR")) {
                    return;
                }

                String respuesta = entrada.readLine();
                System.out.println("Respuesta recibida del servidor: " + respuesta);
            }
        } catch (IOException e) {
            System.err.println("No se pudo comunicar con el servidor: " + e.getMessage());
        }
    }
}