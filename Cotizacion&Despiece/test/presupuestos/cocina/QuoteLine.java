
package presupuestos.cocina;

public class QuoteLine {
    public enum Category { MOBILIARIO, ENCIMERA, SERVICIO, OTROS }

    public String code;
    public Category category;
    public String description;
    public String unit;      // "ml", "m2", "un"
    public double qty;
    public double unitPrice; // sin IVA
    public double discountPct;

    public QuoteLine(String code, Category category, String description, String unit,
                     double qty, double unitPrice, double discountPct) {
        this.code = code;
        this.category = category;
        this.description = description;
        this.unit = unit;
        this.qty = qty;
        this.unitPrice = unitPrice;
        this.discountPct = discountPct;
    }

    public double subtotalSinIva() {
        double base = qty * unitPrice;
        double desc = base * (discountPct / 100.0);
        return base - desc;
    }
}
