package pe.backus.retornos.dao;

import org.springframework.stereotype.Repository;
import pe.backus.retornos.model.Usuario;

import javax.sql.DataSource;
import java.sql.*;
import java.util.Optional;

@Repository
public class UsuarioDAOJdbc implements UsuarioDAO {
    private final DataSource ds;
    public UsuarioDAOJdbc(DataSource ds) { this.ds = ds; }

    @Override
    public Optional<Usuario> buscarActivoPorCredenciales(String login, String passwordHash) {
        String sql = "SELECT id_usuario, id_centro, login, nombre_completo, rol, activo FROM usuario "
                   + "WHERE login = ? AND password_hash = ? AND activo = TRUE";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("id_usuario"));
                u.setIdCentro(rs.getInt("id_centro"));
                u.setLogin(rs.getString("login"));
                u.setNombreCompleto(rs.getString("nombre_completo"));
                u.setRol(rs.getString("rol"));
                u.setActivo(rs.getBoolean("activo"));
                return Optional.of(u);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al consultar usuario", e);
        }
    }
}
