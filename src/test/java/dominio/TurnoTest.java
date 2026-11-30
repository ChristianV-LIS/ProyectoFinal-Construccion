package dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas de {@link Turno}: transiciones de estado y rechazos. */
class TurnoTest {

    private static final LocalDateTime FECHA = LocalDateTime.of(2026, 11, 29, 9, 0);

    private Turno turno;

    @BeforeEach
    void crearTurno() {
        turno = new Turno("T001", 1, FECHA);
    }

    private Turno turnoEnAtencion() {
        turno.iniciarAtencion("V01");
        return turno;
    }

    @Test
    @DisplayName("Un turno nuevo nace En espera y sin ventanilla")
    void turnoNuevoEstaEnEspera() {
        assertEquals("T001", turno.getId());
        assertEquals(1, turno.getSecuencia());
        assertEquals(FECHA, turno.getFechaHoraRegistro());
        assertEquals(EstadoTurno.EN_ESPERA, turno.getEstado());
        assertTrue(turno.estaEnEspera());
        assertNull(turno.getVentanillaAsignada());
    }

    @Test
    @DisplayName("Los datos obligatorios se validan al construir")
    void constructorRechazaDatosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> new Turno(null, 1, FECHA));
        assertThrows(IllegalArgumentException.class, () -> new Turno("  ", 1, FECHA));
        assertThrows(IllegalArgumentException.class, () -> new Turno("T001", 0, FECHA));
        assertThrows(NullPointerException.class, () -> new Turno("T001", 1, null));
    }

    @Test
    @DisplayName("iniciarAtencion pasa a En atención y guarda la ventanilla")
    void iniciarAtencionAsignaVentanilla() {
        turno.iniciarAtencion("V02");

        assertEquals(EstadoTurno.EN_ATENCION, turno.getEstado());
        assertEquals("V02", turno.getVentanillaAsignada());
        assertFalse(turno.estaEnEspera());
    }

    @Test
    @DisplayName("No se puede iniciar la atención de un turno que no está En espera")
    void iniciarAtencionDesdeOtroEstadoSeRechaza() {
        turnoEnAtencion();
        assertThrows(IllegalStateException.class, () -> turno.iniciarAtencion("V02"));
        assertEquals("V01", turno.getVentanillaAsignada());
    }

    @Test
    @DisplayName("iniciarAtencion exige ventanilla y, si falla, no cambia el turno")
    void iniciarAtencionSinVentanillaSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> turno.iniciarAtencion(null));
        assertThrows(IllegalArgumentException.class, () -> turno.iniciarAtencion(" "));
        assertEquals(EstadoTurno.EN_ESPERA, turno.getEstado());
        assertNull(turno.getVentanillaAsignada());
    }

    @Test
    @DisplayName("finalizar pasa a Atendido y conserva la ventanilla para el historial")
    void finalizarPasaAAtendido() {
        turnoEnAtencion().finalizar();

        assertEquals(EstadoTurno.ATENDIDO, turno.getEstado());
        assertEquals("V01", turno.getVentanillaAsignada());
    }

    @Test
    @DisplayName("Solo un turno En atención puede finalizarse")
    void finalizarDesdeOtroEstadoSeRechaza() {
        assertThrows(IllegalStateException.class, () -> turno.finalizar());
        assertEquals(EstadoTurno.EN_ESPERA, turno.getEstado());

        turnoEnAtencion().finalizar();
        assertThrows(IllegalStateException.class, () -> turno.finalizar());
    }

    @Test
    @DisplayName("cancelar pasa de En espera a Cancelado")
    void cancelarTurnoEnEspera() {
        turno.cancelar();

        assertEquals(EstadoTurno.CANCELADO, turno.getEstado());
        assertNull(turno.getVentanillaAsignada());
    }

    @Test
    @DisplayName("No se puede cancelar un turno En atención")
    void cancelarTurnoEnAtencionSeRechaza() {
        turnoEnAtencion();
        TurnoNoCancelableException error = assertThrows(TurnoNoCancelableException.class, () -> turno.cancelar());

        assertTrue(error.getMessage().contains("T001"));
        assertTrue(error.getMessage().contains("En atención"));
        assertEquals(EstadoTurno.EN_ATENCION, turno.getEstado());
    }

    @Test
    @DisplayName("No se puede cancelar un turno Atendido ni uno ya Cancelado")
    void cancelarTurnoTerminalSeRechaza() {
        turnoEnAtencion().finalizar();
        assertThrows(TurnoNoCancelableException.class, () -> turno.cancelar());
        assertEquals(EstadoTurno.ATENDIDO, turno.getEstado());

        Turno cancelado = new Turno("T002", 2, FECHA);
        cancelado.cancelar();
        assertThrows(TurnoNoCancelableException.class, () -> cancelado.cancelar());
        assertEquals(EstadoTurno.CANCELADO, cancelado.getEstado());
    }

    @Test
    @DisplayName("Un turno terminal no puede reabrirse")
    void turnoTerminalNoVuelveAEnAtencion() {
        turno.cancelar();
        assertThrows(IllegalStateException.class, () -> turno.iniciarAtencion("V01"));
        assertEquals(EstadoTurno.CANCELADO, turno.getEstado());
    }

    @Test
    @DisplayName("copiar crea un turno igual pero independiente")
    void copiarEsIndependiente() {
        Turno copia = turno.copiar();

        assertNotSame(turno, copia);
        assertEquals(turno, copia);

        copia.cancelar();
        assertEquals(EstadoTurno.EN_ESPERA, turno.getEstado());
    }
}
