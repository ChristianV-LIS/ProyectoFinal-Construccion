package persistencia;

/** El archivo existe pero no se puede interpretar o rompe una regla (RD-03). */
public class ArchivoCorruptoException extends PersistenciaException {

    private static final long serialVersionUID = 1L;

    public ArchivoCorruptoException(String mensaje) {
        super(mensaje);
    }

    public ArchivoCorruptoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
