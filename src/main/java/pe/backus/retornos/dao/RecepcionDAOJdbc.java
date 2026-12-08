package pe.backus.retornos.dao;

import org.springframework.stereotype.Repository;
import pe.backus.retornos.model.Recepcion;

import javax.sql.DataSource;
import java.sql.*;
import java.util.List;
import java.util.Map;

@Repository
public class RecepcionDAOJdbc implements RecepcionDAO {
    private static final String SELECT = "SELECT r.numero_recepcion, r.numero_guia, r.placa_camion, r.fecha_recepcion, "
            + "c.nombre_centro, t.nombre_transportista, u.nombre_completo AS responsable, a.nombre_articulo, a.unidad_medida, "
            + "d.cantidad_declarada, d.cantidad_util, d.cantidad_danada, d.observacion "
            + "FROM recepcion r JOIN centro c ON r.id_centro = c.id_centro "
            + "JOIN transportista t ON r.id_transportista = t.id_transportista "
            + "JOIN usuario u ON r.id_usuario_responsable = u.id_usuario "
            + "JOIN detalle_recepcion d ON d.id_recepcion = r.id_recepcion "
            + "JOIN articulo a ON d.id_articulo = a.id_articulo ";
    private final DataSource ds;
    public RecepcionDAOJdbc(DataSource ds) { this.ds = ds; }

    @Override
    public boolean existeGuia(Connection c, String numeroGuia) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM recepcion WHERE numero_guia = ?")) {
            ps.setString(1, numeroGuia);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @Override
    public int insertar(Connection c, Recepcion r, String numeroRecepcion) throws SQLException {
        int idRecepcion;
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO recepcion (id_centro, id_transportista, id_usuario_responsable, numero_recepcion, numero_guia, placa_camion, estado) "
              + "VALUES (?, ?, ?, ?, ?, ?, 'Confirmado')", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getIdCentro()); ps.setInt(2, r.getIdTransportista()); ps.setInt(3, r.getIdUsuarioResponsable());
            ps.setString(4, numeroRecepcion); ps.setString(5, r.getNumeroGuia()); ps.setString(6, r.getPlacaCamion());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); idRecepcion = k.getInt(1); }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO detalle_recepcion (id_recepcion, id_articulo, cantidad_declarada, cantidad_util, cantidad_danada, observacion) "
              + "VALUES (?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idRecepcion); ps.setInt(2, r.getIdArticulo()); ps.setInt(3, r.getCantidadDeclarada());
            ps.setInt(4, r.getCantidadUtil()); ps.setInt(5, r.getCantidadDanada());
            ps.setString(6, r.getObservacion() == null || r.getObservacion().isBlank() ? "Sin observaciones" : r.getObservacion());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return k.getInt(1); }
        }
    }

    @Override
    public List<Map<String, Object>> listarRecientes(int idCentro, int limite) {
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE r.id_centro = ? ORDER BY r.fecha_recepcion DESC LIMIT ?")) {
            ps.setInt(1, idCentro); ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) { return ConexionUtil.filas(rs); }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al listar recepciones", e);
        }
    }

    @Override
    public Map<String, Object> buscarPorNumero(String numeroRecepcion) {
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(SELECT + "WHERE r.numero_recepcion = ?")) {
            ps.setString(1, numeroRecepcion);
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> f = ConexionUtil.filas(rs);
                return f.isEmpty() ? null : f.get(0);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar recepción", e);
        }
    }
}
