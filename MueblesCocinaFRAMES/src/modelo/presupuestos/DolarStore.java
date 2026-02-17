
package modelo.presupuestos;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Guarda el tipo de cambio (USD -> CRC) en un archivo simple.
 * Ej: data/dolar.txt
 */
public final class DolarStore {

    private static final File FILE = new File("data/dolar.txt");
    private static double tipoCambio = 540.0; // valor por defecto

    private DolarStore() {}

    public static void load() {
        try {
            if (!FILE.exists()) {
                save(tipoCambio); // crea archivo con default
                return;
            }
            String s = Files.readString(FILE.toPath(), StandardCharsets.UTF_8).trim();
            if (!s.isEmpty()) {
                tipoCambio = Double.parseDouble(s.replace(",", "."));
            }
        } catch (Exception ignore) {
            // si falla, se queda el default
        }
    }

    public static void save(double nuevoTipoCambio) throws IOException {
        tipoCambio = nuevoTipoCambio;
        Files.createDirectories(FILE.toPath().getParent());
        Files.writeString(FILE.toPath(),
                String.valueOf(tipoCambio),
                StandardCharsets.UTF_8);
    }

    public static double getTipoCambio() {
        return tipoCambio;
    }

    public static String moneyCRC(double v) {
        return "₡" + String.format("%,.2f", v);
    }
}
