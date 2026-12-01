package persistencia;

import dominio.GestorTurnos;
import dominio.Turno;
import java.util.List;

/** Contrato de almacenamiento. El servicio depende de esta interfaz, no del archivo (RNF-M01). */
public interface RepositorioTurnos {

    /**
     * Guarda el estado completo del gestor.
     *
     * @param turnos          todos los turnos, como los entrega {@link GestorTurnos#exportar()}
     * @param ultimaSecuencia la de {@link GestorTurnos#getUltimaSecuencia()}
     * @throws PersistenciaException si no se pudo escribir
     */
    void guardar(List<Turno> turnos, long ultimaSecuencia) throws PersistenciaException;

    /**
     * Lee los datos guardados y los carga en el gestor con {@link GestorTurnos#restaurar(List, long)}.
     *
     * @param gestor gestor que recibe los datos
     * @throws PersistenciaException si no se pudo leer o el archivo está dañado
     */
    void cargarEn(GestorTurnos gestor) throws PersistenciaException;
}
