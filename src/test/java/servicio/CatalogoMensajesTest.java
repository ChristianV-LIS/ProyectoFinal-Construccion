package servicio;

import static org.junit.jupiter.api.Assertions.assertTrue;

import dominio.EstadoTurno;
import dominio.Turno;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import persistencia.PersistenciaException;

/** Pruebas de {@link CatalogoMensajes}. */
class CatalogoMensajesTest {

    private static final LocalDateTime FECHA = LocalDateTime.of(2026, 11, 29, 10, 0);

    @Test
    @DisplayName("Los mensajes de éxito incluyen el turno y la ventanilla")
    void losMensajesDeExitoIncluyenElTurnoYLaVentanilla() {
        Turno enAtencion = new Turno("T005", 5, FECHA, EstadoTurno.EN_ATENCION, "V03");

        assertTrue(CatalogoMensajes.turnoRegistrado(new Turno("T005", 5, FECHA)).contains("T005"));
        assertTrue(CatalogoMensajes.turnoAsignado(enAtencion).contains("T005"));
        assertTrue(CatalogoMensajes.turnoAsignado(enAtencion).contains("V03"));
    }

    @Test
    @DisplayName("El error de guardado deja claro que no se aplicó el cambio")
    void elErrorDeGuardadoDejaClaroQueNoSeAplicoElCambio() {
        String mensaje = CatalogoMensajes.errorAlGuardar(new PersistenciaException("Disco lleno."));

        assertTrue(mensaje.contains("no se aplicó"));
        assertTrue(mensaje.contains("Disco lleno."));
    }

    @Test
    @DisplayName("La pregunta de cancelación nombra el turno")
    void laPreguntaDeCancelacionNombraElTurno() {
        assertTrue(CatalogoMensajes.preguntaCancelacion("T002").contains("T002"));
    }
}