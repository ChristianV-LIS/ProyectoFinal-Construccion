package servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dominio.EstadoTurno;
import dominio.GestorTurnos;
import dominio.Turno;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import validacion.ValidadorEntradas;

/** Pruebas de {@link ServicioTurnos}: guardado, rechazos y reversión cuando falla el guardado. */
class ServicioTurnosTest {

    private static final Clock RELOJ_FIJO = Clock.fixed(Instant.parse("2026-11-29T15:00:00Z"), ZoneOffset.UTC);

    private GestorTurnos gestor;
    private RepositorioDePrueba repositorio;
    private ServicioTurnos servicio;

    @BeforeEach
    void preparar() {
        gestor = new GestorTurnos(RELOJ_FIJO);
        repositorio = new RepositorioDePrueba();
        servicio = new ServicioTurnos(gestor, repositorio, new ValidadorEntradas());
    }

    @Test
    @DisplayName("Registrar guarda el cambio y confirma con el id del turno")
    void registrarGuardaYConfirma() {
        ResultadoOperacion resultado = servicio.registrar();

        assertTrue(resultado.exito());
        assertEquals("T001", resultado.turnoId());
        assertEquals(1, repositorio.vecesGuardado());
        assertEquals(gestor.exportar(), repositorio.turnosGuardados());
        assertEquals(1, repositorio.secuenciaGuardada());
    }

    @Test
    @DisplayName("Lo guardado se puede cargar en un gestor nuevo y queda igual")
    void loGuardadoSePuedeRecuperar() {
        servicio.registrar();
        servicio.registrar();
        servicio.asignarSiguiente("V01");

        GestorTurnos otro = new GestorTurnos(RELOJ_FIJO);
        repositorio.cargarEn(otro);

        assertEquals(gestor.exportar(), otro.exportar());
        assertEquals("T003", otro.registrarTurno().getId());
    }

    @Test
    @DisplayName("Un rechazo del dominio no se guarda")
    void unRechazoDelDominioNoSeGuarda() {
        ResultadoOperacion resultado = servicio.asignarSiguiente("V01");

        assertFalse(resultado.exito());
        assertTrue(resultado.mensaje().contains("No hay turnos en espera"));
        assertEquals(0, repositorio.vecesGuardado());
    }

    @Test
    @DisplayName("Una entrada vacía devuelve un mensaje claro y no se aplica")
    void entradaVaciaDevuelveUnMensajeClaro() {
        ResultadoOperacion resultado = servicio.cancelar("  ");

        assertFalse(resultado.exito());
        assertNull(resultado.turnoId());
        assertTrue(resultado.mensaje().contains("ID del turno"));
    }

    @Test
    @DisplayName("Si falla el guardado al registrar no se anuncia éxito y se revierte")
    void siFallaElGuardadoNoSeAnunciaExitoYSeRevierte() {
        repositorio.setFallarAlGuardar(true);

        ResultadoOperacion resultado = servicio.registrar();

        assertFalse(resultado.exito());
        assertTrue(resultado.mensaje().contains("no se aplicó"));
        assertTrue(gestor.exportar().isEmpty());
        assertEquals(0, gestor.getUltimaSecuencia());
    }

    @Test
    @DisplayName("Si falla el guardado al asignar, el turno sigue en espera")
    void siFallaElGuardadoAlAsignarElTurnoSigueEnEspera() {
        servicio.registrar();
        List<Turno> antes = gestor.exportar();
        repositorio.setFallarAlGuardar(true);

        assertFalse(servicio.asignarSiguiente("V02").exito());
        assertEquals(antes, gestor.exportar());
        assertTrue(gestor.consultarVentanillas().get(1).estaLibre());
    }

    @Test
    @DisplayName("Después de revertir un registro, el siguiente id no se salta")
    void trasRevertirLaSecuenciaNoSeSalta() {
        repositorio.setFallarAlGuardar(true);
        servicio.registrar();
        repositorio.setFallarAlGuardar(false);

        assertEquals("T001", servicio.registrar().turnoId());
    }

    @Test
    @DisplayName("Al finalizar se avisa al cajero que puede asignar al siguiente")
    void alFinalizarSeIndicaQueSePuedePasarAlSiguiente() {
        servicio.registrar();
        servicio.asignarSiguiente("V01");

        ResultadoOperacion resultado = servicio.finalizar("V01");

        assertTrue(resultado.exito());
        assertTrue(resultado.mensaje().contains("T001"));
        assertTrue(resultado.mensaje().contains("Asignar siguiente"));
        assertEquals(EstadoTurno.ATENDIDO, gestor.consultarHistorial().get(0).getEstado());
        assertTrue(gestor.consultarVentanillas().get(0).estaLibre());
    }

    @Test
    @DisplayName("Finalizar no pasa a nadie automáticamente: el siguiente sigue en espera")
    void finalizarNoAsignaAutomaticamente() {
        servicio.registrar();
        servicio.registrar();
        servicio.asignarSiguiente("V01");

        servicio.finalizar("V01");

        assertEquals(1, gestor.consultarFila().size());
        assertEquals("T002", gestor.consultarFila().get(0).getId());
        assertTrue(gestor.consultarVentanillas().get(0).estaLibre());
    }

    @Test
    @DisplayName("Cancelar acepta el id escrito en minúsculas o sin ceros")
    void cancelarAceptaElIdEnMinusculas() {
        servicio.registrar();
        servicio.registrar();

        ResultadoOperacion resultado = servicio.cancelar("t2");

        assertTrue(resultado.exito());
        assertEquals("T002", resultado.turnoId());
    }

    @Test
    @DisplayName("El mensaje de error menciona el turno implicado")
    void elMensajeDeErrorMencionaElTurnoImplicado() {
        servicio.registrar();
        servicio.asignarSiguiente("V01");

        assertTrue(servicio.cancelar("T001").mensaje().contains("T001"));
        assertTrue(servicio.cancelar("T050").mensaje().contains("T050"));
    }

    @Test
    @DisplayName("Si falla el guardado al finalizar, el turno sigue en atención")
    void siFallaElGuardadoAlFinalizarElTurnoSigueEnAtencion() {
        servicio.registrar();
        servicio.asignarSiguiente("V01");
        List<Turno> antes = gestor.exportar();
        repositorio.setFallarAlGuardar(true);

        assertFalse(servicio.finalizar("V01").exito());
        assertEquals(antes, gestor.exportar());
        assertFalse(gestor.consultarVentanillas().get(0).estaLibre());
    }

    @Test
    @DisplayName("Si falla el guardado al cancelar, el turno sigue en la fila")
    void siFallaElGuardadoAlCancelarElTurnoSigueEnLaFila() {
        servicio.registrar();
        List<Turno> antes = gestor.exportar();
        repositorio.setFallarAlGuardar(true);

        assertFalse(servicio.cancelar("T001").exito());
        assertEquals(antes, gestor.exportar());
        assertEquals(1, gestor.consultarFila().size());
    }

    @Test
    @DisplayName("Finalizar en una ventanilla libre se rechaza con mensaje claro")
    void finalizarEnVentanillaLibreSeRechazaConMensajeClaro() {
        ResultadoOperacion resultado = servicio.finalizar("V02");

        assertFalse(resultado.exito());
        assertTrue(resultado.mensaje().contains("V02"));
        assertEquals(0, repositorio.vecesGuardado());
    }

    @Test
    @DisplayName("Una ventanilla inexistente o mal escrita se rechaza sin tocar la fila")
    void ventanillaInexistenteOMalEscritaSeRechaza() {
        servicio.registrar();

        assertTrue(servicio.asignarSiguiente("V07").mensaje().contains("V07"));
        assertFalse(servicio.asignarSiguiente("abc").exito());
        assertFalse(servicio.asignarSiguiente(null).exito());
        assertEquals(1, gestor.consultarFila().size());
    }

    @Test
    @DisplayName("Asignar acepta la ventanilla escrita de otra forma (v2 → V02)")
    void asignarAceptaLaVentanillaEscritaDeOtraForma() {
        servicio.registrar();

        ResultadoOperacion resultado = servicio.asignarSiguiente("v2");

        assertTrue(resultado.exito());
        assertTrue(resultado.mensaje().contains("V02"));
    }
}