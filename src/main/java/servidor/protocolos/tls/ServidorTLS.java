package servidor.protocolos.tls;

import config.Configuracion;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSocket;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Acepta conexiones seguras TLS y le entrega cada cliente a un hilo del pool
public class ServidorTLS {
    private static final String[] PROTOCOLOS = {"TLSv1.3", "TLSv1.2"};

    // Solo suites seguras (GCM con secreto perfecto hacia adelante)
    private static final String[] CIFRADOS = {
            "TLS_AES_256_GCM_SHA384",
            "TLS_AES_128_GCM_SHA256",
            "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384",
            "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"
    };

    private final int puerto;
    private final String keystore;
    private final String password;
    private final ExecutorService poolHilos = Executors.newFixedThreadPool(10);

    public ServidorTLS(Configuracion config) {
        this.puerto = Integer.parseInt(config.get("tls.puerto"));
        this.keystore = config.get("tls.keystore");
        this.password = config.get("tls.keystore.password");
    }

    // Bloquea el hilo que lo llama mientras el servidor esté escuchando
    public void iniciar() {
        System.out.println("INICIANDO SERVIDOR TCP SOBRE TLS");

        System.setProperty("javax.net.ssl.keyStore", keystore);
        System.setProperty("javax.net.ssl.keyStorePassword", password);

        SSLServerSocketFactory ssf = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

        try (SSLServerSocket socketServidor = (SSLServerSocket) ssf.createServerSocket(puerto)) {
            socketServidor.setEnabledProtocols(PROTOCOLOS);
            socketServidor.setEnabledCipherSuites(CIFRADOS);

            System.out.println("Esperando a que un cliente se conecte al puerto " + puerto + "...");

            while (true) {
                SSLSocket socketCliente = (SSLSocket) socketServidor.accept();

                System.out.println("¡Cliente conectado desde la IP: " +
                        socketCliente.getInetAddress().getHostAddress() +
                        " y el puerto: " + socketCliente.getPort() + "!");

                poolHilos.execute(new ManejadorCliente(socketCliente));
            }
        } catch (IOException ioe) {
            System.err.println("Error del servidor: " + ioe.getMessage());
        } finally {
            poolHilos.shutdown();
        }
    }
}