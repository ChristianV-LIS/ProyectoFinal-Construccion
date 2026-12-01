package dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EscenariosVerificacionDominioTest {

    private GestorTurnos gestor;

    @BeforeEach
    void crearGestor() {
        gestor = new GestorTurnos();
    }

    private static String turnoEn(List<Ventanilla> ventanillas, String ventanillaId) {
        return ventanillas.stream()
                .filter(v -> v.id().equals(ventanillaId))
                .findFirst().orElseThrow()
                .turnoActual().map(Turno::getId).orElse("libre");
    }

    @Test
    @DisplayName("CV-01: T1, T2 y T3 asignados desde V02 y V01; T3 sigue En espera")
    void cv01AsignacionDesdeVentanillasDistintas() {
        gestor.registrarTurno();
        gestor.registrarTurno();
        gestor.registrarTurno();

        gestor.asignarSiguiente("V02");
        gestor.asignarSiguiente("V01");

        List<Ventanilla> ventanillas = gestor.consultarVentanillas();
        assertEquals("T002", turnoEn(ventanillas, "V01"));
        assertEquals("T001", turnoEn(ventanillas, "V02"));
        assertEquals("libre", turnoEn(ventanillas, "V03"));
        assertEquals(List.of("T003"), gestor.consultarFila().stream().map(Turno::getId).toList());
        assertEquals(EstadoTurno.EN_ESPERA, gestor.consultarFila().get(0).getEstado());
    }

    @Test
    @DisplayName("CV-02: asignar con V02 ocupada se rechaza sin tocar turno vigente ni fila")
    void cv02RechazoSobreVentanillaOcupada() {
        gestor.registrarTurno();
        gestor.registrarTurno();
        gestor.asignarSiguiente("V02");
        List<Turno> historialAntes = gestor.consultarHistorial();
        List<Turno> filaAntes = gestor.consultarFila();

        assertThrows(VentanillaOcupadaException.class, () -> gestor.asignarSiguiente("V02"));

        assertEquals("T001", turnoEn(gestor.consultarVentanillas(), "V02"));
        assertEquals(filaAntes, gestor.consultarFila());
        assertEquals(historialAntes, gestor.consultarHistorial());
    }

    @Test
    @DisplayName("CV-03: con tres ventanillas ocupadas no se habilita una cuarta atención")
    void cv03SinCuartaAtencion() {
        for (int i = 0; i < 5; i++) {
            gestor.registrarTurno();
        }
        gestor.asignarSiguiente("V01");
        gestor.asignarSiguiente("V02");
        gestor.asignarSiguiente("V03");

        assertThrows(VentanillaOcupadaException.class, () -> gestor.asignarSiguiente("V01"));
        assertThrows(VentanillaOcupadaException.class, () -> gestor.asignarSiguiente("V02"));
        assertThrows(VentanillaOcupadaException.class, () -> gestor.asignarSiguiente("V03"));

        long enAtencion = gestor.consultarHistorial().stream().filter(Turno::estaEnAtencion).count();
        assertEquals(3, enAtencion);
        assertEquals(List.of("T004", "T005"), gestor.consultarFila().stream().map(Turno::getId).toList());
        assertTrue(gestor.consultarVentanillas().stream().noneMatch(Ventanilla::estaLibre));
    }

    @Test
    @DisplayName("CV-04: tras finalizar en V02, la ventanilla queda libre y recibe el siguiente pendiente")
    void cv04FinalizarYAsignarDeNuevoDesdeLaMismaVentanilla() {
        gestor.registrarTurno();
        gestor.registrarTurno();
        gestor.asignarSiguiente("V02");

        Turno atendido = gestor.finalizarAtencion("V02");

        assertEquals(EstadoTurno.ATENDIDO, atendido.getEstado());
        assertEquals("libre", turnoEn(gestor.consultarVentanillas(), "V02"));

        gestor.asignarSiguiente("V02");

        assertEquals("T002", turnoEn(gestor.consultarVentanillas(), "V02"));
        assertTrue(gestor.consultarFila().isEmpty());
    }

    @Test
    @DisplayName("CV-05: T2 cancelado figura Cancelado y la siguiente asignación lo omite")
    void cv05CancelarT2EnEsperaYLaAsignacionLoOmite() {
        gestor.registrarTurno();
        gestor.registrarTurno();
        gestor.registrarTurno();
        gestor.asignarSiguiente("V01");

        gestor.cancelarTurno("T002");
        gestor.asignarSiguiente("V02");

        assertEquals("T003", turnoEn(gestor.consultarVentanillas(), "V02"));
        assertEquals(EstadoTurno.CANCELADO, gestor.consultarHistorial().get(1).getEstado());
        assertTrue(gestor.consultarFila().isEmpty());
    }

    @Test
    @DisplayName("CV-06: cancelar un turno En atención se rechaza y conserva turno y ventanilla ocupada")
    void cv06CancelarTurnoEnAtencionSeRechaza() {
        gestor.registrarTurno();
        gestor.asignarSiguiente("V03");
        List<Turno> antes = gestor.exportar();

        assertThrows(TurnoNoCancelableException.class, () -> gestor.cancelarTurno("T001"));

        assertEquals(antes, gestor.exportar());
        assertEquals("T001", turnoEn(gestor.consultarVentanillas(), "V03"));
    }
}
