package aplicacion;

import dominio.GestorTurnos;
import interfaz.ConfirmadorDialogo;
import interfaz.PantallaPrincipal;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import javax.swing.SwingUtilities;
import persistencia.RepositorioArchivoJson;
import persistencia.RepositorioTurnos;
import persistencia.ValidadorEntradas;

/**
 * Punto de entrada de la aplicación: ensambla todas las capas e inicia la interfaz.
 */
public class Aplicacion {

    private final Path rutaDatos;

    public Aplicacion(Path rutaDatos) {
        this.rutaDatos = Objects.requireNonNull(rutaDatos, "rutaDatos");
    }

    /**
     * Construye y conecta los componentes del sistema, cargando el estado inicial.
     */
    public PantallaPrincipal construirPantalla() {
        RepositorioTurnos repositorio = new RepositorioArchivoJson(rutaDatos);
        GestorTurnos gestor = new GestorTurnos();
        ValidadorEntradas validador = new ValidadorEntradas();
        ServicioTurnos servicio = new ServicioTurnos(gestor, repositorio, validador);

        ResultadoOperacion cargaInicial = servicio.iniciar();

        ConsultaTurnos consultas = new ConsultaTurnos(gestor);
        PantallaPrincipal pantalla = new PantallaPrincipal(
                servicio,
                consultas,
                new ConfirmadorDialogo()
        );

        if (!cargaInicial.exito()) {
            pantalla.getAreaMensajes().setText(cargaInicial.mensaje());
        }
        return pantalla;
    }

    public static void main(String[] args) {
        Path ruta = args.length > 0
                ? Paths.get(args[0])
                : Paths.get("datos", "turnos.json");

        SwingUtilities.invokeLater(() -> {
            Aplicacion app = new Aplicacion(ruta);
            PantallaPrincipal pantalla = app.construirPantalla();
            pantalla.setVisible(true);
        });
    }
}