package pe.backus.retornos.dao;

import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public class MovimientoDAOJdbc implements MovimientoDAO {
    private final DataSource ds;
    public MovimientoDAOJdbc(DataSource ds) { this.ds = ds; }

    @Override
    public void registrar(Connection c, int idExistencia, int idUsuario, Integer idDetRecepcion, Integer idDetDespacho,
                          String tipo, int variacion) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO movimiento (id_existencia, id_usuario_responsable, id_detalle_recepcion, id_detalle_despacho, "
              + "tipo_operacion, estado_inventario, variacion_saldo) VALUES (?, ?, ?, ?, ?, 'CONFIRMADO', ?)")) {
            ps.setInt(1, idExistencia); ps.setInt(2, idUsuario);
            if (idDetRecepcion == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, idDetRecepcion);
            if (idDetDespacho == null) ps.setNull(4, Types.INTEGER); else ps.setInt(4, idDetDespacho);
            ps.setString(5, tipo); ps.setInt(6, variacion);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Map<String, Object>> reporte(int idCentro, LocalDate desde, LocalDate hasta) {
        String sql = "SELECT m.fecha_movimiento, m.tipo_operacion, a.codigo_articulo, a.nombre_articulo, m.variacion_saldo, "
                   + "a.unidad_medida, u.nombre_completo AS responsable "
                   + "FROM movimiento m JOIN existencia e ON m.id_existencia = e.id_existencia "
                   + "JOIN articulo a ON e.id_articulo = a.id_articulo JOIN usuario u ON m.id_usuario_responsable = u.id_usuario "
                   + "WHERE e.id_centro = ? AND m.fecha_movimiento >= ? AND m.fecha_movimiento < ? ORDER BY m.fecha_movimiento DESC";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idCentro);
            ps.setTimestamp(2, Timestamp.valueOf(desde.atStartOfDay()));
            ps.setTimestamp(3, Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) { return ConexionUtil.filas(rs); }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al generar reporte", e);
        }
    }
}
