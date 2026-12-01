package dominio;

public class TurnoNoEncontradoException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public TurnoNoEncontradoException(String turnoId) {
        super("No existe ningún turno con el identificador '" + turnoId + "'.");
    }
}
