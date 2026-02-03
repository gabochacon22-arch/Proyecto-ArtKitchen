package modelo.presupuestos;

import java.util.List;

public class FurnitureCostCalculator {

    private static final double IVA_PCT = 0.13;

    public FurnitureCostBreakdown calcular(FurnitureModule module, MaterialCatalog catalog) {

        if (module == null || module.box == null) {
            throw new IllegalArgumentException("FurnitureModule y BoxModel no pueden ser null");
        }
        if (catalog == null) {
            throw new IllegalArgumentException("MaterialCatalog no puede ser null");
        }

        // 1) Generar piezas desde el box
        BoxPieceGenerator gen = new BoxPieceGenerator();
        List<Piece> piezas = gen.generar(module.box);

        // 2) Área total (área real sin merma)
        double areaM2 = 0;
        for (Piece p : piezas) {
            areaM2 += p.areaM2() * p.cantidad;
        }

        // 3) Costo tablero (sin merma)
        CostCalculator calc = new CostCalculator();
        CostCalculator.CostSummary sum = calc.calcular(piezas, catalog);
        double costoTablero = sum.totalCosto;

        // 4) Merma/Desperdicio
        double areaConDesperdicio = areaM2 * (1 + module.desperdicioPct);
        double costoConDesperdicio = costoTablero * (1 + module.desperdicioPct);

        // ✅ 5) CANTO EXACTO: por flags cantoLargo1/2 y cantoAncho1/2
        double metrosCanto = 0.0;
        if (module.incluyeCanto) {
            metrosCanto = calcularMetrosCantoDesdeFlags(piezas);
        }
        double costoCanto = metrosCanto * module.costoCantoPorMl;

        // 6) Mano de obra (porcentaje sobre materiales + extras)
        // (Si luego quiere que sea solo sobre materiales SIN canto, me dice y lo ajusto)
        double costoManoObra = (costoConDesperdicio + costoCanto) * module.manoObraPct;

        // 7) Totales
        FurnitureCostBreakdown r = new FurnitureCostBreakdown();
        r.areaTableroM2 = areaM2;
        r.costoTablero = costoTablero;

        r.areaConDesperdicioM2 = areaConDesperdicio;
        r.costoConDesperdicio = costoConDesperdicio;

        r.metrosCanto = metrosCanto;
        r.costoCanto = costoCanto;

        r.costoManoObra = costoManoObra;

        r.subtotal = costoConDesperdicio + costoCanto + costoManoObra;
        r.iva = r.subtotal * IVA_PCT;
        r.total = r.subtotal + r.iva;

        return r;
    }

    private double calcularMetrosCantoDesdeFlags(List<Piece> piezas) {
        double metros = 0.0;

        for (Piece p : piezas) {
            double largoM = p.largoMm / 1000.0;
            double anchoM = p.anchoMm / 1000.0;

            double mlPorUnidad = 0.0;
            if (p.cantoLargo1) mlPorUnidad += largoM;
            if (p.cantoLargo2) mlPorUnidad += largoM;
            if (p.cantoAncho1) mlPorUnidad += anchoM;
            if (p.cantoAncho2) mlPorUnidad += anchoM;

            metros += mlPorUnidad * p.cantidad;
        }

        return metros;
    }
}
