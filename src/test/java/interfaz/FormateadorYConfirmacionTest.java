package interfaz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import aplicacion.ConsultaTurnos;
import dominio.EstadoTurno;
import dominio.GestorTurnos;
import java.awt.GraphicsEnvironment;
import java.nio.file.Files;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import persistencia.RepositorioArchivoTexto;
import servicio.ServicioTurnos;
import validacion.ValidadorEntradas;

class FormateadorYConfirmacionTest {

    @Test
    @DisplayName("Los cuatro estados se muestran con su texto")
    void formateaTodosLosEstadosVisibles() {
        assertEquals("En espera", FormateadorEstado.formatear(EstadoTurno.EN_ESPERA));
        assertEquals("En atención", FormateadorEstado.formatear(EstadoTurno.EN_ATENCION));
        assertEquals("Atendido", FormateadorEstado.formatear(EstadoTurno.ATENDIDO));
        assertEquals("Cancelado", FormateadorEstado.formatear(EstadoTurno.CANCELADO));
        assertEquals("Desconocido", FormateadorEstado.formatear(null));
    }

    @Test
    @DisplayName("Cancelar solo se aplica si el usuario confirma")
    void cancelarRespetaConfirmadorCuandoRespondeNoYCuandoRespondeSi() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "Requiere entorno gráfico para instanciar JFrame");

        GestorTurnos gestor = new GestorTurnos();
        ServicioTurnos servicio = new ServicioTurnos(gestor,
                new RepositorioArchivoTexto(Files.createTempDirectory("sgt").resolve("turnos.sgt")),
                new ValidadorEntradas());
        ConsultaTurnos consultas = new ConsultaTurnos(gestor);

        // Simulamos un confirmador que primero dice NO y luego SÍ
        final boolean[] respuesta = {false};
        Confirmador confirmadorSimulado = mensaje -> respuesta[0];

        PantallaPrincipal pantalla = new PantallaPrincipal(servicio, consultas, confirmadorSimulado);
        pantalla.getBtnRegistrarTurno().doClick(); // Crea T001

        // 1. Intento de cancelar con respuesta NO -> T001 sigue en espera
        pantalla.getCampoTurnoId().setText("T001");
        pantalla.getBtnCancelar().doClick();
        assertEquals(1, consultas.verFila().size(), "El turno no debe cancelarse si el usuario dice No");

        // 2. Intento de cancelar con respuesta SÍ -> T001 pasa a Cancelado
        respuesta[0] = true;
        pantalla.getCampoTurnoId().setText("T001");
        pantalla.getBtnCancelar().doClick();
        assertTrue(consultas.verFila().isEmpty(), "La fila debe quedar vacía tras confirmar cancelación");
        assertEquals("Cancelado", consultas.verHistorial().get(0).estado());
    }

    @Test
    @DisplayName("Cada ventanilla tiene sus botones y los intentos inválidos se explican")
    void cadaVentanillaTieneSusBotonesYLosIntentosInvalidosSeExplican() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "Requiere entorno gráfico para instanciar JFrame");

        GestorTurnos gestor = new GestorTurnos();
        ServicioTurnos servicio = new ServicioTurnos(gestor,
                new RepositorioArchivoTexto(Files.createTempDirectory("sgt").resolve("turnos.sgt")),
                new ValidadorEntradas());
        ConsultaTurnos consultas = new ConsultaTurnos(gestor);
        PantallaPrincipal pantalla = new PantallaPrincipal(servicio, consultas, mensaje -> true);
        pantalla.getBtnRegistrarTurno().doClick();
        pantalla.getBtnRegistrarTurno().doClick();

        // CV-01: asignar desde V02 entrega T001 a V02
        pantalla.getBtnAsignarSiguiente("V02").doClick();
        assertEquals("T001", consultas.verVentanillas().get(1).turnoId());

        // CV-02: con V02 ocupada se rechaza y se explica
        pantalla.getBtnAsignarSiguiente("V02").doClick();
        assertTrue(pantalla.getAreaMensajes().getText().contains("ocupada"));
        assertEquals(1, consultas.verFila().size());

        // RF-07: finalizar en una ventanilla libre se rechaza
        pantalla.getBtnFinalizar("V01").doClick();
        assertTrue(pantalla.getAreaMensajes().getText().contains("V01"));

        // El cajero de V02 finaliza: queda libre y nadie pasa solo
        pantalla.getBtnFinalizar("V02").doClick();
        assertTrue(consultas.verVentanillas().get(1).libre());
        assertEquals(1, consultas.verFila().size(), "Finalizar no debe pasar al siguiente automáticamente");
    }

    @Test
    @DisplayName("Cancelar con el campo vacío avisa el error sin pedir confirmación")
    void cancelarConCampoVacioNoPideConfirmacion() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "Requiere entorno gráfico para instanciar JFrame");

        GestorTurnos gestor = new GestorTurnos();
        ServicioTurnos servicio = new ServicioTurnos(gestor,
                new RepositorioArchivoTexto(Files.createTempDirectory("sgt").resolve("turnos.sgt")),
                new ValidadorEntradas());
        final boolean[] preguntoConfirmacion = {false};
        PantallaPrincipal pantalla = new PantallaPrincipal(servicio, new ConsultaTurnos(gestor), mensaje -> {
            preguntoConfirmacion[0] = true;
            return true;
        });

        pantalla.getCampoTurnoId().setText("   ");
        pantalla.getBtnCancelar().doClick();

        assertFalse(preguntoConfirmacion[0], "No debe pedir confirmación si no hay ID");
        assertTrue(pantalla.getAreaMensajes().getText().contains("ID del turno"));
    }
}
