package pe.ulima.ulibre.be.exception;

/** Violacion de una regla de negocio (aforo, validacion, rango). Mapea a HTTP 422. */
public class ReglaNegocioException extends ULibreException {
    public ReglaNegocioException(String mensaje) { super(mensaje); }
}
