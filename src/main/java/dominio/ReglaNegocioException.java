package dominio;

/**
 * Excepción base de todas las violaciones de reglas de negocio del dominio.
 */
public class ReglaNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje explicación de la regla violada, dirigida al operador
     */
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
