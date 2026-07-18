package pe.ulima.ulibre.be.exception;

/** Excepcion base del dominio ULibre. */
public class ULibreException extends RuntimeException {
    public ULibreException(String mensaje) { super(mensaje); }
    public ULibreException(String mensaje, Throwable causa) { super(mensaje, causa); }
}
