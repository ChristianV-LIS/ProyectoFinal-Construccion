package aplicacion;

import dominio.GestorTurnos;
import dominio.Turno;
import dominio.Ventanilla;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class ConsultaTurnos {

    public record FilaTurno(String id, LocalDateTime fechaHora) {}

    public record EstadoVentanilla(String id, boolean libre, String turnoId) {}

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
