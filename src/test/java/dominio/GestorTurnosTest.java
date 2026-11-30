package dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas de {@link GestorTurnos}: FIFO, ventanillas, rechazos y restauración. */
class GestorTurnosTest {

    private static final Instant INSTANTE = Instant.parse("2026-11-29T15:00:00Z");
    private static final LocalDateTime FECHA_ESPERADA = LocalDateTime.of(2026, 11, 29, 15, 0);

    private GestorTurnos gestor;

    @BeforeEach
    void crearGestor() {
        gestor = new GestorTurnos(Clock.fixed(INSTANTE, ZoneOffset.UTC));
    }

    private void registrar(int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            gestor.registrarTurno();
        }
    }

    private static List<String> ids(List<Turno> turnos) {
        return turnos.stream().map(Turno::getId).toList();
    }

    private static Ventanilla ventanilla(List<Ventanilla> ventanillas, String id) {
        return ventanillas.stream().filter(v -> v.id().equals(id)).findFirst().orElseThrow();
    }

    // ------------------------------------------------------------- registrar / fila

    @Test
    @DisplayName("Registrar genera id, secuencia y fecha del reloj; el turno queda En espera")
    void registrarTurnoCreaTurnoEnEspera() {
        Turno turno = gestor.registrarTurno();

        assertEquals("T001", turno.getId());
        assertEquals(1, turno.getSecuencia());
        assertEquals(FECHA_ESPERADA, turno.getFechaHoraRegistro());
        assertEquals(EstadoTurno.EN_ESPERA, turno.getEstado());
        assertNull(turno.getVentanillaAsignada());
    }

    @Test
    @DisplayName("Los turnos registrados tienen ids y secuencias únicos y consecutivos")
    void registrarVariosTurnosGeneraIdsUnicos() {
        registrar(3);

        assertEquals(List.of("T001", "T002", "T003"), ids(gestor.consultarFila()));
        assertEquals(3, gestor.getUltimaSecuencia());
    }

    @Test
    @DisplayName("La fila solo contiene pendientes, en orden FIFO")
    void filaExcluyeAsignadosYCancelados() {
        registrar(5);
        gestor.asignarSiguiente("V01");   // T001 en atención
        gestor.cancelarTurno("T003");     // T003 cancelado

        assertEquals(List.of("T002", "T004", "T005"), ids(gestor.consultarFila()));
    }

    @Test
    @DisplayName("La fila se ordena por secuencia, no por id ni por hora (RN-02)")
    void filaSeOrdenaPorSecuencia() {
        LocalDateTime misma = FECHA_ESPERADA;
        // Ids que alfabéticamente irían al revés y fechas idénticas.
        Turno primero = new Turno("T9", 1, misma);
        Turno segundo = new Turno("T10", 2, misma);
        gestor.restaurar(List.of(segundo, primero), 2);

        assertEquals(List.of("T9", "T10"), ids(gestor.consultarFila()));
        assertEquals("T9", gestor.asignarSiguiente("V01").getId());
    }

    // ------------------------------------------------------------- ventanillas

    @Test
    @DisplayName("Al inicio las tres ventanillas V01, V02 y V03 están libres")
    void ventanillasInicialesLibres() {
        List<Ventanilla> ventanillas = gestor.consultarVentanillas();

        assertEquals(List.of("V01", "V02", "V03"), ventanillas.stream().map(Ventanilla::id).toList());
        assertTrue(ventanillas.stream().allMatch(Ventanilla::estaLibre));
    }

    @Test
    @DisplayName("Con un turno activo en V02, solo V02 aparece ocupada")
    void ventanillaOcupadaSeReflejaEnConsulta() {
        registrar(1);
        gestor.asignarSiguiente("V02");

        List<Ventanilla> ventanillas = gestor.consultarVentanillas();
        assertTrue(ventanilla(ventanillas, "V01").estaLibre());
        assertFalse(ventanilla(ventanillas, "V02").estaLibre());
        assertEquals("T001", ventanilla(ventanillas, "V02").turnoActual().orElseThrow().getId());
        assertTrue(ventanilla(ventanillas, "V03").estaLibre());
    }

    // ------------------------------------------------------------- asignar

    @Test
    @DisplayName("Asignar respeta FIFO sin importar qué ventanilla pide primero")
    void asignarSiguienteRespetaFifo() {
        registrar(3);

        Turno primero = gestor.asignarSiguiente("V03");
        Turno segundo = gestor.asignarSiguiente("V01");

        assertEquals("T001", primero.getId());
        assertEquals("V03", primero.getVentanillaAsignada());
        assertEquals(EstadoTurno.EN_ATENCION, primero.getEstado());
        assertEquals("T002", segundo.getId());
        assertEquals("V01", segundo.getVentanillaAsignada());
    }

    @Test
    @DisplayName("Asignar sobre una ventanilla ocupada se rechaza y nada cambia")
    void asignarEnVentanillaOcupadaSeRechaza() {
        registrar(2);
        gestor.asignarSiguiente("V01");
        List<Turno> antes = gestor.consultarHistorial();

        VentanillaOcupadaException error =
                assertThrows(VentanillaOcupadaException.class, () -> gestor.asignarSiguiente("V01"));

        assertTrue(error.getMessage().contains("V01"));
        assertTrue(error.getMessage().contains("T001"));
        assertEquals(antes, gestor.consultarHistorial());
    }

    @Test
    @DisplayName("Asignar con la fila vacía se rechaza y no altera los datos (RN-10)")
    void asignarSinTurnosSeRechaza() {
        assertThrows(SinTurnosEnEsperaException.class, () -> gestor.asignarSiguiente("V01"));
        assertTrue(gestor.consultarHistorial().isEmpty());
        assertTrue(gestor.consultarVentanillas().stream().allMatch(Ventanilla::estaLibre));
    }

    @Test
    @DisplayName("Asignar a una ventanilla inexistente, nula o mal escrita se rechaza")
    void asignarVentanillaInexistenteSeRechaza() {
        registrar(1);

        assertThrows(VentanillaInexistenteException.class, () -> gestor.asignarSiguiente("V04"));
        assertThrows(VentanillaInexistenteException.class, () -> gestor.asignarSiguiente("v01"));
        assertThrows(VentanillaInexistenteException.class, () -> gestor.asignarSiguiente(null));
        assertEquals(EstadoTurno.EN_ESPERA, gestor.consultarHistorial().get(0).getEstado());
    }

    @Test
    @DisplayName("Con las tres ventanillas ocupadas no hay una cuarta atención")
    void tresVentanillasOcupadasNoPermitenCuartaAtencion() {
        registrar(4);
        gestor.asignarSiguiente("V01");
        gestor.asignarSiguiente("V02");
        gestor.asignarSiguiente("V03");

        for (String ventanilla : GestorTurnos.VENTANILLAS) {
            assertThrows(VentanillaOcupadaException.class, () -> gestor.asignarSiguiente(ventanilla));
        }
        assertEquals(List.of("T004"), ids(gestor.consultarFila()));
    }

    // ------------------------------------------------------------- finalizar

    @Test
    @DisplayName("Finalizar deja el turno Atendido y libera la ventanilla")
    void finalizarAtencionLiberaVentanilla() {
        registrar(1);
        gestor.asignarSiguiente("V01");

        Turno atendido = gestor.finalizarAtencion("V01");

        assertEquals(EstadoTurno.ATENDIDO, atendido.getEstado());
        assertTrue(ventanilla(gestor.consultarVentanillas(), "V01").estaLibre());
    }

    @Test
    @DisplayName("Tras finalizar, la ventanilla recibe el siguiente pendiente")
    void ventanillaLiberadaRecibeSiguienteTurno() {
        registrar(2);
        gestor.asignarSiguiente("V02");
        gestor.finalizarAtencion("V02");

        assertEquals("T002", gestor.asignarSiguiente("V02").getId());
    }

    @Test
    @DisplayName("Finalizar en una ventanilla libre se rechaza sin cambios")
    void finalizarEnVentanillaLibreSeRechaza() {
        registrar(2);
        gestor.asignarSiguiente("V01");
        List<Turno> antes = gestor.consultarHistorial();

        VentanillaLibreException error =
                assertThrows(VentanillaLibreException.class, () -> gestor.finalizarAtencion("V02"));

        assertTrue(error.getMessage().contains("V02"));
        assertEquals(antes, gestor.consultarHistorial());
    }

    @Test
    @DisplayName("Finalizar en una ventanilla inexistente se rechaza")
    void finalizarVentanillaInexistenteSeRechaza() {
        assertThrows(VentanillaInexistenteException.class, () -> gestor.finalizarAtencion("V09"));
        assertThrows(VentanillaInexistenteException.class, () -> gestor.finalizarAtencion(null));
    }

    // ------------------------------------------------------------- cancelar

    @Test
    @DisplayName("Cancelar un turno en espera lo saca de la fila pero lo conserva en el historial")
    void cancelarTurnoEnEsperaLoConservaEnHistorial() {
        registrar(3);

        Turno cancelado = gestor.cancelarTurno("T002");

        assertEquals(EstadoTurno.CANCELADO, cancelado.getEstado());
        assertEquals(List.of("T001", "T003"), ids(gestor.consultarFila()));
        assertEquals(List.of("T001", "T002", "T003"), ids(gestor.consultarHistorial()));
    }

    @Test
    @DisplayName("La siguiente asignación omite el turno cancelado")
    void asignarOmiteTurnoCancelado() {
        registrar(3);
        gestor.cancelarTurno("T001");

        assertEquals("T002", gestor.asignarSiguiente("V01").getId());
    }

    @Test
    @DisplayName("Cancelar un id inexistente o nulo se rechaza")
    void cancelarTurnoInexistenteSeRechaza() {
        registrar(1);

        TurnoNoEncontradoException error =
                assertThrows(TurnoNoEncontradoException.class, () -> gestor.cancelarTurno("T099"));

        assertTrue(error.getMessage().contains("T099"));
        assertThrows(TurnoNoEncontradoException.class, () -> gestor.cancelarTurno(null));
        assertEquals(List.of("T001"), ids(gestor.consultarFila()));
    }

    @Test
    @DisplayName("Cancelar un turno En atención, Atendido o Cancelado se rechaza sin cambios")
    void cancelarTurnoNoPendienteSeRechaza() {
        registrar(3);
        gestor.asignarSiguiente("V01");   // T001 En atención
        gestor.asignarSiguiente("V02");   // T002 En atención
        gestor.finalizarAtencion("V02");  // T002 Atendido
        gestor.cancelarTurno("T003");     // T003 Cancelado
        List<Turno> antes = gestor.consultarHistorial();

        for (String id : List.of("T001", "T002", "T003")) {
            assertThrows(TurnoNoCancelableException.class, () -> gestor.cancelarTurno(id));
        }
        assertEquals(antes, gestor.consultarHistorial());
        assertFalse(ventanilla(gestor.consultarVentanillas(), "V01").estaLibre());
    }

    // ------------------------------------------------------------- historial

    @Test
    @DisplayName("El historial muestra turnos en los cuatro estados")
    void historialIncluyeTodosLosEstados() {
        registrar(4);
        gestor.asignarSiguiente("V01");   // T001 -> En atención
        gestor.asignarSiguiente("V02");   // T002 -> En atención
        gestor.finalizarAtencion("V02");  // T002 -> Atendido
        gestor.cancelarTurno("T004");     // T004 -> Cancelado; T003 sigue En espera

        List<EstadoTurno> estados = gestor.consultarHistorial().stream().map(Turno::getEstado).toList();

        assertEquals(List.of(EstadoTurno.EN_ATENCION, EstadoTurno.ATENDIDO,
                EstadoTurno.EN_ESPERA, EstadoTurno.CANCELADO), estados);
    }

    // ------------------------------------------------------------- encapsulamiento

    @Test
    @DisplayName("Modificar un turno devuelto no altera el estado interno del gestor")
    void turnosDevueltosSonCopias() {
        Turno devuelto = gestor.registrarTurno();
        devuelto.cancelar();

        assertEquals(EstadoTurno.EN_ESPERA, gestor.consultarHistorial().get(0).getEstado());
        assertEquals(List.of("T001"), ids(gestor.consultarFila()));
    }

    // ------------------------------------------------------------- exportar / restaurar

    @Test
    @DisplayName("Exportar y restaurar reproducen el estado, incluida la ventanilla ocupada")
    void exportarYRestaurarReproducenEstado() {
        registrar(3);
        gestor.asignarSiguiente("V02");
        List<Turno> respaldo = gestor.exportar();
        long secuencia = gestor.getUltimaSecuencia();

        GestorTurnos otro = new GestorTurnos(Clock.fixed(INSTANTE, ZoneOffset.UTC));
        otro.restaurar(respaldo, secuencia);

        assertEquals(gestor.consultarHistorial(), otro.consultarHistorial());
        assertFalse(ventanilla(otro.consultarVentanillas(), "V02").estaLibre());
        assertEquals(List.of("T002", "T003"), ids(otro.consultarFila()));
    }

    @Test
    @DisplayName("Tras restaurar, los ids y secuencias no se reutilizan")
    void restaurarConservaLaSecuencia() {
        registrar(3);
        gestor.cancelarTurno("T003");
        GestorTurnos otro = new GestorTurnos(Clock.fixed(INSTANTE, ZoneOffset.UTC));
        otro.restaurar(gestor.exportar(), gestor.getUltimaSecuencia());

        Turno nuevo = otro.registrarTurno();

        assertEquals("T004", nuevo.getId());
        assertEquals(4, nuevo.getSecuencia());
    }

    @Test
    @DisplayName("Revertir con restaurar deshace los cambios posteriores")
    void restaurarRevierteCambios() {
        registrar(2);
        List<Turno> respaldo = gestor.exportar();
        long secuencia = gestor.getUltimaSecuencia();

        gestor.asignarSiguiente("V01");
        gestor.registrarTurno();
        gestor.restaurar(respaldo, secuencia);

        assertEquals(List.of("T001", "T002"), ids(gestor.consultarFila()));
        assertEquals(2, gestor.getUltimaSecuencia());
        assertTrue(gestor.consultarVentanillas().stream().allMatch(Ventanilla::estaLibre));
    }

    @Test
    @DisplayName("Exportar entrega copias: modificarlas no afecta al gestor")
    void exportarEntregaCopias() {
        registrar(1);
        gestor.exportar().get(0).cancelar();

        assertEquals(List.of("T001"), ids(gestor.consultarFila()));
    }

    @Test
    @DisplayName("Restaurar con datos incoherentes se rechaza y conserva el estado actual")
    void restaurarInvalidoConservaEstadoActual() {
        registrar(2);
        List<Turno> antes = gestor.consultarHistorial();
        Turno lejano = new Turno("T010", 10, FECHA_ESPERADA);

        assertThrows(IllegalArgumentException.class, () -> gestor.restaurar(List.of(lejano), 5));
        assertThrows(IllegalArgumentException.class, () -> gestor.restaurar(null, 0));
        assertEquals(antes, gestor.consultarHistorial());
        assertEquals(2, gestor.getUltimaSecuencia());
    }
}
