/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presupuestos;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author MSI
 */
public class CostCalculator {
    public static class CostSummary {
        public double totalM2;
        public double totalCosto;
        public Map<String, Double> m2PorMaterial = new LinkedHashMap<>();
        public Map<String, Double> costoPorMaterial = new LinkedHashMap<>();
    }

    public CostSummary calcular(List<Piece> piezas, MaterialCatalog catalog) {
        CostSummary s = new CostSummary();

        for (Piece p : piezas) {
            double m2 = p.areaM2() * p.cantidad;
            s.totalM2 += m2;

            Material mat = catalog.getById(p.materialId);
            double costo = m2 * mat.getCostoPorM2();
            s.totalCosto += costo;

            s.m2PorMaterial.merge(mat.getId(), m2, Double::sum);
            s.costoPorMaterial.merge(mat.getId(), costo, Double::sum);
        }

        return s;
    }
}
