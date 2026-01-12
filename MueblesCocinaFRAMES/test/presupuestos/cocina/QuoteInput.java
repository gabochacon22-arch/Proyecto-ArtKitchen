package presupuestos.cocina;

public class QuoteInput {
    // ---- MOBILIARIO (ML) ----
    public double mlBajos;
    public double mlAereos;
    public double mlTorres;
    public double mlIsla;

    public Material material = Material.MELAMINA_STD;

    // ---- ENCIMERA (ML) ----
    public EncimeraTipo encimeraTipo = EncimeraTipo.PORCELANICO;
    public double mlEncimera;
    public double mlSalpicadero;
    public double mlIslaEncimera;
    public double mlCascada;
    public double mlContratapa;
    public int huecosBrillados; // unidades

    // ---- SERVICIOS / OTROS ----
    public double descuentoPct;            // 0..100
    public double instalacionPct;          // 0..100 (aplica sobre mobiliario sin IVA)
    public double otrosMontoSinIva;        // ₡ sin IVA

    public enum Material {
        MELAMINA_STD, MELAMINA_PREMIUM, MDF_LACADO
    }

    public enum EncimeraTipo {
        PORCELANICO, CUARZO, GRANITO
    }
}
