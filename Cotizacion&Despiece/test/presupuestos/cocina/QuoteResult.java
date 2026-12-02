/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presupuestos.cocina;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author MSI
 */
public class QuoteResult {
    public static final double IVA = 0.13;

    public List<QuoteLine> lines = new ArrayList<>();

    // Totales por sección (con IVA para cliente)
    public double totalMobiliarioConIva;
    public double totalEncimeraConIva;

    // Otros rubros del resumen cliente
    public double descuentoMobiliarioConIva; // si quiere mostrar descuento como línea en resumen
    public double instalacionConIva;
    public double otrosConIva;

    public double ivaTotal;
    public double totalGeneral;
}
