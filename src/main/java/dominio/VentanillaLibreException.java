package dominio;

public class VentanillaLibreException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public VentanillaLibreException(String ventanillaId) {
        super("La ventanilla " + ventanillaId + " está libre: no hay ninguna atención por finalizar.");
    }
}
