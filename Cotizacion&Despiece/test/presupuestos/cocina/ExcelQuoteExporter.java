/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presupuestos.cocina;

import java.io.File;
import java.io.FileOutputStream;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;


/**
 *
 * @author MSI
 */
public class ExcelQuoteExporter {
      public void export(File out, QuoteInput in, QuoteResult r) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {

            Sheet interno = wb.createSheet("INTERNO");
            Sheet cliente = wb.createSheet("CLIENTE");

            CellStyle money = moneyStyle(wb);
            CellStyle header = headerStyle(wb);
            CellStyle bold = boldStyle(wb);

            // ---- INTERNO (tabla detalle) ----
            int row = 0;
            Row h = interno.createRow(row++);
            String[] cols = {"Código","Categoría","Descripción","Unidad","Cantidad","P.Unit (sin IVA)","Desc %","Subtotal sin IVA","IVA 13%","Total con IVA"};
            for (int i=0;i<cols.length;i++){
                Cell c = h.createCell(i);
                c.setCellValue(cols[i]);
                c.setCellStyle(header);
                interno.setColumnWidth(i, (i==2? 9000: 4200));
            }

            for (QuoteLine line : r.lines) {
                Row rr = interno.createRow(row++);
                rr.createCell(0).setCellValue(line.code);
                rr.createCell(1).setCellValue(line.category.name());
                rr.createCell(2).setCellValue(line.description);
                rr.createCell(3).setCellValue(line.unit);

                rr.createCell(4).setCellValue(line.qty);

                Cell pu = rr.createCell(5); pu.setCellValue(line.unitPrice); pu.setCellStyle(money);
                rr.createCell(6).setCellValue(line.discountPct);

                double sub = line.subtotalSinIva();
                Cell cs = rr.createCell(7); cs.setCellValue(sub); cs.setCellStyle(money);

                double iva = sub * QuoteResult.IVA;
                Cell ci = rr.createCell(8); ci.setCellValue(iva); ci.setCellStyle(money);

                double tot = sub + iva;
                Cell ct = rr.createCell(9); ct.setCellValue(tot); ct.setCellStyle(money);
            }

            // Totales internos
            Row t1 = interno.createRow(row++);
            t1.createCell(6).setCellValue("IVA Total");
            Cell iv = t1.createCell(9); iv.setCellValue(r.ivaTotal); iv.setCellStyle(money);

            Row t2 = interno.createRow(row++);
            t2.createCell(6).setCellValue("Total General");
            Cell tg = t2.createCell(9); tg.setCellValue(r.totalGeneral); tg.setCellStyle(money);

            // ---- CLIENTE (Resumen estilo cuadrito) ----
            int cr = 0;

            cr = title(cliente, cr, "Cotización de Cocina", header);

            cr = section(cliente, cr, "A. Costo del Mobiliario", header);

            cr = lineMoney(cliente, cr, "Mobiliario (incluye instalación/otros según aplique)", r.totalMobiliarioConIva, money);
            cr = lineMoney(cliente, cr, "Total", r.totalMobiliarioConIva, money, bold);

            cr++; // espacio

            cr = section(cliente, cr, "B. Costo del Sobre o Encimera", header);

            // Aquí puede mostrar cada sublínea o solo el total; su jefe prefiere simple.
            cr = lineMoney(cliente, cr, "Sobre / Encimera", r.totalEncimeraConIva, money);
            cr = lineMoney(cliente, cr, "Total", r.totalEncimeraConIva, money, bold);

            cr++; // espacio

            // Total general
            Row tot = cliente.createRow(cr++);
            Cell a = tot.createCell(0); a.setCellValue("Total"); a.setCellStyle(header);
            Cell b = tot.createCell(1); b.setCellValue(r.totalGeneral); b.setCellStyle(money);

            cliente.setColumnWidth(0, 11000);
            cliente.setColumnWidth(1, 5000);

            try (FileOutputStream fos = new FileOutputStream(out)) {
                wb.write(fos);
            }
        }
    }

    private int title(Sheet s, int r, String text, CellStyle style) {
        Row row = s.createRow(r++);
        Cell c = row.createCell(0);
        c.setCellValue(text);
        c.setCellStyle(style);
        s.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(r-1,r-1,0,1));
        return r;
    }

    private int section(Sheet s, int r, String text, CellStyle style) {
        Row row = s.createRow(r++);
        Cell c = row.createCell(0);
        c.setCellValue(text);
        c.setCellStyle(style);
        s.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(r-1,r-1,0,1));
        return r;
    }

    private int lineMoney(Sheet s, int r, String label, double value, CellStyle money) {
        Row row = s.createRow(r++);
        row.createCell(0).setCellValue(label);
        Cell v = row.createCell(1); v.setCellValue(value); v.setCellStyle(money);
        return r;
    }

    private int lineMoney(Sheet s, int r, String label, double value, CellStyle money, CellStyle labelStyle) {
        Row row = s.createRow(r++);
        Cell l = row.createCell(0); l.setCellValue(label); l.setCellStyle(labelStyle);
        Cell v = row.createCell(1); v.setCellValue(value); v.setCellStyle(money);
        return r;
    }

    private CellStyle moneyStyle(Workbook wb) {
        CellStyle st = wb.createCellStyle();
        DataFormat df = wb.createDataFormat();
        st.setDataFormat(df.getFormat("₡#,##0.00"));
        return st;
    }

    private CellStyle headerStyle(Workbook wb) {
        CellStyle st = wb.createCellStyle();
        org.apache.poi.ss.usermodel.Font f = wb.createFont();
        f.setBold(true);
        st.setFont(f);

        st.setFillForegroundColor((short) 22); // gris claro
        //st.setFillPattern(CellStyle.SOLID_FOREGROUND);
        //st.setBorderBottom(CellStyle.BORDER_THIN);

        return st;
    }

    private CellStyle boldStyle(Workbook wb) {
        CellStyle st = wb.createCellStyle();
        org.apache.poi.ss.usermodel.Font f = wb.createFont();
        f.setBold(true);
        st.setFont(f);
        return st;
    }
}
