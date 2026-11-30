package aplicacion;

import static org.junit.jupiter.api.Assertions.*;

import dominio.GestorTurnos;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import persistencia.RepositorioArchivoJson;
import persistencia.ValidadorEntradas;

class PruebaRendimientoTest {

    @TempDir
    Path tempDir;

    @Test
    void soporta200TurnosDentroDeTiempoAceptable() {
        Path archivoDatos = tempDir.resolve("rendimiento_200.json");
        GestorTurnos gestor = new GestorTurnos();
        ServicioTurnos servicio = new ServicioTurnos(
                gestor,
                new RepositorioArchivoJson(archivoDatos),
                new ValidadorEntradas()
        );
        ConsultaTurnos consultas = new ConsultaTurnos(gestor);
        servicio.iniciar();

        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> {
            // Registrar 200 turnos
            for (int i = 0; i < 200; i++) {
                assertTrue(servicio.registrar().exito());
            }
            assertEquals(200, consultas.verFila().size());

            // Atender 100 turnos rotando las 3 ventanillas
            String[] ventanillas = {"V01", "V02", "V03"};
            for (int i = 0; i < 100; i++) {
                String v = ventanillas[i % 3];
                assertTrue(servicio.asignar(v).exito());
                assertTrue(servicio.finalizar(v).exito());
            }

            // Consultar vistas completas
            assertEquals(100, consultas.verFila().size());
            assertEquals(3, consultas.verVentanillas().size());
            assertEquals(200, consultas.verHistorial().size());
        });
    }
}