package dominio;

public class TurnoNoCancelableException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public TurnoNoCancelableException(String turnoId, EstadoTurno estado) {
        super("El turno " + turnoId + " no se puede cancelar porque está en estado '"
                + estado.getEtiqueta() + "'. Solo se cancelan turnos En espera.");
    }
}
