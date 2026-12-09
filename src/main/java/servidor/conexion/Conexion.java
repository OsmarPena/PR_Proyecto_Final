package servidor.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import config.Configuracion;

public class Conexion {
    private static final Configuracion config = new Configuracion("config/server.properties");
    private static final String URL = "jdbc:postgresql://" + config.get("host")
            + ":" + config.get("puerto") + "/" + config.get("nombreBD");
    private static final String USUARIO = config.get("usuario");
    private static final String PASSWORD = config.get("password");

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}