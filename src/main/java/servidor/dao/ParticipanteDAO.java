package servidor.dao;

import servidor.conexion.Conexion;
import servidor.modelos.Participante;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ParticipanteDAO {
    public int insertar(Participante participante) throws SQLException {
        String sql = "INSERT INTO participantes(id_partida, id_usuario, puntaje) VALUES (?, ?, ?) RETURNING id_participante";
        try (Connection con = Conexion.getConexion();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, participante.getIdPartida());
            ps.setInt(2, participante.getIdUsuario());
            ps.setInt(3, 0);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_participante");
                }
            }
        }
        return -1;
    }
    public List<Participante> listarPorPartida(int idPartida) throws SQLException {
        List<Participante> lista = new ArrayList<>();
        String sql = "SELECT * FROM participantes WHERE id_partida = ? ORDER BY puntaje DESC, id_participante";
        try (Connection con = Conexion.getConexion();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPartida);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Participante participante = new Participante(
                            rs.getInt("id_participante"),
                            rs.getInt("id_partida"),
                            rs.getInt("id_usuario"),
                            rs.getInt("puntaje"),
                            rs.getTimestamp("fecha_union").toLocalDateTime()
                    );
                    lista.add(participante);
                }
            }
        }
        return lista;
    }
}
