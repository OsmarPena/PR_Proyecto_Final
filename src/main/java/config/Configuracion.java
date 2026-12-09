package config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Configuracion {
    private final Properties props = new Properties();

    public Configuracion(String ruta) {
        try(FileInputStream fis = new FileInputStream(ruta)) {
            props.load(fis);
        } catch (IOException ioe) {
            throw new RuntimeException("No se pudo leer " + ruta, ioe);
        }
    }

    public String get(String clave) {
        String campo = props.getProperty(clave);
        if (campo == null) {
            throw new RuntimeException("Falta la clave '" + clave + "' en la configuración");
        }
        return campo;
    }
}
