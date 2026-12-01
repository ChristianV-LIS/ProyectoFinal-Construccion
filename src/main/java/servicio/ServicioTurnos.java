package servicio;

import dominio.EstadoSistema;
import dominio.GestorTurnos;
import dominio.ReglaNegocioException;
import dominio.Turno;
import java.util.function.Function;
import java.util.function.Supplier;
import persistencia.PersistenciaException;
import persistencia.RepositorioTurnos;
import validacion.EntradaInvalidaException;
import validacion.ValidadorEntradas;

public class ServicioTurnos {

    private final GestorTurnos gestor;
    private final RepositorioTurnos repositorio;
    private final ValidadorEntradas validador;

    public ServicioTurnos(GestorTurnos gestor, RepositorioTurnos repositorio, ValidadorEntradas validador) {
        this.gestor = gestor;
        this.repositorio = repositorio;
        this.validador = validador;
    }

    public ResultadoOperacion registrar() {
        return ejecutar(gestor::registrarTurno, CatalogoMensajes::turnoRegistrado);
    }

    public ResultadoOperacion asignarSiguiente(String ventanillaTexto) {
        return ejecutar(
                () -> gestor.asignarSiguiente(validador.normalizarVentanilla(ventanillaTexto)),
                CatalogoMensajes::turnoAsignado);
    }

    public ResultadoOperacion finalizar(String ventanillaTexto) {
        return ejecutar(
                () -> gestor.finalizarAtencion(validador.normalizarVentanilla(ventanillaTexto)),
                CatalogoMensajes::atencionFinalizada);
    }

    public ResultadoOperacion cancelar(String turnoTexto) {
        return ejecutar(
                () -> gestor.cancelarTurno(validador.normalizarTurnoId(turnoTexto)),
                CatalogoMensajes::turnoCancelado);
    }

    private ResultadoOperacion ejecutar(Supplier<Turno> operacion, Function<Turno, String> mensajeExito) {
        EstadoSistema estadoAnterior = gestor.exportar();
        Turno turno;
        
        try {
            turno = operacion.get();
        } catch (ReglaNegocioException | EntradaInvalidaException rechazo) {
            return ResultadoOperacion.error(rechazo.getMessage());
        }
        try {
            repositorio.guardar(gestor.exportar());
        } catch (PersistenciaException fallo) {
            gestor.restaurar(estadoAnterior);
            return ResultadoOperacion.error(CatalogoMensajes.errorAlGuardar(fallo));
        }
        return ResultadoOperacion.exito(mensajeExito.apply(turno), turno.id());
    }
}