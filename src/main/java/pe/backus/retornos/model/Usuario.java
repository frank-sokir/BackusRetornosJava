package pe.backus.retornos.model;

/** Entidad Usuario con rol (Administrador, Recepcionista, Operario, Supervisor). */
public class Usuario {
    private int idUsuario;
    private int idCentro;
    private String login;
    private String nombreCompleto;
    private String rol;
    private boolean activo;

    public boolean tieneRol(String... roles) {
        for (String r : roles) if (r.equalsIgnoreCase(rol)) return true;
        return false;
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int v) { idUsuario = v; }
    public int getIdCentro() { return idCentro; }
    public void setIdCentro(int v) { idCentro = v; }
    public String getLogin() { return login; }
    public void setLogin(String v) { login = v; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String v) { nombreCompleto = v; }
    public String getRol() { return rol; }
    public void setRol(String v) { rol = v; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean v) { activo = v; }
}
