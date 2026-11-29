package dominio;

/** Se intentó finalizar una atención en una ventanilla que no tiene turno. */
public class VentanillaLibreException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    /**
     * @param ventanillaId ventanilla libre sobre la que se pidió finalizar
     */
    public VentanillaLibreException(String ventanillaId) {
        super("La ventanilla " + ventanillaId + " está libre: no hay ninguna atención por finalizar.");
    }
}
