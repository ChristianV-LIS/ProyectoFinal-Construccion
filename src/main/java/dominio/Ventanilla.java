package dominio;

import java.util.Objects;
import java.util.Optional;

/**
 * Vista de una ventanilla en un instante dado.
 *
 * @param id          identificador: V01, V02 o V03
 * @param turnoActual turno que atiende, o vacío si está libre
 */
public record Ventanilla(String id, Optional<Turno> turnoActual) {

    public Ventanilla {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(turnoActual, "turnoActual");
    }

    /** @return {@code true} si la ventanilla no tiene ningún turno En atención */
    public boolean estaLibre() {
        return turnoActual.isEmpty();
    }
}
