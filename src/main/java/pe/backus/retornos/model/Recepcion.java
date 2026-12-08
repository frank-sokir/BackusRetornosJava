package pe.backus.retornos.model;

/** Entidad Recepcion con su detalle (un artículo por guía en el prototipo). */
public class Recepcion {
    private int idCentro;
    private int idTransportista;
    private int idUsuarioResponsable;
    private String numeroGuia;
    private String placaCamion;
    private int idArticulo;
    private int cantidadDeclarada;
    private int cantidadUtil;
    private int cantidadDanada;
    private String observacion;

    /** Regla RF05: útil + dañada debe cuadrar con lo declarado o llevar observación. */
    public String validar() {
        if (numeroGuia == null || numeroGuia.isBlank()) return "Ingrese el número de guía.";
        if (placaCamion == null || placaCamion.isBlank()) return "Ingrese la placa del camión.";
        if (cantidadDeclarada < 0 || cantidadUtil < 0 || cantidadDanada < 0) return "Las cantidades no pueden ser negativas.";
        boolean hayDiferencia = cantidadUtil + cantidadDanada != cantidadDeclarada;
        if (hayDiferencia && (observacion == null || observacion.isBlank()))
            return "Hay diferencia entre lo declarado y lo contado: registre una observación.";
        return null;
    }

    public int getIdCentro() { return idCentro; }
    public void setIdCentro(int v) { idCentro = v; }
    public int getIdTransportista() { return idTransportista; }
    public void setIdTransportista(int v) { idTransportista = v; }
    public int getIdUsuarioResponsable() { return idUsuarioResponsable; }
    public void setIdUsuarioResponsable(int v) { idUsuarioResponsable = v; }
    public String getNumeroGuia() { return numeroGuia; }
    public void setNumeroGuia(String v) { numeroGuia = v == null ? null : v.trim().toUpperCase(); }
    public String getPlacaCamion() { return placaCamion; }
    public void setPlacaCamion(String v) { placaCamion = v == null ? null : v.trim().toUpperCase(); }
    public int getIdArticulo() { return idArticulo; }
    public void setIdArticulo(int v) { idArticulo = v; }
    public int getCantidadDeclarada() { return cantidadDeclarada; }
    public void setCantidadDeclarada(int v) { cantidadDeclarada = v; }
    public int getCantidadUtil() { return cantidadUtil; }
    public void setCantidadUtil(int v) { cantidadUtil = v; }
    public int getCantidadDanada() { return cantidadDanada; }
    public void setCantidadDanada(int v) { cantidadDanada = v; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String v) { observacion = v; }
}
