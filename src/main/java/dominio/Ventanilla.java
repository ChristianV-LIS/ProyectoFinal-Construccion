package dominio;

import java.util.Objects;
import java.util.Optional;

public record Ventanilla(String id, Optional<Turno> turnoActual) {

    public Ventanilla {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(turnoActual, "turnoActual");
    }

    public boolean estaLibre() {
        return turnoActual.isEmpty();
    }
}
