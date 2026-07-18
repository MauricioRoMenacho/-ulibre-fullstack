package pe.ulima.ulibre.be.exception;

/** Recurso inexistente. Mapea a HTTP 404. */
public class ResourceNotFoundException extends ULibreException {
    public ResourceNotFoundException(String mensaje) { super(mensaje); }
}
