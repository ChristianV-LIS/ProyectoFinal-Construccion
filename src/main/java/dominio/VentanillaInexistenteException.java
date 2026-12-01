package dominio;

import java.util.List;

public class VentanillaInexistenteException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public VentanillaInexistenteException(String ventanillaId, List<String> disponibles) {
        super("La ventanilla '" + ventanillaId + "' no existe. Ventanillas válidas: "
                + String.join(", ", disponibles) + ".");
    }
}
