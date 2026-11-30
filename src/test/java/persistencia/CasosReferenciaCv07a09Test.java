package persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import dominio.EstadoTurno;
import dominio.GestorTurnos;
import dominio.Turno;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import servicio.ServicioTurnos;
import validacion.ValidadorEntradas;

/** Casos CV-07 a CV-09 del ERS: reinicio y fallo de guardado con el archivo real. */
class CasosReferenciaCv07a09Test {

    private static final Clock RELOJ_FIJO = Clock.fixed(Instant.parse("2026-11-29T16:00:00Z"), ZoneOffset.UTC);

    @TempDir
    Path carpeta;

    @Test
    @DisplayName("CV-07: al reiniciar se recuperan estados, ventanilla asignada y secuencia")
    void cv07AlReiniciarSeRecuperaTodo() throws Exception {
        Path archivo = carpeta.resolve("turnos.sgt");
        Sesion antes = abrir(archivo);
        antes.servicio().registrar();
        antes.servicio().registrar();
        antes.servicio().asignarSiguiente("V01");

        Sesion despues = abrir(archivo);

        assertEquals(EstadoTurno.EN_ATENCION, despues.buscar("T001").getEstado());
        assertEquals("V01", despues.buscar("T001").getVentanillaAsignada());
        assertEquals(EstadoTurno.EN_ESPERA, despues.buscar("T002").getEstado());
        assertEquals("T003", despues.servicio().registrar().turnoId());
    }

    @Test
    @DisplayName("CV-08: tras reiniciar no se reutiliza ningún id, ni el de un turno cancelado")
    void cv08TrasReiniciarNoSeReutilizaNingunId() throws Exception {
        Path archivo = carpeta.resolve("turnos.sgt");
        Sesion primera = abrir(archivo);
        primera.servicio().registrar();
        primera.servicio().registrar();
        primera.servicio().cancelar("T002");

        Sesion segunda = abrir(archivo);
        segunda.servicio().registrar();
        segunda.servicio().registrar();

        List<String> ids = segunda.gestor().consultarHistorial().stream().map(Turno::getId).toList();
        assertEquals(List.of("T001", "T002", "T003", "T004"), ids);
    }

    @Test
    @DisplayName("CV-09: si falla el guardado no se anuncia éxito ni quedan datos a medias")
    void cv09SiFallaElGuardadoNoQuedanDatosParciales() throws Exception {
        Path archivo = carpeta.resolve("turnos.sgt");
        abrir(archivo).servicio().registrar();
        String contenidoConfirmado = Files.readString(archivo);

        RepositorioArchivoTexto real = new RepositorioArchivoTexto(archivo);
        RepositorioTurnos queFalla = new RepositorioTurnos() {
            @Override
            public void guardar(List<Turno> turnos, long ultimaSecuencia) throws PersistenciaException {
                throw new PersistenciaException("Disco lleno (simulado).");
            }

            @Override
            public void cargarEn(GestorTurnos gestor) throws PersistenciaException {
                real.cargarEn(gestor);
            }
        };
        GestorTurnos gestor = new GestorTurnos(RELOJ_FIJO);
        queFalla.cargarEn(gestor);
        List<Turno> antes = gestor.exportar();
        ServicioTurnos conFallo = new ServicioTurnos(gestor, queFalla, new ValidadorEntradas());

        assertFalse(conFallo.asignarSiguiente("V01").exito());
        assertEquals(antes, gestor.exportar());
        assertEquals(contenidoConfirmado, Files.readString(archivo));
    }

    private Sesion abrir(Path archivo) throws PersistenciaException {
        RepositorioArchivoTexto repositorio = new RepositorioArchivoTexto(archivo);
        GestorTurnos gestor = new GestorTurnos(RELOJ_FIJO);
        repositorio.cargarEn(gestor);
        return new Sesion(gestor, new ServicioTurnos(gestor, repositorio, new ValidadorEntradas()));
    }

    /** Simula una ejecución de la aplicación: un gestor y un servicio leídos del archivo. */
    private record Sesion(GestorTurnos gestor, ServicioTurnos servicio) {

        Turno buscar(String id) {
            return gestor.consultarHistorial().stream().filter(t -> t.getId().equals(id)).findFirst().orElseThrow();
        }
    }
}
