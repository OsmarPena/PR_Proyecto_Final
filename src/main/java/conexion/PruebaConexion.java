package conexion;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {
    public static void main(String[] args) {
        try (Connection con = Conexion.getConexion()) {
            System.out.println("Conexion exitosa a PostgreSQL");
        } catch (SQLException e) {
            System.out.println("Error de conecion");
            System.out.println(e.getMessage());
        }
    }
}