package dominio;

/** Se intentó asignar un turno a una ventanilla que ya atiende otro. */
public class VentanillaOcupadaException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    /**
     * @param ventanillaId  ventanilla ocupada
     * @param turnoActualId turno que la ventanilla está atendiendo
     */
    public VentanillaOcupadaException(String ventanillaId, String turnoActualId) {
        super("La ventanilla " + ventanillaId + " está ocupada atendiendo el turno "
                + turnoActualId + ".");
    }
}
