package modelo.presupuestos;

import java.util.ArrayList;
import java.util.List;

public class BoxPieceGenerator {

    // Ajustes (puede afinarlos según cómo fabriquen)
    private static final int HOLGURA_PUERTA_MM = 2;            // separación perimetral y entre puertas
    private static final int HOLGURA_GAVETA_LATERAL_MM = 13;   // por lado (correderas)
    private static final int HOLGURA_GAVETA_FONDO_MM = 50;     // fondo libre para corredera/holgura
    
    // “Reveals” (separaciones visibles). Ajuste a su gusto.
    private static final int REVEAL_BORDE_MM = 2;     // separación contra bordes externos
    private static final int REVEAL_ENTRE_MM = 2;     // separación entre puertas / entre frentes




    public List<Piece> generar(BoxModel b) {
        b.validar();
        List<Piece> piezas = new ArrayList<>();

        int t = b.espesorMm;
        int hol = b.holguraMm;

        // ====== ESTRUCTURA ======

        // Laterales (alto x fondo) -> normalmente canto solo en el FRENTE (alto)
        if (b.lateralIzq) piezas.add(pieceConCantoFrontalLargo("Lateral Izq", b.materialEstructuraId, 1, b.altoMm, b.fondoMm));
        if (b.lateralDer) piezas.add(pieceConCantoFrontalLargo("Lateral Der", b.materialEstructuraId, 1, b.altoMm, b.fondoMm));

        // Lateral interno (si existe) -> igual que lateral
        if (b.lateralInterno) {
            piezas.add(pieceConCantoFrontalLargo("Lateral Interno", b.materialEstructuraId, 1, b.altoMm, b.fondoMm));
        }

        // Ancho interno útil
        int anchoInterno = b.anchoMm
                - (b.lateralIzq ? t : 0)
                - (b.lateralDer ? t : 0)
                - hol;

        if (anchoInterno <= 0) {
            throw new IllegalArgumentException("Ancho interno inválido (revise espesor/holgura/laterales)");
        }

        // Piso/Techo (anchoInterno x fondo) -> canto solo al frente (anchoInterno)
        if (b.piso)  piezas.add(pieceConCantoFrontalLargo("Piso",  b.materialEstructuraId, 1, anchoInterno, b.fondoMm));
        if (b.techo) piezas.add(pieceConCantoFrontalLargo("Techo", b.materialEstructuraId, 1, anchoInterno, b.fondoMm));

        // Fondo (ancho x alto) -> normalmente SIN canto (va oculto)
        if (b.fondo) piezas.add(new Piece("Fondo", b.materialFondoId, 1, b.anchoMm, b.altoMm));

        // Alto interno útil
        int altoInterno = b.altoMm
                - (b.piso ? t : 0)
                - (b.techo ? t : 0)
                - hol;

        if (altoInterno <= 0) {
            throw new IllegalArgumentException("Alto interno inválido (revise espesor/holgura)");
        }

        // ====== ESTANTES ======
        if (b.estantesActivos && b.numEstantes > 0) {
            String matEstExt = safeId(b.materialEstanteExteriorId, b.materialEstructuraId);
            String matEstInt = safeId(b.materialEstanteInteriorId, b.materialEstructuraId);

            // Estante normalmente lleva canto SOLO al frente
            piezas.add(pieceConCantoFrontalLargo("Estante (Ext)", matEstExt, b.numEstantes, anchoInterno, b.fondoMm));
            piezas.add(pieceConCantoFrontalLargo("Estante (Int)", matEstInt, b.numEstantes, anchoInterno, b.fondoMm));
        }

        // ====== PUERTAS (OVERLAY) ======
        if (b.puertasActivas && b.numPuertas > 0) {
            int num = b.numPuertas;

            // Puerta overlay: usa dimensiones EXTERNAS
            int altoPuerta = b.altoMm - (REVEAL_BORDE_MM * 2);

            // total reveals horizontales = borde izq + borde der + entre puertas
            int revealsHoriz = (REVEAL_BORDE_MM * 2) + (REVEAL_ENTRE_MM * (num - 1));
            int anchoPuerta = (b.anchoMm - revealsHoriz) / num;

            if (anchoPuerta <= 0 || altoPuerta <= 0) {
                throw new IllegalArgumentException("Puertas inválidas: revise dimensiones/reveals/numPuertas.");
            }

            String matPuertaExt = safeId(b.materialPuertaExteriorId, b.materialEstructuraId);
            String matPuertaInt = safeId(b.materialPuertaInteriorId, b.materialEstructuraId);

            // Canto perimetral completo (4 lados)
            for (int i = 1; i <= num; i++) {
                piezas.add(pieceConCantoPerimetral("Puerta " + i + " (Ext)", matPuertaExt, 1, altoPuerta, anchoPuerta));
                piezas.add(pieceConCantoPerimetral("Puerta " + i + " (Int)", matPuertaInt, 1, altoPuerta, anchoPuerta));
            }
        }


        // ====== GAVETAS (FRENTES OVERLAY dentro del hueco) ======
        if (b.gavetasActivas && b.numGavetas > 0) {

            int num = b.numGavetas;

            int revealsVert = (REVEAL_BORDE_MM * 2) + (REVEAL_ENTRE_MM * (num - 1));
            int altoFrente = (altoInterno - revealsVert) / num;
            int anchoFrente = anchoInterno - (REVEAL_BORDE_MM * 2);

            if (altoFrente <= 0 || anchoFrente <= 0) {
                throw new IllegalArgumentException("Gavetas inválidas: revise altoInterno/anchoInterno/reveals/numGavetas.");
            }

            int anchoCaja = anchoInterno - (HOLGURA_GAVETA_LATERAL_MM * 2);
            int fondoCaja = b.fondoMm - HOLGURA_GAVETA_FONDO_MM;
            int altoCaja = Math.max(80, altoFrente - 20);

            if (anchoCaja <= 0 || fondoCaja <= 0 || altoCaja <= 0) {
                throw new IllegalArgumentException("Caja de gaveta inválida: revise holguras/fondo/ancho.");
            }

            String matGavExt = safeId(b.materialGavetaExteriorId, b.materialEstructuraId);
            String matGavInt = safeId(b.materialGavetaInteriorId, b.materialEstructuraId);

            for (int i = 1; i <= num; i++) {

                // ✅ Frente siempre (ext/int según selección ya viene en matGavExt/matGavInt)
                piezas.add(pieceConCantoPerimetral("Frente gaveta " + i + " (Ext)", matGavExt, 1, altoFrente, anchoFrente));
                piezas.add(pieceConCantoPerimetral("Frente gaveta " + i + " (Int)", matGavInt, 1, altoFrente, anchoFrente));

                switch (b.tipoGaveta) {

                    case COCINA -> {
                        // ✅ Cocina: SOLO "piso" + "atrás" (sin laterales)
                        piezas.add(new Piece("Gaveta " + i + " - Frente/Atras", matGavInt, 1, altoCaja, anchoCaja));
                        piezas.add(new Piece("Gaveta " + i + " - Piso", matGavInt, 1, anchoCaja, fondoCaja));
                    }

                    case CLOSET -> {
                        // ✅ Closet: caja completa
                        piezas.add(new Piece("Gaveta " + i + " - Laterales", matGavInt, 2, altoCaja, fondoCaja));
                        piezas.add(new Piece("Gaveta " + i + " - Frente/Atras", matGavInt, 1, altoCaja, anchoCaja));
                        piezas.add(new Piece("Gaveta " + i + " - Piso", matGavInt, 1, anchoCaja, fondoCaja));
                    }

                    case BANO -> {
                        // ✅ Baño: caja completa (aquí puede ajustar luego si ocupa refuerzos)
                        piezas.add(new Piece("Gaveta " + i + " - Laterales", matGavInt, 2, altoCaja, fondoCaja));
                        piezas.add(new Piece("Gaveta " + i + " - Frente/Atras", matGavInt, 1, altoCaja, anchoCaja));
                        piezas.add(new Piece("Gaveta " + i + " - Piso", matGavInt, 1, anchoCaja, fondoCaja));
                    }
                }
            }
        }
        return piezas;
    }

    private static String safeId(String preferred, String fallback) {
        if (preferred == null || preferred.trim().isEmpty()) return fallback;
        return preferred.trim();
    }

    // Canto al frente: por convención, "frente" lo marcamos en el lado LARGO (largoMm)
    private static Piece pieceConCantoFrontalLargo(String nombre, String materialId, int cantidad, int largoMm, int anchoMm) {
        Piece p = new Piece(nombre, materialId, cantidad, largoMm, anchoMm);
        p.cantoLargo1 = true;
        return p;
    }

    private static Piece pieceConCantoPerimetral(String nombre, String materialId, int cantidad, int largoMm, int anchoMm) {
        Piece p = new Piece(nombre, materialId, cantidad, largoMm, anchoMm);
        p.cantoLargo1 = true;
        p.cantoLargo2 = true;
        p.cantoAncho1 = true;
        p.cantoAncho2 = true;
        return p;
    }
}
