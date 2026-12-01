package dominio;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class GestorTurnos {

    public static final List<String> VENTANILLAS = List.of("V01", "V02", "V03");

    private static final String PREFIJO_ID = "T";
    // el FIFO se ordena por la secuencia, no por el id ni por la hora (RN-02)
    private static final Comparator<Turno> POR_SECUENCIA = Comparator.comparingLong(Turno::getSecuencia);

    private final Clock reloj;
    private List<Turno> turnos = new ArrayList<>();
    private long ultimaSecuencia;

    public GestorTurnos() {
        this(Clock.systemDefaultZone());
    }

    public GestorTurnos(Clock reloj) {
        this.reloj = Objects.requireNonNull(reloj, "reloj");
    }

    public Turno registrarTurno() {
        long secuencia = ultimaSecuencia + 1;
        Turno turno = new Turno(generarId(secuencia), secuencia, LocalDateTime.now(reloj));
        turnos.add(turno);
        ultimaSecuencia = secuencia;
        return turno.copiar();
    }

    public List<Turno> consultarFila() {
        return turnos.stream()
                .filter(Turno::estaEnEspera)
                .sorted(POR_SECUENCIA)
                .map(Turno::copiar)
                .toList();
    }

    public List<Ventanilla> consultarVentanillas() {
        return VENTANILLAS.stream()
                .map(id -> new Ventanilla(id, buscarTurnoEnAtencion(id).map(Turno::copiar)))
                .toList();
    }

    // primero se valida todo y hasta el final se cambia el turno, asi un rechazo no deja nada a medias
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

    public Turno finalizarAtencion(String ventanillaId) {
        validarVentanillaExiste(ventanillaId);
        Turno enAtencion = buscarTurnoEnAtencion(ventanillaId)
                .orElseThrow(() -> new VentanillaLibreException(ventanillaId));

        enAtencion.finalizar();
        return enAtencion.copiar();
    }

    public Turno cancelarTurno(String turnoId) {
        Turno turno = turnos.stream()
                .filter(t -> t.getId().equals(turnoId))
                .findFirst()
                .orElseThrow(() -> new TurnoNoEncontradoException(turnoId));

        turno.cancelar();
        return turno.copiar();
    }

    public List<Turno> consultarHistorial() {
        return turnos.stream()
                .sorted(POR_SECUENCIA)
                .map(Turno::copiar)
                .toList();
    }

    public List<Turno> exportar() {
        return consultarHistorial();
    }

    public long getUltimaSecuencia() {
        return ultimaSecuencia;
    }

    // se usa al cargar el archivo y cuando el servicio tiene que deshacer una operacion
    public void restaurar(List<Turno> turnosRestaurados, long ultimaSecuencia) {
        if (turnosRestaurados == null || turnosRestaurados.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("La lista de turnos es nula o contiene turnos nulos.");
        }
        long mayorSecuencia = turnosRestaurados.stream().mapToLong(Turno::getSecuencia).max().orElse(0);
        // si la secuencia quedara atras se podria repetir un id que ya existe
        if (ultimaSecuencia < mayorSecuencia) {
            throw new IllegalArgumentException("La última secuencia (" + ultimaSecuencia
                    + ") es menor que la mayor secuencia de los turnos (" + mayorSecuencia + ").");
        }
        List<Turno> copias = new ArrayList<>();
        turnosRestaurados.forEach(t -> copias.add(t.copiar()));

        this.turnos = copias;
        this.ultimaSecuencia = ultimaSecuencia;
    }

    public static String generarId(long secuencia) {
        return String.format("%s%03d", PREFIJO_ID, secuencia);
    }

    private void validarVentanillaExiste(String ventanillaId) {
        // ojo: List.of(...).contains(null) truena con NPE, por eso el null se revisa antes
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
