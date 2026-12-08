package pe.backus.retornos.service;

import org.springframework.stereotype.Service;
import pe.backus.retornos.dao.UsuarioDAO;
import pe.backus.retornos.model.Usuario;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

/** Capa de Aplicación - CU01 Autenticar usuario: compara el hash SHA-256, nunca la clave en texto plano. */
@Service
public class AutenticacionService {
    private final UsuarioDAO usuarioDAO;
    public AutenticacionService(UsuarioDAO usuarioDAO) { this.usuarioDAO = usuarioDAO; }

    public Optional<Usuario> autenticar(String login, String password) {
        if (login == null || password == null || login.isBlank()) return Optional.empty();
        return usuarioDAO.buscarActivoPorCredenciales(login.trim(), sha256(password));
    }

    static String sha256(String texto) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
