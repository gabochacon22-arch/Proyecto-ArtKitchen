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

        // 2) Calcular área tablero (área real sin merma)
        double areaM2 = 0;
        for (Piece p : piezas) {
            areaM2 += p.areaM2() * p.cantidad;
        }

        // 3) Costo tablero (costo real sin merma)
        CostCalculator calc = new CostCalculator();
        CostCalculator.CostSummary sum = calc.calcular(piezas, catalog);
        double costoTablero = sum.totalCosto;

        // 4) Merma/Desperdicio (aproximación para cotizar rápido sin optimizar corte)
        double areaConDesperdicio = areaM2 * (1 + module.desperdicioPct);
        double costoConDesperdicio = costoTablero * (1 + module.desperdicioPct);

        // 5) Canto (estimación de frentes visibles)
        double metrosCanto = 0;
        if (module.incluyeCanto) {

            // Frente de laterales
            if (module.box.lateralIzq) metrosCanto += module.box.altoMm / 1000.0;
            if (module.box.lateralDer) metrosCanto += module.box.altoMm / 1000.0;

            // Frente de piso/techo/estantes usa ancho interno
            int t = module.box.espesorMm;
            int hol = module.box.holguraMm;
            int anchoInterno = module.box.anchoMm
                    - (module.box.lateralIzq ? t : 0)
                    - (module.box.lateralDer ? t : 0)
                    - hol;

            if (anchoInterno <= 0) {
                throw new IllegalArgumentException("Ancho interno inválido (revise espesor/holgura).");
            }

            if (module.box.piso)  metrosCanto += anchoInterno / 1000.0;
            if (module.box.techo) metrosCanto += anchoInterno / 1000.0;

            if (module.box.estantesActivos && module.box.numEstantes > 0) {
                metrosCanto += (anchoInterno / 1000.0) * module.box.numEstantes;
            }
        }

        double costoCanto = metrosCanto * module.costoCantoPorMl;

        // 6) Mano de obra (porcentaje sobre material+extras)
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
}
