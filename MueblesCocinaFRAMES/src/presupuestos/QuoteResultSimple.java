/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presupuestos;

/**
 *
 * @author MSI
 */
public class QuoteResultSimple {
    public double mobiliario;
    public double iva;
    public double total;

    public static QuoteResultSimple from(FurnitureCostBreakdown b) {
        QuoteResultSimple q = new QuoteResultSimple();
        q.mobiliario = b.subtotal;
        q.iva = b.iva;
        q.total = b.total;
        return q;
    }
}
