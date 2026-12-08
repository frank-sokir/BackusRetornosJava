package pe.backus.retornos.dao;

import org.springframework.stereotype.Repository;
import pe.backus.retornos.model.Semaforo;

import javax.sql.DataSource;
import java.sql.*;
import java.util.List;
import java.util.Map;

@Repository
public class AlertaDAOJdbc implements AlertaDAO {
    private final DataSource ds;
    public AlertaDAOJdbc(DataSource ds) { this.ds = ds; }

    @Override
    public void sincronizar(Connection c, int idExistencia, Semaforo nivel) throws SQLException {
        if (nivel == Semaforo.VERDE) {
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE alerta SET estado = 'Cerrada', fecha_cierre = CURRENT_TIMESTAMP WHERE id_existencia = ? AND estado = 'Abierta'")) {
                ps.setInt(1, idExistencia); ps.executeUpdate();
            }
            return;
        }
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE alerta SET nivel_alerta = ? WHERE id_existencia = ? AND estado = 'Abierta'")) {
            ps.setString(1, nivel.name()); ps.setInt(2, idExistencia);
            if (ps.executeUpdate() > 0) return;
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO alerta (id_existencia, nivel_alerta, estado) VALUES (?, ?, 'Abierta')")) {
            ps.setInt(1, idExistencia); ps.setString(2, nivel.name()); ps.executeUpdate();
        }
    }

    @Override
    public List<Map<String, Object>> listarAbiertas(int idCentro) {
        String sql = "SELECT al.nivel_alerta, al.fecha_apertura, a.nombre_articulo, e.saldo_disponible, e.umbral_critico, "
                   + "e.umbral_preventivo, a.unidad_medida FROM alerta al JOIN existencia e ON al.id_existencia = e.id_existencia "
                   + "JOIN articulo a ON e.id_articulo = a.id_articulo WHERE al.estado = 'Abierta' AND e.id_centro = ? "
                   + "ORDER BY FIELD(al.nivel_alerta, 'ROJO', 'AMARILLO'), al.fecha_apertura DESC";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idCentro);
            try (ResultSet rs = ps.executeQuery()) { return ConexionUtil.filas(rs); }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al listar alertas", e);
        }
    }
}
