package servidor.dao;

import servidor.conexion.Conexion;
import servidor.modelos.Usuario;
import java.sql.*;

public class UsuarioDAO {
    public boolean insertar(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuarios(nombre, correo, password_hash) VALUES (?, ?, ?)";
        try (Connection con = Conexion.getConexion();
        PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getCorreo());
            ps.setString(3, usuario.getPasswordHash());
            return ps.executeUpdate() > 0;
        }
    }
    public Usuario buscarPorCorreo(String correo) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE correo = ?";
        try(Connection con = Conexion.getConexion();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("nombre"),
                            rs.getString("correo"),
                            rs.getString("password_hash"),
                            rs.getTimestamp("fecha_registro").toLocalDateTime()
                    );
                }
            }
        }
        return null;
    }
}
