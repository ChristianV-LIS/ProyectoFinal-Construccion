package dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de integración de los casos de verificación de referencia de la ERS
 * que solo dependen del dominio
 */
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
}
