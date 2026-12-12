package servidor.dao;

import servidor.conexion.Conexion;
import servidor.modelos.Partida;
import java.sql.*;

public class PartidaDAO {

    public int insertar(Partida partida) throws SQLException {

        String sql = "INSERT INTO partidas(id_trivia, id_anfitrion, codigo, estado) VALUES (?, ?, ?, ?) RETURNING id_partida";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, partida.getIdTrivia());
            ps.setInt(2, partida.getIdAnfitrion());
            ps.setString(3, partida.getCodigo());
            ps.setString(4, partida.getEstado());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("id_partida");
                }
            }
        }

        return -1;
    }

    public Partida buscarPorCodigo(String codigo) throws SQLException {

        String sql = "SELECT * FROM partidas WHERE codigo = ?";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Timestamp inicio = rs.getTimestamp("fecha_inicio");
                    Timestamp fin = rs.getTimestamp("fecha_fin");

                    return new Partida(
                            rs.getInt("id_partida"),
                            rs.getInt("id_trivia"),
                            rs.getInt("id_anfitrion"),
                            rs.getString("codigo"),
                            rs.getString("estado"),
                            rs.getTimestamp("fecha_creacion").toLocalDateTime(),
                            inicio == null ? null : inicio.toLocalDateTime(),
                            fin == null ? null : fin.toLocalDateTime()
                    );
                }
            }
        }

        return null;
    }

    public boolean iniciarPartida(int idPartida) throws SQLException {

        String sql = "UPDATE partidas SET estado = 'EN_CURSO', fecha_inicio = CURRENT_TIMESTAMP WHERE id_partida = ? AND estado = 'ESPERA'";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPartida);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean finalizarPartida(int idPartida) throws SQLException {

        String sql = "UPDATE partidas SET estado = 'FINALIZADA', fecha_fin = CURRENT_TIMESTAMP WHERE id_partida = ? AND estado = 'EN_CURSO'";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPartida);

            return ps.executeUpdate() > 0;
        }
    }

    // Cancela una partida que aún no empezó (el esquema solo permite ESPERA/EN_CURSO/FINALIZADA)
    public void cancelar(int idPartida) throws SQLException {
        String sql = "UPDATE partidas SET estado = 'FINALIZADA', fecha_fin = CURRENT_TIMESTAMP WHERE id_partida = ? AND estado = 'ESPERA'";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPartida);
            ps.executeUpdate();
        }
    }
}