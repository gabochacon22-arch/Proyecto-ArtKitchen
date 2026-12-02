package modelo.despieces;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ReglasModulos {

    // Detecta: "Modulo 3Gav", "Modulo 2P", "Aereo 3P", "Alacena 4Gav", "Closet 5Gav", "Closet 2Colgador"
    private static final Pattern PATRON_CANTIDAD = Pattern.compile(
            "(modulos?|aereo|alacena|closet)\\s*(\\d+)\\s*(p\\b|gav\\w*|colgador\\w*)",
            Pattern.CASE_INSENSITIVE
    );

    private ReglasModulos() {}

    public static int extraerCantidad(String nombreModulo, int porDefecto) {
        if (nombreModulo == null) return porDefecto;
        Matcher m = PATRON_CANTIDAD.matcher(nombreModulo.trim());
        if (m.find()) {
            int n = Integer.parseInt(m.group(2));
            return n > 0 ? n : porDefecto;
        }
        return porDefecto;
    }

    public static String obtenerModuloBase(String nombreModulo) {
        if (nombreModulo == null) return "";
        String limpio = nombreModulo.trim().toLowerCase();
        Matcher m = PATRON_CANTIDAD.matcher(limpio);
        if (m.find()) {
            String tipo = m.group(1).toLowerCase();
            String sufijoRaw = m.group(3).toLowerCase();
            String sufijo;
            if (sufijoRaw.startsWith("gav")) {
                sufijo = "gav";
            } else if (sufijoRaw.startsWith("colgador")) {
                sufijo = "colgador";
            } else {
                sufijo = "p";
            }
            return tipo + " " + sufijo;
        }
        return limpio;
    }

    /**
     * Ajusta las cantidades solo para las piezas ya presentes en el mapa (las seleccionadas por el usuario).
     */
    public static void ajustarCantidades(String moduloBase, int cantidad, HashMap<String, Integer> cantidades) {
        if (cantidad <= 0 || cantidades == null) return;

        for (Map.Entry<String, Integer> entry : cantidades.entrySet()) {
            String desc = entry.getKey().toLowerCase().trim();

            // Puertas (Modulo #P, Aereo #P, Modulos #P)
            if (moduloBase.endsWith(" p") && (desc.equals("puertas") || desc.equals("puerta"))) {
                entry.setValue(cantidad);
            }

            // Gavetas (Modulo #Gav, Alacena #Gav, Closet #Gav)
            if (moduloBase.endsWith(" gav")) {
                if (desc.startsWith("fondo de gaveta")) {
                    entry.setValue(cantidad);
                } else if (desc.equals("lateral de gaveta") || desc.equals("laterales de gaveta")) {
                    entry.setValue(cantidad * 2);
                } else if (desc.equals("f/a") || desc.equals("f/a cortado")) {
                    entry.setValue(cantidad);
                } else if (desc.equals("frente de gaveta") || desc.equals("frente de gaveta interno")) {
                    entry.setValue(cantidad);
                } else if (desc.equals("f/a alta")) {
                    // Según tu comentario en ifrm_cocinasInternas: 2 gavetas -> 2 altas; 3 gavetas -> 1 alta
                    // A verificar para 4 o más gavetas
                    entry.setValue(cantidad == 2 ? 2 : 1);
                } else if (desc.equals("f/a baja")) {
                    // 2 gavetas -> 0 bajas; 3 gavetas -> 2 bajas; N >= 3 -> N - 1 bajas (a verificar)
                    entry.setValue(cantidad <= 2 ? 0 : cantidad - 1);
                } else if (desc.equals("frente de gaveta superior") || desc.equals("frente de gaveta sup")) {
                    entry.setValue(cantidad <= 2 ? 1 : cantidad - 1);
                } else if (desc.equals("frente de gaveta inferior") || desc.equals("frente de gaveta inf")) {
                    entry.setValue(1);
                }
            }
        }
    }

    /**
     * Fórmula general de ancho por puerta asumiendo 3 mm de luz por cada puerta:
     * 1P -> ancho - 3 | 2P -> (ancho - 6) / 2 | 3P -> (ancho - 9) / 3
     */
    public static int calcularAnchoPuerta(int anchoTotal, int cantidadPuertas) {
        int n = Math.max(1, cantidadPuertas);
        return (anchoTotal - (3 * n)) / n;
    }
}