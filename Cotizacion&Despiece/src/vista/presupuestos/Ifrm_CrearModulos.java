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
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

public class Ifrm_CrearModulos extends javax.swing.JInternalFrame {

    DefaultTableModel ak = new DefaultTableModel();
    DefaultTableModel cliente;
    private MaterialCatalog materialCatalog;
    private static final double IVA = 0.13;
    private static final double GANANCIA_AK = 2.2;       // 2.2
    private static final double DESCUENTO_PCT = 0.20;      // 20%
    private ModuleCatalog moduleCatalog;
    private double costoMateriales = 0.0;
    private final List<ItemPrecio> todosItemsExcel = new ArrayList<>();
    private boolean filtrandoExcel = false;
    private SavedModules moduloEnConstruccion = null;
    private final List<SavedModules.ExtraGuardado> extrasAgregados = new ArrayList<>();
    private final List<SavedModules.DecorativoGuardado> decorativosAgregados = new ArrayList<>();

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
        configurarEliminacionTablaAK();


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
        cbx_excelPresupuesto.setEditable(true);

        JTextField editor = (JTextField) cbx_excelPresupuesto.getEditor().getEditorComponent();
        editor.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_UP || code == KeyEvent.VK_DOWN
                        || code == KeyEvent.VK_ENTER || code == KeyEvent.VK_ESCAPE
                        || code == KeyEvent.VK_LEFT || code == KeyEvent.VK_RIGHT) {
                    return;
                }
                SwingUtilities.invokeLater(() -> filtrarComboExcel(editor.getText()));
            }
        });
    }
    
    private String normalizarBusqueda(String s) {
        if (s == null) {
            return "";
        }
        String n = norm(s); // ya quita tildes, pasa a minúsculas y colapsa espacios
        return n.replace(",", "").trim();
    }

    private void filtrarComboExcel(String textoEscrito) {
        if (filtrandoExcel) {
            return;
        }
        filtrandoExcel = true;
        try {
            String filtro = normalizarBusqueda(textoEscrito);
            String[] palabras = filtro.isEmpty() ? new String[0] : filtro.split(" ");

            DefaultComboBoxModel<ItemPrecio> modeloFiltrado = new DefaultComboBoxModel<>();
            for (ItemPrecio item : todosItemsExcel) {
                String descNorm = normalizarBusqueda(item.descripcion);
                boolean coincide = true;
                for (String p : palabras) {
                    if (!descNorm.contains(p)) {
                        coincide = false;
                        break;
                    }
                }
                if (coincide) {
                    modeloFiltrado.addElement(item);
                }
            }

            cbx_excelPresupuesto.setModel(modeloFiltrado);
            cbx_excelPresupuesto.setSelectedItem(null);

            JTextField editor = (JTextField) cbx_excelPresupuesto.getEditor().getEditorComponent();
            editor.setText(textoEscrito);
            editor.setCaretPosition(textoEscrito.length());

            if (cbx_excelPresupuesto.isShowing()) {
                cbx_excelPresupuesto.setPopupVisible(modeloFiltrado.getSize() > 0);
            }
        } finally {
            filtrandoExcel = false;
        }
    }

    private void restaurarComboExcel() {
        filtrandoExcel = true;
        try {
            DefaultComboBoxModel<ItemPrecio> m = new DefaultComboBoxModel<>();
            for (ItemPrecio item : todosItemsExcel) {
                m.addElement(item);
            }
            cbx_excelPresupuesto.setModel(m);
            cbx_excelPresupuesto.setSelectedItem(null);
            JTextField editor = (JTextField) cbx_excelPresupuesto.getEditor().getEditorComponent();
            editor.setText("");
        } finally {
            filtrandoExcel = false;
        }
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
            todosItemsExcel.clear();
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

                ItemPrecio item = new ItemPrecio(desc, precio, tienePrecio);
                todosItemsExcel.add(item);
                m.addElement(item);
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
    moduloEnConstruccion = null;
    extrasAgregados.clear();
    decorativosAgregados.clear();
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
        // Estante
        jCheckBox4.setSelected(false);  // "Lleva exterior?" estante
        jCheckBox1.setSelected(false);  // "Lleva interior?" estante

        // Puertas
        jCheckBox2.setSelected(false);  // "Lleva exterior?" puertas
        jCheckBox5.setSelected(false);  // "Lleva interior?" puertas

        // Gavetas
        jCheckBox3.setSelected(false);  // "Lleva exterior?" gavetas
        jCheckBox6.setSelected(false);  // "Lleva interior?" gavetas

        // Listeners de habilitación
        jCheckBox4.addActionListener(e -> aplicarEstadoMateriales());
        jCheckBox1.addActionListener(e -> aplicarEstadoMateriales());
        jCheckBox2.addActionListener(e -> aplicarEstadoMateriales());
        jCheckBox5.addActionListener(e -> aplicarEstadoMateriales());
        jCheckBox3.addActionListener(e -> aplicarEstadoMateriales());
        jCheckBox6.addActionListener(e -> aplicarEstadoMateriales());

        // Sincronizar combos secundarios cuando el usuario cambia Material exterior o interno arriba
        cbx_materialExterior.addActionListener(e -> sincronizarMaterialesSecundarios(true));
        cbx_materialInterior.addActionListener(e -> sincronizarMaterialesSecundarios(false));

        // Al marcar Estante, Puertas o Gavetas, activar automáticamente los checkboxes correspondientes
        chbx_estante.addActionListener(e -> {
            if (chbx_estante.isSelected() && !jCheckBox4.isSelected() && !jCheckBox1.isSelected()) {
                jCheckBox1.setSelected(true); // Estante interior por defecto
                aplicarEstadoMateriales();
            }
        });

        chbx_puertas.addActionListener(e -> {
            if (chbx_puertas.isSelected() && !jCheckBox2.isSelected() && !jCheckBox5.isSelected()) {
                jCheckBox2.setSelected(true); // Puerta exterior por defecto
                aplicarEstadoMateriales();
            }
        });

        chbx_gavetas.addActionListener(e -> {
            if (chbx_gavetas.isSelected() && !jCheckBox3.isSelected() && !jCheckBox6.isSelected()) {
                jCheckBox3.setSelected(true); // Frente en material exterior
                jCheckBox6.setSelected(true); // Caja en material interior
                aplicarEstadoMateriales();
            }
        });

        sincronizarMaterialesSecundarios(true);
        sincronizarMaterialesSecundarios(false);
        aplicarEstadoMateriales();
    }

    private void sincronizarMaterialesSecundarios(boolean esExterior) {
        if (esExterior) {
            Object matExt = cbx_materialExterior.getSelectedItem();
            if (matExt instanceof Material m) {
                seleccionarMaterialPorId(cbx_materialExteriorEstante, m.getId());
                seleccionarMaterialPorId(cbx_materialExteriorPuertas, m.getId());
                seleccionarMaterialPorId(cbx_materialExteriorGavetas, m.getId());
            }
        } else {
            Object matInt = cbx_materialInterior.getSelectedItem();
            if (matInt instanceof Material m) {
                seleccionarMaterialPorId(cbx_materialInteriorEstante, m.getId());
                seleccionarMaterialPorId(cbx_materialInteriorPuertas, m.getId());
                seleccionarMaterialPorId(cbx_materialInteriorGavetas, m.getId());
            }
        }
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
            txt_fondoMm.getText().trim()
        };

        for (String c : campos) {
            if (c.isEmpty()) {
                throw new IllegalArgumentException("Complete todas las medidas (ancho, alto y fondo).");
            }
        }

        BoxModel b = new BoxModel();
        b.anchoMm = Integer.parseInt(txt_anchoMm.getText().trim());
        b.altoMm = Integer.parseInt(txt_altoMm.getText().trim());
        b.fondoMm = Integer.parseInt(txt_fondoMm.getText().trim());

        b.lateralIzq = chbx_LatIzq.isSelected();
        b.lateralDer = chbx_LatDer.isSelected();
        b.lateralInterno = chbx_LatInterno.isSelected();
        b.piso = chbx_piso.isSelected();
        b.techo = chbx_techo.isSelected();
        b.fondo = chbx_fondo.isSelected();

        Material mExt = (Material) cbx_materialExterior.getSelectedItem();
        Material mInt = (Material) cbx_materialInterior.getSelectedItem();
        if (mExt == null || mInt == null) {
            throw new IllegalStateException("Seleccione material exterior e interior.");
        }
        // Estructura (laterales, lateral interno, piso, techo) y Respaldo usan Material INTERNO
        b.materialEstructuraId = mInt.getId();
        b.materialFondoId = mInt.getId();


        // Estantes
        b.estantesActivos = chbx_estante.isSelected();
        if (b.estantesActivos) {
            b.numEstantes = parseIntOrDefault(txt_estanteMm.getText().trim(), 1);
            if (b.numEstantes <= 0) {
                throw new IllegalArgumentException("Cantidad de estantes inválida.");
            }
            b.materialEstanteExteriorId = jCheckBox4.isSelected() ? materialIdFromCombo(cbx_materialExteriorEstante) : null;
            b.materialEstanteInteriorId = jCheckBox1.isSelected() ? materialIdFromCombo(cbx_materialInteriorEstante) : null;
            if (b.materialEstanteExteriorId == null && b.materialEstanteInteriorId == null) {
                throw new IllegalArgumentException("Marcó Estante: seleccione 'Lleva exterior?' y/o 'Lleva interior?'.");
            }
        } else {
            b.numEstantes = 0;
        }

        // Puertas
        b.puertasActivas = chbx_puertas.isSelected();
        if (b.puertasActivas) {
            b.numPuertas = parseIntOrDefault(txt_puertas.getText().trim(), 2);
            if (b.numPuertas <= 0) {
                throw new IllegalArgumentException("Cantidad de puertas inválida.");
            }
            b.materialPuertaExteriorId = jCheckBox2.isSelected() ? materialIdFromCombo(cbx_materialExteriorPuertas) : null;
            b.materialPuertaInteriorId = jCheckBox5.isSelected() ? materialIdFromCombo(cbx_materialInteriorPuertas) : null;
            if (b.materialPuertaExteriorId == null && b.materialPuertaInteriorId == null) {
                throw new IllegalArgumentException("Marcó Puertas: seleccione 'Lleva exterior?' y/o 'Lleva interior?'.");
            }
        } else {
            b.numPuertas = 0;
        }

        // Gavetas
        b.gavetasActivas = chbx_gavetas.isSelected();
        if (b.gavetasActivas) {
            b.numGavetas = parseIntOrDefault(txt_gavetas.getText().trim(), 3);
            if (b.numGavetas <= 0) {
                throw new IllegalArgumentException("Cantidad de gavetas inválida.");
            }
            b.tipoGaveta = tipoGavetaSeleccionada;
            b.materialGavetaExteriorId = jCheckBox3.isSelected() ? materialIdFromCombo(cbx_materialExteriorGavetas) : null;
            b.materialGavetaInteriorId = jCheckBox6.isSelected() ? materialIdFromCombo(cbx_materialInteriorGavetas) : null;
            if (b.materialGavetaExteriorId == null && b.materialGavetaInteriorId == null) {
                throw new IllegalArgumentException("Marcó Gavetas: seleccione 'Lleva exterior?' y/o 'Lleva interior?'.");
            }
        } else {
            b.numGavetas = 0;
        }

        // Refuerzos
        b.refuerzosActivos = chbx_refuerzos.isSelected();
        if (b.refuerzosActivos) {
            int cant = parseIntOrDefault(txt_refuerzos.getText().trim(), 2);
            b.numRefuerzos = Math.max(2, cant);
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
            Object val = modelo.getValueAt(i, 5); // Columna "Costo Total"
            if (val != null) {
                total += parseMoneyFlexible(val.toString());
            }
        }
        return total;
    }

            private void configurarEliminacionTablaAK() {
        // 1) Tecla Supr / Delete
        jtbl_tablaAK.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    eliminarFilaSeleccionadaAK();
                }
            }
        });

        // 2) Menú de clic derecho sobre la tabla
        javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
        javax.swing.JMenuItem itemEliminar = new javax.swing.JMenuItem("Eliminar fila seleccionada");
        itemEliminar.addActionListener(e -> eliminarFilaSeleccionadaAK());
        menu.add(itemEliminar);
        jtbl_tablaAK.setComponentPopupMenu(menu);
    }

    private void eliminarFilaSeleccionadaAK() {
        int[] filas = jtbl_tablaAK.getSelectedRows();
        if (filas == null || filas.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione al menos un producto de la tabla para eliminar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Eliminar " + (filas.length == 1 ? "el elemento seleccionado" : filas.length + " elementos seleccionados") + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Borrar de abajo hacia arriba para no alterar índices
        for (int i = filas.length - 1; i >= 0; i--) {
            int row = filas[i];
            String desc = String.valueOf(ak.getValueAt(row, 1));
            extrasAgregados.removeIf(ex -> desc.equals(ex.descripcion));
            decorativosAgregados.removeIf(dec -> desc.equals(dec.tipo + " (" + dec.materialNombre + ") " + dec.altoMm + "x" + dec.anchoMm + "mm"));
            ak.removeRow(row);
        }

        if (ak.getRowCount() == 0) {
            limpiarTablasDespuesDeGuardar();
        } else {
            costoMateriales = calcularTotalDesdeTablaAK();
            actualizarResumenCliente(costoMateriales);
            lbl_resultado.setText("Total: " + money(costoMateriales));
        }
    }
    
        private void recalcularPreciosTablaAK() {
        if (materialCatalog == null || ak == null || ak.getRowCount() == 0) {
            return;
        }

        boolean huboCambios = false;
        java.util.regex.Pattern patDims = java.util.regex.Pattern.compile("(\\d+)x(\\d+)mm$");

        for (int i = 0; i < ak.getRowCount(); i++) {
            String metrosStr = String.valueOf(ak.getValueAt(i, 2)).trim();
            // Ignora extras del Excel (no tienen área en m²)
            if (!metrosStr.contains("m²")) {
                continue;
            }

            String desc = String.valueOf(ak.getValueAt(i, 1)).trim();
            Material matActualizado = null;

            for (Material m : materialCatalog.list()) {
                if (desc.contains("(" + m.getNombre() + ") ")) {
                    matActualizado = m;
                    break;
                }
            }
            if (matActualizado == null) {
                continue;
            }

            double m2 = 0.0;
            java.util.regex.Matcher matcher = patDims.matcher(desc);
            if (matcher.find()) {
                int cant = parseIntOrDefault(String.valueOf(ak.getValueAt(i, 0)), 1);
                int largoMm = Integer.parseInt(matcher.group(1));
                int anchoMm = Integer.parseInt(matcher.group(2));
                m2 = (largoMm / 1000.0) * (anchoMm / 1000.0) * cant;
            } else {
                // Respaldo si alguna fila no trae dimensiones LxAmm
                String num = metrosStr.replace("m²", "").replace("\u00A0", "").trim().replace(",", ".");
                m2 = Double.parseDouble(num);
            }

            double costoSinIva = m2 * matActualizado.getCostoPorM2();
            double iva = costoSinIva * IVA;
            double total = costoSinIva + iva;

            ak.setValueAt(money(costoSinIva), i, 3);
            ak.setValueAt(money(iva), i, 4);
            ak.setValueAt(money(total), i, 5);
            huboCambios = true;
        }

        if (huboCambios) {
            costoMateriales = calcularTotalDesdeTablaAK();
            actualizarResumenCliente(costoMateriales);
            lbl_resultado.setText("Total: " + money(costoMateriales));
        }
    }


    
    private void registrarBoxEnModuloActual(BoxModel b) {
        if (moduloEnConstruccion == null) {
            moduloEnConstruccion = new SavedModules();
            moduloEnConstruccion.anchoMm = b.anchoMm;
            moduloEnConstruccion.altoMm  = b.altoMm;
            moduloEnConstruccion.fondoMm = b.fondoMm;
            moduloEnConstruccion.materialEstructuraId = b.materialEstructuraId;
            moduloEnConstruccion.materialFondoId      = b.materialFondoId;
        }

        moduloEnConstruccion.lateralIzq     |= b.lateralIzq;
        moduloEnConstruccion.lateralDer     |= b.lateralDer;
        moduloEnConstruccion.lateralInterno |= b.lateralInterno;
        moduloEnConstruccion.piso           |= b.piso;
        moduloEnConstruccion.techo          |= b.techo;
        moduloEnConstruccion.fondo          |= b.fondo;

        if (b.estantesActivos && b.numEstantes > 0) {
            moduloEnConstruccion.estantesActivos = true;
            moduloEnConstruccion.numEstantes += b.numEstantes;
            if (b.materialEstanteExteriorId != null) moduloEnConstruccion.materialEstanteExteriorId = b.materialEstanteExteriorId;
            if (b.materialEstanteInteriorId != null) moduloEnConstruccion.materialEstanteInteriorId = b.materialEstanteInteriorId;
        }

        if (b.puertasActivas && b.numPuertas > 0) {
            moduloEnConstruccion.puertasActivas = true;
            moduloEnConstruccion.numPuertas += b.numPuertas;
            if (b.materialPuertaExteriorId != null) moduloEnConstruccion.materialPuertaExteriorId = b.materialPuertaExteriorId;
            if (b.materialPuertaInteriorId != null) moduloEnConstruccion.materialPuertaInteriorId = b.materialPuertaInteriorId;
        }

        if (b.gavetasActivas && b.numGavetas > 0) {
            moduloEnConstruccion.gavetasActivas = true;
            moduloEnConstruccion.numGavetas += b.numGavetas;
            moduloEnConstruccion.tipoGaveta = b.tipoGaveta;
            if (b.materialGavetaExteriorId != null) moduloEnConstruccion.materialGavetaExteriorId = b.materialGavetaExteriorId;
            if (b.materialGavetaInteriorId != null) moduloEnConstruccion.materialGavetaInteriorId = b.materialGavetaInteriorId;
        }

        if (b.refuerzosActivos && b.numRefuerzos > 0) {
            moduloEnConstruccion.refuerzosActivos = true;
            moduloEnConstruccion.numRefuerzos += b.numRefuerzos;
        }
    }

    private SavedModules buildSavedModuleFromPanel(String nombre) {
        SavedModules sm = (moduloEnConstruccion != null) ? moduloEnConstruccion : new SavedModules();
        sm.nombre = nombre;
        sm.extras = new ArrayList<>(extrasAgregados);
        sm.decorativos = new ArrayList<>(decorativosAgregados);

        sm.desperdicioPct  = 0.12;
        sm.incluyeCanto    = true;
        sm.costoCantoPorMl = 1200;
        sm.manoObraPct     = 0.25;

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
        btn_decorativos = new javax.swing.JButton();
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
        btn_agregarMaterialExcel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_agregarMaterialExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_agregarMaterialExcelActionPerformed(evt);
            }
        });

        cbx_excelPresupuesto.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Cantidad:");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txt_cantMaterialExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbx_excelPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 338, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_agregarMaterialExcel)
                .addContainerGap(11, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(txt_cantMaterialExcel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cbx_excelPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(btn_agregarMaterialExcel, javax.swing.GroupLayout.DEFAULT_SIZE, 45, Short.MAX_VALUE))
                .addContainerGap())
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
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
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

        btn_decorativos.setBackground(new java.awt.Color(0, 153, 51));
        btn_decorativos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_decorativos.setForeground(new java.awt.Color(255, 255, 255));
        btn_decorativos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/amphora-32.png"))); // NOI18N
        btn_decorativos.setText("Añadir decorativos");
        btn_decorativos.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_decorativos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_decorativosActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btn_decorativos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_editarPrecios, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 227, Short.MAX_VALUE)
                    .addComponent(btn_agregarEnTabla, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 227, Short.MAX_VALUE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_agregarEnTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_decorativos, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_editarPrecios, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(10, 10, 10)
                            .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(35, Short.MAX_VALUE))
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
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
            registrarBoxEnModuloActual(b);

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
                recalcularPreciosTablaAK();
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
        Object seleccionado = cbx_excelPresupuesto.getSelectedItem();
        ItemPrecio it = null;

        if (seleccionado instanceof ItemPrecio) {
            it = (ItemPrecio) seleccionado;
        } else if (seleccionado instanceof String) {
            String buscado = normalizarBusqueda((String) seleccionado);
            for (ItemPrecio item : todosItemsExcel) {
                if (normalizarBusqueda(item.descripcion).equals(buscado)) {
                    it = item;
                    break;
                }
            }
        }

        if (it == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un material válido de la lista.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!it.tienePrecio || it.precioFAK <= 0) {
            JOptionPane.showMessageDialog(this, "El artículo seleccionado no tiene precio en el Excel.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cant;
        try {
            cant = Integer.parseInt(txt_cantMaterialExcel.getText().trim());
            if (cant <= 0) {
                throw new NumberFormatException();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Cantidad inválida.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double costoSinIva = cant * it.precioFAK;
        double iva = costoSinIva * IVA;
        double total = costoSinIva + iva;

        ak.addRow(new Object[]{
            cant,
            it.descripcion,
            "",
            money(costoSinIva),
            money(iva),
            money(total)
        });
        extrasAgregados.add(new SavedModules.ExtraGuardado(cant, it.descripcion));

        costoMateriales += total;

        actualizarResumenCliente(costoMateriales);
        lbl_resultado.setText("Total: " + money(costoMateriales));

        txt_cantMaterialExcel.setText("");
        restaurarComboExcel();
        txt_cantMaterialExcel.requestFocusInWindow();
    }//GEN-LAST:event_btn_agregarMaterialExcelActionPerformed

    private void btn_addToDataBaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_addToDataBaseActionPerformed
        try {
            if (moduleCatalog == null) {
                throw new IllegalStateException("Catálogo de módulos no inicializado.");
            }

            if (costoMateriales <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Primero debe calcular el costo (botón Agregar) antes de guardar el módulo.",
                        "Aviso", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            String nombre = JOptionPane.showInputDialog(this, "Nombre del módulo a guardar:");
            if (nombre == null) {
                return;
            }
            nombre = nombre.trim();

            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Debe indicar un nombre.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            SavedModules sm = buildSavedModuleFromPanel(nombre);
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

    private void btn_decorativosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_decorativosActionPerformed
        Object[] opciones = {"Decorativo", "Filler", "Tapas", "Cenefas"};
        int r = JOptionPane.showOptionDialog(
                this,
                "¿Qué tipo de decorativo desea añadir?",
                "Añadir decorativos",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        if (r == JOptionPane.CLOSED_OPTION || r < 0) {
            return;
        }

        String tipoDecorativo = opciones[r].toString();

        // Segundo diálogo: pedir altura, anchura, cantidad y material
        JTextField txtAlto = new JTextField();
        JTextField txtAncho = new JTextField();
        JTextField txtCant = new JTextField("1");

        JComboBox<Material> cbxMat = new JComboBox<>(
                materialCatalog.list().toArray(new Material[0])
        );
        Object matExteriorActual = cbx_materialExterior.getSelectedItem();
        if (matExteriorActual instanceof Material) {
            cbxMat.setSelectedItem(matExteriorActual);
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Altura (mm):"));
        panel.add(txtAlto);
        panel.add(new JLabel("Anchura (mm):"));
        panel.add(txtAncho);
        panel.add(new JLabel("Cantidad:"));
        panel.add(txtCant);
        panel.add(new JLabel("Material:"));
        panel.add(cbxMat);

        int ok = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Dimensiones de " + tipoDecorativo,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (ok != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            int altoMm = Integer.parseInt(txtAlto.getText().trim());
            int anchoMm = Integer.parseInt(txtAncho.getText().trim());
            int cantidad = Integer.parseInt(txtCant.getText().trim());

            if (altoMm <= 0 || anchoMm <= 0 || cantidad <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Altura, anchura y cantidad deben ser mayores a 0.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Material mat = (Material) cbxMat.getSelectedItem();
            if (mat == null) {
                JOptionPane.showMessageDialog(this,
                        "Debe seleccionar un material válido.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double m2 = (altoMm / 1000.0) * (anchoMm / 1000.0) * cantidad;
            double costoSinIva = m2 * mat.getCostoPorM2();
            double iva = costoSinIva * IVA;
            double total = costoSinIva + iva;

            ak.addRow(new Object[]{
                cantidad,
                tipoDecorativo + " (" + mat.getNombre() + ") " + altoMm + "x" + anchoMm + "mm",
                String.format("%,.3f m²", m2),
                money(costoSinIva),
                money(iva),
                money(total)
            });
            decorativosAgregados.add(new SavedModules.DecorativoGuardado(cantidad, tipoDecorativo, mat.getNombre(), altoMm, anchoMm));

            costoMateriales += total;
            actualizarResumenCliente(costoMateriales);
            lbl_resultado.setText("Total: " + money(costoMateriales));

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese solo números enteros válidos para altura, anchura y cantidad.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_decorativosActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_addToDataBase;
    private javax.swing.JButton btn_agregarEnTabla;
    private javax.swing.JButton btn_agregarMaterialExcel;
    private javax.swing.JButton btn_decorativos;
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
