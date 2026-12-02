package archivoManager;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelPreciosLoader {

    public static class PrecioRow {
        public double cant;
        public String material;
        public String descripcion;
        public double costo;
        public double costoXM;
        public double costoIva;
        public double costoTotal;
    }

    public static List<PrecioRow> leerBDPrecios(File file) throws Exception {
        try (FileInputStream fis = new FileInputStream(file);
             Workbook wb = new XSSFWorkbook(fis)) {

            Sheet sh = wb.getSheet("BD precios");
            if (sh == null) {
                throw new IllegalArgumentException("No existe la hoja 'BD precios' en el Excel.");
            }

            DataFormatter fmt = new DataFormatter();
            FormulaEvaluator eval = wb.getCreationHelper().createFormulaEvaluator();

            int headerRowIdx = encontrarFilaHeader(sh, fmt, eval);
            if (headerRowIdx < 0) {
                throw new IllegalArgumentException("No se encontró encabezado con 'Material' / 'Descripción' en 'BD precios'.");
            }

            Row header = sh.getRow(headerRowIdx);
            Map<String, Integer> col = mapearColumnas(header, fmt, eval);

            // Requeridas (como su screenshot)
            int cCant       = col.getOrDefault("cant", -1);
            int cMaterial   = col.getOrDefault("material", -1);
            int cDesc       = col.getOrDefault("descripción", col.getOrDefault("descripcion", -1));
            int cCosto      = col.getOrDefault("costo", -1);
            int cCostoXM    = col.getOrDefault("costo x m", col.getOrDefault("costo x m.", -1));
            int cCostoIva   = col.getOrDefault("costo ivi", col.getOrDefault("costo iva", -1));
            int cCostoTotal = col.getOrDefault("costo total", -1);

            if (cMaterial < 0 || cDesc < 0 || cCosto < 0 || cCostoXM < 0 || cCostoIva < 0 || cCostoTotal < 0) {
                throw new IllegalArgumentException("Faltan columnas. Verifique que existan: Material, Descripción, Costo, Costo x M, Costo IVI/IVA, Costo total.");
            }

            List<PrecioRow> out = new ArrayList<>();

            int last = sh.getLastRowNum();
            for (int r = headerRowIdx + 1; r <= last; r++) {
                Row row = sh.getRow(r);
                if (row == null) continue;

                String material = leerString(row, cMaterial, fmt, eval);
                String desc     = leerString(row, cDesc, fmt, eval);

                // criterio de fin: si viene completamente vacío, saltar (o podría cortar si su excel tiene bloques)
                if ((material == null || material.isBlank()) && (desc == null || desc.isBlank())) {
                    continue;
                }

                PrecioRow pr = new PrecioRow();
                pr.cant       = (cCant >= 0) ? leerDouble(row, cCant, fmt, eval) : 0.0;
                pr.material   = material == null ? "" : material.trim();
                pr.descripcion= desc == null ? "" : desc.trim();
                pr.costo      = leerDouble(row, cCosto, fmt, eval);
                pr.costoXM    = leerDouble(row, cCostoXM, fmt, eval);
                pr.costoIva   = leerDouble(row, cCostoIva, fmt, eval);
                pr.costoTotal = leerDouble(row, cCostoTotal, fmt, eval);

                out.add(pr);
            }

            return out;
        }
    }

    private static int encontrarFilaHeader(Sheet sh, DataFormatter fmt, FormulaEvaluator eval) {
        // Busca en las primeras ~30 filas alguna que contenga "Material" y "Descripción"
        int max = Math.min(30, sh.getLastRowNum());
        for (int r = 0; r <= max; r++) {
            Row row = sh.getRow(r);
            if (row == null) continue;

            String a = "";
            String b = "";
            for (int c = 0; c < Math.min(20, row.getLastCellNum()); c++) {
                String v = normalizar(leerString(row, c, fmt, eval));
                if (v.contains("material")) a = v;
                if (v.contains("descripcion") || v.contains("descripción")) b = v;
            }
            if (!a.isEmpty() && !b.isEmpty()) return r;
        }
        return -1;
    }

    private static Map<String, Integer> mapearColumnas(Row header, DataFormatter fmt, FormulaEvaluator eval) {
        Map<String, Integer> map = new HashMap<>();
        short last = header.getLastCellNum();

        for (int c = 0; c < last; c++) {
            String name = normalizar(leerString(header, c, fmt, eval));
            if (name.isBlank()) continue;

            // normalizaciones típicas
            name = name.replace("í", "i").replace("ó", "o").replace("á", "a").replace("é", "e").replace("ú", "u");

            map.put(name, c);
        }

        // “costo x m” puede venir con espacios/variantes
        // (el map ya guarda el string normalizado)
        return map;
    }

    private static String normalizar(String s) {
        if (s == null) return "";
        return s.trim().toLowerCase().replaceAll("\\s+", " ");
    }

    private static String leerString(Row row, int col, DataFormatter fmt, FormulaEvaluator eval) {
        Cell cell = row.getCell(col, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) return "";
        return fmt.formatCellValue(cell, eval);
    }

    private static double leerDouble(Row row, int col, DataFormatter fmt, FormulaEvaluator eval) {
        Cell cell = row.getCell(col, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) return 0.0;

        try {
            if (cell.getCellType() == CellType.FORMULA) {
                CellValue cv = eval.evaluate(cell);
                if (cv == null) return 0.0;
                if (cv.getCellType() == CellType.NUMERIC) return cv.getNumberValue();
                String s = cv.formatAsString();
                return parseNumero(s);
            }

            if (cell.getCellType() == CellType.NUMERIC) {
                return cell.getNumericCellValue();
            }

            // Si viene como texto con ₡, comas, etc.
            String s = fmt.formatCellValue(cell, eval);
            return parseNumero(s);

        } catch (Exception ex) {
            // Si algo raro ocurre, intente parsear como string mostrado
            String s = fmt.formatCellValue(cell, eval);
            return parseNumero(s);
        }
    }

    private static double parseNumero(String s) {
        if (s == null) return 0.0;
        s = s.trim();
        if (s.isEmpty()) return 0.0;

        // Quitar moneda y espacios
        s = s.replace("₡", "").replace("\u00A0", "").replaceAll("\\s+", "");

        // Detectar formato ES: 12.345,67
        if (s.contains(",") && s.lastIndexOf(",") > s.lastIndexOf(".")) {
            s = s.replace(".", "").replace(",", ".");
            return Double.parseDouble(s);
        }

        // Formato US: 12,345.67
        s = s.replace(",", "");
        return Double.parseDouble(s);
    }
}
