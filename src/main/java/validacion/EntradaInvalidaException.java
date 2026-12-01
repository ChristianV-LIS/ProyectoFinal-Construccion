package validacion;

public class EntradaInvalidaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EntradaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
