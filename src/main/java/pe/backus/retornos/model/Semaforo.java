package pe.backus.retornos.model;

/** Estados del semáforo de stock. Cada estado lleva texto e ícono para no depender solo del color (accesibilidad). */
public enum Semaforo {
    ROJO("Crítico", "▲"), AMARILLO("Preventivo", "●"), VERDE("Normal", "✔");

    private final String descripcion;
    private final String icono;

    Semaforo(String descripcion, String icono) { this.descripcion = descripcion; this.icono = icono; }
    public String getDescripcion() { return descripcion; }
    public String getIcono() { return icono; }
}
