package validacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas de {@link ValidadorEntradas}: formato de lo que escribe el operador (RNF-S04). */
class ValidadorEntradasTest {

    private final ValidadorEntradas validador = new ValidadorEntradas();

    @Test
    @DisplayName("Acepta varias formas de escribir el turno y las normaliza a T001")
    void aceptaVariasFormasDeEscribirElTurno() {
        assertEquals("T001", validador.normalizarTurnoId("T001"));
        assertEquals("T002", validador.normalizarTurnoId("  t2 "));
        assertEquals("T015", validador.normalizarTurnoId("15"));
    }

    @Test
    @DisplayName("Rechaza un turno vacío o nulo")
    void rechazaTurnoVacioONulo() {
        assertThrows(EntradaInvalidaException.class, () -> validador.normalizarTurnoId(""));
        assertThrows(EntradaInvalidaException.class, () -> validador.normalizarTurnoId("   "));
        assertThrows(EntradaInvalidaException.class, () -> validador.normalizarTurnoId(null));
    }

    @Test
    @DisplayName("Rechaza un turno mal escrito")
    void rechazaTurnoMalEscrito() {
        assertThrows(EntradaInvalidaException.class, () -> validador.normalizarTurnoId("abc"));
        assertThrows(EntradaInvalidaException.class, () -> validador.normalizarTurnoId("T-1"));
        assertThrows(EntradaInvalidaException.class, () -> validador.normalizarTurnoId("1; DROP"));
    }

    @Test
    @DisplayName("Rechaza un texto demasiado largo")
    void rechazaTextoDemasiadoLargo() {
        assertThrows(EntradaInvalidaException.class, () -> validador.normalizarTurnoId("T0000000000001"));
    }

    @Test
    @DisplayName("Normaliza la ventanilla a V01, V02 o V03")
    void normalizaLaVentanilla() {
        assertEquals("V01", validador.normalizarVentanilla("V01"));
        assertEquals("V02", validador.normalizarVentanilla("v2"));
        assertEquals("V03", validador.normalizarVentanilla("3"));
    }

    @Test
    @DisplayName("Rechaza una ventanilla vacía, nula o mal escrita")
    void rechazaVentanillaVaciaOMalEscrita() {
        assertThrows(EntradaInvalidaException.class, () -> validador.normalizarVentanilla(""));
        assertThrows(EntradaInvalidaException.class, () -> validador.normalizarVentanilla(null));
        assertThrows(EntradaInvalidaException.class, () -> validador.normalizarVentanilla("ventanilla"));
    }
}
