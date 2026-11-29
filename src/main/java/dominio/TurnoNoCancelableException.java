package dominio;

/** Se intentó cancelar un turno que no está En espera. */
public class TurnoNoCancelableException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    /**
     * @param turnoId identificador del turno que no puede cancelarse
     * @param estado  estado actual del turno, para explicar la causa
     */
    public TurnoNoCancelableException(String turnoId, EstadoTurno estado) {
        super("El turno " + turnoId + " no se puede cancelar porque está en estado '"
                + estado.getEtiqueta() + "'. Solo se cancelan turnos En espera.");
    }
}
