package pe.backus.retornos.dao;

import pe.backus.retornos.model.Usuario;
import java.util.Optional;

/** DAO de Usuario (CU01). */
public interface UsuarioDAO {
    Optional<Usuario> buscarActivoPorCredenciales(String login, String passwordHash);
}
