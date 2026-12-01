package aplicacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dominio.GestorTurnos;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import persistencia.PersistenciaException;
import persistencia.RepositorioArchivoTexto;
import servicio.ResultadoOperacion;
import servicio.ServicioTurnos;
import validacion.ValidadorEntradas;

class IntegracionFlujoCompletoTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("CV-10: recorrido completo y reinicio desde el archivo")
    void recorridoCompletoYReinicioDesdeArchivo() throws PersistenciaException {
        Path archivoDatos = tempDir.resolve("turnos.sgt");

        // --- Primera sesión ---
        GestorTurnos gestor1 = new GestorTurnos();
        ServicioTurnos servicio1 = abrir(gestor1, archivoDatos);
        ConsultaTurnos consultas1 = new ConsultaTurnos(gestor1);

        // 1. Registrar T001 y T002
        assertTrue(servicio1.registrar().exito());
        assertTrue(servicio1.registrar().exito());
        assertEquals(2, consultas1.verFila().size());

        // 2. Asignar T001 a V01 y finalizarlo (el cajero decide cuándo termina)
        assertTrue(servicio1.asignarSiguiente("V01").exito());
        assertFalse(consultas1.verVentanillas().get(0).libre());
        assertEquals("T001", consultas1.verVentanillas().get(0).turnoId());

        assertTrue(servicio1.finalizar("V01").exito());
        assertTrue(consultas1.verVentanillas().get(0).libre());

        // 3. Cancelar T002
        assertTrue(servicio1.cancelar("T002").exito());
        assertTrue(consultas1.verFila().isEmpty());

        // --- Segunda sesión (reinicio del sistema) ---
        GestorTurnos gestor2 = new GestorTurnos();
        ServicioTurnos servicio2 = abrir(gestor2, archivoDatos);
        ConsultaTurnos consultas2 = new ConsultaTurnos(gestor2);

        assertEquals(2, consultas2.verHistorial().size());
        assertEquals("Atendido", consultas2.verHistorial().get(0).estado());
        assertEquals("Cancelado", consultas2.verHistorial().get(1).estado());

        ResultadoOperacion nuevo = servicio2.registrar();
        assertTrue(nuevo.exito());
        assertEquals("T003", nuevo.turnoId());
    }

    private static ServicioTurnos abrir(GestorTurnos gestor, Path archivo) throws PersistenciaException {
        RepositorioArchivoTexto repositorio = new RepositorioArchivoTexto(archivo);
        repositorio.cargarEn(gestor);
        return new ServicioTurnos(gestor, repositorio, new ValidadorEntradas());
    }
}
