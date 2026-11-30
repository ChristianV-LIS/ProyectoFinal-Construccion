package persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dominio.EstadoTurno;
import dominio.GestorTurnos;
import dominio.Turno;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pruebas de {@link RepositorioArchivoTexto}: guardar, cargar y archivos dañados. */
class RepositorioArchivoTextoTest {

    private static final LocalDateTime FECHA = LocalDateTime.of(2026, 11, 29, 10, 0, 5);

    @TempDir
    Path carpeta;

    @Test
    @DisplayName("Sin archivo, el gestor arranca vacío")
    void sinArchivoSeArrancaVacio() throws Exception {
        GestorTurnos gestor = new GestorTurnos();

        new RepositorioArchivoTexto(carpeta.resolve("turnos.sgt")).cargarEn(gestor);

        assertTrue(gestor.exportar().isEmpty());
        assertEquals(0, gestor.getUltimaSecuencia());
    }

    @Test
    @DisplayName("Guardar y cargar conserva los cuatro estados, la ventanilla y la secuencia")
    void guardarYCargarConservaLosCuatroEstados() throws Exception {
        List<Turno> turnos = List.of(
                new Turno("T001", 1, FECHA, EstadoTurno.ATENDIDO, "V01"),
                new Turno("T002", 2, FECHA, EstadoTurno.EN_ATENCION, "V02"),
                new Turno("T003", 3, FECHA, EstadoTurno.CANCELADO, null),
                new Turno("T004", 4, FECHA, EstadoTurno.EN_ESPERA, null));
        Path archivo = carpeta.resolve("turnos.sgt");

        new RepositorioArchivoTexto(archivo).guardar(turnos, 5);
        GestorTurnos gestor = new GestorTurnos();
        new RepositorioArchivoTexto(archivo).cargarEn(gestor);

        assertEquals(turnos, gestor.exportar());
        assertEquals(5, gestor.getUltimaSecuencia());
    }

    @Test
    @DisplayName("Un archivo dañado se reporta y no se sobrescribe ni se carga")
    void archivoDanadoSeReportaYNoSeSobrescribe() throws Exception {
        Path archivo = carpeta.resolve("turnos.sgt");
        String contenidoDanado = "SGT v1\nultimaSecuencia=2\nT001;1;no-es-fecha;EN_ESPERA;\n";
        Files.writeString(archivo, contenidoDanado);
        GestorTurnos gestor = new GestorTurnos();

        assertThrows(ArchivoCorruptoException.class, () -> new RepositorioArchivoTexto(archivo).cargarEn(gestor));
        assertEquals(contenidoDanado, Files.readString(archivo));
        assertTrue(gestor.exportar().isEmpty());
    }

    @Test
    @DisplayName("Un archivo sin encabezado se reporta")
    void archivoSinEncabezadoSeReporta() throws Exception {
        Path archivo = carpeta.resolve("turnos.sgt");
        Files.writeString(archivo, "cualquier cosa\n");

        assertThrows(ArchivoCorruptoException.class,
                () -> new RepositorioArchivoTexto(archivo).cargarEn(new GestorTurnos()));
    }

    @Test
    @DisplayName("Una línea con campos de más o de menos se reporta")
    void lineaConCamposIncorrectosSeReporta() throws Exception {
        Path archivo = carpeta.resolve("turnos.sgt");
        Files.writeString(archivo, "SGT v1\nultimaSecuencia=1\nT001;1;2026-11-29T10:00\n");

        assertThrows(ArchivoCorruptoException.class,
                () -> new RepositorioArchivoTexto(archivo).cargarEn(new GestorTurnos()));
    }

    @Test
    @DisplayName("Dos turnos en atención en la misma ventanilla se reportan")
    void archivoConDosTurnosEnLaMismaVentanillaSeReporta() throws Exception {
        Path archivo = carpeta.resolve("turnos.sgt");
        Files.writeString(archivo, "SGT v1\nultimaSecuencia=2\n"
                + "T001;1;2026-11-29T10:00;EN_ATENCION;V01\n"
                + "T002;2;2026-11-29T10:01;EN_ATENCION;V01\n");

        assertThrows(ArchivoCorruptoException.class,
                () -> new RepositorioArchivoTexto(archivo).cargarEn(new GestorTurnos()));
    }

    @Test
    @DisplayName("Si no se puede escribir se lanza PersistenciaException y no queda archivo")
    void siNoSePuedeEscribirSeLanzaPersistenciaException() throws Exception {
        Path noEsCarpeta = Files.writeString(carpeta.resolve("archivo-normal"), "x");
        RepositorioArchivoTexto repositorio = new RepositorioArchivoTexto(noEsCarpeta.resolve("turnos.sgt"));

        assertThrows(PersistenciaException.class, () -> repositorio.guardar(List.of(), 0));
    }

    @Test
    @DisplayName("Guardar dos veces reemplaza el archivo y no deja temporales")
    void guardarReemplazaSinDejarTemporales() throws Exception {
        Path archivo = carpeta.resolve("turnos.sgt");
        RepositorioArchivoTexto repositorio = new RepositorioArchivoTexto(archivo);

        repositorio.guardar(List.of(new Turno("T001", 1, FECHA)), 1);
        repositorio.guardar(List.of(), 1);

        try (var archivos = Files.list(carpeta)) {
            assertEquals(List.of(archivo), archivos.toList());
        }
    }
}
