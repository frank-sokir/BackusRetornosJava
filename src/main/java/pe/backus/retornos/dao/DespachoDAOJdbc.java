package pe.backus.retornos.dao;

import org.springframework.stereotype.Repository;
import pe.backus.retornos.model.Despacho;

import java.sql.*;

@Repository
public class DespachoDAOJdbc implements DespachoDAO {
    @Override
    public int insertar(Connection c, Despacho d, String referenciaUnica) throws SQLException {
        int idDespacho;
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO despacho (id_centro, id_usuario_responsable, referencia_unica, destino, estado) VALUES (?, ?, ?, ?, 'Confirmado')",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getIdCentro()); ps.setInt(2, d.getIdUsuarioResponsable());
            ps.setString(3, referenciaUnica); ps.setString(4, d.getDestino());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); idDespacho = k.getInt(1); }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO detalle_despacho (id_despacho, id_articulo, cantidad_salida, observacion) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idDespacho); ps.setInt(2, d.getIdArticulo()); ps.setInt(3, d.getCantidadSalida());
            ps.setString(4, d.getObservacion() == null || d.getObservacion().isBlank() ? "Despacho a planta" : d.getObservacion());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { k.next(); return k.getInt(1); }
        }
    }
}
