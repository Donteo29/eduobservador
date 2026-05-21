package util;

import java.util.Scanner;

/**
 * Pequeña utilidad para leer datos del teclado de forma segura.
 *
 * <p>Solo se encarga de parsear y validar la entrada; no imprime
 * mensajes al usuario. Quien llame este método debe mostrar
 * el mensaje de solicitud antes de llamarlo.</p>
 */
public final class InputUtil {

    /** No se puede instanciar; todos sus métodos son estáticos. */
    private InputUtil() { }

    /**
     * Lee una línea del scanner e intenta convertirla a entero.
     * Si el usuario escribe algo que no sea un número, devuelve {@code -1}
     * para que la vista lo maneje sin lanzar excepciones.
     *
     * @param sc El scanner activo desde el que se leerá.
     * @return El número entero leído, o {@code -1} si la entrada no era válida.
     */
    public static int leerEntero(Scanner sc) {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
