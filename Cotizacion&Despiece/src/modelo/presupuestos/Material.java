package modelo.presupuestos;


public class Material {
    private final String id;          // ej: "MELAMINA_18_BLANCO"
    private final String nombre;      // ej: "Melamina 18mm Blanco"
    private final double espesorMm;   // ej: 18
    private double costoPorM2;        // ₡ por m² (editable)

    public Material(String id, String nombre, double espesorMm, double costoPorM2) {
        this.id = id;
        this.nombre = nombre;
        this.espesorMm = espesorMm;
        this.costoPorM2 = costoPorM2;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public double getEspesorMm() { return espesorMm; }
    public double getCostoPorM2() { return costoPorM2; }

    public void setCostoPorM2(double costoPorM2) { this.costoPorM2 = costoPorM2; }

    @Override
    public String toString() {
        return nombre + " (₡" + String.format("%,.0f", costoPorM2) + "/m²)";
    }
}
