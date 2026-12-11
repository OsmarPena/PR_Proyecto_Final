package servidor.dao;

import servidor.conexion.Conexion;
import servidor.modelos.Usuario;
import java.sql.*;

public class UsuarioDAO {
    public int insertar(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuarios(nombre, password_hash) VALUES (?, ?) RETURNING id_usuario";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getPasswordHash());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            // SQLState 23505: violación de UNIQUE. El nombre ya existe
            if ("23505".equals(e.getSQLState()))
                return -1;
            throw e;
        }
    }

    public Usuario buscarPorNombre(String nombre) throws SQLException {
        // LOWER permite la insensibilidad a mayúsculas y minúsculas
        String sql = "SELECT * FROM usuarios WHERE LOWER(nombre) = LOWER(?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("nombre"),
                            rs.getString("password_hash"),
                            rs.getTimestamp("fecha_registro").toLocalDateTime()
                    );
                }
            }
        }
        return null;
    }
}
