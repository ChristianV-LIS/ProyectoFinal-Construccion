package dominio;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Solicitud individual de atención.
 */
public final class Turno {

    private final String id;
    private final long secuencia;
    private final LocalDateTime fechaHoraRegistro;
    private EstadoTurno estado;
    private String ventanillaAsignada;

    /**
     * Crea un turno nuevo En espera y sin ventanilla.
     *
     * @param id                identificador legible, por ejemplo {@code "T001"}
     * @param secuencia         número de orden de llegada, único y mayor que cero
     * @param fechaHoraRegistro momento del registro
     */
    public Turno(String id, long secuencia, LocalDateTime fechaHoraRegistro) {
        this(id, secuencia, fechaHoraRegistro, EstadoTurno.EN_ESPERA, null);
    }

    /**
     * Reconstruye un turno con cualquier estado; se usa al restaurar datos persistidos.
     *
     * Solo valida que los datos sean utilizables. La coherencia entre turnos
     * (ids repetidos, ventanillas con dos turnos, etc.) la verifica quien carga
     * los datos.
     *
     * @param id                identificador no vacío
     * @param secuencia         mayor que cero
     * @param fechaHoraRegistro no nula
     * @param estado            no nulo
     * @param ventanillaAsignada ventanilla o {@code null} si no está asignado
     * @throws IllegalArgumentException si algún dato obligatorio falta o es inválido
     */
    public Turno(String id, long secuencia, LocalDateTime fechaHoraRegistro,
                 EstadoTurno estado, String ventanillaAsignada) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El id del turno es obligatorio.");
        }
        if (secuencia <= 0) {
            throw new IllegalArgumentException("La secuencia debe ser mayor que cero: " + secuencia);
        }
        this.id = id;
        this.secuencia = secuencia;
        this.fechaHoraRegistro = Objects.requireNonNull(fechaHoraRegistro, "fechaHoraRegistro");
        this.estado = Objects.requireNonNull(estado, "estado");
        this.ventanillaAsignada = ventanillaAsignada;
    }

    public String getId() {
        return id;
    }

    public long getSecuencia() {
        return secuencia;
    }

    public LocalDateTime getFechaHoraRegistro() {
        return fechaHoraRegistro;
    }

    public EstadoTurno getEstado() {
        return estado;
    }

    /** @return id de la ventanilla asignada, o {@code null} si aún no se asigna */
    public String getVentanillaAsignada() {
        return ventanillaAsignada;
    }

    public boolean estaEnEspera() {
        return estado == EstadoTurno.EN_ESPERA;
    }

    public boolean estaEnAtencion() {
        return estado == EstadoTurno.EN_ATENCION;
    }

    /**
     * Pasa el turno de En espera a En atención en la ventanilla indicada.
     *
     * @param ventanillaId ventanilla que lo atenderá
     * @throws IllegalStateException    si el turno no está En espera
     * @throws IllegalArgumentException si la ventanilla es nula o vacía
     */
    public void iniciarAtencion(String ventanillaId) {
        if (!estaEnEspera()) {
            throw new IllegalStateException("Solo un turno En espera puede iniciar atención; "
                    + id + " está en estado '" + estado.getEtiqueta() + "'.");
        }
        if (ventanillaId == null || ventanillaId.isBlank()) {
            throw new IllegalArgumentException("La ventanilla es obligatoria para iniciar la atención.");
        }
        this.estado = EstadoTurno.EN_ATENCION;
        this.ventanillaAsignada = ventanillaId;
    }

    /**
     * Pasa el turno de En atención a Atendido. Conserva la
     * ventanilla que lo atendió para efectos del historial.
     *
     * @throws IllegalStateException si el turno no está En atención
     */
    public void finalizar() {
        if (!estaEnAtencion()) {
            throw new IllegalStateException("Solo un turno En atención puede finalizarse; "
                    + id + " está en estado '" + estado.getEtiqueta() + "'.");
        }
        this.estado = EstadoTurno.ATENDIDO;
    }

    /**
     * Pasa el turno de En espera a Cancelado.
     *
     * @throws TurnoNoCancelableException si el turno no está En espera
     */
    public void cancelar() {
        if (!estaEnEspera()) {
            throw new TurnoNoCancelableException(id, estado);
        }
        this.estado = EstadoTurno.CANCELADO;
    }

    /**
     * Crea una copia independiente. El gestor entrega copias para que nadie
     * pueda saltarse sus validaciones modificando un turno interno.
     *
     * @return turno nuevo con los mismos valores
     */
    public Turno copiar() {
        return new Turno(id, secuencia, fechaHoraRegistro, estado, ventanillaAsignada);
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Turno)) {
            return false;
        }
        Turno t = (Turno) otro;
        return secuencia == t.secuencia
                && id.equals(t.id)
                && fechaHoraRegistro.equals(t.fechaHoraRegistro)
                && estado == t.estado
                && Objects.equals(ventanillaAsignada, t.ventanillaAsignada);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, secuencia, fechaHoraRegistro, estado, ventanillaAsignada);
    }

    @Override
    public String toString() {
        return "Turno[id=" + id + ", secuencia=" + secuencia + ", estado=" + estado.getEtiqueta()
                + ", ventanilla=" + (ventanillaAsignada == null ? "-" : ventanillaAsignada) + "]";
    }
}
