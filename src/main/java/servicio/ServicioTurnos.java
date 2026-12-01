package servicio;

import dominio.GestorTurnos;
import dominio.ReglaNegocioException;
import dominio.Turno;
import java.util.List;
import java.util.Objects;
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
        this.gestor = Objects.requireNonNull(gestor, "gestor");
        this.repositorio = Objects.requireNonNull(repositorio, "repositorio");
        this.validador = Objects.requireNonNull(validador, "validador");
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

    // las 4 operaciones pasan por aqui: se guarda una copia, se aplica el cambio y se guarda en el archivo.
    // si guardar falla se regresa a la copia, para no decir que funciono cuando no se guardo (RD-02)
    private ResultadoOperacion ejecutar(Supplier<Turno> operacion, Function<Turno, String> mensajeExito) {
        List<Turno> turnosAntes = gestor.exportar();
        long secuenciaAntes = gestor.getUltimaSecuencia();
        Turno turno;
        try {
            turno = operacion.get();
        } catch (ReglaNegocioException | EntradaInvalidaException rechazo) {
            return ResultadoOperacion.error(rechazo.getMessage());
        }
        try {
            repositorio.guardar(gestor.exportar(), gestor.getUltimaSecuencia());
        } catch (PersistenciaException fallo) {
            gestor.restaurar(turnosAntes, secuenciaAntes);
            return ResultadoOperacion.error(CatalogoMensajes.errorAlGuardar(fallo));
        }
        return ResultadoOperacion.exito(mensajeExito.apply(turno), turno.getId());
    }
}
