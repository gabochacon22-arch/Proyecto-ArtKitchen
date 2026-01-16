package presupuestos;

public class Piece {
    public String nombre;         // "Lateral Izq"
    public String materialId;     // id del material
    public int cantidad;          // 1,2,...
    public int largoMm;           // mm
    public int anchoMm;           // mm

    // Cantos (si quiere): true = lleva canto en ese lado
    public boolean cantoLargo1;
    public boolean cantoLargo2;
    public boolean cantoAncho1;
    public boolean cantoAncho2;

    public Piece(String nombre, String materialId, int cantidad, int largoMm, int anchoMm) {
        this.nombre = nombre;
        this.materialId = materialId;
        this.cantidad = cantidad;
        this.largoMm = largoMm;
        this.anchoMm = anchoMm;
    }

    public double areaM2() {
        // (mm * mm) -> m²
        return (largoMm / 1000.0) * (anchoMm / 1000.0);
    }
}
