package dominio;

/** No existe un turno con el identificador indicado. */
public class TurnoNoEncontradoException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    /**
     * @param turnoId identificador buscado (puede ser {@code null})
     */
    public TurnoNoEncontradoException(String turnoId) {
        super("No existe ningún turno con el identificador '" + turnoId + "'.");
    }
}
