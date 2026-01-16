package presupuestos;

public class FurnitureModule {
    public BoxModel box;

    // Reglas de negocio (editables después)
    public double desperdicioPct = 0.12;     // 12%
    public double manoObraPct = 0.20;        // 20% del material

    // Extras simples (por ahora)
    public boolean incluyeCanto = true;
    public double costoCantoPorMl = 850;     // ₡/ml (placeholder)

    public FurnitureModule(BoxModel box) {
        this.box = box;
    }
}
