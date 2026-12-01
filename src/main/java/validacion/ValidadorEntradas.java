package validacion;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ValidadorEntradas {

    private static final int LONGITUD_MAXIMA = 12;
    // la T y los ceros de adelante son opcionales: T001, t1 y 1 se toman como T001
    private static final Pattern FORMATO_TURNO = Pattern.compile("T?0*(\\d{1,9})");
    // igual con la ventanilla: V01, v1 y 1 son V01. si existe o no lo revisa el dominio
    private static final Pattern FORMATO_VENTANILLA = Pattern.compile("V?0*(\\d{1,2})");

    public String normalizarTurnoId(String texto) {
        String limpio = limpiar(texto, "Escribe el ID del turno, por ejemplo T001.");
        Matcher coincidencia = FORMATO_TURNO.matcher(limpio);
        if (!coincidencia.matches()) {
            throw new EntradaInvalidaException("\"" + limpio + "\" no es un ID de turno válido. Usa el formato T001.");
        }
        return String.format(Locale.ROOT, "T%03d", Long.parseLong(coincidencia.group(1)));
    }

    public String normalizarVentanilla(String texto) {
        String limpio = limpiar(texto, "Selecciona una ventanilla.");
        Matcher coincidencia = FORMATO_VENTANILLA.matcher(limpio);
        if (!coincidencia.matches()) {
            throw new EntradaInvalidaException("\"" + limpio + "\" no es una ventanilla válida. Usa V01, V02 o V03.");
        }
        return String.format(Locale.ROOT, "V%02d", Integer.parseInt(coincidencia.group(1)));
    }

    private String limpiar(String texto, String mensajeSiVacio) {
        if (texto == null || texto.isBlank()) {
            throw new EntradaInvalidaException(mensajeSiVacio);
        }
        String limpio = texto.strip().toUpperCase(Locale.ROOT);
        if (limpio.length() > LONGITUD_MAXIMA) {
            throw new EntradaInvalidaException("El texto escrito es demasiado largo.");
        }
        return limpio;
    }
}
