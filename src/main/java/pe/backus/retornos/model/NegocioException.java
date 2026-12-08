package pe.backus.retornos.model;

/** Error de regla de negocio que se muestra al usuario con un mensaje claro. */
public class NegocioException extends RuntimeException {
    public NegocioException(String mensaje) { super(mensaje); }
}
