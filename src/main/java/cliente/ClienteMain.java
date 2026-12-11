package cliente;

import cliente.protocolos.tls.ClienteTLS;
import config.Configuracion;

public class ClienteMain {
    public static void main(String[] args) {
        Configuracion config = new Configuracion("config/client.properties");
        new ClienteTLS(config).iniciar();
    }
}