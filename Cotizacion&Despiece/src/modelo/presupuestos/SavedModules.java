package modelo.presupuestos;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.annotations.SerializedName;

public class SavedModules {
    public String id;
    public String nombre;
    public List<ExtraGuardado> extras = new ArrayList<>();
    public List<DecorativoGuardado> decorativos = new ArrayList<>();

    // Dimensiones
    public int anchoMm;
    public int altoMm;
    public int fondoMm;

    // Estructura básica
    public boolean lateralIzq;
    public boolean lateralDer;
    public boolean lateralInterno;
    public boolean piso;
    public boolean techo;
    public boolean fondo;

    // Estantes
    public boolean estantesActivos;
    public int numEstantes;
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
    public TipoGaveta tipoGaveta;

    // Refuerzos
    public boolean refuerzosActivos;
    public int numRefuerzos;

    // Materiales generales
    public String materialEstructuraId;
    public String materialFondoId;

    // Parámetros de cotización del módulo
    public double desperdicioPct;
    public boolean incluyeCanto;
    public double costoCantoPorMl;
    public double manoObraPct;

    @SerializedName(value = "costoMaterialesEmpresaConIva", alternate = {"costoMateriales"})
    public double costoMateriales;
    
    public static class ExtraGuardado {
        public int cantidad;
        public String descripcion;

        public ExtraGuardado() {}

        public ExtraGuardado(int cantidad, String descripcion) {
            this.cantidad = cantidad;
            this.descripcion = descripcion;
        }
    }
    
    public static class DecorativoGuardado {
        public int cantidad;
        public String tipo;
        public String materialNombre;
        public int altoMm;
        public int anchoMm;

        public DecorativoGuardado() {}

        public DecorativoGuardado(int cantidad, String tipo, String materialNombre, int altoMm, int anchoMm) {
            this.cantidad = cantidad;
            this.tipo = tipo;
            this.materialNombre = materialNombre;
            this.altoMm = altoMm;
            this.anchoMm = anchoMm;
        }
    }

    public FurnitureModule toFurnitureModule() {
        BoxModel b = new BoxModel();
        b.anchoMm = anchoMm;
        b.altoMm = altoMm;
        b.fondoMm = fondoMm;

        b.lateralIzq = lateralIzq;
        b.lateralDer = lateralDer;
        b.lateralInterno = lateralInterno;
        b.piso = piso;
        b.techo = techo;
        b.fondo = fondo;

        b.estantesActivos = estantesActivos;
        b.numEstantes = numEstantes;
        b.materialEstanteExteriorId = materialEstanteExteriorId;
        b.materialEstanteInteriorId = materialEstanteInteriorId;

        b.puertasActivas = puertasActivas;
        b.numPuertas = numPuertas;
        b.materialPuertaExteriorId = materialPuertaExteriorId;
        b.materialPuertaInteriorId = materialPuertaInteriorId;

        b.gavetasActivas = gavetasActivas;
        b.numGavetas = numGavetas;
        b.materialGavetaExteriorId = materialGavetaExteriorId;
        b.materialGavetaInteriorId = materialGavetaInteriorId;
        b.tipoGaveta = (tipoGaveta != null) ? tipoGaveta : TipoGaveta.COCINA;

        b.refuerzosActivos = refuerzosActivos;
        b.numRefuerzos = numRefuerzos;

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