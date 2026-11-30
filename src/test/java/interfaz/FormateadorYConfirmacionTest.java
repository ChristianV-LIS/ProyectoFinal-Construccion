package interfaz;

import static org.junit.jupiter.api.Assertions.*;

import aplicacion.ConsultaTurnos;
import aplicacion.ServicioTurnos;
import dominio.EstadoTurno;
import dominio.GestorTurnos;
import java.awt.GraphicsEnvironment;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import persistencia.RepositorioEnMemoria;
import persistencia.ValidadorEntradas;

class FormateadorYConfirmacionTest {

    @Test
    void formateaTodosLosEstadosVisibles() {
        assertEquals("En espera", FormateadorEstado.formatear(EstadoTurno.EN_ESPERA));
        assertEquals("En atención", FormateadorEstado.formatear(EstadoTurno.EN_ATENCION));
        assertEquals("Atendido", FormateadorEstado.formatear(EstadoTurno.ATENDIDO));
        assertEquals("Cancelado", FormateadorEstado.formatear(EstadoTurno.CANCELADO));
        assertEquals("Desconocido", FormateadorEstado.formatear(null));
    }

    @Test
    void cancelarRespetaConfirmadorCuandoRespondeNoYCuandoRespondeSi() {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "Requiere entorno gráfico para instanciar JFrame");

        GestorTurnos gestor = new GestorTurnos();
        ServicioTurnos servicio = new ServicioTurnos(gestor, new RepositorioEnMemoria(), new ValidadorEntradas());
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
}