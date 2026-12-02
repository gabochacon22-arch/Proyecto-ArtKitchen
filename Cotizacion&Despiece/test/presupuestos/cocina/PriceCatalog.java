/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presupuestos.cocina;

/**
 *
 * @author MSI
 */
import java.util.HashMap;
import java.util.Map;

public class PriceCatalog {

    private final Map<String, Double> prices = new HashMap<>();

    public PriceCatalog() {
        // ---- MOBILIARIO (₡/ml) por material ----
        // MELAMINA_STD
        prices.put("MOB_BAJO_ML_MELAMINA_STD", 125000.0);
        prices.put("MOB_AEREO_ML_MELAMINA_STD", 110000.0);
        prices.put("MOB_TORRE_ML_MELAMINA_STD", 185000.0);
        prices.put("MOB_ISLA_ML_MELAMINA_STD", 160000.0);

        // MELAMINA_PREMIUM
        prices.put("MOB_BAJO_ML_MELAMINA_PREMIUM", 145000.0);
        prices.put("MOB_AEREO_ML_MELAMINA_PREMIUM", 130000.0);
        prices.put("MOB_TORRE_ML_MELAMINA_PREMIUM", 205000.0);
        prices.put("MOB_ISLA_ML_MELAMINA_PREMIUM", 180000.0);

        // MDF_LACADO
        prices.put("MOB_BAJO_ML_MDF_LACADO", 185000.0);
        prices.put("MOB_AEREO_ML_MDF_LACADO", 175000.0);
        prices.put("MOB_TORRE_ML_MDF_LACADO", 260000.0);
        prices.put("MOB_ISLA_ML_MDF_LACADO", 235000.0);

        // ---- ENCIMERA (₡/ml) ----
        prices.put("ENC_PORCELANICO_ML", 95000.0);
        prices.put("ENC_CUARZO_ML", 165000.0);
        prices.put("ENC_GRANITO_ML", 145000.0);

        prices.put("SALPICADERO_ML", 35000.0);
        prices.put("CASCADA_ML", 85000.0);
        prices.put("CONTRATAPA_ML", 30000.0);
        prices.put("HUECO_BRILLADO_UN", 25000.0);

        // ---- SERVICIOS ----
        // Instalación se calcula por porcentaje, aquí no se guarda
    }

    public double get(String code) {
        Double v = prices.get(code);
        if (v == null) throw new IllegalArgumentException("No existe precio para: " + code);
        return v;
    }

    public String keyMaterial(String base, QuoteInput.Material material) {
        return base + "_" + material.name();
    }
}