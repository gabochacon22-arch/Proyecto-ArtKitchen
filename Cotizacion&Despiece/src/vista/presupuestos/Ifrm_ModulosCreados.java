package vista.presupuestos;
import com.lowagie.text.PageSize;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.presupuestos.FurnitureCostBreakdown;
import modelo.presupuestos.FurnitureCostCalculator;
import modelo.presupuestos.MaterialCatalog;
import modelo.presupuestos.ModuleCatalog;
import modelo.presupuestos.SavedModules;
import modelo.presupuestos.PersonalizacionTablas;
import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import java.io.FileInputStream;
import org.apache.poi.ss.usermodel.*;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import javax.swing.JFileChooser;
import javax.swing.JTable;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import java.awt.RenderingHints;
import java.util.ArrayList;
import modelo.presupuestos.ArchivoSeguroUtil;



public class Ifrm_ModulosCreados extends javax.swing.JInternalFrame {

    private static final double IVA = 0.13;
    private static final double GANANCIA_AK = 2.2;
    private static final double DESCUENTO_PCT = 0.20;
    private double totalEmpresaConIvaAcumulado = 0.0;
    private final List<SavedModules> modulosEnTabla = new ArrayList<>();
    private boolean updatingIvi = false;

    // filas editables (sección B)
    private static final int ROW_A_TOTAL       = 8;   // Total Sección A (según su formato)
    private static final int ROW_B_SOBRE       = 10;
    private static final int ROW_B_SALPICADERO = 11;
    private static final int ROW_B_ISLA        = 12;
    private static final int ROW_B_CASCADA     = 13;
    private static final int ROW_B_CONTRATAPA  = 14;
    private static final int ROW_B_HUECO       = 15;
    private static final int ROW_B_TRANSPORTE  = 16;  // Transporte (Sección B)
    private static final int ROW_B_TOTAL       = 17;   // "Total" de sección B
    private static final int ROW_TOTAL_FINAL   = 18; // "Total" final amarillo (si lo usa)
    private javax.swing.table.DefaultTableModel modelBdPrecios;

    private static class MaterialSeccionBItem {
        final String nombre;
        final double usdPorMl; 
        MaterialSeccionBItem(String nombre, double usdPorMl) {
            this.nombre = nombre;
            this.usdPorMl = usdPorMl;
        }
        @Override
        public String toString() { return nombre; }
    }
    
    private MaterialCatalog materialCatalog;
    private ModuleCatalog moduleCatalog;
    private DefaultTableModel modeloCliente;
    private DefaultTableModel model;

    public Ifrm_ModulosCreados() {
        initComponents();
        initExtrasTable();
        File excel = getExcelBdPreciosConfigurado();
        if (excel != null) {
            loadBdPreciosToTable(excel);
        } else {
            // Si no existe ninguno, puede pedirlo de una vez (opcional)
            // importarExcelBdPrecios();
        }

        initData();
        initTable();
        recargarCombo();
        hookButtons();
        modelo.presupuestos.GasolinaStore.load();
        modeloCliente = PersonalizacionTablas.formatoCotizacion(jtbl_presupuestoCliente);
        initComboMaterialSeccionB();
        instalarListenerIvi(modeloCliente);
                chbx_IvaSeccionBOG.addActionListener(e -> recalcularSeccionBPorMaterialEIVA());
        cbx_MaterialSeccionB.addActionListener(e -> recalcularSeccionBPorMaterialEIVA());
        recalcularSeccionBPorMaterialEIVA();
        
        txt_transpXkmRecorridoMobilario.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
        private void run() { 
            recalcularTodo(); 
        }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { run(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { run(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { run(); }
        });
        
        txt_transpXkmRecorridoEncimera.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
        private void run() { recalcularTodo(); }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { run(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { run(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { run(); }
        });

    }
    

    private String getCellString(Row row, int col, DataFormatter fmt, FormulaEvaluator eval) {
        if (row == null || col < 0) return "";
        Cell cell = row.getCell(col, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) return "";
        return fmt.formatCellValue(cell, eval);
    }

    private String norm(String s) {
        if (s == null) return "";
        s = s.trim().toLowerCase();
        s = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        s = s.replaceAll("\\s+", " ");
        return s;
    }

    private double parseMoneyFlexible(String s) {
        if (s == null) {
            return 0.0;
        }

        s = s.replace("₡", "").replace("\u00A0", " ").trim();
        s = s.replace("–", "-").replace("—", "-");
        s = s.replaceAll("\\s+", "");
        if (s.isEmpty() || s.equals("-") || s.equals("-0") || s.equals("0") || s.equals("0.0") || s.equals("0,0")) {
            return 0.0;
        }
        s = s.replaceAll("[^0-9,\\.\\-]", "");
        if (s.isEmpty() || s.equals("-")) {
            return 0.0;
        }

        // ES: 46.386,48 -> 46386.48
        if (s.contains(",") && s.lastIndexOf(",") > s.lastIndexOf(".")) {
            s = s.replace(".", "").replace(",", ".");
            try {
                return Double.parseDouble(s);
            } catch (Exception e) {
                return 0.0;
            }
        }

        // US: 46,386.48 -> 46386.48
        s = s.replace(",", "");
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            return 0.0;
        }
    }

    
    private void initComboMaterialSeccionB() {
        DefaultComboBoxModel<MaterialSeccionBItem> m = new DefaultComboBoxModel<>();
        m.addElement(new MaterialSeccionBItem("Cuarzo", 230));
        m.addElement(new MaterialSeccionBItem("Porcelánico", 350));
        cbx_MaterialSeccionB.setModel(m);

        // ✅ Para mostrar "230  Cuarzo" (número a la izquierda)
        cbx_MaterialSeccionB.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            String txt = (value == null) ? "" : (String.format("%.0f", value.usdPorMl) + "   " + value.nombre);
            JLabel lb = new JLabel(txt);
            lb.setOpaque(true);
            if (isSelected) {
                lb.setBackground(list.getSelectionBackground());
                lb.setForeground(list.getSelectionForeground());
            } else {
                lb.setBackground(list.getBackground());
                lb.setForeground(list.getForeground());
            }
            return lb;
        });
    }

    private MaterialSeccionBItem getMaterialB() {
        Object o = cbx_MaterialSeccionB.getSelectedItem();
        return (o instanceof MaterialSeccionBItem) ? (MaterialSeccionBItem) o : new MaterialSeccionBItem("Porcelánico", 350);
    }

    // Tipo de cambio (por ahora usando gasolina como usted dijo)
    private double getTipoCambio() {
        modelo.presupuestos.DolarStore.load(); // opcional si ya lo carga al inicio de la app
        return modelo.presupuestos.DolarStore.getTipoCambio();
    }

    private void recalcularSeccionBPorMaterialEIVA() {
        if (modeloCliente == null) return;

        MaterialSeccionBItem mat = getMaterialB();
        double tipoCambio = getTipoCambio(); // por ahora gasolina SIN IVA como "tipo de cambio"

        boolean incluyeIva = (chbx_IvaSeccionBOG != null && chbx_IvaSeccionBOG.isSelected());
        double factorIva = incluyeIva ? (1.0 + IVA) : 1.0;

        // Precio CRC por mL (o por unidad de medida que usted esté usando en esas filas)
        double precioUnitCRC = mat.usdPorMl * tipoCambio * factorIva;

        updatingIvi = true;
        try {
            // Filas afectadas por material (NO incluye Hueco ni Transporte)
            int[] filasMaterial = {
                ROW_B_SOBRE,
                ROW_B_SALPICADERO,
                ROW_B_ISLA,
                ROW_B_CASCADA,
                ROW_B_CONTRATAPA
            };

            for (int row : filasMaterial) {
                double cant = parseDoubleFlexible(modeloCliente.getValueAt(row, 0));
                double total = cant * precioUnitCRC;
                modeloCliente.setValueAt(money(total), row, 2);
            }

            // Hueco brillado: si usted quiere que también respete el IVA del checkbox, aplíquelo aquí.
            // Si NO quiere que lleve IVA nunca, deje huecoUnit = 35000.0 siempre.
            double huecoUnit = 35000.0 * factorIva;
            double cantHueco = parseDoubleFlexible(modeloCliente.getValueAt(ROW_B_HUECO, 0));
            modeloCliente.setValueAt(money(cantHueco * huecoUnit), ROW_B_HUECO, 2);

            // Transporte encimera ya lo setea recalcularTodo(); aquí solo sumamos y totalizamos.
            recalcularTotalSeccionB(modeloCliente);

            double totalA = parseMoney(String.valueOf(modeloCliente.getValueAt(ROW_A_TOTAL, 2)));
            double totalB = parseMoney(String.valueOf(modeloCliente.getValueAt(ROW_B_TOTAL, 2)));
            modeloCliente.setValueAt(money(totalA + totalB), ROW_TOTAL_FINAL, 2);

        } finally {
            updatingIvi = false;
        }
    }
    
    
    private boolean updatingExtras = false;

    private void initExtrasTable() {

        // 1) Modelo primero
        modelBdPrecios = new DefaultTableModel(
                new Object[]{"Cant", "Descripción", "Precio F AK", "Total"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return c == 0; // solo Cant editable
            }
        };

        // 2) Setear modelo a la tabla
        jtbl_extras.setModel(modelBdPrecios);
        jtbl_extras.setRowHeight(22);

        // 3) Anchos de columnas (DESPUÉS del setModel)
        jtbl_extras.getColumnModel().getColumn(0).setPreferredWidth(60);   // Cant
        jtbl_extras.getColumnModel().getColumn(1).setPreferredWidth(520);  // Descripción
        jtbl_extras.getColumnModel().getColumn(2).setPreferredWidth(130);  // Precio
        jtbl_extras.getColumnModel().getColumn(3).setPreferredWidth(130);  // Total

        // 4) Render para alinear números a la derecha
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);

        jtbl_extras.getColumnModel().getColumn(0).setCellRenderer(right); // Cant (opcional, se ve bien)
        jtbl_extras.getColumnModel().getColumn(2).setCellRenderer(right); // Precio
        jtbl_extras.getColumnModel().getColumn(3).setCellRenderer(right); // Total

        // 5) Listener: cuando cambia Cant, recalcula Total y la tabla amarilla
        modelBdPrecios.addTableModelListener(e -> {
            if (updatingExtras) {
                return;
            }
            if (e.getType() != javax.swing.event.TableModelEvent.UPDATE) {
                return;
            }

            int row = e.getFirstRow();
            int col = e.getColumn();

            if (col != 0) {
                return; // solo Cant
            }
            // Dentro de modelBdPrecios.addTableModelListener en initExtrasTable():
            try {
                updatingExtras = true;

                String precioTxt = String.valueOf(modelBdPrecios.getValueAt(row, 2)).trim();
                double cant = parseDoubleFlexible(modelBdPrecios.getValueAt(row, 0));

                if (cant < 0) {
                    cant = 0;
                    modelBdPrecios.setValueAt(0, row, 0);
                }

                if (precioTxt.equalsIgnoreCase("SIN PRECIO")) {
                    if (cant > 0) {
                        JOptionPane.showMessageDialog(this,
                                "Este artículo no tiene precio asignado en el Excel.",
                                "Aviso", JOptionPane.WARNING_MESSAGE);
                        modelBdPrecios.setValueAt(0, row, 0);
                    }
                    modelBdPrecios.setValueAt(money(0.0), row, 3);
                } else {
                    double precio = parseMoneyFlexible(precioTxt);
                    modelBdPrecios.setValueAt(money(cant * precio), row, 3);
                }
            } finally {
                updatingExtras = false;
            }
            recalcularTodo();
        });
    }



    private int findHeaderRowBd(Sheet sheet, DataFormatter fmt, FormulaEvaluator eval) {
        for (int r = 0; r <= Math.min(sheet.getLastRowNum(), 60); r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;

            boolean hasDesc = false;
            boolean hasFAK = false;

            for (int c = 0; c < Math.min(row.getLastCellNum(), 60); c++) {
                String v = norm(getCellString(row, c, fmt, eval));
                if (v.equals("descripcion")) hasDesc = true;
                if (v.equals("precio f ak") || v.equals("precio fak")) hasFAK = true;
            }
            if (hasDesc && hasFAK) return r;
        }
        return -1;
    }

    private int findColBd(Row header, String expectedNorm, DataFormatter fmt, FormulaEvaluator eval) {
        if (header == null) return -1;
        for (int c = 0; c < header.getLastCellNum(); c++) {
            String v = norm(getCellString(header, c, fmt, eval));
            if (v.equals(expectedNorm)) return c;
            if (expectedNorm.equals("precio f ak") && (v.equals("precio f ak") || v.equals("precio fak"))) return c;
        }
        return -1;
    }

    
    public void loadBdPreciosToTable(File excelFile) {
    if (excelFile == null || !excelFile.exists()) {
        JOptionPane.showMessageDialog(this,
            "No hay Excel configurado.\nUse una opción para 'Importar Excel'.",
            "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
    }

    modelBdPrecios.setRowCount(0);

    try (FileInputStream fis = new FileInputStream(excelFile);
         Workbook wb = WorkbookFactory.create(fis)) {

        Sheet sheet = ArchivoSeguroUtil.buscarHojaBdPrecios(wb);
        if (sheet == null) {
            JOptionPane.showMessageDialog(this,
                "No existe la hoja 'BD Precios' en el Excel.",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Locale loc = new Locale("es", "CR");
        DataFormatter fmt = new DataFormatter(loc);
        FormulaEvaluator eval = wb.getCreationHelper().createFormulaEvaluator();

        int headerRow = findHeaderRowBd(sheet, fmt, eval);
        if (headerRow < 0) {
            JOptionPane.showMessageDialog(this,
                "No encontré encabezados para 'Descripción' y 'Precio F AK'.",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Row header = sheet.getRow(headerRow);
        int cDesc = findColBd(header, "descripcion", fmt, eval);
        int cFAK  = findColBd(header, "precio f ak", fmt, eval);

        if (cDesc < 0 || cFAK < 0) {
            JOptionPane.showMessageDialog(this,
                "No encontré columnas necesarias.\nDescripción=" + cDesc + " | Precio F AK=" + cFAK,
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        for (int r = headerRow + 1; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;

            String desc = getCellString(row, cDesc, fmt, eval).trim();
            String precioStr = getCellString(row, cFAK, fmt, eval).trim();

            if (desc.isEmpty()) continue;

            double precio = 0.0;
            boolean tienePrecio = true;

            if (precioStr.isEmpty() || precioStr.equals("-")) {
                tienePrecio = false;
            } else {
                precio = parseMoneyFlexible(precioStr);
                if (precio <= 0) tienePrecio = false;
            }

            double precioFinal = tienePrecio ? precio : 0.0;

            modelBdPrecios.addRow(new Object[]{
                0,                      // Cantidad inicial
                desc,
                tienePrecio ? money(precioFinal) : "SIN PRECIO",
                money(0.0)              // Total
            });

        }

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "Error leyendo Excel:\n" + ex.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
    }
}

   



    private String money(double v) {
        return "₡" + String.format("%,.2f", v);
    }

    private void instalarListenerIvi(DefaultTableModel modelo) {
        modelo.addTableModelListener(e -> {
        if (updatingIvi) return;
        if (e.getType() != javax.swing.event.TableModelEvent.UPDATE) return;

        int row = e.getFirstRow();
        int col = e.getColumn(); // puede ser -1 (ALL_COLUMNS)

        // Solo filas que afectan Sección B (incluye transporte)
        if (!esFilaSeccionBParaRecalculo(row)) return;

        boolean col0 = (col == 0);
        boolean col2 = (col == 2);
        boolean all  = (col == javax.swing.event.TableModelEvent.ALL_COLUMNS);

        // Solo reaccionamos a cambios en Cantidad (col 0) o Monto (col 2) o ALL
        if (!(col0 || col2 || all)) return;

        try {
            updatingIvi = true;

            // 1) Si cambió Cantidad (col 0) en filas 10..15 => recalcular monto col 2
            if ((col0 || all) && esFilaSeccionBCantidad(row)) {

                double cant = parseDoubleFlexible(modelo.getValueAt(row, 0));
                String detalle = String.valueOf(modelo.getValueAt(row, 1)).toLowerCase();

                // ✅ Filas que dependen del material seleccionado en Combo + IVA checkbox
                if (row == ROW_B_SOBRE ||
                    row == ROW_B_SALPICADERO ||
                    row == ROW_B_ISLA ||
                    row == ROW_B_CASCADA ||
                    row == ROW_B_CONTRATAPA) {

                    MaterialSeccionBItem mat = getMaterialB();
                    double tipoCambio = getTipoCambio();
                    double factorIva = (chbx_IvaSeccionBOG != null && chbx_IvaSeccionBOG.isSelected()) ? (1.0 + IVA) : 1.0;

                    // Precio unitario CRC por mL
                    double precioUnitCRC = mat.usdPorMl * tipoCambio * factorIva;

                    double total = cant * precioUnitCRC;
                    modelo.setValueAt(money(total), row, 2);

                } else {
                    // Hueco brillado u otros casos que usted mantiene “quemados”
                    double precioUnit = precioUnitarioIvi(detalle);
                    double total = cant * precioUnit;
                    modelo.setValueAt(money(total), row, 2);
                }
            }

            // 2) Recalcular Total Sección B (sumatoria 10..16)
            recalcularTotalSeccionB(modelo);

            // 3) Total final = Total A + Total B
            double totalA = parseMoney(String.valueOf(modelo.getValueAt(ROW_A_TOTAL, 2)));
            double totalB = parseMoney(String.valueOf(modelo.getValueAt(ROW_B_TOTAL, 2)));
            modelo.setValueAt(money(totalA + totalB), ROW_TOTAL_FINAL, 2);
            } finally {
                updatingIvi = false;
            }
        });
    }

    
    private boolean esFilaSeccionBCantidad(int row) {
        // filas con mL (10..15)
        return row >= ROW_B_SOBRE && row <= ROW_B_HUECO;
    }

    private boolean esFilaSeccionBParaRecalculo(int row) {
        // filas que afectan total B (10..16, incluye transporte)
        return row >= ROW_B_SOBRE && row <= ROW_B_TRANSPORTE;
    }


    
    private double precioUnitarioIvi(String detalle) {
        detalle = detalle.toLowerCase();

        if (detalle.contains("sobre o encimera")) return 185500.0;
        if (detalle.contains("salpicadero"))      return 185500.0;       
        if (detalle.contains("sobre de isla"))    return 185500.0;
        if (detalle.contains("cascada"))          return 185500.0;
        if (detalle.contains("contratapa"))       return 185500.0;
        if (detalle.contains("hueco brillado"))   return 35000.0;       

        return 0.0;
    }


    private void recalcularTotalSeccionB(DefaultTableModel modelo) {
        double suma = 0.0;

        for (int r = ROW_B_SOBRE; r <= ROW_B_TRANSPORTE; r++) {
            suma += parseMoney(String.valueOf(modelo.getValueAt(r, 2)));
        }

        modelo.setValueAt(money(suma), ROW_B_TOTAL, 2);
    }


    private double parseDoubleFlexible(Object v) {
        if (v == null) return 0.0;
        String s = v.toString().trim().replace(",", ".");
        if (s.isEmpty()) return 0.0;
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }   

    private void actualizarResumenCliente(double costoMaterialesConIvaEmpresa, double transporte) {
        DefaultTableModel modelo = (DefaultTableModel) jtbl_presupuestoCliente.getModel();

        double mobiliario = costoMaterialesConIvaEmpresa * GANANCIA_AK;
        double descuento = mobiliario * DESCUENTO_PCT;
        double otros = 0.0;

        double subtotal = mobiliario - descuento + transporte + otros;
        double ivaCliente = subtotal * IVA;
        double totalCliente = subtotal + ivaCliente;

        modelo.setValueAt(money(mobiliario), 2, 2);          // Mobiliario
        modelo.setValueAt("-" + money(descuento), 3, 2);     // Descuento
        modelo.setValueAt(money(transporte), 4, 2);          // Transporte
        modelo.setValueAt(money(otros), 5, 2);               // Otros
        modelo.setValueAt(money(subtotal), 6, 2);            // Subtotal
        modelo.setValueAt(money(ivaCliente), 7, 2);          // IVA
        modelo.setValueAt(money(totalCliente), 8, 2);        // Total
        modelo.setValueAt(money(totalCliente), 18, 2);       // Total final abajo
    }

        private double sumarCostoMaterialesEmpresaDesdeTabla() {
        double total = 0.0;
        for (int i = 0; i < model.getRowCount(); i++) {
            Object val = model.getValueAt(i, 2); // "Costo de Materiales" (empresa) 
            if (val == null) {
                continue;
            }
            String s = val.toString().replace("₡", "").replace("\u00A0", "").replaceAll("\\s+", "").replace(",", ""); // deja formato 12,345.67 -> 12345.67 
            if (!s.isEmpty()) {
                total += Double.parseDouble(s);
            }
        }
        return total;
    }
        
    private void recalcularTodo() {
        double kmMob = 0.0;
        double kmEnc = 0.0;

        try {
            kmMob = parseKm(txt_transpXkmRecorridoMobilario.getText());
            kmEnc = parseKm(txt_transpXkmRecorridoEncimera.getText());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double precioGasConIva = modelo.presupuestos.GasolinaStore.getPrecioConIva();

        double transporteMob = kmMob * precioGasConIva; // Sección A
        double transporteEnc = kmEnc * precioGasConIva; // Sección B

        double totalModulos = sumarColumnaComoDouble(4);   // jTable1 col "Total"
        double totalExtras = sumarExtrasComoDouble(); 
        totalEmpresaConIvaAcumulado = totalModulos + totalExtras;


        actualizarResumenCliente(totalEmpresaConIvaAcumulado, transporteMob);

        updatingIvi = true;
        try {
            // 1) Transporte encimera en Sección B
            modeloCliente.setValueAt(money(transporteEnc), ROW_B_TRANSPORTE, 2);

            // 2) Recalcular sección B completa (material + iva + hueco + total B + total final)
            recalcularSeccionBPorMaterialEIVA();

        } finally {
            updatingIvi = false;
        }
    }



    
    private void initData() {
        try {
            Files.createDirectories(Path.of("data"));
            materialCatalog = new MaterialCatalog(new File("data/materials.json"));
            moduleCatalog = new ModuleCatalog(new File("data/modules.json"));
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error cargando data:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void initTable() {
        model = new DefaultTableModel(new Object[]{"Cant", "Módulo", "Costo de Materiales", "Costo IVA", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        jTable1.setModel(model);
        jTable1.setRowHeight(24);

        // Anchos de columnas (después de setModel)
        jTable1.getColumnModel().getColumn(0).setMinWidth(45);
        jTable1.getColumnModel().getColumn(0).setPreferredWidth(50);
        jTable1.getColumnModel().getColumn(0).setMaxWidth(65);      // Cant compacta

        jTable1.getColumnModel().getColumn(1).setPreferredWidth(320); // Módulo amplio
        jTable1.getColumnModel().getColumn(2).setPreferredWidth(135); // Costo de Materiales
        jTable1.getColumnModel().getColumn(3).setPreferredWidth(115); // Costo IVA
        jTable1.getColumnModel().getColumn(4).setPreferredWidth(135); // Total

        // Alineación visual: Cant centrada y montos a la derecha
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        jTable1.getColumnModel().getColumn(0).setCellRenderer(center);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        jTable1.getColumnModel().getColumn(2).setCellRenderer(right);
        jTable1.getColumnModel().getColumn(3).setCellRenderer(right);
        jTable1.getColumnModel().getColumn(4).setCellRenderer(right);
    }

    private void recargarCombo() {
        if (moduleCatalog == null) return;
        List<SavedModules> mods = moduleCatalog.list();

        // ✅ Orden alfabético A-Z (ignorando mayúsculas/minúsculas y acentos)
        Collator collator = Collator.getInstance(new Locale("es", "CR"));
        collator.setStrength(Collator.PRIMARY);
        mods.sort(Comparator.comparing(m -> m.nombre == null ? "" : m.nombre, collator));

        jComboBox1.setModel(new DefaultComboBoxModel<>(mods.toArray(new SavedModules[0])));

        // ✅ Mostrar solo el nombre en el combo (por si SavedModules#toString no está sobreescrito)
        jComboBox1.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            String text = (value instanceof SavedModules) ? ((SavedModules) value).nombre : String.valueOf(value);
            JLabel lb = new JLabel(text == null ? "" : text);
            lb.setOpaque(true);
            if (isSelected) {
                lb.setBackground(list.getSelectionBackground());
                lb.setForeground(list.getSelectionForeground());
            } else {
                lb.setBackground(list.getBackground());
                lb.setForeground(list.getForeground());
            }
            return lb;
        });
    }
    
    private File getExcelBdPreciosConfigurado() {
        File local = ArchivoSeguroUtil.EXCEL_BD_PRECIOS.toFile();
        return local.exists() ? local : null;
    }

    private void guardarExcelBdPreciosPreferido(File chosen) {
        try {
            Files.createDirectories(ArchivoSeguroUtil.EXCEL_BD_PRECIOS.getParent());
            Files.copy(chosen.toPath(), ArchivoSeguroUtil.EXCEL_BD_PRECIOS,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el Excel en /data.\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void importarExcelBdPrecios() {
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
        fc.setDialogTitle("Seleccione el Excel (BD Precios)");
        int r = fc.showOpenDialog(this);

        if (r == javax.swing.JFileChooser.APPROVE_OPTION) {
            File chosen = fc.getSelectedFile();
            guardarExcelBdPreciosPreferido(chosen);

            // Cargar inmediatamente lo que quedó en /data
            loadBdPreciosToTable(new File("data/BD_Precios.xlsx"));
            JOptionPane.showMessageDialog(this,
                "Excel actualizado y cargado correctamente.",
                "OK", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private double sumarExtrasComoDouble() {
        double total = 0.0;

        for (int i = 0; i < modelBdPrecios.getRowCount(); i++) {
            Object v = modelBdPrecios.getValueAt(i, 3); // columna Total
            if (v == null) continue;
            total += parseMoney(v.toString());
        }

        return total;
    }


    private void hookButtons() {
        btn_agregar.addActionListener(e -> onAgregar());
        btn_eliminar.addActionListener(e -> onEliminar());
        btn_refrescarExcel.addActionListener(e -> importarExcelBdPrecios());
    }

    private void onAgregar() {
        try {
            Object o = jComboBox1.getSelectedItem();
            if (!(o instanceof SavedModules)) {
                JOptionPane.showMessageDialog(this, "Seleccione un módulo.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            SavedModules sm = (SavedModules) o;

            String sCant = JOptionPane.showInputDialog(this, "Cantidad:", "1");
            if (sCant == null) {
                return;
            }

            int cant = Integer.parseInt(sCant.trim());
            if (cant <= 0) {
                throw new IllegalArgumentException("Cantidad inválida.");
            }

            // ✅ COSTO BASE (SIN IVA) guardado en el módulo
            double baseSinIvaUnidad = sm.costoMateriales;
            if (baseSinIvaUnidad <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Este módulo no tiene costo guardado. Guárdelo de nuevo desde el creador.",
                        "Aviso", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // ✅ Calcular totales de la FILA (multiplicando por cantidad)
            double baseSinIvaTotal = baseSinIvaUnidad * cant;
            double ivaEmpresaTotal = baseSinIvaTotal * IVA;
            double empresaConIvaTotal = baseSinIvaTotal + ivaEmpresaTotal;

            // ✅ Agregar fila coherente (TODO en total por fila)
            model.addRow(new Object[]{
                cant,
                sm.nombre,
                money(baseSinIvaTotal), // Costo de Materiales (SIN IVA) total fila
                money(ivaEmpresaTotal), // IVA total fila
                money(empresaConIvaTotal) // Total con IVA (empresa) total fila
            });
            modulosEnTabla.add(sm);

            // ✅ Recalcular acumulado desde la tabla (sin parse raro extra)
            totalEmpresaConIvaAcumulado = sumarColumnaComoDouble(4); // columna "Total"
            recalcularTodo();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

    }

    private void onEliminar() {
        int row = jTable1.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una fila para eliminar.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        model.removeRow(row);
        if(row < modulosEnTabla.size()){
            modulosEnTabla.remove(row);
        }

        // ✅ Recalcular acumulado y refrescar tabla amarilla
        totalEmpresaConIvaAcumulado = sumarColumnaComoDouble(4); // columna "Total"
        recalcularTodo();
    }
        
    private double sumarColumnaComoDouble(int colIndex) {
        double total = 0.0;
        for (int i = 0; i < model.getRowCount(); i++) {
            Object v = model.getValueAt(i, colIndex);
            if (v == null) continue;
            total += parseMoney(v.toString());
        }
        return total;
    }

    // Parser tolerante a "₡46.386,48" (ES) y "₡46,386.48" (US)
    private double parseMoney(String s) {
        if (s == null) return 0.0;
        s = s.replace("₡", "").replace("\u00A0", "").replaceAll("\\s+", "").trim();
        if (s.isEmpty()) return 0.0;

        // Caso ES: 46.386,48  -> miles '.' y decimal ','
        if (s.contains(",") && s.lastIndexOf(",") > s.lastIndexOf(".")) {
            s = s.replace(".", "").replace(",", ".");
            return Double.parseDouble(s);
        }

        // Caso US: 46,386.48 -> miles ',' y decimal '.'
        s = s.replace(",", "");
        return Double.parseDouble(s);
    }
    
    private double parseKm(String s) {
        if (s == null) return 0.0;
        s = s.trim();
        if (s.isEmpty()) return 0.0;
        s = s.replace(",", ".");
        double km = Double.parseDouble(s);
        if (km < 0) throw new IllegalArgumentException("Los km no pueden ser negativos.");
        return km;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel(){
            private Image image;
            {
                try {
                    // Usar la ruta relativa dentro de la carpeta 'src'
                    image = ImageIO.read(getClass().getResource("/imagenes/fondoModulosCreados.jpg"
                    ));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            }
        };
        jScrollPane2 = new javax.swing.JScrollPane();
        jtbl_presupuestoCliente = new javax.swing.JTable();
        cbx_MaterialSeccionB = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        chbx_IvaSeccionBOG = new javax.swing.JCheckBox();
        jScrollPane3 = new javax.swing.JScrollPane();
        jtbl_extras = new javax.swing.JTable();
        btn_refrescarExcel = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        btn_exportarPDF = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btn_agregar = new javax.swing.JButton();
        btn_eliminar = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        txt_transpXkmRecorridoEncimera = new javax.swing.JTextField();
        txt_transpXkmRecorridoMobilario = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setTitle("Modulos creados");

        jtbl_presupuestoCliente.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        jScrollPane2.setViewportView(jtbl_presupuestoCliente);

        jLabel4.setText("Material sección B:");

        chbx_IvaSeccionBOG.setText("Lleva IVA? (Encimera, cascada, etc.)");

        jScrollPane3.setToolTipText("");

        jtbl_extras.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        jScrollPane3.setViewportView(jtbl_extras);

        btn_refrescarExcel.setText("Refrescar");
        btn_refrescarExcel.addActionListener(this::btn_refrescarExcelActionPerformed);

        jLabel5.setText("<html> Este botón es para cuando <br> se actualiza el excel </html> ");

        btn_exportarPDF.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_exportarPDF.setText("Exportar a PDF");
        btn_exportarPDF.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(255, 0, 0)));
        btn_exportarPDF.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_exportarPDF.addActionListener(this::btn_exportarPDFActionPerformed);

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Nombre del módulo:");

        jComboBox1.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/box-32.png"))); // NOI18N
        jLabel6.setText("Añadir Módulo");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        jScrollPane1.setViewportView(jTable1);

        btn_agregar.setBackground(javax.swing.UIManager.getDefaults().getColor("ToggleButton.tab.underlineColor"));
        btn_agregar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_agregar.setForeground(new java.awt.Color(255, 255, 255));
        btn_agregar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/add-32.png"))); // NOI18N
        btn_agregar.setText("Agregar");
        btn_agregar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_agregar.addActionListener(this::btn_agregarActionPerformed);

        btn_eliminar.setBackground(new java.awt.Color(247, 247, 250));
        btn_eliminar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_eliminar.setForeground(new java.awt.Color(255, 51, 0));
        btn_eliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/trash-32.png"))); // NOI18N
        btn_eliminar.setText("Eliminar");
        btn_eliminar.setBorder(javax.swing.BorderFactory.createEtchedBorder(java.awt.Color.red, null));
        btn_eliminar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/gas-can-40.png"))); // NOI18N
        jLabel3.setText("<html>   Transporte x km <br>recorrido de la encimera: </html> ");

        txt_transpXkmRecorridoEncimera.addActionListener(this::txt_transpXkmRecorridoEncimeraActionPerformed);

        txt_transpXkmRecorridoMobilario.addActionListener(this::txt_transpXkmRecorridoMobilarioActionPerformed);

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/gas-pump-40.png"))); // NOI18N
        jLabel2.setText("<html>Transporte x km <br>recorrido del mobiliario: </html> ");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(btn_agregar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btn_eliminar, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 48, Short.MAX_VALUE)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txt_transpXkmRecorridoMobilario, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txt_transpXkmRecorridoEncimera, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(265, 265, 265)
                                .addComponent(jLabel6)))
                        .addGap(0, 179, Short.MAX_VALUE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(26, 26, 26)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE, false)
                                .addComponent(btn_agregar, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btn_eliminar))
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(txt_transpXkmRecorridoEncimera, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(txt_transpXkmRecorridoMobilario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 299, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btn_refrescarExcel)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbx_MaterialSeccionB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(chbx_IvaSeccionBOG)
                            .addComponent(btn_exportarPDF, javax.swing.GroupLayout.PREFERRED_SIZE, 281, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jScrollPane3))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 327, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 393, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 67, Short.MAX_VALUE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(21, 21, 21)
                                .addComponent(btn_exportarPDF, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel4)
                                    .addComponent(cbx_MaterialSeccionB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(chbx_IvaSeccionBOG)
                                .addGap(135, 135, 135))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_refrescarExcel)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_agregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_agregarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btn_agregarActionPerformed

    private void txt_transpXkmRecorridoMobilarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_transpXkmRecorridoMobilarioActionPerformed
        recalcularTodo();
    }//GEN-LAST:event_txt_transpXkmRecorridoMobilarioActionPerformed

    private void txt_transpXkmRecorridoEncimeraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_transpXkmRecorridoEncimeraActionPerformed
        recalcularTodo();
    }//GEN-LAST:event_txt_transpXkmRecorridoEncimeraActionPerformed

    private void btn_exportarPDFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_exportarPDFActionPerformed
        JTable tabla = jtbl_presupuestoCliente;

        // Confirmar cualquier edición activa en ambas tablas
        if (tabla.isEditing()) {
            tabla.getCellEditor().stopCellEditing();
        }
        if (jtbl_extras.isEditing()) {
            jtbl_extras.getCellEditor().stopCellEditing();
        }
        tabla.clearSelection();

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Guardar cotización como PDF");
        fc.setFileFilter(new FileNameExtensionFilter("Archivos PDF (*.pdf)", "pdf"));
        fc.setSelectedFile(new File("Cotizacion.pdf"));

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = fc.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".pdf");
        }

        if (archivo.exists()) {
            int resp = JOptionPane.showConfirmDialog(
                    this,
                    "El archivo ya existe. ¿Desea reemplazarlo?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION
            );
            if (resp != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            int ancho = tabla.getWidth() > 0 ? tabla.getWidth() : tabla.getPreferredSize().width;
            int alto = tabla.getHeight() > 0 ? tabla.getHeight() : tabla.getPreferredSize().height;

            int escala = 3;
            BufferedImage img = new BufferedImage(ancho * escala, alto * escala, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = img.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, ancho * escala, alto * escala);
            g2.scale(escala, escala);
            tabla.paint(g2);
            g2.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "png", baos);

            Document doc = new Document(PageSize.LETTER, 36, 36, 36, 36);
            try (FileOutputStream fos = new FileOutputStream(archivo)) {
                PdfWriter.getInstance(doc, fos);
                doc.open();

                // Página 1: Cotización general
                com.lowagie.text.Image pdfImg = com.lowagie.text.Image.getInstance(baos.toByteArray());
                float anchoUtil = doc.getPageSize().getWidth() - 72;
                float altoUtil = doc.getPageSize().getHeight() - 72;
                pdfImg.scaleToFit(anchoUtil, altoUtil);
                pdfImg.setAlignment(com.lowagie.text.Image.ALIGN_CENTER);
                doc.add(pdfImg);

                // Página 2: Detalle de componentes y herrajes (sin nomenclatura interna ni precios)
                agregarDesgloseCliente(doc);

                doc.close();
            }

            JOptionPane.showMessageDialog(this, "PDF guardado correctamente en:\n" + archivo.getAbsolutePath());
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al exportar a PDF:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_exportarPDFActionPerformed

    private void agregarDesgloseCliente(Document doc) throws Exception {
        int totalPuertas = 0;
        int totalGavetas = 0;
        int totalEstantes = 0;

        java.util.Map<String, Double> mapaHerrajes = new java.util.LinkedHashMap<>();

        // 1) Leer puertas, gavetas, estantes y extras del Excel guardados en cada módulo agregado
        int filasModulos = Math.min(model.getRowCount(), modulosEnTabla.size());
        for (int i = 0; i < filasModulos; i++) {
            int cant = (int) Math.round(parseDoubleFlexible(model.getValueAt(i, 0)));
            if (cant <= 0) {
                continue;
            }

            SavedModules sm = modulosEnTabla.get(i);
            if (sm.puertasActivas && sm.numPuertas > 0) {
                totalPuertas += sm.numPuertas * cant;
            }
            if (sm.gavetasActivas && sm.numGavetas > 0) {
                totalGavetas += sm.numGavetas * cant;
            }
            if (sm.estantesActivos && sm.numEstantes > 0) {
                totalEstantes += sm.numEstantes * cant;
            }

            if (sm.extras != null) {
                for (SavedModules.ExtraGuardado ex : sm.extras) {
                    if (ex != null && ex.cantidad > 0 && ex.descripcion != null && !ex.descripcion.isBlank()) {
                        mapaHerrajes.merge(ex.descripcion.trim(), (double) (ex.cantidad * cant), Double::sum);
                    }
                }
            }
        }

        // 2) Sumar también los herrajes/extras seleccionados en la tabla inferior (jtbl_extras)
        for (int i = 0; i < modelBdPrecios.getRowCount(); i++) {
            double cant = parseDoubleFlexible(modelBdPrecios.getValueAt(i, 0));
            if (cant <= 0) {
                continue;
            }

            String desc = String.valueOf(modelBdPrecios.getValueAt(i, 1)).trim();
            if (!desc.isEmpty()) {
                mapaHerrajes.merge(desc, cant, Double::sum);
            }
        }

        List<String[]> herrajesIncluidos = new ArrayList<>();
        for (java.util.Map.Entry<String, Double> entry : mapaHerrajes.entrySet()) {
            double cant = entry.getValue();
            String cantTxt = (cant == Math.floor(cant))
                    ? String.valueOf((long) cant)
                    : String.format("%,.2f", cant);
            herrajesIncluidos.add(new String[]{cantTxt, entry.getKey()});
        }

        boolean hayComponentes = (totalPuertas > 0 || totalGavetas > 0 || totalEstantes > 0);
        if (!hayComponentes && herrajesIncluidos.isEmpty()) {
            return;
        }

        doc.newPage();

        com.lowagie.text.Font fTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(35, 35, 35));
        com.lowagie.text.Font fSubtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE);
        com.lowagie.text.Font fHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new Color(35, 35, 35));
        com.lowagie.text.Font fTexto = FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(45, 45, 45));

        Color colorBarra = new Color(64, 64, 64);
        Color colorHeader = new Color(242, 242, 242);
        Color colorBorde = new Color(210, 210, 210);

        Paragraph titulo = new Paragraph("Detalle de Mobiliario y Herrajes Incluidos", fTitulo);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(14f);
        doc.add(titulo);

        // Tabla A: Solo puertas, gavetas y estantes
        if (hayComponentes) {
            PdfPTable tblResumen = new PdfPTable(new float[]{1.2f, 5.8f});
            tblResumen.setWidthPercentage(100);
            tblResumen.setSpacingAfter(16f);

            PdfPCell barra = new PdfPCell(new Phrase("Componentes del mobiliario", fSubtitulo));
            barra.setColspan(2);
            barra.setBackgroundColor(colorBarra);
            barra.setPadding(6f);
            barra.setBorderColor(colorBarra);
            tblResumen.addCell(barra);

            agregarFilaDesglose(tblResumen, "Cant.", "Componente", fHeader, colorHeader, colorBorde);
            if (totalPuertas > 0) {
                agregarFilaDesglose(tblResumen, String.valueOf(totalPuertas), "Puertas", fTexto, Color.WHITE, colorBorde);
            }
            if (totalGavetas > 0) {
                agregarFilaDesglose(tblResumen, String.valueOf(totalGavetas), "Gavetas", fTexto, Color.WHITE, colorBorde);
            }
            if (totalEstantes > 0) {
                agregarFilaDesglose(tblResumen, String.valueOf(totalEstantes), "Estantes / repisas internas", fTexto, Color.WHITE, colorBorde);
            }

            doc.add(tblResumen);
        }

        // Tabla B: Únicamente herrajes y extras del Excel (sin precios)
        if (!herrajesIncluidos.isEmpty()) {
            PdfPTable tblHerrajes = new PdfPTable(new float[]{1.2f, 5.8f});
            tblHerrajes.setWidthPercentage(100);
            tblHerrajes.setHeaderRows(2);

            PdfPCell barra = new PdfPCell(new Phrase("Herrajes, accesorios y extras incluidos", fSubtitulo));
            barra.setColspan(2);
            barra.setBackgroundColor(colorBarra);
            barra.setPadding(6f);
            barra.setBorderColor(colorBarra);
            tblHerrajes.addCell(barra);

            agregarFilaDesglose(tblHerrajes, "Cant.", "Descripción", fHeader, colorHeader, colorBorde);
            for (String[] fila : herrajesIncluidos) {
                agregarFilaDesglose(tblHerrajes, fila[0], fila[1], fTexto, Color.WHITE, colorBorde);
            }

            doc.add(tblHerrajes);
        }
    }
    
    private void agregarFilaDesglose(PdfPTable tabla, String col1, String col2, com.lowagie.text.Font fuente, Color fondo, Color borde) {
        PdfPCell c1 = new PdfPCell(new Phrase(col1, fuente));
        c1.setHorizontalAlignment(Element.ALIGN_CENTER);
        c1.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c1.setBackgroundColor(fondo);
        c1.setBorderColor(borde);
        c1.setPadding(5f);

        PdfPCell c2 = new PdfPCell(new Phrase(col2, fuente));
        c2.setHorizontalAlignment(Element.ALIGN_LEFT);
        c2.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c2.setBackgroundColor(fondo);
        c2.setBorderColor(borde);
        c2.setPadding(5f);

        tabla.addCell(c1);
        tabla.addCell(c2);
    }
    
    private void btn_refrescarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_refrescarExcelActionPerformed
        
    }//GEN-LAST:event_btn_refrescarExcelActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_agregar;
    private javax.swing.JButton btn_eliminar;
    private javax.swing.JButton btn_exportarPDF;
    private javax.swing.JButton btn_refrescarExcel;
    private javax.swing.JComboBox<MaterialSeccionBItem> cbx_MaterialSeccionB;
    private javax.swing.JCheckBox chbx_IvaSeccionBOG;
    private javax.swing.JComboBox<SavedModules> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jtbl_extras;
    private javax.swing.JTable jtbl_presupuestoCliente;
    private javax.swing.JTextField txt_transpXkmRecorridoEncimera;
    private javax.swing.JTextField txt_transpXkmRecorridoMobilario;
    // End of variables declaration//GEN-END:variables
}
