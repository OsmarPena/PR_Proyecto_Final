package servidor.dao;

import servidor.conexion.Conexion;
import servidor.modelos.Trivia;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TriviaDAO {
    public int insertar(Trivia trivia) throws SQLException {
        String sql = "INSERT INTO trivias(id_usuario, titulo, tema, descripcion) VALUES (?, ?, ?, ?) RETURNING id_trivia";
        try (Connection con = Conexion.getConexion();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, trivia.getIdUsuario());
            ps.setString(2, trivia.getTitulo());
            ps.setString(3, trivia.getTema());
            ps.setString(4, trivia.getDescripcion());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_trivia");
                }
            }
        }
        return -1;
    }
    public List<Trivia> listarPorUsuario(int idUsuario) throws SQLException {
        List<Trivia> lista = new ArrayList<>();
        String sql = "SELECT * FROM trivias WHERE id_usuario = ?";
        try (Connection con = Conexion.getConexion();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Trivia trivia = new Trivia(
                            rs.getInt("id_trivia"),
                            rs.getInt("id_usuario"),
                            rs.getString("titulo"),
                            rs.getString("tema"),
                            rs.getString("descripcion"),
                            rs.getTimestamp("fecha_creacion").toLocalDateTime()
                    );
                    lista.add(trivia);
                }
            }
        }
        return lista;
    }
}
