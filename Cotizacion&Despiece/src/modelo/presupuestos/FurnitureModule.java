package modelo.presupuestos;

public class FurnitureModule {
    public String nombre = "Módulo";
    public BoxModel box;
    
    public FurnitureModule(BoxModel box) {
        this.box = box;
    }
    public FurnitureModule() {
    }

    public double desperdicioPct = 0.12;
    public double manoObraPct = 0.20;

    public boolean incluyeCanto = true;
    public double costoCantoPorMl = 850;

    
    
}
