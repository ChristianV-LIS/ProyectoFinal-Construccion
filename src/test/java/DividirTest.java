import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DividirTest {
    @Test void divisionConDecimales() { assertEquals(2.5, Main.dividir(5, 2), 0.001); }
    @Test void divisionConNegativos() { assertEquals(-2.0, Main.dividir(-6, 3), 0.001); }
    @Test void divisionEntreCeroLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> Main.dividir(5, 0));
    }
}