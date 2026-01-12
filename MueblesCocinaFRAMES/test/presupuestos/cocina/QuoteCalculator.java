/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presupuestos.cocina;

import presupuestos.cocina.QuoteLine.Category;

/**
 *
 * @author MSI
 */
public class QuoteCalculator {
    public QuoteResult calculate(QuoteInput in, PriceCatalog cat) {
        QuoteResult r = new QuoteResult();

        // ---- MOBILIARIO (líneas internas) ----
        addIf(r, in.mlBajos,  "MOB_BAJO",  "Mobiliario bajo",  "ml",
                cat.get(cat.keyMaterial("MOB_BAJO_ML", in.material)), in.descuentoPct, Category.MOBILIARIO);

        addIf(r, in.mlAereos, "MOB_AEREO", "Mobiliario aéreo", "ml",
                cat.get(cat.keyMaterial("MOB_AEREO_ML", in.material)), in.descuentoPct, Category.MOBILIARIO);

        addIf(r, in.mlTorres, "MOB_TORRE", "Torres / Pantry",  "ml",
                cat.get(cat.keyMaterial("MOB_TORRE_ML", in.material)), in.descuentoPct, Category.MOBILIARIO);

        addIf(r, in.mlIsla,   "MOB_ISLA",  "Isla (mobiliario)", "ml",
                cat.get(cat.keyMaterial("MOB_ISLA_ML", in.material)), in.descuentoPct, Category.MOBILIARIO);

        // Total mobiliario sin IVA (ya con descuento aplicado línea a línea)
        double mobSinIva = sumCategory(r, Category.MOBILIARIO);

        // ---- SERVICIO: Instalación/Transporte (sobre mobiliario sin IVA) ----
        double instalSinIva = mobSinIva * (in.instalacionPct / 100.0);
        if (instalSinIva > 0) {
            r.lines.add(new QuoteLine("SERV_INST", Category.SERVICIO,
                    "Transporte e instalación", "serv", 1, instalSinIva, 0));
        }

        // ---- OTROS (monto directo) ----
        if (in.otrosMontoSinIva > 0) {
            r.lines.add(new QuoteLine("OTROS", Category.OTROS,
                    "Otros", "₡", 1, in.otrosMontoSinIva, 0));
        }

        // ---- ENCIMERA (ml) ----
        double precioEnc = switch (in.encimeraTipo) {
            case PORCELANICO -> cat.get("ENC_PORCELANICO_ML");
            case CUARZO      -> cat.get("ENC_CUARZO_ML");
            case GRANITO     -> cat.get("ENC_GRANITO_ML");
        };

        addIf(r, in.mlEncimera,     "ENC_SOBRE", "Sobre o encimera", "ml", precioEnc, 0, Category.ENCIMERA);
        addIf(r, in.mlSalpicadero,  "ENC_SALP",  "Salpicadero alto", "ml", cat.get("SALPICADERO_ML"), 0, Category.ENCIMERA);
        addIf(r, in.mlIslaEncimera, "ENC_ISLA",  "Sobre de isla", "ml", precioEnc, 0, Category.ENCIMERA);
        addIf(r, in.mlCascada,      "ENC_CASC",  "Cascada", "ml", cat.get("CASCADA_ML"), 0, Category.ENCIMERA);
        addIf(r, in.mlContratapa,   "ENC_CONT",  "Contratapa", "ml", cat.get("CONTRATAPA_ML"), 0, Category.ENCIMERA);

        if (in.huecosBrillados > 0) {
            r.lines.add(new QuoteLine("ENC_HUECO", Category.ENCIMERA,
                    "Hueco brillado", "un", in.huecosBrillados, cat.get("HUECO_BRILLADO_UN"), 0));
        }

        // ---- Totales finales ----
        double encSinIva = sumCategory(r, Category.ENCIMERA);
        double servSinIva = sumCategory(r, Category.SERVICIO);
        double otrosSinIva = sumCategory(r, Category.OTROS);

        double subtotalSinIva = mobSinIva + encSinIva + servSinIva + otrosSinIva;
        r.ivaTotal = subtotalSinIva * QuoteResult.IVA;
        r.totalGeneral = subtotalSinIva + r.ivaTotal;

        // Para resumen cliente: secciones con IVA
        r.totalMobiliarioConIva = (mobSinIva + servSinIva + otrosSinIva) * (1 + QuoteResult.IVA); // como su cuadro, todo lo “A”
        r.totalEncimeraConIva = encSinIva * (1 + QuoteResult.IVA);

        r.instalacionConIva = servSinIva * (1 + QuoteResult.IVA);
        r.otrosConIva = otrosSinIva * (1 + QuoteResult.IVA);

        // “Descuento” como línea visible en el resumen si quiere (opcional)
        // Como aquí el descuento se aplicó dentro de cada línea, si desea mostrarlo,
        // habría que calcular "mobiliario sin descuento" - "mobiliario con descuento".
        // Lo hacemos en la siguiente iteración si su jefe lo pide.

        return r;
    }

    private void addIf(QuoteResult r, double qty, String code, String desc, String unit,
                       double unitPrice, double discountPct, Category cat) {
        if (qty <= 0) return;
        r.lines.add(new QuoteLine(code, cat, desc, unit, qty, unitPrice, discountPct));
    }

    private double sumCategory(QuoteResult r, Category c) {
        return r.lines.stream()
                .filter(x -> x.category == c)
                .mapToDouble(QuoteLine::subtotalSinIva)
                .sum();
    }
}
