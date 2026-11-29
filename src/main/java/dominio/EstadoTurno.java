package dominio;

/**
 * Estados por los que puede pasar un {@link Turno} durante su ciclo de vida.
 * {@link #ATENDIDO} y {@link #CANCELADO} son estados terminales: un turno que
 * llega a ellos no puede reabrirse ni cambiar de estado.
 */
public enum EstadoTurno {

    /** Turno registrado que aún no ha sido asignado a una ventanilla. */
    EN_ESPERA("En espera"),

    /** Turno asignado a una ventanilla cuya atención no ha concluido. */
    EN_ATENCION("En atención"),

    /** Turno cuya atención concluyó. Estado terminal. */
    ATENDIDO("Atendido"),

    /** Turno cerrado sin atención, solo posible desde EN_ESPERA. Estado terminal. */
    CANCELADO("Cancelado");

    private final String etiqueta;

    EstadoTurno(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * @return etiqueta legible del estado
     */
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Indica si el estado es terminal, es decir, si el turno ya no puede cambiar.
     *
     * @return {@code true} para ATENDIDO y CANCELADO; {@code false} en otro caso
     */
    public boolean esTerminal() {
        return this == ATENDIDO || this == CANCELADO;
    }
}
