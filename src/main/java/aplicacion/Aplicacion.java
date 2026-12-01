package aplicacion;

import dominio.GestorTurnos;
import interfaz.ConfirmadorDialogo;
import interfaz.PantallaPrincipal;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import persistencia.PersistenciaException;
import persistencia.RepositorioArchivoTexto;
import persistencia.RepositorioTurnos;
import servicio.ServicioTurnos;
import validacion.ValidadorEntradas;

public class Aplicacion {

    private final Path rutaDatos;

    public Aplicacion(Path rutaDatos) {
        this.rutaDatos = Objects.requireNonNull(rutaDatos, "rutaDatos");
    }

    public PantallaPrincipal construirPantalla() throws PersistenciaException {
        RepositorioTurnos repositorio = new RepositorioArchivoTexto(rutaDatos);
        GestorTurnos gestor = new GestorTurnos();
        repositorio.cargarEn(gestor);
        ServicioTurnos servicio = new ServicioTurnos(gestor, repositorio, new ValidadorEntradas());
        return new PantallaPrincipal(servicio, new ConsultaTurnos(gestor), new ConfirmadorDialogo());
    }

    public static void main(String[] args) {
        Path ruta = args.length > 0 ? Paths.get(args[0]) : Paths.get("datos", "turnos.sgt");

        SwingUtilities.invokeLater(() -> {
            try {
                new Aplicacion(ruta).construirPantalla().setVisible(true);
            // si no se pudo leer el archivo mejor cerramos sin escribir nada para no perder los datos
            } catch (PersistenciaException e) {
                JOptionPane.showMessageDialog(null,
                        e.getMessage() + "\nRevisa o respalda el archivo " + ruta.toAbsolutePath() + ".",
                        "No se pudieron cargar los turnos", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
