package persistencia;

import static org.junit.jupiter.api.Assertions.assertThrows;

import dominio.EstadoTurno;
import dominio.Turno;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorEstadoTest {

    private static final LocalDateTime FECHA = LocalDateTime.of(2026, 11, 29, 10, 0);

    private final ValidadorEstado validador = new ValidadorEstado();

    @Test
    @DisplayName("Datos correctos pasan sin errores")
    void estadoCorrectoPasaSinErrores() throws Exception {
        validador.validar(List.of(
                new Turno("T001", 1, FECHA, EstadoTurno.EN_ATENCION, "V01"),
                new Turno("T002", 2, FECHA, EstadoTurno.EN_ATENCION, "V02"),
                new Turno("T003", 3, FECHA)), 3);
    }

    @Test
    @DisplayName("Un id o una secuencia repetidos se rechazan")
    void idOSecuenciaRepetidosSeRechazan() {
        assertThrows(ArchivoCorruptoException.class, () -> validador.validar(List.of(
                new Turno("T001", 1, FECHA), new Turno("T001", 2, FECHA)), 2));
        assertThrows(ArchivoCorruptoException.class, () -> validador.validar(List.of(
                new Turno("T001", 1, FECHA), new Turno("T002", 1, FECHA)), 2));
    }

    @Test
    @DisplayName("Un id que no corresponde a su secuencia se rechaza")
    void idQueNoCorrespondeASuSecuenciaSeRechaza() {
        assertThrows(ArchivoCorruptoException.class,
                () -> validador.validar(List.of(new Turno("T009", 1, FECHA)), 1));
    }

    @Test
    @DisplayName("Una secuencia mayor que la última registrada se rechaza")
    void secuenciaMayorQueLaUltimaSeRechaza() {
        assertThrows(ArchivoCorruptoException.class,
                () -> validador.validar(List.of(new Turno("T005", 5, FECHA)), 3));
    }

    @Test
    @DisplayName("Una ventanilla que no es V01, V02 ni V03 se rechaza")
    void ventanillaInexistenteSeRechaza() {
        assertThrows(ArchivoCorruptoException.class, () -> validador.validar(List.of(
                new Turno("T001", 1, FECHA, EstadoTurno.EN_ATENCION, "V09")), 1));
    }

    @Test
    @DisplayName("Dos turnos en atención en la misma ventanilla se rechazan")
    void dosTurnosEnAtencionEnLaMismaVentanillaSeRechazan() {
        assertThrows(ArchivoCorruptoException.class, () -> validador.validar(List.of(
                new Turno("T001", 1, FECHA, EstadoTurno.EN_ATENCION, "V03"),
                new Turno("T002", 2, FECHA, EstadoTurno.EN_ATENCION, "V03")), 2));
    }

    @Test
    @DisplayName("En atención sin ventanilla, o en espera con ventanilla, se rechaza")
    void ventanillaIncoherenteConElEstadoSeRechaza() {
        assertThrows(ArchivoCorruptoException.class, () -> validador.validar(List.of(
                new Turno("T001", 1, FECHA, EstadoTurno.EN_ATENCION, null)), 1));
        assertThrows(ArchivoCorruptoException.class, () -> validador.validar(List.of(
                new Turno("T001", 1, FECHA, EstadoTurno.EN_ESPERA, "V01")), 1));
    }
}
