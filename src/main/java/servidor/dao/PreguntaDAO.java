package servidor.dao;

import servidor.conexion.Conexion;
import servidor.modelos.Pregunta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PreguntaDAO {
    public int insertar(Pregunta pregunta, Connection con) throws SQLException {
        String sql = "INSERT INTO preguntas(id_trivia, pregunta, tiempo_limite, puntos) VALUES (?, ?, ?, ?) RETURNING id_pregunta";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pregunta.getIdTrivia());
            ps.setString(2, pregunta.getPregunta());
            ps.setInt(3, pregunta.getTiempoLimite());
            ps.setInt(4, pregunta.getPuntos());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_pregunta");
                }
            }
        }
        return -1;
    }
    public List<Pregunta> listarPorTrivia(int idTrivia) throws SQLException {
        List<Pregunta> lista = new ArrayList<>();
        String sql = "SELECT * FROM preguntas WHERE id_trivia = ? ORDER BY id_pregunta";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTrivia);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pregunta pregunta = new Pregunta(
                            rs.getInt("id_pregunta"),
                            rs.getInt("id_trivia"),
                            rs.getString("pregunta"),
                            rs.getInt("tiempo_limite"),
                            rs.getInt("puntos")
                    );
                    lista.add(pregunta);
                }
            }
        }
        return lista;
    }

    public void borrarPorTrivia(int idTrivia, Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM preguntas WHERE id_trivia = ?")) {
            ps.setInt(1, idTrivia);
            ps.executeUpdate();
        }
    }
}
