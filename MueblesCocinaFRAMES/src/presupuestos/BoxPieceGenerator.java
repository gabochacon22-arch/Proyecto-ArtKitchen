/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package presupuestos;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author MSI
 */
public class BoxPieceGenerator {
    public List<Piece> generar(BoxModel b) {
        b.validar();
        List<Piece> piezas = new ArrayList<>();

        int t = b.espesorMm;
        int hol = b.holguraMm;

        // Laterales: alto x fondo
        if (b.lateralIzq) piezas.add(new Piece("Lateral Izq", b.materialEstructuraId, 1, b.altoMm, b.fondoMm));
        if (b.lateralDer) piezas.add(new Piece("Lateral Der", b.materialEstructuraId, 1, b.altoMm, b.fondoMm));

        // Piso/Techo: (ancho - 2*t) x fondo (si hay ambos laterales)
        int anchoInterno = b.anchoMm - (b.lateralIzq ? t : 0) - (b.lateralDer ? t : 0) - hol;
        if (anchoInterno <= 0) throw new IllegalArgumentException("Ancho interno inválido (revise espesor/holgura)");

        if (b.piso)  piezas.add(new Piece("Piso",  b.materialEstructuraId, 1, anchoInterno, b.fondoMm));
        if (b.techo) piezas.add(new Piece("Techo", b.materialEstructuraId, 1, anchoInterno, b.fondoMm));

        // Fondo: ancho x alto (normalmente delgado 6mm)
        if (b.fondo) piezas.add(new Piece("Fondo", b.materialFondoId, 1, b.anchoMm, b.altoMm));

        // Estantes: anchoInterno x fondo
        if (b.estantesActivos && b.numEstantes > 0) {
            piezas.add(new Piece("Estante", b.materialEstructuraId, b.numEstantes, anchoInterno, b.fondoMm));
        }

        return piezas;
    }
}
