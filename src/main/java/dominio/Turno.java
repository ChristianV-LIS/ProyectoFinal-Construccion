package dominio;

import java.time.LocalDateTime;
import java.util.Objects;

public final class Turno {

    private final String id;
    private final long secuencia;
    private final LocalDateTime fechaHoraRegistro;
    private EstadoTurno estado;
    private String ventanillaAsignada;

    public Turno(String id, long secuencia, LocalDateTime fechaHoraRegistro) {
        this(id, secuencia, fechaHoraRegistro, EstadoTurno.EN_ESPERA, null);
    }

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

    public String getVentanillaAsignada() {
        return ventanillaAsignada;
    }

    public boolean estaEnEspera() {
        return estado == EstadoTurno.EN_ESPERA;
    }

    public boolean estaEnAtencion() {
        return estado == EstadoTurno.EN_ATENCION;
    }

    void iniciarAtencion(String ventanillaId) {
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

    void finalizar() {
        if (!estaEnAtencion()) {
            throw new IllegalStateException("Solo un turno En atención puede finalizarse; "
                    + id + " está en estado '" + estado.getEtiqueta() + "'.");
        }
        this.estado = EstadoTurno.ATENDIDO;
    }

    void cancelar() {
        if (!estaEnEspera()) {
            throw new TurnoNoCancelableException(id, estado);
        }
        this.estado = EstadoTurno.CANCELADO;
    }

    // el gestor regresa copias para que nadie cambie un turno por fuera sin pasar por sus validaciones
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
