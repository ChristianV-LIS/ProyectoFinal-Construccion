public class Main {
    public static void main(String[] args) {
        System.out.println("Hola, mundo!");
        System.out.println("2 + 3 = " + sumar(2, 3));
    }

    /**
     * Suma dos números enteros.
     *
     * @param a primer sumando
     * @param b segundo sumando
     * @return la suma de a y b
     */
    public static int sumar(int a, int b) {
        return a + b;
    }

    public static double dividir(int a, int b) {
    if (b == 0) {
        throw new IllegalArgumentException("El divisor no puede ser 0");
    }
    return (double) a / b;
}
}


