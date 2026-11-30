package aplicacion;

import static org.junit.jupiter.api.Assertions.*;

import dominio.GestorTurnos;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import persistencia.RepositorioArchivoJson;
import persistencia.ValidadorEntradas;

class IntegracionFlujoCompletoTest {

    @TempDir
    Path tempDir;

    @Test
    void recorridoCompletoYReinicioDesdeArchivo() {
        Path archivoDatos = tempDir.resolve("turnos_integracion.json");

        // --- Primera sesión ---
        GestorTurnos gestor1 = new GestorTurnos();
        ServicioTurnos servicio1 = new ServicioTurnos(
                gestor1,
                new RepositorioArchivoJson(archivoDatos),
                new ValidadorEntradas()
        );
        ConsultaTurnos consultas1 = new ConsultaTurnos(gestor1);
        assertTrue(servicio1.iniciar().exito());

        // 1. Registrar T001 y T002
        assertTrue(servicio1.registrar().exito());
        assertTrue(servicio1.registrar().exito());
        assertEquals(2, consultas1.verFila().size());

        // 2. Asignar T001 a V01 y finalizarlo
        assertTrue(servicio1.asignar("V01").exito());
        assertFalse(consultas1.verVentanillas().get(0).libre());
        assertEquals("T001", consultas1.verVentanillas().get(0).turnoId());

        assertTrue(servicio1.finalizar("V01").exito());
        assertTrue(consultas1.verVentanillas().get(0).libre());

        // 3. Cancelar T002
        assertTrue(servicio1.cancelar("T002").exito());
        assertTrue(consultas1.verFila().isEmpty());

        // --- Segunda sesión (reinicio del sistema) ---
        GestorTurnos gestor2 = new GestorTurnos();
        ServicioTurnos servicio2 = new ServicioTurnos(
                gestor2,
                new RepositorioArchivoJson(archivoDatos),
                new ValidadorEntradas()
        );
        ConsultaTurnos consultas2 = new ConsultaTurnos(gestor2);
        assertTrue(servicio2.iniciar().exito());

        // Verifica que el historial y la secuencia sobrevivieron al reinicio
        assertEquals(2, consultas2.verHistorial().size());
        assertEquals("Atendido", consultas2.verHistorial().get(0).estado());
        assertEquals("Cancelado", consultas2.verHistorial().get(1).estado());

        // El siguiente turno registrado debe continuar en T003
        ResultadoOperacion nuevo = servicio2.registrar();
        assertTrue(nuevo.exito());
        assertEquals("T003", nuevo.turnoId());
    }
}