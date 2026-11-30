package dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas de {@link EstadoTurno} */
class EstadoTurnoTest {

    @Test
    @DisplayName("Cada estado tiene su etiqueta en español")
    void etiquetasEnEspanol() {
        assertEquals("En espera", EstadoTurno.EN_ESPERA.getEtiqueta());
        assertEquals("En atención", EstadoTurno.EN_ATENCION.getEtiqueta());
        assertEquals("Atendido", EstadoTurno.ATENDIDO.getEtiqueta());
        assertEquals("Cancelado", EstadoTurno.CANCELADO.getEtiqueta());
    }

    @Test
    @DisplayName("Solo Atendido y Cancelado son terminales")
    void soloAtendidoYCanceladoSonTerminales() {
        assertFalse(EstadoTurno.EN_ESPERA.esTerminal());
        assertFalse(EstadoTurno.EN_ATENCION.esTerminal());
        assertTrue(EstadoTurno.ATENDIDO.esTerminal());
        assertTrue(EstadoTurno.CANCELADO.esTerminal());
    }
}
