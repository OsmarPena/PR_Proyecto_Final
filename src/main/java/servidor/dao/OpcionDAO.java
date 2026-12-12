package servidor.dao;

import servidor.conexion.Conexion;
import servidor.modelos.Opcion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OpcionDAO {
    public void insertar(List<Opcion> opciones, Connection con) throws SQLException {
        String sql = "INSERT INTO opciones(id_pregunta, opcion, es_correcta) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Opcion opcion : opciones) {
                ps.setInt(1, opcion.getIdPregunta());
                ps.setString(2, opcion.getOpcion());
                ps.setBoolean(3, opcion.isEsCorrecta());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
    public List<Opcion> listarPorPregunta(int idPregunta) throws SQLException {
        List<Opcion> lista = new ArrayList<>();
        String sql = "SELECT * FROM opciones WHERE id_pregunta = ? ORDER BY id_opcion";
        try (Connection con = Conexion.getConexion();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPregunta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Opcion opcion = new Opcion(
                            rs.getInt("id_opcion"),
                            rs.getInt("id_pregunta"),
                            rs.getString("opcion"),
                            rs.getBoolean("es_correcta")
                    );
                    lista.add(opcion);
                }
            }
        }
        return lista;
    }
    public boolean verificarRespuesta(int idPregunta, int idOpcion) throws SQLException {
        String sql = "SELECT es_correcta FROM opciones WHERE id_pregunta = ? AND id_opcion = ?";
        try (Connection con = Conexion.getConexion();
            PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, idPregunta);
        ps.setInt(2, idOpcion);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getBoolean("es_correcta");
            }
        }
    }
    return false;
    }

    public void borrarPorTrivia(int idTrivia, Connection con) throws SQLException {
        String sql = "DELETE FROM opciones WHERE id_pregunta IN (SELECT id_pregunta FROM preguntas WHERE id_trivia = ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTrivia);
            ps.executeUpdate();
        }
    }
}
