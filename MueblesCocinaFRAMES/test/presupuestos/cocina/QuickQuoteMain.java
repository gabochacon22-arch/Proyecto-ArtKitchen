
package presupuestos.cocina;

import java.io.File;

public class QuickQuoteMain {
    public static void main(String[] args) throws Exception {
        QuoteInput in = new QuoteInput();
        in.material = QuoteInput.Material.MELAMINA_PREMIUM;

        in.mlBajos = 4.8;
        in.mlAereos = 4.8;
        in.mlTorres = 1.2;
        in.mlIsla = 2.4;

        in.encimeraTipo = QuoteInput.EncimeraTipo.PORCELANICO;
        in.mlEncimera = 6.0;
        in.mlSalpicadero = 3.0;
        in.mlIslaEncimera = 2.4;
        in.mlCascada = 0.6;
        in.mlContratapa = 2.0;
        in.huecosBrillados = 2;

        in.descuentoPct = 5;
        in.instalacionPct = 10;
        in.otrosMontoSinIva = 0;

        PriceCatalog cat = new PriceCatalog();
        QuoteCalculator calc = new QuoteCalculator();
        QuoteResult res = calc.calculate(in, cat);

        new ExcelQuoteExporter().export(
    new File("C:\\Users\\MSI\\Documents\\PRUEBA_COTIZACION.xlsx"),
    in, res
                
);
        System.out.println("Generado: Cotizacion_Cocina_2Hojas.xlsx");
    }
}
