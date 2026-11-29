package dominio;

import java.util.List;

/** La ventanilla solicitada no es una de las predefinidas. */
public class VentanillaInexistenteException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    /**
     * @param ventanillaId  identificador recibido (puede ser {@code null})
     * @param disponibles   identificadores válidos, para orientar al operador
     */
    public VentanillaInexistenteException(String ventanillaId, List<String> disponibles) {
        super("La ventanilla '" + ventanillaId + "' no existe. Ventanillas válidas: "
                + String.join(", ", disponibles) + ".");
    }
}
