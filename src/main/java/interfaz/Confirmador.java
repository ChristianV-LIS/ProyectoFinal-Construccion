package interfaz;

/**
 * Abstracción para solicitar confirmación al usuario antes de acciones críticas
 * (por ejemplo, cancelar un turno), permitiendo simular respuestas en pruebas.
 */
@FunctionalInterface
public interface Confirmador {
    boolean confirmar(String mensaje);
}