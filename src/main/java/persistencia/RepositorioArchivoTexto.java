package persistencia;

import dominio.EstadoTurno;
import dominio.GestorTurnos;
import dominio.Turno;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// formato del archivo:
//   SGT v1
//   ultimaSecuencia=3
//   T001;1;2026-11-13T10:00:05;ATENDIDO;V01
//   T002;2;2026-11-13T10:01:10;EN_ESPERA;
// lo hicimos en texto plano para no meter librerias y poder revisarlo a mano
public class RepositorioArchivoTexto implements RepositorioTurnos {

    static final String ENCABEZADO = "SGT v1";
    private static final String PREFIJO_SECUENCIA = "ultimaSecuencia=";
    private static final String SEPARADOR = ";";
    private static final int CAMPOS_POR_TURNO = 5;
    private static final int PRIMERA_LINEA_DE_TURNOS = 2;

    private final Path rutaArchivo;
    private final ValidadorEstado validador;

    public RepositorioArchivoTexto(Path rutaArchivo) {
        this(rutaArchivo, new ValidadorEstado());
    }

    public RepositorioArchivoTexto(Path rutaArchivo, ValidadorEstado validador) {
        this.rutaArchivo = Objects.requireNonNull(rutaArchivo, "rutaArchivo").toAbsolutePath();
        this.validador = Objects.requireNonNull(validador, "validador");
    }

    @Override
    // se escribe primero en un temporal y luego se mueve encima del original,
    // asi si algo falla a la mitad el archivo anterior sigue completo
    public void guardar(List<Turno> turnos, long ultimaSecuencia) throws PersistenciaException {
        Path temporal = null;
        try {
            Path carpeta = rutaArchivo.getParent();
            Files.createDirectories(carpeta);
            temporal = Files.createTempFile(carpeta, "turnos", ".tmp");
            Files.write(temporal, aLineas(turnos, ultimaSecuencia), StandardCharsets.UTF_8);
            moverSobreOriginal(temporal);
        } catch (IOException e) {
            borrarSiExiste(temporal);
            throw new PersistenciaException("No se pudo escribir el archivo " + rutaArchivo.getFileName() + ".", e);
        }
    }

    @Override
    // si el archivo esta dañado no se carga nada ni se sobrescribe, solo se avisa (RD-03)
    public void cargarEn(GestorTurnos gestor) throws PersistenciaException {
        if (Files.notExists(rutaArchivo)) {
            return;
        }
        List<String> lineas;
        try {
            lineas = Files.readAllLines(rutaArchivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer el archivo " + rutaArchivo.getFileName() + ".", e);
        }
        long ultimaSecuencia = leerUltimaSecuencia(lineas);
        List<Turno> turnos = leerTurnos(lineas);
        validador.validar(turnos, ultimaSecuencia);
        try {
            gestor.restaurar(turnos, ultimaSecuencia);
        } catch (IllegalArgumentException e) {
            throw new ArchivoCorruptoException(e.getMessage(), e);
        }
    }

    private List<String> aLineas(List<Turno> turnos, long ultimaSecuencia) {
        List<String> lineas = new ArrayList<>();
        lineas.add(ENCABEZADO);
        lineas.add(PREFIJO_SECUENCIA + ultimaSecuencia);
        for (Turno turno : turnos) {
            String ventanilla = turno.getVentanillaAsignada() == null ? "" : turno.getVentanillaAsignada();
            lineas.add(String.join(SEPARADOR,
                    turno.getId(),
                    String.valueOf(turno.getSecuencia()),
                    turno.getFechaHoraRegistro().toString(),
                    turno.getEstado().name(),
                    ventanilla));
        }
        return lineas;
    }

    private long leerUltimaSecuencia(List<String> lineas) throws ArchivoCorruptoException {
        if (lineas.size() < PRIMERA_LINEA_DE_TURNOS || !ENCABEZADO.equals(lineas.get(0))
                || !lineas.get(1).startsWith(PREFIJO_SECUENCIA)) {
            throw new ArchivoCorruptoException("El archivo de turnos no tiene el encabezado esperado.");
        }
        try {
            long ultimaSecuencia = Long.parseLong(lineas.get(1).substring(PREFIJO_SECUENCIA.length()));
            if (ultimaSecuencia < 0) {
                throw new ArchivoCorruptoException("La última secuencia no puede ser negativa.");
            }
            return ultimaSecuencia;
        } catch (NumberFormatException e) {
            throw new ArchivoCorruptoException("La línea 2 no tiene una secuencia válida.", e);
        }
    }

    private List<Turno> leerTurnos(List<String> lineas) throws ArchivoCorruptoException {
        List<Turno> turnos = new ArrayList<>();
        for (int i = PRIMERA_LINEA_DE_TURNOS; i < lineas.size(); i++) {
            if (!lineas.get(i).isBlank()) {
                turnos.add(leerTurno(lineas.get(i), i + 1));
            }
        }
        return turnos;
    }

    private Turno leerTurno(String linea, int numeroLinea) throws ArchivoCorruptoException {
        // el -1 es para que no se pierda el ultimo campo cuando esta vacio (turno sin ventanilla)
        String[] campos = linea.split(SEPARADOR, -1);
        if (campos.length != CAMPOS_POR_TURNO) {
            throw new ArchivoCorruptoException(
                    "La línea " + numeroLinea + " no tiene " + CAMPOS_POR_TURNO + " campos.");
        }
        try {
            String ventanilla = campos[4].isEmpty() ? null : campos[4];
            return new Turno(
                    campos[0],
                    Long.parseLong(campos[1]),
                    LocalDateTime.parse(campos[2]),
                    EstadoTurno.valueOf(campos[3]),
                    ventanilla);
        } catch (IllegalArgumentException | NullPointerException | DateTimeException e) {
            throw new ArchivoCorruptoException("La línea " + numeroLinea + " tiene datos inválidos.", e);
        }
    }

    private void moverSobreOriginal(Path temporal) throws IOException {
        try {
            Files.move(temporal, rutaArchivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        // algunos sistemas de archivos no dejan mover de forma atomica, entonces se mueve normal
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporal, rutaArchivo, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void borrarSiExiste(Path temporal) {
        if (temporal == null) {
            return;
        }
        try {
            Files.deleteIfExists(temporal);
        } catch (IOException ignorada) {
        }
    }
}
