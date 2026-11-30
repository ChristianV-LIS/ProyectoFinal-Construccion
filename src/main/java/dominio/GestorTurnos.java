package dominio;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Núcleo del dominio: administra la cola única FIFO y las tres ventanillas.
 */
public class GestorTurnos {

    /** Ventanillas predefinidas*/
    public static final List<String> VENTANILLAS = List.of("V01", "V02", "V03");

    private static final String PREFIJO_ID = "T";
    private static final Comparator<Turno> POR_SECUENCIA = Comparator.comparingLong(Turno::getSecuencia);

    private final Clock reloj;
    private List<Turno> turnos = new ArrayList<>();
    private long ultimaSecuencia;

    /** Crea un gestor vacío que usa el reloj del sistema. */
    public GestorTurnos() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Crea un gestor vacío con el reloj indicado.
     *
     * @param reloj fuente de la fecha y hora de registro
     */
    public GestorTurnos(Clock reloj) {
        this.reloj = Objects.requireNonNull(reloj, "reloj");
    }

    /**
     * Registra un turno nuevo al final de la fila.
     *
     * @return copia del turno creado, En espera y sin ventanilla
     */
    public Turno registrarTurno() {
        long secuencia = ultimaSecuencia + 1;
        Turno turno = new Turno(generarId(secuencia), secuencia, LocalDateTime.now(reloj));
        turnos.add(turno);
        ultimaSecuencia = secuencia;
        return turno.copiar();
    }

    /**
     * Turnos En espera en orden FIFO.
     *
     * @return copias ordenadas por secuencia ascendente
     */
    public List<Turno> consultarFila() {
        return turnos.stream()
                .filter(Turno::estaEnEspera)
                .sorted(POR_SECUENCIA)
                .map(Turno::copiar)
                .toList();
    }

    /**
     * Estado de las tres ventanillas, calculado a partir de los turnos En atención.
     *
     * @return una {@link Ventanilla} por cada id de {@link #VENTANILLAS}, en ese orden
     */
    public List<Ventanilla> consultarVentanillas() {
        return VENTANILLAS.stream()
                .map(id -> new Ventanilla(id, buscarTurnoEnAtencion(id).map(Turno::copiar)))
                .toList();
    }

    /**
     * Asigna a la ventanilla el turno En espera más antiguo e inicia su atención
     * @param ventanillaId ventanilla que solicita turno
     * @return copia del turno asignado, ya En atención
     * @throws VentanillaInexistenteException si la ventanilla no existe
     * @throws VentanillaOcupadaException     si la ventanilla ya atiende un turno
     * @throws SinTurnosEnEsperaException     si la fila está vacía
     */
    public Turno asignarSiguiente(String ventanillaId) {
        validarVentanillaExiste(ventanillaId);
        buscarTurnoEnAtencion(ventanillaId).ifPresent(actual -> {
            throw new VentanillaOcupadaException(ventanillaId, actual.getId());
        });
        Turno siguiente = turnos.stream()
                .filter(Turno::estaEnEspera)
                .min(POR_SECUENCIA)
                .orElseThrow(SinTurnosEnEsperaException::new);

        siguiente.iniciarAtencion(ventanillaId);
        return siguiente.copiar();
    }

    /**
     * Finaliza la atención vigente en la ventanilla y la deja libre.
     *
     * @param ventanillaId ventanilla donde termina la atención
     * @return copia del turno ya Atendido
     * @throws VentanillaInexistenteException si la ventanilla no existe
     * @throws VentanillaLibreException       si la ventanilla no tiene turno en atención
     */
    public Turno finalizarAtencion(String ventanillaId) {
        validarVentanillaExiste(ventanillaId);
        Turno enAtencion = buscarTurnoEnAtencion(ventanillaId)
                .orElseThrow(() -> new VentanillaLibreException(ventanillaId));

        enAtencion.finalizar();
        return enAtencion.copiar();
    }

    /**
     * Cancela un turno que sigue En espera; permanece en el historial.
     *
     * @param turnoId identificador del turno
     * @return copia del turno ya Cancelado
     * @throws TurnoNoEncontradoException si no existe un turno con ese id
     * @throws TurnoNoCancelableException si el turno no está En espera
     */
    public Turno cancelarTurno(String turnoId) {
        Turno turno = turnos.stream()
                .filter(t -> t.getId().equals(turnoId))
                .findFirst()
                .orElseThrow(() -> new TurnoNoEncontradoException(turnoId));

        turno.cancelar(); // valida el estado antes de modificarlo
        return turno.copiar();
    }

    /**
     * Todos los turnos registrados, sea cual sea su estado.
     *
     * @return copias ordenadas por secuencia ascendente
     */
    public List<Turno> consultarHistorial() {
        return turnos.stream()
                .sorted(POR_SECUENCIA)
                .map(Turno::copiar)
                .toList();
    }

    /**
     * Copia de los turnos para guardarlos o respaldarlos. Junto con
     * {@link #getUltimaSecuencia()} describe el estado completo del gestor.
     *
     * @return copias de todos los turnos, ordenadas por secuencia
     */
    public List<Turno> exportar() {
        return consultarHistorial();
    }

    /** @return última secuencia asignada; los ids y secuencias no se reutilizan (RF-11) */
    public long getUltimaSecuencia() {
        return ultimaSecuencia;
    }

    /**
     * Reemplaza el estado del gestor, por ejemplo al cargar datos guardados o
     * al revertir una operación cuyo guardado falló.
     *
     * @param turnosRestaurados turnos a adoptar
     * @param ultimaSecuencia   última secuencia usada; no puede ser menor que la mayor de los turnos
     * @throws IllegalArgumentException si la lista es nula, contiene nulos o la secuencia es incoherente
     */
    public void restaurar(List<Turno> turnosRestaurados, long ultimaSecuencia) {
        if (turnosRestaurados == null || turnosRestaurados.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("La lista de turnos es nula o contiene turnos nulos.");
        }
        long mayorSecuencia = turnosRestaurados.stream().mapToLong(Turno::getSecuencia).max().orElse(0);
        if (ultimaSecuencia < mayorSecuencia) {
            throw new IllegalArgumentException("La última secuencia (" + ultimaSecuencia
                    + ") es menor que la mayor secuencia de los turnos (" + mayorSecuencia + ").");
        }
        List<Turno> copias = new ArrayList<>();
        turnosRestaurados.forEach(t -> copias.add(t.copiar()));

        this.turnos = copias;
        this.ultimaSecuencia = ultimaSecuencia;
    }

    // ---------------------------------------------------------------- auxiliares

    private static String generarId(long secuencia) {
        return String.format("%s%03d", PREFIJO_ID, secuencia);
    }

    private void validarVentanillaExiste(String ventanillaId) {
        // List.of(...).contains(null) lanza NPE, por eso se comprueba null aparte.
        if (ventanillaId == null || !VENTANILLAS.contains(ventanillaId)) {
            throw new VentanillaInexistenteException(ventanillaId, VENTANILLAS);
        }
    }

    private Optional<Turno> buscarTurnoEnAtencion(String ventanillaId) {
        return turnos.stream()
                .filter(Turno::estaEnAtencion)
                .filter(t -> ventanillaId.equals(t.getVentanillaAsignada()))
                .findFirst();
    }
}
