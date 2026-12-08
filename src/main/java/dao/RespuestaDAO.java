package dao;

import conexion.Conexion;
import modelos.Respuesta;
import java.sql.*;

public class RespuestaDAO {
    public boolean insertar(Respuesta respuesta) throws SQLException {
        String sqlRespuesta = "INSERT INTO respuestas(id_participante, id_pregunta, id_opcion, es_correcta, tiempo_respuesta, puntos_obtenidos) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlPuntaje = "UPDATE participantes SET puntaje = puntaje + ? WHERE id_participante = ?";
        try (Connection con = Conexion.getConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement psRespuesta = con.prepareStatement(sqlRespuesta);
                PreparedStatement psPuntaje = con.prepareStatement(sqlPuntaje)) {
                psRespuesta.setInt(1, respuesta.getIdParticipante());
                psRespuesta.setInt(2, respuesta.getIdPregunta());
                psRespuesta.setInt(3, respuesta.getIdOpcion());
                psRespuesta.setBoolean(4, respuesta.isEsCorrecta());
                psRespuesta.setInt(5, respuesta.getTiempoRepuesta());
                psRespuesta.setInt(6, respuesta.getPuntosObtenidos());
                if (psRespuesta.executeUpdate() !=1) {
                    throw new SQLException("No se pudo registrar la respuesta");
                }
                ps.Puntaje.setInt(1, respuesta.getPuntosObtenidos());
                ps.Puntaje.setInt(2, respuesta.getIdParticipante());
                if (psPuntaje.executeUpdate() != 1) {
                    throw new SQLException("No se pudo actualizar el puntaje");
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}