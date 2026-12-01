package servicio;

import dominio.Turno;

public final class CatalogoMensajes {

    private CatalogoMensajes() {
    }

    public static String turnoRegistrado(Turno turno) {
        return "Turno " + turno.getId() + " registrado. Quedó en espera.";
    }

    public static String turnoAsignado(Turno turno) {
        return "Turno " + turno.getId() + " asignado a " + turno.getVentanillaAsignada()
                + ". Ya está en atención.";
    }

    public static String atencionFinalizada(Turno turno) {
        return "Atención del turno " + turno.getId() + " finalizada. " + turno.getVentanillaAsignada()
                + " quedó libre: pulsa \"Asignar siguiente\" para pasar a la siguiente persona.";
    }

    public static String turnoCancelado(Turno turno) {
        return "Turno " + turno.getId() + " cancelado. Sigue visible en el historial.";
    }

    public static String errorAlGuardar(Exception causa) {
        return "No se pudo guardar el cambio, así que no se aplicó. " + causa.getMessage();
    }

    public static String preguntaCancelacion(String turnoTexto) {
        return "¿Seguro que quieres cancelar el turno " + turnoTexto + "? Esta acción no se puede deshacer.";
    }

    public static String cancelacionDescartada() {
        return "No se canceló ningún turno.";
    }
}
