package servidor.dao;

import servidor.conexion.Conexion;
import servidor.modelos.Respuesta;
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
                psRespuesta.setInt(5, respuesta.getTiempoRespuesta());
                psRespuesta.setInt(6, respuesta.getPuntosObtenidos());
                if (psRespuesta.executeUpdate() !=1) {
                    throw new SQLException("No se pudo registrar la respuesta");
                }
                psPuntaje.setInt(1, respuesta.getPuntosObtenidos());
                psPuntaje.setInt(2, respuesta.getIdParticipante());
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