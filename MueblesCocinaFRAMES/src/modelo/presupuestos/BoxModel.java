package modelo.presupuestos;
import modelo.presupuestos.TipoGaveta;

public class BoxModel {
    // dimensiones externas
    public int anchoMm;
    public int altoMm;
    public int fondoMm;

    // espesor general (por defecto 18)
    public int espesorMm = 18;

    // piezas activas
    public boolean lateralIzq = true;
    public boolean lateralDer = true;
    public boolean piso = true;
    public boolean techo = true;
    public boolean fondo = true;

    // material por pieza (id)
    public String materialEstructuraId = "MELAMINA_18_BLANCO"; // laterales, piso, techo
    public String materialFondoId = "MELAMINA_6_FONDO";
    

    // extras simples
    public int numEstantes = 0;
    public boolean estantesActivos = false;

    // holgura interna (para que no quede exacto exacto)
    public int holguraMm = 2;
    
    // Lateral interno
    public boolean lateralInterno;

    // Estantes: materiales separados
    public String materialEstanteExteriorId;
    public String materialEstanteInteriorId;

    // Puertas
    public boolean puertasActivas;
    public int numPuertas;
    public String materialPuertaExteriorId;
    public String materialPuertaInteriorId;

    // Gavetas
    public boolean gavetasActivas;
    public int numGavetas;
    public String materialGavetaExteriorId;
    public String materialGavetaInteriorId;
    
    public TipoGaveta tipoGaveta = TipoGaveta.COCINA; // default
    
    // Refuerzos (tiras de melamina)
    public boolean refuerzosActivos = false;
    public int numRefuerzos = 0;



    public void validar() {
        if (anchoMm <= 0 || altoMm <= 0 || fondoMm <= 0) {
            throw new IllegalArgumentException("Dimensiones deben ser > 0");
        }
        if (espesorMm <= 0) throw new IllegalArgumentException("Espesor inválido");
        if (anchoMm <= espesorMm*2) throw new IllegalArgumentException("Ancho muy pequeño para ese espesor");
        if (altoMm <= espesorMm*2) throw new IllegalArgumentException("Alto muy pequeño para ese espesor");
    }
}