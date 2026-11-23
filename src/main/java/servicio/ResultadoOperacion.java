package servicio;

/** Respuesta de cada operación para la pantalla */
public record ResultadoOperacion(boolean exito, String mensaje, String turnoId) {

    public static ResultadoOperacion exito(String mensaje, String turnoId) {
        return new ResultadoOperacion(true, mensaje, turnoId);
    }

    public static ResultadoOperacion error(String mensaje) {
        return new ResultadoOperacion(false, mensaje, null);
    }
}