package pe.ulima.ulibre.be.exception;

/** Violacion de integridad (duplicados, claves foraneas). Mapea a HTTP 409. */
public class DataIntegrityViolationException extends ULibreException {
    public DataIntegrityViolationException(String mensaje) { super(mensaje); }
    public DataIntegrityViolationException(String mensaje, Throwable causa) { super(mensaje, causa); }
}
