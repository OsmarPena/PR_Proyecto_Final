package servidor;

import config.Configuracion;
import servidor.protocolos.tls.ServidorTLS;

public class ServidorMain {
    public static void main(String[] args) {
        Configuracion config = new Configuracion("config/server.properties");
        new ServidorTLS(config).iniciar();
    }
}
