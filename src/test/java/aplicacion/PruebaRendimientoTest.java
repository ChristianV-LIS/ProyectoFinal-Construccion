package aplicacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dominio.GestorTurnos;
import java.nio.file.Path;
import java.util.function.Supplier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import persistencia.RepositorioArchivoTexto;
import servicio.ResultadoOperacion;
import servicio.ServicioTurnos;
import validacion.ValidadorEntradas;

class PruebaRendimientoTest {

    private static final long LIMITE_MS = 2000;
    private static final int TURNOS = 200;

    @TempDir
    Path tempDir;

    private long peorRegistrar;
    private long peorConsultar;
    private long peorAsignar;
    private long peorFinalizar;

    @Test
    @DisplayName("RNF-P01: con 200 turnos, cada operación responde en menos de 2 segundos")
    void cadaOperacionRespondeEnMenosDeDosSegundosCon200Turnos() throws Exception {
        GestorTurnos gestor = new GestorTurnos();
        RepositorioArchivoTexto repositorio = new RepositorioArchivoTexto(tempDir.resolve("rendimiento.sgt"));
        ServicioTurnos servicio = new ServicioTurnos(gestor, repositorio, new ValidadorEntradas());
        ConsultaTurnos consultas = new ConsultaTurnos(gestor);

        for (int i = 0; i < TURNOS; i++) {
            peorRegistrar = Math.max(peorRegistrar, medir(servicio::registrar));
        }
        String[] ventanillas = {"V01", "V02", "V03"};
        for (int i = 0; i < TURNOS / 2; i++) {
            String ventanilla = ventanillas[i % ventanillas.length];
            peorAsignar = Math.max(peorAsignar, medir(() -> servicio.asignarSiguiente(ventanilla)));
            peorFinalizar = Math.max(peorFinalizar, medir(() -> servicio.finalizar(ventanilla)));
            long inicio = System.nanoTime();
            consultas.verFila();
            consultas.verVentanillas();
            consultas.verHistorial();
            peorConsultar = Math.max(peorConsultar, (System.nanoTime() - inicio) / 1_000_000);
        }

        System.out.printf("RNF-P01 con %d turnos (peor caso, ms): registrar=%d, consultar=%d, asignar=%d, "
                + "finalizar=%d | Java %s, %s, %d CPU%n", TURNOS, peorRegistrar, peorConsultar, peorAsignar,
                peorFinalizar, System.getProperty("java.version"), System.getProperty("os.name"),
                Runtime.getRuntime().availableProcessors());

        assertEquals(TURNOS / 2, consultas.verFila().size());
        assertEquals(TURNOS, consultas.verHistorial().size());
        assertTrue(peorRegistrar <= LIMITE_MS, "registrar tardó " + peorRegistrar + " ms");
        assertTrue(peorConsultar <= LIMITE_MS, "consultar tardó " + peorConsultar + " ms");
        assertTrue(peorAsignar <= LIMITE_MS, "asignar tardó " + peorAsignar + " ms");
        assertTrue(peorFinalizar <= LIMITE_MS, "finalizar tardó " + peorFinalizar + " ms");
    }

    private static long medir(Supplier<ResultadoOperacion> operacion) {
        long inicio = System.nanoTime();
        ResultadoOperacion resultado = operacion.get();
        long milisegundos = (System.nanoTime() - inicio) / 1_000_000;
        assertTrue(resultado.exito(), resultado.mensaje());
        return milisegundos;
    }
}
