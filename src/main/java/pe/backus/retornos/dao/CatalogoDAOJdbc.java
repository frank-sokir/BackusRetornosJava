package pe.backus.retornos.dao;

import org.springframework.stereotype.Repository;
import pe.backus.retornos.model.Catalogo;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CatalogoDAOJdbc implements CatalogoDAO {
    private final DataSource ds;
    public CatalogoDAOJdbc(DataSource ds) { this.ds = ds; }

    private List<Catalogo> listar(String sql) {
        List<Catalogo> lista = new ArrayList<>();
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new Catalogo(rs.getInt(1), rs.getString(2), rs.getString(3)));
        } catch (SQLException e) {
            throw new IllegalStateException("Error al listar catálogo", e);
        }
        return lista;
    }

    @Override public List<Catalogo> listarCentros() {
        return listar("SELECT id_centro, codigo_centro, nombre_centro FROM centro WHERE activo = TRUE ORDER BY nombre_centro");
    }
    @Override public List<Catalogo> listarTransportistas() {
        return listar("SELECT id_transportista, codigo_transportista, nombre_transportista FROM transportista WHERE activo = TRUE ORDER BY nombre_transportista");
    }
    @Override public List<Catalogo> listarArticulos() {
        return listar("SELECT id_articulo, codigo_articulo, nombre_articulo FROM articulo WHERE activo = TRUE ORDER BY codigo_articulo");
    }
}
