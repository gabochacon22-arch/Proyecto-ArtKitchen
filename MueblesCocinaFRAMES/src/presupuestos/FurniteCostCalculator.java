/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presupuestos;

import java.util.List;

/**
 *
 * @author MSI
 */
public class FurniteCostCalculator {
    public FurnitureCostBreakdown calcular(FurnitureModule module, MaterialCatalog catalog) {

        // 1) Generar piezas desde el box
        BoxPieceGenerator gen = new BoxPieceGenerator();
        List<Piece> piezas = gen.generar(module.box);

        // 2) Calcular área tablero
        double areaM2 = 0;
        for (Piece p : piezas) {
            areaM2 += p.areaM2() * p.cantidad;
        }

        // 3) Costo tablero
        CostCalculator calc = new CostCalculator();
        CostCalculator.CostSummary sum =
                calc.calcular(piezas, catalog);

        double costoTablero = sum.totalCosto;

        // 4) Desperdicio
        double areaConDesperdicio =
                areaM2 * (1 + module.desperdicioPct);

        double costoConDesperdicio =
                costoTablero * (1 + module.desperdicioPct);

        // 5) Canto (simplificado por ahora)
        double metrosCanto = 0;
        if (module.incluyeCanto) {
            // perímetro frontal aproximado
            metrosCanto =
                    (module.box.anchoMm + module.box.altoMm) * 2 / 1000.0;
        }

        double costoCanto =
                metrosCanto * module.costoCantoPorMl;

        // 6) Mano de obra
        double costoManoObra =
                (costoConDesperdicio + costoCanto) * module.manoObraPct;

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
        r.iva = r.subtotal * 0.13;
        r.total = r.subtotal + r.iva;

        return r;
    }
}
