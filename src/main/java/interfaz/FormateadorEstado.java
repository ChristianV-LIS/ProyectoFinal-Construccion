package interfaz;

import dominio.EstadoTurno;
import java.awt.Color;

/**
 * Formatea los estados de los turnos a texto visible y proporciona
 * colores de apoyo visual (nunca como único indicador, RNF-U03).
 */
public final class FormateadorEstado {

    private FormateadorEstado() {}

    public static String formatear(EstadoTurno estado) {
        if (estado == null) {
            return "Desconocido";
        }
        return estado.getEtiqueta();
    }

    public static String formatearTexto(String estadoTexto) {
        if (estadoTexto == null || estadoTexto.isBlank()) {
            return "Desconocido";
        }
        for (EstadoTurno e : EstadoTurno.values()) {
            if (e.name().equalsIgnoreCase(estadoTexto.trim())
                    || e.getEtiqueta().equalsIgnoreCase(estadoTexto.trim())) {
                return e.getEtiqueta();
            }
        }
        return estadoTexto;
    }

    /** Color suave de apoyo para la interfaz gráfica. */
    public static Color colorApoyo(String estadoTexto) {
        String normalizado = formatearTexto(estadoTexto);
        return switch (normalizado) {
            case "En espera" -> new Color(255, 248, 220);   // Amarillo suave
            case "En atención" -> new Color(224, 242, 254); // Azul suave
            case "Atendido" -> new Color(220, 252, 231);    // Verde suave
            case "Cancelado" -> new Color(254, 226, 226);   // Rojo suave
            default -> Color.WHITE;
        };
    }
}