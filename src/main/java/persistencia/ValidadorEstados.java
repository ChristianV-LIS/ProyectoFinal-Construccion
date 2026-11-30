package persistencia;

import dominio.EstadoTurno;
import dominio.GestorTurnos;
import dominio.Turno;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Revisa que los datos leídos del archivo respeten las reglas del sistema antes de cargarlos (RD-03).
 * Cada {@link Turno} ya valida sus datos al construirse; aquí se revisa el conjunto.
 */
public class ValidadorEstado {

    /**
     * @param turnos          turnos leídos del archivo
     * @param ultimaSecuencia última secuencia leída del archivo
     * @throws ArchivoCorruptoException si algún dato rompe una regla
     */
    public void validar(List<Turno> turnos, long ultimaSecuencia) throws ArchivoCorruptoException {
        Set<String> ids = new HashSet<>();
        Set<Long> secuencias = new HashSet<>();
        Set<String> ventanillasOcupadas = new HashSet<>();
        for (Turno turno : turnos) {
            if (!ids.add(turno.getId())) {
                throw new ArchivoCorruptoException("El turno " + turno.getId() + " está repetido.");
            }
            if (!secuencias.add(turno.getSecuencia())) {
                throw new ArchivoCorruptoException("La secuencia " + turno.getSecuencia() + " está repetida.");
            }
            if (turno.getSecuencia() > ultimaSecuencia) {
                throw new ArchivoCorruptoException(
                        "El turno " + turno.getId() + " tiene una secuencia mayor que la última registrada.");
            }
            validarVentanilla(turno, ventanillasOcupadas);
        }
    }

    private void validarVentanilla(Turno turno, Set<String> ventanillasOcupadas) throws ArchivoCorruptoException {
        String ventanilla = turno.getVentanillaAsignada();
        if (ventanilla != null && !GestorTurnos.VENTANILLAS.contains(ventanilla)) {
            throw new ArchivoCorruptoException(
                    "El turno " + turno.getId() + " tiene una ventanilla inexistente: " + ventanilla + ".");
        }
        if (turno.getEstado() == EstadoTurno.EN_ESPERA && ventanilla != null) {
            throw new ArchivoCorruptoException(
                    "El turno " + turno.getId() + " está en espera pero tiene ventanilla asignada.");
        }
        if (turno.getEstado() == EstadoTurno.EN_ATENCION) {
            if (ventanilla == null) {
                throw new ArchivoCorruptoException(
                        "El turno " + turno.getId() + " está en atención pero no tiene ventanilla.");
            }
            if (!ventanillasOcupadas.add(ventanilla)) {
                throw new ArchivoCorruptoException(
                        "La ventanilla " + ventanilla + " tiene más de un turno en atención.");
            }
        }
    }
}
