
package modelo.presupuestos;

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
