package judicial.ui;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Lectura de datos por teclado con validación. */
public class Consola {

    /** Se lanza cuando se acaba la entrada (por ejemplo, si se cierra la terminal). */
    public static class FinDeEntrada extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private final Scanner scanner = new Scanner(System.in);

    public String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!scanner.hasNextLine()) {
                throw new FinDeEntrada();
            }
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("  Este dato es obligatorio.");
        }
    }

    /** Permite dejar el dato vacío (retorna cadena vacía). */
    public String leerOpcional(String mensaje) {
        System.out.print(mensaje);
        if (!scanner.hasNextLine()) {
            throw new FinDeEntrada();
        }
        return scanner.nextLine().trim();
    }

    public int leerEntero(String mensaje, int minimo, int maximo) {
        while (true) {
            String texto = leerTexto(mensaje);
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // se repite la pregunta
            }
            System.out.println("  Escriba un número entre " + minimo + " y " + maximo + ".");
        }
    }

    /** Fecha opcional en formato AAAA-MM-DD; vacío retorna null. */
    public LocalDate leerFechaOpcional(String mensaje) {
        while (true) {
            String texto = leerOpcional(mensaje);
            if (texto.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(texto);
            } catch (DateTimeParseException e) {
                System.out.println("  Fecha no válida. Use el formato AAAA-MM-DD, por ejemplo 2025-11-30.");
            }
        }
    }

    public boolean confirmar(String mensaje) {
        String r = leerTexto(mensaje + " (s/n): ").toLowerCase();
        return r.startsWith("s");
    }
}
