package pe.backus.retornos.model;

/** Entidad Existencia: saldo disponible, merma y umbrales por centro y artículo. */
public class Existencia {
    private int idExistencia;
    private int idCentro;
    private int idArticulo;
    private String codigoArticulo;
    private String nombreArticulo;
    private String unidadMedida;
    private String nombreCentro;
    private int saldoDisponible;
    private int saldoMerma;
    private int umbralCritico;
    private int umbralPreventivo;

    /** Regla de negocio: ROJO bajo el crítico, AMARILLO bajo el preventivo, VERDE en otro caso. */
    public Semaforo evaluarSemaforo() {
        if (saldoDisponible < umbralCritico) return Semaforo.ROJO;
        if (saldoDisponible < umbralPreventivo) return Semaforo.AMARILLO;
        return Semaforo.VERDE;
    }

    /** Regla de negocio: 0 <= crítico < preventivo (CU08). */
    public static boolean umbralesValidos(int critico, int preventivo) {
        return critico >= 0 && critico < preventivo;
    }

    public Semaforo getSemaforo() { return evaluarSemaforo(); }
    public int getIdExistencia() { return idExistencia; }
    public void setIdExistencia(int v) { idExistencia = v; }
    public int getIdCentro() { return idCentro; }
    public void setIdCentro(int v) { idCentro = v; }
    public int getIdArticulo() { return idArticulo; }
    public void setIdArticulo(int v) { idArticulo = v; }
    public String getCodigoArticulo() { return codigoArticulo; }
    public void setCodigoArticulo(String v) { codigoArticulo = v; }
    public String getNombreArticulo() { return nombreArticulo; }
    public void setNombreArticulo(String v) { nombreArticulo = v; }
    public String getUnidadMedida() { return unidadMedida; }
    public void setUnidadMedida(String v) { unidadMedida = v; }
    public String getNombreCentro() { return nombreCentro; }
    public void setNombreCentro(String v) { nombreCentro = v; }
    public int getSaldoDisponible() { return saldoDisponible; }
    public void setSaldoDisponible(int v) { saldoDisponible = v; }
    public int getSaldoMerma() { return saldoMerma; }
    public void setSaldoMerma(int v) { saldoMerma = v; }
    public int getUmbralCritico() { return umbralCritico; }
    public void setUmbralCritico(int v) { umbralCritico = v; }
    public int getUmbralPreventivo() { return umbralPreventivo; }
    public void setUmbralPreventivo(int v) { umbralPreventivo = v; }
}
