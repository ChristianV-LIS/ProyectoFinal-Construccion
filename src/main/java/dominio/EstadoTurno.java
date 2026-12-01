package dominio;

public enum EstadoTurno {

    EN_ESPERA("En espera"),

    EN_ATENCION("En atención"),

    ATENDIDO("Atendido"),

    CANCELADO("Cancelado");

    private final String etiqueta;

    EstadoTurno(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esTerminal() {
        return this == ATENDIDO || this == CANCELADO;
    }
}
