package dominio;

/** Se pidió asignar un turno pero la fila está vacía. */
public class SinTurnosEnEsperaException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public SinTurnosEnEsperaException() {
        super("No hay turnos en espera para asignar.");
    }
}
