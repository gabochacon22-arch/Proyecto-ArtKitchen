package modelo.presupuestos;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.NumberFormat;
import java.util.Locale;

public final class GasolinaStore {

    private static final double IVA = 0.13;
    private static final File FILE = new File("data/gasolina.json");

    private static double precioSinIva = 0.0;

    private GasolinaStore() {}

    public static void load() {
        try {
            if (!FILE.exists()) {
                precioSinIva = 0.0;
                return;
            }
            String s = Files.readString(FILE.toPath(), StandardCharsets.UTF_8).trim();
            int i = s.indexOf(":");
            int j = s.indexOf("}", i);
            if (i < 0 || j < 0) return;

            String num = s.substring(i + 1, j).trim();
            precioSinIva = Double.parseDouble(num);
        } catch (Exception ex) {
            precioSinIva = 0.0; 
        }
    }

    public static void save(double nuevoPrecioSinIva) throws IOException {
        precioSinIva = nuevoPrecioSinIva;
        Files.createDirectories(FILE.toPath().getParent());
        String json = "{\"precioSinIva\":" + Double.toString(precioSinIva) + "}";
        Files.writeString(FILE.toPath(), json, StandardCharsets.UTF_8);
    }

    public static double getPrecioSinIva() {
        return precioSinIva;
    }

    public static double getPrecioConIva() {
        return precioSinIva * (1.0 + IVA);
    }

    // Formato: ₡734,32 
    public static String moneyCRC(double v) {
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("es", "CR"));
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return "₡" + nf.format(v);
    }
}
