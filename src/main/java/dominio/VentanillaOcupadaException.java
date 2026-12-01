package dominio;

public class VentanillaOcupadaException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public VentanillaOcupadaException(String ventanillaId, String turnoActualId) {
        super("La ventanilla " + ventanillaId + " está ocupada atendiendo el turno "
                + turnoActualId + ".");
    }
}
