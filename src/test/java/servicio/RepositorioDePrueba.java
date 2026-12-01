package servicio;

import dominio.GestorTurnos;
import dominio.Turno;
import java.util.List;
import persistencia.PersistenciaException;
import persistencia.RepositorioTurnos;

class RepositorioDePrueba implements RepositorioTurnos {

    private List<Turno> turnosGuardados = List.of();
    private long secuenciaGuardada;
    private int vecesGuardado;
    private boolean fallarAlGuardar;

    void setFallarAlGuardar(boolean fallarAlGuardar) {
        this.fallarAlGuardar = fallarAlGuardar;
    }

    int vecesGuardado() {
        return vecesGuardado;
    }

    List<Turno> turnosGuardados() {
        return turnosGuardados;
    }

    long secuenciaGuardada() {
        return secuenciaGuardada;
    }

    @Override
    public void guardar(List<Turno> turnos, long ultimaSecuencia) throws PersistenciaException {
        if (fallarAlGuardar) {
            throw new PersistenciaException("Fallo de escritura simulado.");
        }
        turnosGuardados = turnos.stream().map(Turno::copiar).toList();
        secuenciaGuardada = ultimaSecuencia;
        vecesGuardado++;
    }

    @Override
    public void cargarEn(GestorTurnos gestor) {
        gestor.restaurar(turnosGuardados, secuenciaGuardada);
    }
}
