package modelo.presupuestos;
import com.google.gson.annotations.SerializedName;

public class SavedModules {
    public String id;
    public String nombre;

    // BoxModel (config del módulo)
    public int anchoMm;
    public int altoMm;
    public int fondoMm;

    public boolean lateralIzq;
    public boolean lateralDer;
    public boolean piso;
    public boolean techo;
    public boolean fondo;

    public boolean estantesActivos;
    public int numEstantes;

    public String materialEstructuraId;
    public String materialFondoId;

    // Parámetros de cotización del módulo
    public double desperdicioPct;
    public boolean incluyeCanto;
    public double costoCantoPorMl;
    public double manoObraPct;
    
    @SerializedName(value = "costoMaterialesEmpresaConIva", alternate = {"costoMateriales"})
    public double costoMateriales;
    
    public FurnitureModule toFurnitureModule() {
        BoxModel b = new BoxModel();
        b.anchoMm = anchoMm;
        b.altoMm = altoMm;
        b.fondoMm = fondoMm;

        b.lateralIzq = lateralIzq;
        b.lateralDer = lateralDer;
        b.piso = piso;
        b.techo = techo;
        b.fondo = fondo;

        b.estantesActivos = estantesActivos;
        b.numEstantes = numEstantes;

        b.materialEstructuraId = materialEstructuraId;
        b.materialFondoId = materialFondoId;

        FurnitureModule m = new FurnitureModule();
        m.nombre = nombre;
        m.box = b;

        m.desperdicioPct = desperdicioPct;
        m.incluyeCanto = incluyeCanto;
        m.costoCantoPorMl = costoCantoPorMl;
        m.manoObraPct = manoObraPct;

        return m;
    }
    
    @Override
    public String toString() {
        return nombre == null ? "" : nombre;
    }
}
