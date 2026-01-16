package Vista;

import ArchivoManager.CargarExcel;
import Modelo.Presupuestos;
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
import presupuestos.BoxModel;
import presupuestos.BoxPieceGenerator;
import presupuestos.Material;
import presupuestos.MaterialCatalog;
import presupuestos.Piece;
import presupuestos.CostCalculator;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.DefaultComboBoxModel;

public class ifrm_presupuestos extends javax.swing.JInternalFrame {

    DefaultTableModel ak = new DefaultTableModel();
    DefaultTableModel cliente;
    private MaterialCatalog materialCatalog;
    private static final double IVA_PCT = 0.13;

    // Si quiere acumular varios módulos/cajones, use esto:
    private double acumuladoSubtotal = 0.0;
    private double acumuladoIva = 0.0;
    private double acumuladoTotal = 0.0;

    // Opcional: para saber si la tabla AK es "acumulada" o "solo el último cálculo"
    private boolean modoAcumular = true;

    public ifrm_presupuestos() {
        initComponents();

        try {
            Files.createDirectories(Path.of("data"));
            materialCatalog = new MaterialCatalog(new File("data/materials.json"));
            recargarCombosMateriales();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "No se pudo cargar materials.json:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        SwingUtilities.invokeLater(() -> getRootPane().requestFocusInWindow());

        txt_anchoMm.setOpaque(false);
        txt_anchoMm.setBackground(new Color(0, 0, 0, 0));
        btn_crearPresupuesto.setContentAreaFilled(false); // No fondo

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

        String ruta = "C:\\Users\\Admin\\Documents\\NetBeansProjects\\Proyecto-ArtKitchen\\Formato Cotización Jul2024.xlsx";
        //String ruta = "C:\\Users\\MSI\\Documents\\NetBeansProjects\\ProyectoArtKitchen\\MueblesCocinaFRAMES\\Formato Cotización Jul2024.xlsx";
        List<Presupuestos> lista = CargarExcel.obtenerModulosDesdeExcel(ruta);

        for (Presupuestos m : lista) {
            cbx_modulos.addItem(m);
        }

        for (int i = 1; i < 99; i++) {
            cbx_cantidad.addItem(String.valueOf(i));
        }
        //txt_anchoMm.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
        
        //crearTablaCotizacion();

        DefaultTableModel modeloCliente = new DefaultTableModel(
                new Object[][]{
                    {"Cotización de cocina"},
                    {"A. Costo del Mobiliario"},
                    {"Mobiliario"},
                    {"Descuento"},
                    {"Transporte e instalación"},
                    {"Otros"},
                    {"SubTotal"},
                    {"IVA"},
                    {"Total"},
                    {"B. Costo del Sobre o Encimera IVI"},
                    {"Sobre o Encimera (mL)"},
                    {" .Salpicadero alto (mL)"},
                    {"Sobre de isla (mL)"},
                    {"  .Cascada (mL)"},
                    {"  .Contratapa (mL)"},
                    {"Hueco Brillado"},
                    {"Transporte"},
                    {"Total"},
                    {"Total"}
                },
                new Object[]{"Cotización de cocina"} // Solo una columna
        );
        jtbl_presupuestoCliente.setModel(modeloCliente);
        jtbl_presupuestoCliente.getTableHeader().setUI(null); // Oculta el encabezado

        // 🎨 Personalizar celdas
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // 🔳 Fila 0 - Título principal
                if (row == 0 || row == 18) {
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                    c.setFont(new Font("Calibri", Font.BOLD, 16));
                    c.setBackground(new Color(255, 192, 0)); // Amarillo
                    c.setForeground(Color.BLACK);
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                } else if (row == 1 || row == 9) {
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                    c.setBackground(new Color(95, 95, 95)); // Gris oscuro
                    c.setForeground(Color.WHITE);
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                } else if (row == 8 || row == 17) {
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                    c.setBackground(new Color(208, 206, 206)); // Gris claro
                    c.setForeground(Color.BLACK);
                } else {
                    c.setFont(c.getFont().deriveFont(Font.PLAIN));
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
                }
                return c;
            }
        };

// Aplicar renderer a todas las columnas
        for (int i = 0; i < jtbl_presupuestoCliente.getColumnCount(); i++) {
            jtbl_presupuestoCliente.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

    }

    private void recargarCombosMateriales() {
        if (materialCatalog == null) {
            return;
        }

        // 1) Guardar selección actual (por ID)
        String selExtId = null;
        String selIntId = null;

        Object extObj = cbx_materialExterior.getSelectedItem();
        if (extObj instanceof Material) {
            selExtId = ((Material) extObj).getId();
        }

        Object intObj = cbx_materialInterior.getSelectedItem();
        if (intObj instanceof Material) {
            selIntId = ((Material) intObj).getId();
        }

        // 2) Recargar modelos
        DefaultComboBoxModel<Material> modelExt
                = new DefaultComboBoxModel<>(materialCatalog.list().toArray(new Material[0]));
        cbx_materialExterior.setModel(modelExt);

        DefaultComboBoxModel<Material> modelInt
                = new DefaultComboBoxModel<>(materialCatalog.list().toArray(new Material[0]));
        cbx_materialInterior.setModel(modelInt);

        // 3) Render para mostrar nombre (y respetar selección visual)
        cbx_materialExterior.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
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

        cbx_materialInterior.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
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

        // 4) Restaurar selección anterior por ID (clave del fix)
        if (selExtId != null) {
            seleccionarMaterialPorId(cbx_materialExterior, selExtId);
        }
        if (selIntId != null) {
            seleccionarMaterialPorId(cbx_materialInterior, selIntId);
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

    private void actualizarResultado() {
        try {
            Presupuestos seleccionado = (Presupuestos) cbx_modulos.getSelectedItem();
            int cantidad = Integer.parseInt(cbx_cantidad.getSelectedItem().toString());
            double metros = Double.parseDouble(txt_anchoMm.getText());
            double total = (cantidad * (metros * seleccionado.getPrecioMetro())) * 1.13;

            lbl_resultado.setText("Total: ₡" + String.format("%,.2f", total));
        } catch (Exception e) {
            lbl_resultado.setText("Total: ₡0,00");
        }
    }

    //2026 p2
    private void generarCajonUniversalParametrico() {
        try {
            // Asegura carpeta data/
            Files.createDirectories(Path.of("data"));

            // Carga/crea catálogo de materiales editable
            MaterialCatalog catalog = new MaterialCatalog(new File("data/materials.json"));

            // --- UI de entrada (mm) ---
            JTextField ancho = new JTextField("800");
            JTextField alto = new JTextField("720");
            JTextField fondo = new JTextField("560");
            JTextField espesor = new JTextField("18");
            JTextField holgura = new JTextField("2");
            JTextField estantes = new JTextField("1");

            JCheckBox chkLI = new JCheckBox("Lateral izquierdo", true);
            JCheckBox chkLD = new JCheckBox("Lateral derecho", true);
            JCheckBox chkPiso = new JCheckBox("Piso", true);
            JCheckBox chkTecho = new JCheckBox("Techo", true);
            JCheckBox chkFondo = new JCheckBox("Fondo", true);
            JCheckBox chkEst = new JCheckBox("Agregar estantes", false);

            JComboBox<Material> cmbEstructura = new JComboBox<>(catalog.list().toArray(new Material[0]));
            JComboBox<Material> cmbFondo = new JComboBox<>(catalog.list().toArray(new Material[0]));

            seleccionarMaterialPorId(cmbEstructura, "MELAMINA_18_BLANCO");
            seleccionarMaterialPorId(cmbFondo, "MELAMINA_6_FONDO");

            JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
            panel.add(new JLabel("Ancho (mm):"));
            panel.add(ancho);
            panel.add(new JLabel("Alto (mm):"));
            panel.add(alto);
            panel.add(new JLabel("Fondo (mm):"));
            panel.add(fondo);
            panel.add(new JLabel("Espesor (mm):"));
            panel.add(espesor);
            panel.add(new JLabel("Holgura (mm):"));
            panel.add(holgura);

            panel.add(chkLI);
            panel.add(chkLD);
            panel.add(chkPiso);
            panel.add(chkTecho);
            panel.add(chkFondo);
            panel.add(chkEst);

            panel.add(new JLabel("# Estantes:"));
            panel.add(estantes);
            panel.add(new JLabel("Material estructura:"));
            panel.add(cmbEstructura);
            panel.add(new JLabel("Material fondo:"));
            panel.add(cmbFondo);

            int r = JOptionPane.showConfirmDialog(
                    this, panel, "Cajón universal (paramétrico)", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
            );
            if (r != JOptionPane.OK_OPTION) {
                return;
            }

            // --- Construir modelo ---
            BoxModel b = new BoxModel();
            b.anchoMm = Integer.parseInt(ancho.getText().trim());
            b.altoMm = Integer.parseInt(alto.getText().trim());
            b.fondoMm = Integer.parseInt(fondo.getText().trim());
            b.espesorMm = Integer.parseInt(espesor.getText().trim());
            b.holguraMm = Integer.parseInt(holgura.getText().trim());

            b.lateralIzq = chkLI.isSelected();
            b.lateralDer = chkLD.isSelected();
            b.piso = chkPiso.isSelected();
            b.techo = chkTecho.isSelected();
            b.fondo = chkFondo.isSelected();

            b.estantesActivos = chkEst.isSelected();
            b.numEstantes = Integer.parseInt(estantes.getText().trim());

            Material mE = (Material) cmbEstructura.getSelectedItem();
            Material mF = (Material) cmbFondo.getSelectedItem();
            b.materialEstructuraId = mE.getId();
            b.materialFondoId = mF.getId();

            // --- Generar piezas y calcular costo ---
            BoxPieceGenerator gen = new BoxPieceGenerator();
            List<Piece> piezas = gen.generar(b);

            CostCalculator cc = new CostCalculator();
            CostCalculator.CostSummary sum = cc.calcular(piezas, catalog);

            double subtotal = sum.totalCosto;         // por ahora solo tablero
            double iva = subtotal * 0.13;
            double total = subtotal + iva;

            // --- Actualizar tabla AK (interno) ---
            DefaultTableModel modeloAK = (DefaultTableModel) jtbl_tablaAK.getModel();
            // Limpia para que se vea el nuevo cálculo (si quiere acumular, quite esta línea)
            modeloAK.setRowCount(0);

            for (Piece pz : piezas) {
                double m2 = pz.areaM2() * pz.cantidad;
                Material mat = catalog.getById(pz.materialId);
                double costoSinIva = m2 * mat.getCostoPorM2();
                double costoConIva = costoSinIva * 1.13;

                modeloAK.addRow(new Object[]{
                    pz.cantidad,
                    pz.nombre + " (" + mat.getNombre() + ") " + pz.largoMm + "x" + pz.anchoMm + "mm",
                    String.format("%,.3f m²", m2),
                    String.format("₡%,.2f", costoSinIva),
                    String.format("₡%,.2f", costoConIva),
                    String.format("₡%,.2f", costoConIva) // esta línea es por pieza, si quiere, cambie por acumulado
                });
            }

            // --- Actualizar resumen cliente (su cuadrito) ---
            actualizarResumenCliente(subtotal, iva, total);

            lbl_resultado.setText("Total: ₡" + String.format("%,.2f", total));

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void actualizarResumenCliente(double subtotal, double iva, double total) {
        DefaultTableModel modelo = (DefaultTableModel) jtbl_presupuestoCliente.getModel();

        // IMPORTANTE:
        // su tabla del cliente tiene 1 columna, entonces solo podemos poner texto ahí.
        // Por ahora lo hacemos tipo: "Mobiliario: ₡xxx"
        // Luego si usted quiere 2 columnas (concepto/monto), lo ajustamos.
        modelo.setValueAt("Mobiliario: ₡" + String.format("%,.2f", subtotal), 2, 0);
        modelo.setValueAt("IVA: ₡" + String.format("%,.2f", iva), 7, 0);
        modelo.setValueAt("Total: ₡" + String.format("%,.2f", total), 8, 0);
        modelo.setValueAt("Total: ₡" + String.format("%,.2f", total), 18, 0);
    }
    
    private BoxModel buildBoxModelFromPanel() {
        String[] campos = {
            txt_anchoMm.getText().trim(),
            txt_altoMm.getText().trim(),
            txt_fondoMm.getText().trim(),
            txt_espesorMm.getText().trim(),
            txt_holguraMm.getText().trim()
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
        b.espesorMm = Integer.parseInt(txt_espesorMm.getText().trim());
        b.holguraMm = Integer.parseInt(txt_holguraMm.getText().trim());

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

        // Si su BoxModel tiene validar(), actívelo:
        // b.validar();

        return b;
    }

    private static class QuoteResult {
        final List<Piece> piezas;
        final double subtotal;
        final double iva;
        final double total;

        QuoteResult(List<Piece> piezas, double subtotal, double iva, double total) {
            this.piezas = piezas;
            this.subtotal = subtotal;
            this.iva = iva;
            this.total = total;
        }
    }

    private QuoteResult calcularQuote(BoxModel b) throws Exception {
        if (materialCatalog == null) {
            Files.createDirectories(Path.of("data"));
            materialCatalog = new MaterialCatalog(new File("data/materials.json"));
        }

        BoxPieceGenerator gen = new BoxPieceGenerator();
        List<Piece> piezas = gen.generar(b);

        CostCalculator cc = new CostCalculator();
        CostCalculator.CostSummary sum = cc.calcular(piezas, materialCatalog);

        double subtotal = sum.totalCosto;
        double iva = subtotal * IVA_PCT;
        double total = subtotal + iva;

        return new QuoteResult(piezas, subtotal, iva, total);
    }

    private void renderQuote(QuoteResult q, boolean limpiarTabla) {
        DefaultTableModel modeloAK = (DefaultTableModel) jtbl_tablaAK.getModel();
        if (limpiarTabla) {
            modeloAK.setRowCount(0);
        }

        for (Piece pz : q.piezas) {
            Material mat = materialCatalog.getById(pz.materialId);
            if (mat == null) {
                throw new IllegalStateException("Material no existe en catálogo: " + pz.materialId);
            }

            double m2 = pz.areaM2() * pz.cantidad;
            double costoSinIva = m2 * mat.getCostoPorM2();
            double costoConIva = costoSinIva * (1.0 + IVA_PCT);

            modeloAK.addRow(new Object[]{
                pz.cantidad,
                pz.nombre + " (" + mat.getNombre() + ") " + pz.largoMm + "x" + pz.anchoMm + "mm",
                String.format("%,.3f m²", m2),
                String.format("₡%,.2f", costoSinIva),
                String.format("₡%,.2f", costoConIva),
                String.format("₡%,.2f", costoConIva)
            });
        }

        // Resumen cliente según acumulado o cálculo actual
        if (modoAcumular) {
            actualizarResumenCliente(acumuladoSubtotal, acumuladoIva, acumuladoTotal);
            lbl_resultado.setText("Total: ₡" + String.format("%,.2f", acumuladoTotal));
        } else {
            actualizarResumenCliente(q.subtotal, q.iva, q.total);
            lbl_resultado.setText("Total: ₡" + String.format("%,.2f", q.total));
        }
    }

    private void recalcularDesdePanelYMostrar() {
        try {
            BoxModel b = buildBoxModelFromPanel();
            QuoteResult q = calcularQuote(b);
            renderQuote(q, true);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            lbl_resultado.setText("Total: ₡0,00");
        }
    }


    

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel(){
            private Image image;
            {
                try {
                    // Usar la ruta relativa dentro de la carpeta 'src'
                    image = ImageIO.read(getClass().getResource("/Imagenes/presupuestoPanel.jpg"));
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
        btn_agregarEnTabla = new javax.swing.JButton();
        cbx_modulos = new javax.swing.JComboBox<>();
        lbl_resultado = new javax.swing.JLabel();
        txt_anchoMm = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jtbl_tablaAK = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        jtbl_presupuestoCliente = new javax.swing.JTable();
        cbx_cantidad = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        btn_crearPresupuesto = new javax.swing.JButton();
        btn_editarPrecios = new javax.swing.JButton();
        txt_metros1 = new javax.swing.JTextField();
        txt_altoMm = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txt_fondoMm = new javax.swing.JTextField();
        txt_espesorMm = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txt_holguraMm = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        chbx_LatIzq = new javax.swing.JCheckBox();
        chbx_LatDer = new javax.swing.JCheckBox();
        chbx_piso = new javax.swing.JCheckBox();
        chbx_techo = new javax.swing.JCheckBox();
        chbx_fondo = new javax.swing.JCheckBox();
        txt_estanteMm = new javax.swing.JTextField();
        chbx_estante = new javax.swing.JCheckBox();
        cbx_materialExterior = new javax.swing.JComboBox();
        cbx_materialInterior = new javax.swing.JComboBox();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jTabbedPane2 = new javax.swing.JTabbedPane();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setTitle("Presupuesto");

        jTabbedPane1.setPreferredSize(new java.awt.Dimension(1172, 660));

        btn_agregarEnTabla.setText("Agregar");
        btn_agregarEnTabla.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_agregarEnTabla.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_agregarEnTablaActionPerformed(evt);
            }
        });

        cbx_modulos.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cbx_modulos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbx_modulosActionPerformed(evt);
            }
        });

        lbl_resultado.setText("Total: ₡ 0,00");
        lbl_resultado.setToolTipText("");
        lbl_resultado.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        txt_anchoMm.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));
        txt_anchoMm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_anchoMmActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Digite los metros:");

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

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Material exterior:");

        btn_crearPresupuesto.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/crear excel.png")));
        btn_crearPresupuesto.setBorder(null);
        btn_crearPresupuesto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_crearPresupuestoActionPerformed(evt);
            }
        });

        btn_editarPrecios.setText("Editar Precios");
        btn_editarPrecios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_editarPreciosActionPerformed(evt);
            }
        });

        txt_metros1.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));
        txt_metros1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_metros1ActionPerformed(evt);
            }
        });

        txt_altoMm.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));
        txt_altoMm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_altoMmActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("Alto:");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("Fondo:");

        txt_fondoMm.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));
        txt_fondoMm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_fondoMmActionPerformed(evt);
            }
        });

        txt_espesorMm.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));
        txt_espesorMm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_espesorMmActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("Espersor");

        txt_holguraMm.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));
        txt_holguraMm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_holguraMmActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setText("Holgura");

        chbx_LatIzq.setText("Lateral Izquierdo");

        chbx_LatDer.setText("Lateral Derecho");

        chbx_piso.setText("Piso");

        chbx_techo.setText("Techo");

        chbx_fondo.setText("Fondo");

        txt_estanteMm.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));
        txt_estanteMm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_estanteMmActionPerformed(evt);
            }
        });

        chbx_estante.setText("Estante");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setText("Ancho:");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setText("Material interno:");
        jLabel8.setToolTipText("");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txt_holguraMm, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txt_espesorMm, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(txt_anchoMm, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(txt_altoMm, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addGap(55, 55, 55)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(chbx_piso)
                                                .addGap(18, 18, 18)
                                                .addComponent(chbx_techo)
                                                .addGap(18, 18, 18)
                                                .addComponent(chbx_fondo))
                                            .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(chbx_LatIzq)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(chbx_LatDer))))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txt_fondoMm, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(109, 109, 109)
                                        .addComponent(chbx_estante)
                                        .addGap(18, 18, 18)
                                        .addComponent(txt_estanteMm, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(75, 75, 75)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel2)
                                        .addGap(18, 18, 18)
                                        .addComponent(cbx_materialExterior, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel8)
                                        .addGap(18, 18, 18)
                                        .addComponent(cbx_materialInterior, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(93, 93, 93)
                                .addComponent(cbx_modulos, javax.swing.GroupLayout.PREFERRED_SIZE, 341, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(68, 68, 68)
                                .addComponent(lbl_resultado, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbx_cantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 71, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(btn_editarPrecios)
                                .addGap(40, 40, 40)
                                .addComponent(jLabel1))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(btn_agregarEnTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(44, 44, 44)
                                .addComponent(txt_metros1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addGap(79, 79, 79)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_crearPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(55, 55, 55))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(63, 63, 63)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(txt_estanteMm, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(chbx_estante)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel2)
                                    .addComponent(txt_anchoMm, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(chbx_LatIzq)
                                    .addComponent(chbx_LatDer)
                                    .addComponent(cbx_materialExterior, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel7))
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                            .addComponent(jLabel3)
                                            .addComponent(txt_altoMm, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(chbx_piso)
                                            .addComponent(chbx_techo)
                                            .addComponent(chbx_fondo))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                            .addComponent(jLabel4)
                                            .addComponent(txt_fondoMm, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(16, 16, 16)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                            .addComponent(cbx_materialInterior, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel8))))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel5)
                                    .addComponent(txt_espesorMm, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(txt_holguraMm, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 389, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btn_editarPrecios)
                            .addComponent(cbx_modulos, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbl_resultado)
                            .addComponent(cbx_cantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel1)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 402, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btn_crearPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btn_agregarEnTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txt_metros1, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Cocina", jPanel1);
        jTabbedPane1.addTab("Closet", jTabbedPane2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1376, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 700, Short.MAX_VALUE)
        );

        jTabbedPane1.getAccessibleContext().setAccessibleName("Cocina");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_agregarEnTablaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_agregarEnTablaActionPerformed
        try {
        BoxModel b = buildBoxModelFromPanel();
        QuoteResult q = calcularQuote(b);

        modoAcumular = true;

        acumuladoSubtotal += q.subtotal;
        acumuladoIva      += q.iva;
        acumuladoTotal    += q.total;

        renderQuote(q, false); // NO limpia

        actualizarResumenCliente(acumuladoSubtotal, acumuladoIva, acumuladoTotal);
        lbl_resultado.setText("Total: ₡" + String.format("%,.2f", acumuladoTotal));

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_agregarEnTablaActionPerformed

    private void cbx_modulosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbx_modulosActionPerformed
        //actualizarResultado();
        //actualizarTablaCliente();
    }//GEN-LAST:event_cbx_modulosActionPerformed

    private void txt_anchoMmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_anchoMmActionPerformed

    }//GEN-LAST:event_txt_anchoMmActionPerformed

    private void btn_crearPresupuestoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_crearPresupuestoActionPerformed
        modoAcumular = false;
        recalcularDesdePanelYMostrar();
    }//GEN-LAST:event_btn_crearPresupuestoActionPerformed

    private void btn_editarPreciosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_editarPreciosActionPerformed
        try {
            ifrm_EditorPreciosMateriales win = new ifrm_EditorPreciosMateriales();
            win.setOnSaved(() -> {
                try {
                    materialCatalog = new MaterialCatalog(new File("data/materials.json"));
                    recargarCombosMateriales();

                    // Recalcular lo que esté en pantalla
                    recalcularDesdePanelYMostrar();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error refrescando:\n" + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            javax.swing.JDesktopPane dp
                    = (javax.swing.JDesktopPane) SwingUtilities.getAncestorOfClass(javax.swing.JDesktopPane.class, this);

            if (dp == null) {
                JOptionPane.showMessageDialog(this, "No se encontró el DesktopPane.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            dp.add(win);
            win.setVisible(true);
            win.toFront();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error abriendo editor:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_editarPreciosActionPerformed

    private void txt_metros1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_metros1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_metros1ActionPerformed

    private void txt_altoMmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_altoMmActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_altoMmActionPerformed

    private void txt_fondoMmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_fondoMmActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_fondoMmActionPerformed

    private void txt_espesorMmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_espesorMmActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_espesorMmActionPerformed

    private void txt_holguraMmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_holguraMmActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_holguraMmActionPerformed

    private void txt_estanteMmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_estanteMmActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_estanteMmActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_agregarEnTabla;
    private javax.swing.JButton btn_crearPresupuesto;
    private javax.swing.JButton btn_editarPrecios;
    private javax.swing.JComboBox<String> cbx_cantidad;
    private javax.swing.JComboBox cbx_materialExterior;
    private javax.swing.JComboBox cbx_materialInterior;
    private javax.swing.JComboBox<Presupuestos> cbx_modulos;
    private javax.swing.JCheckBox chbx_LatDer;
    private javax.swing.JCheckBox chbx_LatIzq;
    private javax.swing.JCheckBox chbx_estante;
    private javax.swing.JCheckBox chbx_fondo;
    private javax.swing.JCheckBox chbx_piso;
    private javax.swing.JCheckBox chbx_techo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTabbedPane jTabbedPane2;
    private javax.swing.JTable jtbl_presupuestoCliente;
    private javax.swing.JTable jtbl_tablaAK;
    private javax.swing.JLabel lbl_resultado;
    private javax.swing.JTextField txt_altoMm;
    private javax.swing.JTextField txt_anchoMm;
    private javax.swing.JTextField txt_espesorMm;
    private javax.swing.JTextField txt_estanteMm;
    private javax.swing.JTextField txt_fondoMm;
    private javax.swing.JTextField txt_holguraMm;
    private javax.swing.JTextField txt_metros1;
    // End of variables declaration//GEN-END:variables
}
