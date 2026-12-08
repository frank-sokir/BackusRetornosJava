package pe.backus.retornos.model;

/** Entidad Despacho de envases disponibles hacia planta. */
public class Despacho {
    private int idCentro;
    private int idUsuarioResponsable;
    private String destino;
    private int idArticulo;
    private int cantidadSalida;
    private String observacion;

    public String validar() {
        if (destino == null || destino.isBlank()) return "Indique el destino (planta).";
        if (cantidadSalida <= 0) return "La cantidad a despachar debe ser mayor que cero.";
        return null;
    }

    public int getIdCentro() { return idCentro; }
    public void setIdCentro(int v) { idCentro = v; }
    public int getIdUsuarioResponsable() { return idUsuarioResponsable; }
    public void setIdUsuarioResponsable(int v) { idUsuarioResponsable = v; }
    public String getDestino() { return destino; }
    public void setDestino(String v) { destino = v; }
    public int getIdArticulo() { return idArticulo; }
    public void setIdArticulo(int v) { idArticulo = v; }
    public int getCantidadSalida() { return cantidadSalida; }
    public void setCantidadSalida(int v) { cantidadSalida = v; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String v) { observacion = v; }
}
