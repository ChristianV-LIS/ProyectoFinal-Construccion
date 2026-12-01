package persistencia;

import dominio.GestorTurnos;
import dominio.Turno;
import java.util.List;

public interface RepositorioTurnos {

    void guardar(List<Turno> turnos, long ultimaSecuencia) throws PersistenciaException;

    void cargarEn(GestorTurnos gestor) throws PersistenciaException;
}
