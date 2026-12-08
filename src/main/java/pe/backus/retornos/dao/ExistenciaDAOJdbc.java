package pe.backus.retornos.dao;

import org.springframework.stereotype.Repository;
import pe.backus.retornos.model.Existencia;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ExistenciaDAOJdbc implements ExistenciaDAO {
    private static final String SELECT = "SELECT e.*, a.codigo_articulo, a.nombre_articulo, a.unidad_medida, c.nombre_centro "
            + "FROM existencia e JOIN articulo a ON e.id_articulo = a.id_articulo JOIN centro c ON e.id_centro = c.id_centro ";
    private final DataSource ds;
    public ExistenciaDAOJdbc(DataSource ds) { this.ds = ds; }

    private Existencia mapear(ResultSet rs) throws SQLException {
        Existencia e = new Existencia();
        e.setIdExistencia(rs.getInt("id_existencia"));
        e.setIdCentro(rs.getInt("id_centro"));
        e.setIdArticulo(rs.getInt("id_articulo"));
        e.setCodigoArticulo(rs.getString("codigo_articulo"));
        e.setNombreArticulo(rs.getString("nombre_articulo"));
        e.setUnidadMedida(rs.getString("unidad_medida"));
        e.setNombreCentro(rs.getString("nombre_centro"));
        e.setSaldoDisponible(rs.getInt("saldo_disponible"));
        e.setSaldoMerma(rs.getInt("saldo_merma"));
        e.setUmbralCritico(rs.getInt("umbral_critico"));
        e.setUmbralPreventivo(rs.getInt("umbral_preventivo"));
        return e;
    }

    @Override
    public List<Existencia> listarPorCentro(int idCentro) {
        List<Existencia> lista = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE e.id_centro = ? ORDER BY a.codigo_articulo")) {
            ps.setInt(1, idCentro);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) lista.add(mapear(rs)); }
        } catch (SQLException ex) {
            throw new IllegalStateException("Error al listar existencias", ex);
        }
        return lista;
    }

    @Override
    public Optional<Existencia> bloquearPorCentroArticulo(Connection c, int idCentro, int idArticulo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "WHERE e.id_centro = ? AND e.id_articulo = ? FOR UPDATE")) {
            ps.setInt(1, idCentro);
            ps.setInt(2, idArticulo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(mapear(rs)) : Optional.empty(); }
        }
    }

    @Override
    public void actualizarSaldos(Connection c, int idExistencia, int disponible, int merma) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE existencia SET saldo_disponible = ?, saldo_merma = ? WHERE id_existencia = ?")) {
            ps.setInt(1, disponible); ps.setInt(2, merma); ps.setInt(3, idExistencia);
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizarUmbrales(Connection c, int idExistencia, int critico, int preventivo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE existencia SET umbral_critico = ?, umbral_preventivo = ? WHERE id_existencia = ?")) {
            ps.setInt(1, critico); ps.setInt(2, preventivo); ps.setInt(3, idExistencia);
            ps.executeUpdate();
        }
    }
}
