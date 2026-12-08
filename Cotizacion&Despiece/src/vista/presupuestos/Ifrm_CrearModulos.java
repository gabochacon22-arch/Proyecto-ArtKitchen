package vista.presupuestos;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.List;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.Image;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import modelo.presupuestos.BoxModel;
import modelo.presupuestos.BoxPieceGenerator;
import modelo.presupuestos.Material;
import modelo.presupuestos.MaterialCatalog;
import modelo.presupuestos.Piece;
import modelo.presupuestos.CostCalculator;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.DefaultComboBoxModel;
import modelo.presupuestos.FurnitureModule;
import modelo.presupuestos.FurnitureCostBreakdown;
import modelo.presupuestos.FurnitureCostCalculator;
import modelo.presupuestos.ModuleCatalog;
import modelo.presupuestos.PersonalizacionTablas;
import modelo.presupuestos.SavedModules;
import java.nio.file.Paths;
import modelo.presupuestos.ArchivoSeguroUtil;
import vista.UiUtils;

public class Ifrm_CrearModulos extends javax.swing.JInternalFrame {

    DefaultTableModel ak = new DefaultTableModel();
    DefaultTableModel cliente;
    private MaterialCatalog materialCatalog;
    private static final double IVA = 0.13;
    private static final double GANANCIA_AK = 2.2;       // 2.2
    private static final double DESCUENTO_PCT = 0.20;      // 20%
    private ModuleCatalog moduleCatalog;
    private double costoMateriales = 0.0;


    //varios módulos/cajones
    private double acumuladoSubtotal = 0.0;
    private double acumuladoIva = 0.0;
    private double acumuladoTotal = 0.0;
    private DefaultTableModel modeloCliente;
    // Opcional: para saber si la tabla AK es "acumulada" o "solo el último cálculo"
    private boolean modoAcumular = true;
    
    private modelo.presupuestos.TipoGaveta tipoGavetaSeleccionada = modelo.presupuestos.TipoGaveta.COCINA;
    private boolean evitandoEventoGavetas = false;
    
    // Carpeta base donde corre la app (con Launch4j + Chdir=%EXEDIR% será la carpeta del .exe)
    private final Path BASE_DIR = Paths.get(System.getProperty("user.dir")).toAbsolutePath();
    private final Path DATA_DIR = BASE_DIR.resolve("data");

    private File dataFile(String name) {
        return DATA_DIR.resolve(name).toFile();
    }


    public Ifrm_CrearModulos() {
        initComponents();
        initComboBdPrecios();
        UiUtils.envolverTabConScroll(jTabbedPane1, 0);
        // Asegura que exista la carpeta data al lado del exe/jar
        try {
            Files.createDirectories(DATA_DIR);
        } catch (Exception e) {
            e.printStackTrace();
        }

    // Excel (sin depender del working directory)
        File f = dataFile("BD_Precios.xlsx");
        if (!f.exists()) {
            // Recomendación: use un nombre SIN tildes en disco
            File alt = dataFile("FormatoCotizacionJul2024.xlsx");
            if (alt.exists()) {
                f = alt;
            }
        }
        loadBdPreciosToCombo(f);

    // JSONs (sin depender del working directory)
        try {
            materialCatalog = new MaterialCatalog(dataFile("materials.json"));
            recargarCombosMateriales();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "No se pudo cargar materials.json:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        configurarMaterialesPorCheckbox();

        try {
            moduleCatalog = new ModuleCatalog(dataFile("modules.json"));
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "No se pudo cargar modules.json:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }


        SwingUtilities.invokeLater(() -> getRootPane().requestFocusInWindow());

        txt_anchoMm.setOpaque(false);
        txt_anchoMm.setBackground(new Color(0, 0, 0, 0));
        txt_altoMm.setOpaque(false);
        txt_altoMm.setBackground(new Color(0, 0, 0, 0));
        txt_fondoMm.setOpaque(false);
        txt_fondoMm.setBackground(new Color(0, 0, 0, 0));

        jtbl_tablaAK.setOpaque(false);
        jtbl_tablaAK.setBackground(new Color(0, 0, 0, 0));

        String ids[] = {"Cant", "Descripcion", "Metros", "Costo", "Costo IVA", "Costo Total"};
        ak.setColumnIdentifiers(ids);
        jtbl_tablaAK.setModel(ak);

        jtbl_tablaAK.getColumnModel().getColumn(0).setPreferredWidth(50); // "Cantidad"
        jtbl_tablaAK.getColumnModel().getColumn(1).setPreferredWidth(250); // "Descripcion"
        jtbl_tablaAK.getColumnModel().getColumn(2).setPreferredWidth(50); // "Metros"
        jtbl_tablaAK.getColumnModel().getColumn(3).setPreferredWidth(150); // "Costo"
        jtbl_tablaAK.getColumnModel().getColumn(4).setPreferredWidth(150); // "Costo IVA"
        jtbl_tablaAK.getColumnModel().getColumn(5).setPreferredWidth(150); // "Costo Total"

        modeloCliente = PersonalizacionTablas.formatoCotizacion(jtbl_presupuestoCliente);   

        
        SwingUtilities.invokeLater(() -> {
            Object ui = cbx_excelPresupuesto.getUI();

            if (ui instanceof javax.swing.plaf.basic.BasicComboBoxUI) {
                javax.swing.plaf.basic.BasicComboBoxUI basicUI =
                        (javax.swing.plaf.basic.BasicComboBoxUI) ui;

                javax.accessibility.Accessible acc =
                        basicUI.getAccessibleChild(cbx_excelPresupuesto, 0);

                if (acc instanceof javax.swing.plaf.basic.BasicComboPopup) {
                    javax.swing.plaf.basic.BasicComboPopup popup =
                            (javax.swing.plaf.basic.BasicComboPopup) acc;

                    java.awt.Dimension size = popup.getPreferredSize();
                    size.width = Math.max(size.width, 650); // ajuste ancho aquí
                    popup.setPreferredSize(size);
                }
            }
        });
        UiUtils.hacerDesplazable(this);
    }
    
    private static class ItemPrecio {
        final String descripcion;
        final double precioFAK;
        final boolean tienePrecio;

        ItemPrecio(String descripcion, double precioFAK, boolean tienePrecio) {
            this.descripcion = descripcion;
            this.precioFAK = precioFAK;
            this.tienePrecio = tienePrecio;
        }

        @Override
        public String toString() { return descripcion; }
    }

    
    private void initComboBdPrecios() {
        cbx_excelPresupuesto.setModel(new DefaultComboBoxModel<>());
        cbx_excelPresupuesto.setSelectedItem(null);

        cbx_excelPresupuesto.setRenderer(new javax.swing.ListCellRenderer<ItemPrecio>() {
            private final javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.BorderLayout(8, 0));
            private final javax.swing.JLabel lbDesc = new javax.swing.JLabel();
            private final javax.swing.JLabel lbPrecio = new javax.swing.JLabel();

            {
                panel.setOpaque(true);
                lbDesc.setOpaque(false);
                lbPrecio.setOpaque(false);
                lbPrecio.setHorizontalAlignment(SwingConstants.RIGHT);
                lbPrecio.setFont(new Font("Segoe UI", Font.BOLD, 12));

                panel.add(lbDesc, java.awt.BorderLayout.CENTER);
                panel.add(lbPrecio, java.awt.BorderLayout.EAST);
            }

            @Override
            public Component getListCellRendererComponent(javax.swing.JList<? extends ItemPrecio> list,
                                                          ItemPrecio value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {

                String desc = (value == null) ? "" : value.descripcion;
                String precio = "";
                if (value != null) {
                    precio = value.tienePrecio ? money(value.precioFAK) : "SIN PRECIO";
                }

                lbDesc.setText(desc);
                lbPrecio.setText(precio);

                if (isSelected) {
                    panel.setBackground(list.getSelectionBackground());
                    lbDesc.setForeground(list.getSelectionForeground());
                    lbPrecio.setForeground(list.getSelectionForeground());
                } else {
                    panel.setBackground(list.getBackground());
                    lbDesc.setForeground(list.getForeground());
                    lbPrecio.setForeground(list.getForeground());
                }

                return panel;
            }
        });

        // Esto ayuda a que el combo calcule mejor el ancho (texto largo + precio)
        cbx_excelPresupuesto.setPrototypeDisplayValue(
            new ItemPrecio("XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX", 999999999.99, true)
        );
    }


    private String recortar(String s, int max) {
        if (s == null) return "";
        s = s.trim();
        if (s.length() <= max) return s;
        return s.substring(0, Math.max(0, max - 3)) + "...";
    }
    
    public void loadBdPreciosToCombo(File excelFile) {
        if (excelFile == null || !excelFile.exists()) {
            JOptionPane.showMessageDialog(this, "Archivo no encontrado.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        DefaultComboBoxModel<ItemPrecio> m = new DefaultComboBoxModel<>();

        try (java.io.FileInputStream fis = new java.io.FileInputStream(excelFile);
             org.apache.poi.ss.usermodel.Workbook wb = org.apache.poi.ss.usermodel.WorkbookFactory.create(fis)) {

            org.apache.poi.ss.usermodel.Sheet sheet = ArchivoSeguroUtil.buscarHojaBdPrecios(wb);
            if (sheet == null) {
                JOptionPane.showMessageDialog(this, "No existe la hoja 'BD Precios'.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            java.util.Locale loc = new java.util.Locale("es", "CR");
            org.apache.poi.ss.usermodel.DataFormatter fmt = new org.apache.poi.ss.usermodel.DataFormatter(loc);
            org.apache.poi.ss.usermodel.FormulaEvaluator eval = wb.getCreationHelper().createFormulaEvaluator();

            int headerRow = findHeaderRowBd(sheet, fmt, eval);
            if (headerRow < 0) {
                JOptionPane.showMessageDialog(this,
                        "No encontré encabezados para 'Descripción' y 'Precio F AK'.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            org.apache.poi.ss.usermodel.Row header = sheet.getRow(headerRow);
            int cDesc = findColBd(header, "descripcion", fmt, eval);
            int cFAK = findColBd(header, "precio f ak", fmt, eval);

            if (cDesc < 0 || cFAK < 0) {
                JOptionPane.showMessageDialog(this,
                        "No encontré columnas necesarias.\nDescripción=" + cDesc + " | Precio F AK=" + cFAK,
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            for (int r = headerRow + 1; r <= sheet.getLastRowNum(); r++) {
                org.apache.poi.ss.usermodel.Row row = sheet.getRow(r);
                if (row == null) continue;

                String desc = getCellString(row, cDesc, fmt, eval).trim();
                String precioStr = getCellString(row, cFAK, fmt, eval).trim();

                if (desc.isEmpty()) continue;

                boolean tienePrecio = true;
                double precio = 0.0;

                if (precioStr.isEmpty() || precioStr.equals("-")) {
                    tienePrecio = false;           // <- existe pero sin precio
                } else {
                    precio = parseMoneyFlexible(precioStr);
                    if (precio <= 0) tienePrecio = false;
                }

                m.addElement(new ItemPrecio(desc, precio, tienePrecio));
            }
            cbx_excelPresupuesto.setModel(m);
            cbx_excelPresupuesto.setSelectedItem(null); // ✅ queda vacío al cargar

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error leyendo Excel:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /*ESTOS SON HELPERS*/
    
    private int findHeaderRowBd(org.apache.poi.ss.usermodel.Sheet sheet,
        org.apache.poi.ss.usermodel.DataFormatter fmt,
        org.apache.poi.ss.usermodel.FormulaEvaluator eval) {
        for (int r = 0; r <= Math.min(sheet.getLastRowNum(), 60); r++) {
            org.apache.poi.ss.usermodel.Row row = sheet.getRow(r);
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

    private int findColBd(org.apache.poi.ss.usermodel.Row header, String expectedNorm,
        org.apache.poi.ss.usermodel.DataFormatter fmt,
        org.apache.poi.ss.usermodel.FormulaEvaluator eval) {
        if (header == null) return -1;
        for (int c = 0; c < header.getLastCellNum(); c++) {
            String v = norm(getCellString(header, c, fmt, eval));
            if (v.equals(expectedNorm)) return c;

            if (expectedNorm.equals("precio f ak") && (v.equals("precio f ak") || v.equals("precio fak"))) return c;
        }
        return -1;
    }

    private String getCellString(org.apache.poi.ss.usermodel.Row row, int col,
        org.apache.poi.ss.usermodel.DataFormatter fmt,
        org.apache.poi.ss.usermodel.FormulaEvaluator eval) {
        if (row == null || col < 0) return "";
        org.apache.poi.ss.usermodel.Cell cell = row.getCell(col, org.apache.poi.ss.usermodel.Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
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
        if (s == null) return 0.0;

        // Quitar símbolo, NBSP y espacios
        s = s.replace("₡", "")
             .replace("\u00A0", " ")
             .trim();

        // Normalizar guiones raros (en Excel a veces viene “–” o “—”)
        s = s.replace("–", "-").replace("—", "-");

        // Quitar TODOS los espacios internos: "- 0" -> "-0"
        s = s.replaceAll("\\s+", "");

        // Casos que no son número
        if (s.isEmpty() || s.equals("-") || s.equals("-0") || s.equals("0") || s.equals("0.0") || s.equals("0,0")) {
            return 0.0;
        }

        // Si trae texto raro, deje solo dígitos, separadores y signo
        // (Esto también elimina cosas como "₡" repetido o caracteres invisibles)
        s = s.replaceAll("[^0-9,\\.\\-]", "");

        if (s.isEmpty() || s.equals("-")) return 0.0;

        // Formato ES: 46.386,48  -> 46386.48
        if (s.contains(",") && s.lastIndexOf(",") > s.lastIndexOf(".")) {
            s = s.replace(".", "").replace(",", ".");
            try { return Double.parseDouble(s); } catch (Exception e) { return 0.0; }
        }

        // Formato US: 46,386.48 -> 46386.48
        s = s.replace(",", "");
        try { return Double.parseDouble(s); } catch (Exception e) { return 0.0; }
    }





    /*
    * Limpia las tablas (AK y Cliente) para facilitar la creación de un nuevo módulo.
    * Solo afecta el contenido de las tablas y los acumulados de costo.
    */
    private void limpiarTablasDespuesDeGuardar() {
    // 1) Tabla AK (esta sí se limpia porque son líneas agregadas)
    if (ak != null) {
        ak.setRowCount(0);
    }

    // 2) Presupuesto cliente: NO borrar filas, solo resetear montos
    resetPresupuestoCliente();

    // 3) Reiniciar acumulados / total calculado
    costoMateriales = 0.0;
    acumuladoSubtotal = 0.0;
    acumuladoIva = 0.0;
    acumuladoTotal = 0.0;

    // 4) Label de resultado
    if (lbl_resultado != null) {
        lbl_resultado.setText("Total: ₡0.00");
    }
}

    private void resetPresupuestoCliente() {
        DefaultTableModel modelo = (DefaultTableModel) jtbl_presupuestoCliente.getModel();
        if (modelo == null) return;

        // Si por alguna razón quedó vacío (por el bug anterior), vuelva a aplicar el formato plantilla
        if (modelo.getRowCount() == 0) {
            modeloCliente = PersonalizacionTablas.formatoCotizacion(jtbl_presupuestoCliente);
            modelo = (DefaultTableModel) jtbl_presupuestoCliente.getModel();
        }

        // Resetea solo la columna de montos (col = 2) en las filas que usted usa
        int[] filasMonto = {2,3,4,5,6,7,8,18};
        for (int fila : filasMonto) {
            if (fila >= 0 && fila < modelo.getRowCount()) {
                // Mantenga el formato de descuento con "-" si quiere, pero en reset lo dejo neutro
                modelo.setValueAt(money(0.0), fila, 2);
            }
        }

        // Si quiere que Descuento quede como "-₡0.00":
        if (3 < modelo.getRowCount()) {
            modelo.setValueAt("-" + money(0.0), 3, 2);
        }
    }


    
    private void configurarMaterialesPorCheckbox() {

        // ✅ Estado inicial sugerido (cámbielo a su gusto)
        // Estante
        jCheckBox4.setSelected(false);  // "Lleva exterior?" estante
        jCheckBox1.setSelected(false);  // "Lleva interior?" estante

        // Puertas
        jCheckBox2.setSelected(false);  // "Lleva exterior?" puertas
        jCheckBox5.setSelected(false);  // "Lleva interior?" puertas

        // Gavetas
        jCheckBox3.setSelected(false);  // "Lleva exterior?" gavetas
        jCheckBox6.setSelected(false);  // "Lleva interior?" gavetas

        // Listeners
        jCheckBox4.addActionListener(e -> aplicarEstadoMateriales());
        jCheckBox1.addActionListener(e -> aplicarEstadoMateriales());

        jCheckBox2.addActionListener(e -> aplicarEstadoMateriales());
        jCheckBox5.addActionListener(e -> aplicarEstadoMateriales());

        jCheckBox3.addActionListener(e -> aplicarEstadoMateriales());
        jCheckBox6.addActionListener(e -> aplicarEstadoMateriales());

        aplicarEstadoMateriales();
    }
    
    private void aplicarEstadoMateriales() {

        // ESTANTE
        cbx_materialExteriorEstante.setEnabled(jCheckBox4.isSelected());
        cbx_materialInteriorEstante.setEnabled(jCheckBox1.isSelected());

        // PUERTAS
        cbx_materialExteriorPuertas.setEnabled(jCheckBox2.isSelected());
        cbx_materialInteriorPuertas.setEnabled(jCheckBox5.isSelected());

        // GAVETAS
        cbx_materialExteriorGavetas.setEnabled(jCheckBox3.isSelected());
        cbx_materialInteriorGavetas.setEnabled(jCheckBox6.isSelected());

        // Opcional: si deshabilita, se ve “gris”; esto refresca el panel
        jPanel1.revalidate();
        jPanel1.repaint();
    }


    
    private String materialIdFromCombo(javax.swing.JComboBox combo) {
        Object o = combo.getSelectedItem();
        if (o instanceof Material) return ((Material) o).getId();
        return null;
    }

    private int parseIntOrDefault(String s, int def) {
        if (s == null || s.isBlank()) return def;
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { return def; }
    }


    private void recargarCombosMateriales() {
        
        cargarComboMaterial(cbx_materialExteriorEstante, null);
        cargarComboMaterial(cbx_materialInteriorEstante, null);

        cargarComboMaterial(cbx_materialExteriorPuertas, null);
        cargarComboMaterial(cbx_materialInteriorPuertas, null);

        cargarComboMaterial(cbx_materialExteriorGavetas, null);
        cargarComboMaterial(cbx_materialInteriorGavetas, null);

        if (materialCatalog == null) return;

        javax.swing.JComboBox[] combos = new javax.swing.JComboBox[]{
            cbx_materialExterior, cbx_materialInterior,
            cbx_materialExteriorEstante, cbx_materialInteriorEstante,
            cbx_materialExteriorGavetas, cbx_materialInteriorGavetas,
            cbx_materialExteriorPuertas, cbx_materialInteriorPuertas
        };

        // 1) Guardar selección actual por ID
        java.util.Map<javax.swing.JComboBox, String> selectedById = new java.util.HashMap<>();
        for (javax.swing.JComboBox cb : combos) {
            Object it = cb.getSelectedItem();
            if (it instanceof Material) selectedById.put(cb, ((Material) it).getId());
            else selectedById.put(cb, null);
        }

        // 2) Set model
        Material[] items = materialCatalog.list().toArray(new Material[0]);
        for (javax.swing.JComboBox cb : combos) {
            cb.setModel(new DefaultComboBoxModel<>(items));
            cb.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
                JLabel lb = new JLabel(value == null ? "" : ((Material) value).getNombre());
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

        // 3) Restaurar selección por ID
        for (javax.swing.JComboBox cb : combos) {
            String id = selectedById.get(cb);
            if (id != null) seleccionarMaterialPorId(cb, id);
        }
    }
    
    private void cargarComboMaterial(javax.swing.JComboBox<Material> combo, String selectedId) {
        DefaultComboBoxModel<Material> m = new DefaultComboBoxModel<>(materialCatalog.list().toArray(new Material[0]));
        combo.setModel(m);

        combo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel lb = new JLabel(value == null ? "" : value.getNombre());
            lb.setOpaque(true);
            lb.setBackground(isSelected ? list.getSelectionBackground() : list.getBackground());
            lb.setForeground(isSelected ? list.getSelectionForeground() : list.getForeground());
            return lb;
        });

        if (selectedId != null) {
            seleccionarMaterialPorId(combo, selectedId);
        }
    }


    private void seleccionarMaterialPorId(javax.swing.JComboBox combo, String id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Object o = combo.getItemAt(i);
            if (o instanceof Material) {
                Material m = (Material) o;
                if (m.getId().equals(id)) {
                    combo.setSelectedIndex(i);
                    return;
                }
            }
        }
    }
    private String money(double v) {
        return "₡" + String.format("%,.2f", v);
    }

    private void actualizarResumenCliente(double costoMaterialesConIvaEmpresa) {
        DefaultTableModel modelo = (DefaultTableModel) jtbl_presupuestoCliente.getModel();

        double mobiliario = costoMaterialesConIvaEmpresa * GANANCIA_AK;
        double descuento = mobiliario * DESCUENTO_PCT;

        double transporte = 0.0;
        double otros = 0.0;

        double subtotal = mobiliario - descuento + transporte + otros;
        double ivaCliente = subtotal * IVA;
        double totalCliente = subtotal + ivaCliente;

        // Pintar tabla amarilla (columna 2 es el monto)
        modelo.setValueAt(money(mobiliario), 2, 2);                 // Mobiliario
        modelo.setValueAt("-" + money(descuento), 3, 2);            // Descuento
        modelo.setValueAt(money(transporte), 4, 2);                 // Transporte
        modelo.setValueAt(money(otros), 5, 2);                      // Otros
        modelo.setValueAt(money(subtotal), 6, 2);                   // Subtotal
        modelo.setValueAt(money(ivaCliente), 7, 2);                 // IVA
        modelo.setValueAt(money(totalCliente), 8, 2);               // Total
        modelo.setValueAt(money(totalCliente), 18, 2);              // Total final abajo
    }

    
    private BoxModel buildBoxModelFromPanel() {
        String[] campos = {
            txt_anchoMm.getText().trim(),
            txt_altoMm.getText().trim(),
            txt_fondoMm.getText().trim(),
        };

        for (String c : campos) {
            if (c.isEmpty()) {
                throw new IllegalArgumentException("Complete todas las medidas (ancho/alto/fondo/espesor/holgura).");
            }
        }

        BoxModel b = new BoxModel();
        b.anchoMm   = Integer.parseInt(txt_anchoMm.getText().trim());
        b.altoMm    = Integer.parseInt(txt_altoMm.getText().trim());
        b.fondoMm   = Integer.parseInt(txt_fondoMm.getText().trim());

        b.lateralIzq = chbx_LatIzq.isSelected();
        b.lateralDer = chbx_LatDer.isSelected();
        b.piso       = chbx_piso.isSelected();
        b.techo      = chbx_techo.isSelected();
        b.fondo      = chbx_fondo.isSelected();

        b.estantesActivos = chbx_estante.isSelected();
        if (b.estantesActivos) {
            String s = txt_estanteMm.getText().trim();
            b.numEstantes = s.isEmpty() ? 1 : Integer.parseInt(s);
        } else {
            b.numEstantes = 0;
        }

        Material mE = (Material) cbx_materialExterior.getSelectedItem();
        Material mF = (Material) cbx_materialInterior.getSelectedItem();
        if (mE == null || mF == null) {
            throw new IllegalStateException("Seleccione material exterior e interior.");
        }

        b.materialEstructuraId = mE.getId();
        b.materialFondoId      = mF.getId();
        
                // Lateral interno (nuevo)
        b.lateralInterno = chbx_LatInterno.isSelected();

        // ===== Estantes con materiales separados =====
        b.estantesActivos = chbx_estante.isSelected();
        if (b.estantesActivos) {
            String s = txt_estanteMm.getText().trim(); // (usted lo usa como cantidad)
            b.numEstantes = s.isEmpty() ? 1 : Integer.parseInt(s);
        } else {
            b.numEstantes = 0;
        }

        // Material estantes
        Material mEstExt = (Material) cbx_materialExteriorEstante.getSelectedItem();
        Material mEstInt = (Material) cbx_materialInteriorEstante.getSelectedItem();
        b.materialEstanteExteriorId = (mEstExt != null ? mEstExt.getId() : b.materialEstructuraId);
        b.materialEstanteInteriorId = (mEstInt != null ? mEstInt.getId() : b.materialEstructuraId);

        // ===== Puertas =====
        b.puertasActivas = chbx_puertas.isSelected();
        if (b.puertasActivas) {
            String s = txt_puertas.getText().trim();
            b.numPuertas = s.isEmpty() ? 1 : Integer.parseInt(s);
            if (b.numPuertas <= 0) throw new IllegalArgumentException("Cantidad de puertas inválida.");
        } else {
            b.numPuertas = 0;
        }

        Material mPueExt = (Material) cbx_materialExteriorPuertas.getSelectedItem();
        Material mPueInt = (Material) cbx_materialInteriorPuertas.getSelectedItem();
        b.materialPuertaExteriorId = (mPueExt != null ? mPueExt.getId() : b.materialEstructuraId);
        b.materialPuertaInteriorId = (mPueInt != null ? mPueInt.getId() : b.materialEstructuraId);

        // ===== Gavetas =====
        b.gavetasActivas = chbx_gavetas.isSelected();
        if (b.gavetasActivas) {
            String s = txt_gavetas.getText().trim();
            b.numGavetas = s.isEmpty() ? 1 : Integer.parseInt(s);
            if (b.numGavetas <= 0) throw new IllegalArgumentException("Cantidad de gavetas inválida.");
        } else {
            b.numGavetas = 0;
        }

        Material mGavExt = (Material) cbx_materialExteriorGavetas.getSelectedItem();
        Material mGavInt = (Material) cbx_materialInteriorGavetas.getSelectedItem();
        b.materialGavetaExteriorId = (mGavExt != null ? mGavExt.getId() : b.materialEstructuraId);
        b.materialGavetaInteriorId = (mGavInt != null ? mGavInt.getId() : b.materialEstructuraId);

        // Lateral interno
        b.lateralInterno = chbx_LatInterno.isSelected();

        // Estantes
        b.estantesActivos = chbx_estante.isSelected();
        b.numEstantes = b.estantesActivos ? parseIntOrDefault(txt_estanteMm.getText().trim(), 1) : 0;

        // Puertas
        b.puertasActivas = chbx_puertas.isSelected();
        b.numPuertas = b.puertasActivas ? parseIntOrDefault(txt_puertas.getText().trim(), 2) : 0;

        // Gavetas
        b.gavetasActivas = chbx_gavetas.isSelected();
        b.numGavetas = b.gavetasActivas ? parseIntOrDefault(txt_gavetas.getText().trim(), 3) : 0;

        // Materiales específicos (si no selecciona, el generator cae al fallback)
        // Estantes
        b.materialEstanteExteriorId = jCheckBox4.isSelected() ? materialIdFromCombo(cbx_materialExteriorEstante) : null;
        b.materialEstanteInteriorId = jCheckBox1.isSelected() ? materialIdFromCombo(cbx_materialInteriorEstante) : null;

        // Puertas
        b.materialPuertaExteriorId  = jCheckBox2.isSelected() ? materialIdFromCombo(cbx_materialExteriorPuertas) : null;
        b.materialPuertaInteriorId  = jCheckBox5.isSelected() ? materialIdFromCombo(cbx_materialInteriorPuertas) : null;

        // Gavetas
        b.materialGavetaExteriorId  = jCheckBox3.isSelected() ? materialIdFromCombo(cbx_materialExteriorGavetas) : null;
        b.materialGavetaInteriorId  = jCheckBox6.isSelected() ? materialIdFromCombo(cbx_materialInteriorGavetas) : null;

        // ===== Refuerzos =====
        b.refuerzosActivos = chbx_refuerzos.isSelected();

        if (b.refuerzosActivos) {
            String s = txt_refuerzos.getText().trim();

            // ✅ el usuario digita cantidad, pero el mínimo es 2
            int cant = parseIntOrDefault(s, 2);

            // Si viene vacío, parseIntOrDefault ya devuelve 2
            if (cant < 2) cant = 2;

            b.numRefuerzos = cant;
        } else {
            b.numRefuerzos = 0;
        }
        return b;
    }

    private void renderBreakdown(FurnitureModule m, FurnitureCostBreakdown r, boolean limpiarTabla) {
        DefaultTableModel modeloAK = (DefaultTableModel) jtbl_tablaAK.getModel();
        if (limpiarTabla) {
            modeloAK.setRowCount(0);
        }

        // 1) Tablero base
        addRowAK(modeloAK, 1, "Tablero (área real)", r.areaTableroM2, r.costoTablero);

        // 2) Merma (como línea aparte para transparencia)
        double costoMerma = r.costoConDesperdicio - r.costoTablero;
        double areaMerma = r.areaConDesperdicioM2 - r.areaTableroM2;
        addRowAK(modeloAK, 1, "Merma (" + (int) (m.desperdicioPct * 100) + "%)", areaMerma, costoMerma);

        // 3) Canto (en "Metros" muestre ml)
        addRowAK_ml(modeloAK, 1, "Canto", r.metrosCanto, r.costoCanto);

        // 4) Mano de obra (sin metros)
        addRowAK(modeloAK, 1, "Mano de obra (" + (int) (m.manoObraPct * 100) + "%)", 0.0, r.costoManoObra);

        // Total final (opcional como línea)
        addRowAK(modeloAK, 1, "TOTAL", 0.0, r.subtotal);
    }

    private FurnitureModule buildFurnitureModuleFromPanel() {
        BoxModel b = buildBoxModelFromPanel();

        FurnitureModule m = new FurnitureModule();
        m.nombre = "Módulo paramétrico";
        m.box = b;

        // Valores editables (luego se van a JSON/config)
        m.desperdicioPct = 0.12;     // 12% merma recomendado como base
        m.incluyeCanto = true;
        m.costoCantoPorMl = 1200;    // ejemplo
        m.manoObraPct = 0.25;        // 25%

        return m;
    }

    private void addRowAK(DefaultTableModel modelo, int cant, String desc, double metrosM2, double costoSinIva) {
        double iva = costoSinIva * IVA;
        double total = costoSinIva + iva;
        modelo.addRow(new Object[]{
            cant,
            desc,
            metrosM2 <= 0 ? "" : String.format("%,.3f m²", metrosM2),
            String.format("₡%,.2f", costoSinIva),
            String.format("₡%,.2f", iva),
            String.format("₡%,.2f", total)
        });
    }

    private void addRowAK_ml(DefaultTableModel modelo, int cant, String desc, double ml, double costoSinIva) {
        double iva = costoSinIva * IVA;
        double total = costoSinIva + iva;
        modelo.addRow(new Object[]{
            cant,
            desc,
            String.format("%,.2f ml", ml),
            String.format("₡%,.2f", costoSinIva),
            String.format("₡%,.2f", iva),
            String.format("₡%,.2f", total)
        });
    }

    private void renderPiezas(List<Piece> piezas, boolean limpiarTabla) {
        DefaultTableModel modeloAK = (DefaultTableModel) jtbl_tablaAK.getModel();
        if (limpiarTabla) {
            modeloAK.setRowCount(0);
        }

        for (Piece pz : piezas) {
            Material mat = materialCatalog.getById(pz.materialId);
            if (mat == null) {
                throw new IllegalStateException("Material no existe en catálogo: " + pz.materialId);
            }

            double m2 = pz.areaM2() * pz.cantidad;
            double costoSinIva = m2 * mat.getCostoPorM2();
            double iva = costoSinIva * IVA;
            double total = costoSinIva + iva;

            modeloAK.addRow(new Object[]{
                pz.cantidad,
                pz.nombre + " (" + mat.getNombre() + ") " + pz.largoMm + "x" + pz.anchoMm + "mm",
                String.format("%,.3f m²", m2),
                String.format("₡%,.2f", costoSinIva),
                String.format("₡%,.2f", iva),
                String.format("₡%,.2f", total)
            });
        }
    }
    private void ventanaEditorPrecios() {
        try {
            FurnitureModule module = buildFurnitureModuleFromPanel();
            FurnitureCostCalculator calc = new FurnitureCostCalculator();
            FurnitureCostBreakdown r = calc.calcular(module, materialCatalog);

            modoAcumular = false;
            renderBreakdown(module, r, true);

            actualizarResumenCliente(r.subtotal);
            lbl_resultado.setText("Total: ₡" + String.format("%,.2f", r.total));

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            lbl_resultado.setText("Total: ₡0,00");
        }
    }

    private void recalcularPiezasDesdePanelYMostrar() {
        try {
            BoxModel b = buildBoxModelFromPanel();

            BoxPieceGenerator gen = new BoxPieceGenerator();
            List<Piece> piezas = gen.generar(b);

            // calcular totales de tablero (solo piezas)
            CostCalculator cc = new CostCalculator();
            CostCalculator.CostSummary sum = cc.calcular(piezas, materialCatalog);

            modoAcumular = false;

            renderPiezas(piezas, true);

            // ✅ Use el valor real (numérico)
            double mobiliarioSinIva = sum.totalCosto;

            actualizarResumenCliente(mobiliarioSinIva);

            double descuento = mobiliarioSinIva * DESCUENTO_PCT;
            double subtotal = mobiliarioSinIva - descuento;
            double totalFinal = subtotal * (1 + IVA);

            lbl_resultado.setText("Total: " + money(totalFinal));

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            lbl_resultado.setText("Total: ₡0,00");
        }
    }
    private double costoMaterialesConIvaEmpresaDesdeSum(CostCalculator.CostSummary sum) {
    // sum.totalCosto = suma de "Costo" (sin IVA)  -> asumimos eso por su tabla
    return sum.totalCosto * (1.0 + IVA);
}


    private double calcularTotalDesdeTablaAK() {
        DefaultTableModel modelo = (DefaultTableModel) jtbl_tablaAK.getModel();
        double total = 0.0;

        for (int i = 0; i < modelo.getRowCount(); i++) {
            Object val = modelo.getValueAt(i, 5); // Costo Total (con IVA)
            if (val != null) {
                String s = val.toString();

                // Quitar símbolo y TODO tipo de espacios (incluye NBSP)
                s = s.replace("₡", "")
                     .replace("\u00A0", "")   // NBSP
                     .replaceAll("\\s+", "")  // cualquier espacio raro
                     .replace(".", "")        // por si viniera con separador de miles europeo
                     .replace(",", ".");      // para parse si viniera como 74.793,01

                // Si viene formato CR típico: 74,793.01
                // El bloque anterior lo convertiría mal, entonces detectamos ese caso:
                if (s.contains(".") && s.indexOf(".") < s.length() - 3) {
                    // caso 74,793.01 -> quitar comas y dejar punto decimal
                    s = val.toString()
                            .replace("₡", "")
                            .replace("\u00A0", "")
                            .replaceAll("\\s+", "")
                            .replace(",", "");
                }

                total += Double.parseDouble(s);
            }
        }
        return total;
    }
    
    private SavedModules buildSavedModuleFromPanel(String nombre) {
        BoxModel b = buildBoxModelFromPanel();

        // Puede ajustar estos valores si luego los mete a UI
        double desperdicioPct = 0.12;
        boolean incluyeCanto = true;
        double costoCantoPorMl = 1200;
        double manoObraPct = 0.25;

        SavedModules sm = new SavedModules();
        sm.nombre = nombre;

        sm.anchoMm = b.anchoMm;
        sm.altoMm = b.altoMm;
        sm.fondoMm = b.fondoMm;

        sm.lateralIzq = b.lateralIzq;
        sm.lateralDer = b.lateralDer;
        sm.piso = b.piso;
        sm.techo = b.techo;
        sm.fondo = b.fondo;

        sm.estantesActivos = b.estantesActivos;
        sm.numEstantes = b.numEstantes;

        sm.materialEstructuraId = b.materialEstructuraId;
        sm.materialFondoId = b.materialFondoId;

        sm.desperdicioPct = desperdicioPct;
        sm.incluyeCanto = incluyeCanto;
        sm.costoCantoPorMl = costoCantoPorMl;
        sm.manoObraPct = manoObraPct;

        return sm;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane3 = new javax.swing.JScrollPane();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel(){
            private Image image;
            {
                try {
                    // Usar la ruta relativa dentro de la carpeta 'src'
                    image = ImageIO.read(getClass().getResource("/imagenes/fondoCrearModulo.jpg"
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
        }
        ;
        lbl_resultado = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jtbl_tablaAK = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        jtbl_presupuestoCliente = new javax.swing.JTable();
        btn_addToDataBase = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        btn_agregarMaterialExcel = new javax.swing.JButton();
        cbx_excelPresupuesto = new javax.swing.JComboBox<>();
        txt_cantMaterialExcel = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        txt_fondoMm = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txt_altoMm = new javax.swing.JTextField();
        txt_anchoMm = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        cbx_materialExterior = new javax.swing.JComboBox();
        jLabel2 = new javax.swing.JLabel();
        cbx_materialInterior = new javax.swing.JComboBox();
        jLabel6 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        chbx_LatIzq = new javax.swing.JCheckBox();
        chbx_LatDer = new javax.swing.JCheckBox();
        chbx_LatInterno = new javax.swing.JCheckBox();
        chbx_piso = new javax.swing.JCheckBox();
        chbx_techo = new javax.swing.JCheckBox();
        chbx_fondo = new javax.swing.JCheckBox();
        chbx_refuerzos = new javax.swing.JCheckBox();
        txt_refuerzos = new javax.swing.JTextField();
        chbx_estante = new javax.swing.JCheckBox();
        txt_estanteMm = new javax.swing.JTextField();
        jCheckBox4 = new javax.swing.JCheckBox();
        cbx_materialExteriorEstante = new javax.swing.JComboBox();
        jCheckBox1 = new javax.swing.JCheckBox();
        cbx_materialInteriorEstante = new javax.swing.JComboBox();
        chbx_puertas = new javax.swing.JCheckBox();
        txt_puertas = new javax.swing.JTextField();
        jCheckBox2 = new javax.swing.JCheckBox();
        cbx_materialExteriorPuertas = new javax.swing.JComboBox();
        jCheckBox5 = new javax.swing.JCheckBox();
        cbx_materialInteriorPuertas = new javax.swing.JComboBox();
        chbx_gavetas = new javax.swing.JCheckBox();
        txt_gavetas = new javax.swing.JTextField();
        jCheckBox3 = new javax.swing.JCheckBox();
        cbx_materialExteriorGavetas = new javax.swing.JComboBox();
        jCheckBox6 = new javax.swing.JCheckBox();
        cbx_materialInteriorGavetas = new javax.swing.JComboBox();
        jLabel10 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        btn_agregarEnTabla = new javax.swing.JButton();
        btn_editarPrecios = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        jTabbedPane2 = new javax.swing.JTabbedPane();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setTitle("Crear módulo");

        jTabbedPane1.setPreferredSize(new java.awt.Dimension(1172, 660));

        lbl_resultado.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lbl_resultado.setText("₡ 0,00");
        lbl_resultado.setToolTipText("");
        lbl_resultado.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jtbl_tablaAK.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        jtbl_tablaAK.setOpaque(false);
        jScrollPane1.setViewportView(jtbl_tablaAK);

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

        btn_addToDataBase.setBackground(javax.swing.UIManager.getDefaults().getColor("ToggleButton.tab.underlineColor"));
        btn_addToDataBase.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_addToDataBase.setForeground(new java.awt.Color(255, 255, 255));
        btn_addToDataBase.setText("Añadir a la base de datos");
        btn_addToDataBase.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_addToDataBase.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_addToDataBaseActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Costo total de los materiales:");

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Añadir extras (patas x ejemplo)", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 3, 12))); // NOI18N
        jPanel2.setForeground(javax.swing.UIManager.getDefaults().getColor("Tree.selectionBorderColor"));

        btn_agregarMaterialExcel.setText("Agregar");
        btn_agregarMaterialExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_agregarMaterialExcelActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Cantidad:");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txt_cantMaterialExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbx_excelPresupuesto, 0, 371, Short.MAX_VALUE)
                        .addGap(6, 6, 6))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(btn_agregarMaterialExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txt_cantMaterialExcel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbx_excelPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_agregarMaterialExcel)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setName(""); // NOI18N

        jPanel6.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createTitledBorder(""), "Dimensiones (cm)", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 13))); // NOI18N

        txt_fondoMm.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("Fondo:");

        txt_altoMm.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        txt_anchoMm.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setText("Ancho:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("Alto:");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txt_anchoMm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txt_altoMm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txt_fondoMm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 35, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_anchoMm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txt_altoMm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_fondoMm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jPanel7.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Materiales", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 13))); // NOI18N

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setText("Material interno:");
        jLabel8.setToolTipText("");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Material exterior:");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(0, 78, Short.MAX_VALUE))
                    .addComponent(cbx_materialExterior, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cbx_materialInterior, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbx_materialExterior, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbx_materialInterior, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/box-32.png"))); // NOI18N
        jLabel6.setText("Dimensiones y materiales");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel6)
                .addGap(5, 5, 5)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        chbx_LatIzq.setText("Lateral Izquierdo");

        chbx_LatDer.setText("Lateral Derecho");

        chbx_LatInterno.setText("Lateral Interno");

        chbx_piso.setText("Piso");

        chbx_techo.setText("Techo");

        chbx_fondo.setText("Respaldo");

        chbx_refuerzos.setText("Refuerzos");

        txt_refuerzos.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        chbx_estante.setText("Estante");

        txt_estanteMm.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        jCheckBox4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jCheckBox4.setText("Lleva exterior?");

        jCheckBox1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jCheckBox1.setText("Lleva interior?");

        chbx_puertas.setText("Puertas");

        txt_puertas.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        jCheckBox2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jCheckBox2.setText("Lleva exterior?");

        jCheckBox5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jCheckBox5.setText("Lleva interior?");

        chbx_gavetas.setText("Gavetas");
        chbx_gavetas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chbx_gavetasActionPerformed(evt);
            }
        });

        txt_gavetas.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        jCheckBox3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jCheckBox3.setText("Lleva exterior?");

        jCheckBox6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jCheckBox6.setText("Lleva interior?");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/puzzle-32.png"))); // NOI18N
        jLabel10.setText("Componentes del módulo");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel4Layout.createSequentialGroup()
                                .addComponent(chbx_estante)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txt_estanteMm, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel4Layout.createSequentialGroup()
                                .addComponent(chbx_gavetas)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txt_gavetas, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel4Layout.createSequentialGroup()
                                .addComponent(chbx_puertas)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txt_puertas, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(jCheckBox4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbx_materialExteriorEstante, 0, 107, Short.MAX_VALUE))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(jCheckBox3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbx_materialExteriorGavetas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(jCheckBox2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbx_materialExteriorPuertas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(jCheckBox5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbx_materialInteriorPuertas, 0, 100, Short.MAX_VALUE))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(jCheckBox6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbx_materialInteriorGavetas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(jCheckBox1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbx_materialInteriorEstante, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addContainerGap(9, Short.MAX_VALUE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(chbx_piso)
                                .addGap(18, 18, 18)
                                .addComponent(chbx_techo)
                                .addGap(18, 18, 18)
                                .addComponent(chbx_fondo)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(chbx_refuerzos)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txt_refuerzos, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(chbx_LatIzq)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(chbx_LatInterno)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(chbx_LatDer))
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 326, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(chbx_LatIzq)
                    .addComponent(chbx_LatDer)
                    .addComponent(chbx_LatInterno))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(chbx_refuerzos)
                        .addComponent(txt_refuerzos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(chbx_piso)
                        .addComponent(chbx_techo)
                        .addComponent(chbx_fondo)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(chbx_estante)
                    .addComponent(txt_estanteMm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbx_materialExteriorEstante, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jCheckBox4)
                    .addComponent(cbx_materialInteriorEstante, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jCheckBox1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(chbx_puertas)
                    .addComponent(txt_puertas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jCheckBox2)
                    .addComponent(cbx_materialExteriorPuertas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jCheckBox5)
                    .addComponent(cbx_materialInteriorPuertas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(chbx_gavetas)
                    .addComponent(txt_gavetas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(cbx_materialExteriorGavetas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jCheckBox3)
                        .addComponent(jCheckBox6)
                        .addComponent(cbx_materialInteriorGavetas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );

        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        btn_agregarEnTabla.setBackground(javax.swing.UIManager.getDefaults().getColor("Objects.GreenAndroid"));
        btn_agregarEnTabla.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_agregarEnTabla.setForeground(new java.awt.Color(255, 255, 255));
        btn_agregarEnTabla.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/add-32.png"))); // NOI18N
        btn_agregarEnTabla.setText("Agregar módulo");
        btn_agregarEnTabla.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        btn_agregarEnTabla.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_agregarEnTabla.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_agregarEnTablaActionPerformed(evt);
            }
        });

        btn_editarPrecios.setBackground(javax.swing.UIManager.getDefaults().getColor("ToggleButton.tab.underlineColor"));
        btn_editarPrecios.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_editarPrecios.setForeground(new java.awt.Color(255, 255, 255));
        btn_editarPrecios.setText("Edición avanzada");
        btn_editarPrecios.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_editarPrecios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_editarPreciosActionPerformed(evt);
            }
        });

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/info-32.png"))); // NOI18N
        jLabel9.setText("Acciones rápidas");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btn_editarPrecios, javax.swing.GroupLayout.DEFAULT_SIZE, 227, Short.MAX_VALUE)
                    .addComponent(btn_agregarEnTabla, javax.swing.GroupLayout.DEFAULT_SIZE, 227, Short.MAX_VALUE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_agregarEnTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btn_editarPrecios, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                .addComponent(btn_addToDataBase, javax.swing.GroupLayout.PREFERRED_SIZE, 452, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lbl_resultado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jScrollPane1))
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 452, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(39, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 387, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btn_addToDataBase, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel5)
                        .addComponent(lbl_resultado)))
                .addContainerGap(21, Short.MAX_VALUE))
        );

        jPanel3.getAccessibleContext().setAccessibleDescription("");

        jTabbedPane1.addTab("Cocina", jPanel1);
        jTabbedPane1.addTab("Closet", jTabbedPane2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1300, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 772, Short.MAX_VALUE)
        );

        jTabbedPane1.getAccessibleContext().setAccessibleName("Cocina");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_agregarEnTablaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_agregarEnTablaActionPerformed
        try {
            BoxModel b = buildBoxModelFromPanel();

            BoxPieceGenerator gen = new BoxPieceGenerator();
            List<Piece> piezas = gen.generar(b);

            CostCalculator cc = new CostCalculator();
            CostCalculator.CostSummary sum = cc.calcular(piezas, materialCatalog);

            renderPiezas(piezas, false);

            double costoEmpresa = costoMaterialesConIvaEmpresaDesdeSum(sum); // ✅ fila 44

            // Tabla amarilla: usa costo empresa -> *2.2 -> descuento -> IVA cliente
            costoMateriales += costoEmpresa;
            actualizarResumenCliente(costoMateriales);
            lbl_resultado.setText("Total: " + money(costoMateriales));


        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_agregarEnTablaActionPerformed

    private void btn_editarPreciosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_editarPreciosActionPerformed
        try {
            Ifrm_EditorPreciosMateriales win = new Ifrm_EditorPreciosMateriales();
            
            win.setOnSaved(() -> {
            try {
                materialCatalog = new MaterialCatalog(dataFile("materials.json"));
                recargarCombosMateriales();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "No se pudieron recargar los materiales:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
             });

            javax.swing.JDesktopPane dp =
                (javax.swing.JDesktopPane) SwingUtilities.getAncestorOfClass(
                    javax.swing.JDesktopPane.class, this);

            if (dp == null) {
                JOptionPane.showMessageDialog(this,
                    "No se encontró el DesktopPane.",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 🔹 Tamaño inicial del formulario
            win.setSize(1200, 650);
            win.setPreferredSize(new java.awt.Dimension(1200, 650));

            dp.add(win);
            win.setVisible(true);

            // 🔹 Centrar en el DesktopPane
            int x = (dp.getWidth() - win.getWidth()) / 2;
            int y = (dp.getHeight() - win.getHeight()) / 2;
            win.setLocation(Math.max(x, 0), Math.max(y, 0));

            win.toFront();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error abriendo formulario:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_editarPreciosActionPerformed

    private void chbx_gavetasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chbx_gavetasActionPerformed
       if (evitandoEventoGavetas) return;
        // Si el usuario desmarca, no pregunte nada
        if (!chbx_gavetas.isSelected()) {
            return;
        }

        Object[] opciones = {"Cocina", "Closet", "Baño"};
        int r = JOptionPane.showOptionDialog(
                this,
                "¿Para qué tipo de gaveta es?",
                "Especificación de gavetas",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        // Si canceló (cerró ventana), se desmarca la gaveta
        if (r == JOptionPane.CLOSED_OPTION) {
            evitandoEventoGavetas = true;
            chbx_gavetas.setSelected(false);
            evitandoEventoGavetas = false;
            return;
        }

        switch (r) {
            case 0 -> tipoGavetaSeleccionada = modelo.presupuestos.TipoGaveta.COCINA;
            case 1 -> tipoGavetaSeleccionada = modelo.presupuestos.TipoGaveta.CLOSET;
            case 2 -> tipoGavetaSeleccionada = modelo.presupuestos.TipoGaveta.BANO;
            default -> tipoGavetaSeleccionada = modelo.presupuestos.TipoGaveta.COCINA;
        }

        // (Opcional) feedback
        JOptionPane.showMessageDialog(this,
            "Seleccionado: " + opciones[r],
            "OK",
            JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_chbx_gavetasActionPerformed

    private void btn_agregarMaterialExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_agregarMaterialExcelActionPerformed
        ItemPrecio it = (ItemPrecio) cbx_excelPresupuesto.getSelectedItem();
        if (it == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un material del combo.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!it.tienePrecio || it.precioFAK <= 0) {
            JOptionPane.showMessageDialog(this, "El artículo seleccionado no tiene precio en el Excel.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cant;
        try {
            cant = Integer.parseInt(txt_cantMaterialExcel.getText().trim());
            if (cant <= 0) throw new NumberFormatException();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Cantidad inválida.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double costoSinIva = cant * it.precioFAK;
        double iva = costoSinIva * IVA;
        double total = costoSinIva + iva;

        // Agregar a tabla AK como “extra” (sin metros)
        ak.addRow(new Object[]{
            cant,
            it.descripcion,
            "",
            money(costoSinIva),
            money(iva),
            money(total)
        });

        // acumular costo empresa con IVA (así luego lo mete al mobiliario)
        costoMateriales += total;

        actualizarResumenCliente(costoMateriales);
        lbl_resultado.setText("Total: " + money(costoMateriales));

        // limpiar para el siguiente
        txt_cantMaterialExcel.setText("");
        cbx_excelPresupuesto.setSelectedItem(null);
        txt_cantMaterialExcel.requestFocusInWindow();
    }//GEN-LAST:event_btn_agregarMaterialExcelActionPerformed

    private void btn_addToDataBaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_addToDataBaseActionPerformed
        try {
            if (moduleCatalog == null) {
                throw new IllegalStateException("Catálogo de módulos no inicializado.");
            }

            // ✅ Primero: validar que ya se calculó el costo
            if (costoMateriales <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Primero debe calcular el costo (botón Agregar) antes de guardar el módulo.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // ✅ Pedir nombre
            String nombre = JOptionPane.showInputDialog(this, "Nombre del módulo a guardar:");
            if (nombre == null) return; // canceló
            nombre = nombre.trim();

            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Debe indicar un nombre.",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // ✅ Construir y guardar
            SavedModules sm = buildSavedModuleFromPanel(nombre);

            // Guardar el costo calculado (empresa con IVA)
            sm.costoMateriales = costoMateriales;

            moduleCatalog.addOrUpdate(sm);

            JOptionPane.showMessageDialog(this,
                "Módulo guardado en data/modules.json:\n" + nombre,
                "OK", JOptionPane.INFORMATION_MESSAGE);
            limpiarTablasDespuesDeGuardar();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_btn_addToDataBaseActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_addToDataBase;
    private javax.swing.JButton btn_agregarEnTabla;
    private javax.swing.JButton btn_agregarMaterialExcel;
    private javax.swing.JButton btn_editarPrecios;
    private javax.swing.JComboBox<ItemPrecio> cbx_excelPresupuesto;
    private javax.swing.JComboBox cbx_materialExterior;
    private javax.swing.JComboBox cbx_materialExteriorEstante;
    private javax.swing.JComboBox cbx_materialExteriorGavetas;
    private javax.swing.JComboBox cbx_materialExteriorPuertas;
    private javax.swing.JComboBox cbx_materialInterior;
    private javax.swing.JComboBox cbx_materialInteriorEstante;
    private javax.swing.JComboBox cbx_materialInteriorGavetas;
    private javax.swing.JComboBox cbx_materialInteriorPuertas;
    private javax.swing.JCheckBox chbx_LatDer;
    private javax.swing.JCheckBox chbx_LatInterno;
    private javax.swing.JCheckBox chbx_LatIzq;
    private javax.swing.JCheckBox chbx_estante;
    private javax.swing.JCheckBox chbx_fondo;
    private javax.swing.JCheckBox chbx_gavetas;
    private javax.swing.JCheckBox chbx_piso;
    private javax.swing.JCheckBox chbx_puertas;
    private javax.swing.JCheckBox chbx_refuerzos;
    private javax.swing.JCheckBox chbx_techo;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JCheckBox jCheckBox3;
    private javax.swing.JCheckBox jCheckBox4;
    private javax.swing.JCheckBox jCheckBox5;
    private javax.swing.JCheckBox jCheckBox6;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTabbedPane jTabbedPane2;
    private javax.swing.JTable jtbl_presupuestoCliente;
    private javax.swing.JTable jtbl_tablaAK;
    private javax.swing.JLabel lbl_resultado;
    private javax.swing.JTextField txt_altoMm;
    private javax.swing.JTextField txt_anchoMm;
    private javax.swing.JTextField txt_cantMaterialExcel;
    private javax.swing.JTextField txt_estanteMm;
    private javax.swing.JTextField txt_fondoMm;
    private javax.swing.JTextField txt_gavetas;
    private javax.swing.JTextField txt_puertas;
    private javax.swing.JTextField txt_refuerzos;
    // End of variables declaration//GEN-END:variables
}
