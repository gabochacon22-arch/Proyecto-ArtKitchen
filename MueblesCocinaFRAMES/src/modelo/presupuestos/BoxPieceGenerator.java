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
    
    private static final int REFUERZO_ANCHO_MM = 100; // 10 cm
    private static final String REFUERZO_MATERIAL_ID = "MELAMINA_18_BLANCO";

    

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
            String matEstExt = safeId(b.materialEstanteExteriorId);
            String matEstInt = safeId(b.materialEstanteInteriorId);

            if (matEstExt != null) {
                piezas.add(pieceConCantoFrontalLargo("Estante (Ext)", matEstExt, b.numEstantes, anchoInterno, b.fondoMm));
            }
            if (matEstInt != null) {
                piezas.add(pieceConCantoFrontalLargo("Estante (Int)", matEstInt, b.numEstantes, anchoInterno, b.fondoMm));
            }
        }  
        // ===== REFUERZOS =====
        // Piezas tipo “tira”: largo = anchoInterno, ancho = 100mm, material = melamina
        if (b.refuerzosActivos && b.numRefuerzos >= 2) {
            piezas.add(new Piece(
                "Refuerzo",
                REFUERZO_MATERIAL_ID,
                b.numRefuerzos,
                anchoInterno,          // largo variable del módulo
                REFUERZO_ANCHO_MM      // 10cm fijo
            ));
        }

        // ====== PUERTAS (OVERLAY) ======
        if (b.puertasActivas && b.numPuertas > 0) {
            int num = b.numPuertas;

            int altoPuerta = b.altoMm - (REVEAL_BORDE_MM * 2);

            int revealsHoriz = (REVEAL_BORDE_MM * 2) + (REVEAL_ENTRE_MM * (num - 1));
            int anchoPuerta = (b.anchoMm - revealsHoriz) / num;

            if (anchoPuerta <= 0 || altoPuerta <= 0) {
                throw new IllegalArgumentException("Puertas inválidas: revise dimensiones/reveals/numPuertas.");
            }

            String matPuertaExt = safeId(b.materialPuertaExteriorId);
            String matPuertaInt = safeId(b.materialPuertaInteriorId);

            // ✅ Exterior (solo si el checkbox está activo)
            if (matPuertaExt != null) {
                piezas.add(pieceConCantoPerimetral("Puerta (Ext)", matPuertaExt, num, altoPuerta, anchoPuerta));
            }

            // ✅ Interior (solo si el checkbox está activo)
            if (matPuertaInt != null) {
                piezas.add(pieceConCantoPerimetral("Puerta (Int)", matPuertaInt, num, altoPuerta, anchoPuerta));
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

            String matGavExt = safeId(b.materialGavetaExteriorId);
            String matGavInt = safeId(b.materialGavetaInteriorId);

            // ✅ Frentes (agrupados)
            if (matGavExt != null) {
                piezas.add(pieceConCantoPerimetral("Frente gaveta (Ext)", matGavExt, num, altoFrente, anchoFrente));
            }
            if (matGavInt != null) {
                piezas.add(pieceConCantoPerimetral("Frente gaveta (Int)", matGavInt, num, altoFrente, anchoFrente));
            }

            // ✅ Caja (depende del tipo)
            // Si no hay material interior, no se puede fabricar caja (usted puede cambiar esta regla si quiere)
            if (matGavInt == null) {
                return piezas; // solo frentes, si aplica
            }

            switch (b.tipoGaveta) {

                case COCINA -> {
                    // ✅ Cocina: SOLO piso + frente/atrás (sin laterales)
                    piezas.add(new Piece("Gaveta - Frente/Atras", matGavInt, 2 * num, altoCaja, anchoCaja));
                    piezas.add(new Piece("Gaveta - Piso",         matGavInt, 1 * num, anchoCaja, fondoCaja));
                }

                case CLOSET -> {
                    // ✅ Closet: caja completa
                    piezas.add(new Piece("Gaveta - Laterales",    matGavInt, 2 * num, altoCaja, fondoCaja));
                    piezas.add(new Piece("Gaveta - Frente/Atras", matGavInt, 2 * num, altoCaja, anchoCaja));
                    piezas.add(new Piece("Gaveta - Piso",         matGavInt, 1 * num, anchoCaja, fondoCaja));
                }

                case BANO -> {
                    // ✅ Baño: caja completa (ajuste si necesita refuerzos)
                    piezas.add(new Piece("Gaveta - Laterales",    matGavInt, 2 * num, altoCaja, fondoCaja));
                    piezas.add(new Piece("Gaveta - Frente/Atras", matGavInt, 2 * num, altoCaja, anchoCaja));
                    piezas.add(new Piece("Gaveta - Piso",         matGavInt, 1 * num, anchoCaja, fondoCaja));
                }
            }
        }

        return piezas;
    }

    private static String safeId(String preferred) {
        if (preferred == null || preferred.trim().isEmpty()) return null;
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
