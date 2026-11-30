package aplicacion;

import dominio.GestorTurnos;
import dominio.Turno;
import dominio.Ventanilla;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Capa de consulta de solo lectura para alimentar la pantalla principal
 * sin exponer directamente las entidades del dominio.
 */
public class ConsultaTurnos {

    /** Registro ligero de un turno en espera para la tabla de fila. */
    public record FilaTurno(String id, LocalDateTime fechaHora) {}

    /** Registro ligero del estado actual de una ventanilla. */
    public record EstadoVentanilla(String id, boolean libre, String turnoId) {}

    /** Registro ligero para la tabla de historial general de turnos. */
    public record RegistroHistorial(String id, LocalDateTime fechaHora, String estado, String ventanilla) {}

    private final GestorTurnos gestor;

    public ConsultaTurnos(GestorTurnos gestor) {
        this.gestor = Objects.requireNonNull(gestor, "gestor");
    }

    public List<FilaTurno> verFila() {
        return gestor.consultarFila().stream()
                .map(t -> new FilaTurno(t.getId(), t.getFechaHoraRegistro()))
                .toList();
    }

    public List<EstadoVentanilla> verVentanillas() {
        return gestor.consultarVentanillas().stream()
                .map(this::mapearVentanilla)
                .toList();
    }

    public List<RegistroHistorial> verHistorial() {
        return gestor.consultarHistorial().stream()
                .map(t -> new RegistroHistorial(
                        t.getId(),
                        t.getFechaHoraRegistro(),
                        t.getEstado().getEtiqueta(),
                        t.getVentanillaAsignada() == null ? "-" : t.getVentanillaAsignada()
                ))
                .toList();
    }

    private EstadoVentanilla mapearVentanilla(Ventanilla v) {
        String turnoActualId = v.turnoActual()
                .map(Turno::getId)
                .orElse("-");
        return new EstadoVentanilla(v.id(), v.estaLibre(), turnoActualId);
    }
}