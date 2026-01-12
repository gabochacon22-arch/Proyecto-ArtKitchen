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

    
    public ifrm_presupuestos() {
        initComponents();
        try {
    Files.createDirectories(Path.of("data"));
    materialCatalog = new MaterialCatalog(new File("data/materials.json"));
} catch (Exception ex) {
    ex.printStackTrace();
    JOptionPane.showMessageDialog(this, "No se pudo cargar materials.json:\n" + ex.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
}
        
        SwingUtilities.invokeLater(() -> getRootPane().requestFocusInWindow());

        txt_metros.setOpaque(false);
        txt_metros.setBackground(new Color(0, 0, 0, 0));
        btn_crearPresupuesto.setContentAreaFilled(false); // No fondo


        jtbl_tablaAK.setOpaque(false);
        jtbl_tablaAK.setBackground(new Color(0, 0, 0, 0));

        String ids [] = {"Cant", "Descripcion", "Metros", "Costo", "Costo IVA", "Costo Total"};
        ak.setColumnIdentifiers(ids);
        jtbl_tablaAK.setModel(ak);
        
        jtbl_tablaAK.getColumnModel().getColumn(0).setPreferredWidth(50); // "Cantidad"
        jtbl_tablaAK.getColumnModel().getColumn(1).setPreferredWidth(250); // "Descripcion"
        jtbl_tablaAK.getColumnModel().getColumn(2).setPreferredWidth(50); // "Metros"
        jtbl_tablaAK.getColumnModel().getColumn(3).setPreferredWidth(150); // "Costo"
        jtbl_tablaAK.getColumnModel().getColumn(4).setPreferredWidth(150); // "Costo IVA"
        jtbl_tablaAK.getColumnModel().getColumn(5).setPreferredWidth(150); // "Costo Total"

        //String ruta = "C:\\Users\\Admin\\Documents\\NetBeansProjects\\Proyecto-ArtKitchen\\Formato Cotización Jul2024.xlsx";
        String ruta = "C:\\Users\\MSI\\Documents\\NetBeansProjects\\ProyectoArtKitchen\\MueblesCocinaFRAMES\\Formato Cotización Jul2024.xlsx";
        List<Presupuestos> lista = CargarExcel.obtenerModulosDesdeExcel(ruta);

        for (Presupuestos m : lista) {
            cbx_modulos.addItem(m);
        }
        
        for(int i = 1; i<99; i++){
            cbx_cantidad.addItem(String.valueOf(i));
        }
        txt_metros.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                actualizarResultado();
            }
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                actualizarResultado();
            }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                actualizarResultado();
            }
        });

        cbx_modulos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                actualizarResultado();
            }
        });
        cbx_cantidad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                actualizarResultado();
            }
        });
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
    
    private void actualizarResultado() {
        try {
            Presupuestos seleccionado = (Presupuestos) cbx_modulos.getSelectedItem();
            int cantidad = Integer.parseInt(cbx_cantidad.getSelectedItem().toString());
            double metros = Double.parseDouble(txt_metros.getText());
            double total = (cantidad * (metros * seleccionado.getPrecioMetro())) *1.13;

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


    private void seleccionarMaterialPorId(JComboBox<Material> combo, String id) {
    for (int i = 0; i < combo.getItemCount(); i++) {
        Material m = combo.getItemAt(i);
        if (m.getId().equals(id)) {
            combo.setSelectedIndex(i);
            return;
        }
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

    
    /*2026
    private void generarCotizacionRapidaDialogo() {
    try {
        QuoteInput in = pedirDatosCotizacion();
        if (in == null) return; // usuario canceló

        PriceCatalog cat = new PriceCatalog();
        QuoteCalculator calc = new QuoteCalculator();
        QuoteResult res = calc.calculate(in, cat);

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Guardar cotización");
        fc.setSelectedFile(new File("Cotizacion_Cocina.xlsx"));

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File out = fc.getSelectedFile();
        if (!out.getName().toLowerCase().endsWith(".xlsx")) {
            out = new File(out.getAbsolutePath() + ".xlsx");
        }

        new ExcelQuoteExporter().export(out, in, res);

        JOptionPane.showMessageDialog(
                this,
                "Cotización generada correctamente:\n" + out.getAbsolutePath(),
                "Éxito",
                JOptionPane.INFORMATION_MESSAGE
        );

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(
                this,
                "Error generando cotización:\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

    
    private QuoteInput pedirDatosCotizacion() {
    JTextField mlBajos = new JTextField("4.8");
    JTextField mlAereos = new JTextField("4.8");
    JTextField mlTorres = new JTextField("1.2");
    JTextField mlIsla = new JTextField("2.4");

    JComboBox<QuoteInput.Material> material =
            new JComboBox<>(QuoteInput.Material.values());

    JComboBox<QuoteInput.EncimeraTipo> encimera =
            new JComboBox<>(QuoteInput.EncimeraTipo.values());

    JTextField mlEncimera = new JTextField("6.0");
    JTextField mlSalpicadero = new JTextField("3.0");
    JTextField mlIslaEnc = new JTextField("2.4");
    JTextField mlCascada = new JTextField("0.6");
    JTextField mlContratapa = new JTextField("2.0");
    JTextField huecos = new JTextField("2");

    JTextField descuento = new JTextField("5");
    JTextField instalacion = new JTextField("10");
    JTextField otros = new JTextField("0");

    JPanel panel = new JPanel(new java.awt.GridLayout(0, 2, 6, 6));

    panel.add(new JLabel("ML Bajos:")); panel.add(mlBajos);
    panel.add(new JLabel("ML Aéreos:")); panel.add(mlAereos);
    panel.add(new JLabel("ML Torres:")); panel.add(mlTorres);
    panel.add(new JLabel("ML Isla (mobiliario):")); panel.add(mlIsla);

    panel.add(new JLabel("Material:")); panel.add(material);

    panel.add(new JLabel("Tipo Encimera:")); panel.add(encimera);
    panel.add(new JLabel("ML Encimera:")); panel.add(mlEncimera);
    panel.add(new JLabel("ML Salpicadero:")); panel.add(mlSalpicadero);
    panel.add(new JLabel("ML Isla (encimera):")); panel.add(mlIslaEnc);
    panel.add(new JLabel("ML Cascada:")); panel.add(mlCascada);
    panel.add(new JLabel("ML Contratapa:")); panel.add(mlContratapa);
    panel.add(new JLabel("Huecos brillados (un):")); panel.add(huecos);

    panel.add(new JLabel("Descuento mobiliario (%):")); panel.add(descuento);
    panel.add(new JLabel("Instalación (%):")); panel.add(instalacion);
    panel.add(new JLabel("Otros (₡ sin IVA):")); panel.add(otros);

    int r = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Cotización rápida de cocina",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
    );

    if (r != JOptionPane.OK_OPTION) return null;

    QuoteInput in = new QuoteInput();

    in.mlBajos = Double.parseDouble(mlBajos.getText());
    in.mlAereos = Double.parseDouble(mlAereos.getText());
    in.mlTorres = Double.parseDouble(mlTorres.getText());
    in.mlIsla = Double.parseDouble(mlIsla.getText());

    in.material = (QuoteInput.Material) material.getSelectedItem();

    in.encimeraTipo = (QuoteInput.EncimeraTipo) encimera.getSelectedItem();
    in.mlEncimera = Double.parseDouble(mlEncimera.getText());
    in.mlSalpicadero = Double.parseDouble(mlSalpicadero.getText());
    in.mlIslaEncimera = Double.parseDouble(mlIslaEnc.getText());
    in.mlCascada = Double.parseDouble(mlCascada.getText());
    in.mlContratapa = Double.parseDouble(mlContratapa.getText());
    in.huecosBrillados = Integer.parseInt(huecos.getText());

    in.descuentoPct = Double.parseDouble(descuento.getText());
    in.instalacionPct = Double.parseDouble(instalacion.getText());
    in.otrosMontoSinIva = Double.parseDouble(otros.getText());

    return in;
}

    
    /*
    private void actualizarTablaCliente() {
        try {
            Presupuestos seleccionado = (Presupuestos) cbx_modulos.getSelectedItem();
            int cantidad = Integer.parseInt(cbx_cantidad.getSelectedItem().toString());
            double metros = Double.parseDouble(txt_metros.getText());

            double precioUnitario = metros * seleccionado.getPrecioMetro();
            double subtotal = cantidad * precioUnitario;
            double iva = subtotal * 0.13;
            double total = subtotal + iva;

            DefaultTableModel modelo = (DefaultTableModel) jtbl_presupuestoCliente.getModel();

            modelo.setValueAt("₡" + String.format("%,.2f", subtotal), 1, 1); // MOBILIARIO
            modelo.setValueAt("₡" + String.format("%,.2f", subtotal), 5, 1); // SUBTOTAL
            modelo.setValueAt("₡" + String.format("%,.2f", iva), 6, 1);      // IVA
            modelo.setValueAt("₡" + String.format("%,.2f", total), 7, 1);    // TOTAL
            modelo.setValueAt("₡" + String.format("%,.2f", total), 17, 1);   // TOTAL GENERAL

        } catch (Exception e) {
            // Si hay un error, reiniciar a cero
            DefaultTableModel modelo = (DefaultTableModel) jtbl_presupuestoCliente.getModel();
            modelo.setValueAt("₡0,00", 1, 1);
            modelo.setValueAt("₡0,00", 5, 1);
            modelo.setValueAt("₡0,00", 6, 1);
            modelo.setValueAt("₡0,00", 7, 1);
            modelo.setValueAt("₡0,00", 17, 1);
        }
    }
    
    private void crearTablaCotizacion() {
        Object[][] datos = {
            {"A. Costo del Mobiliario", "", ""},
            {"Mobiliario", "₡0,00", ""},
            {"Descuento", "₡0,00", ""},
            {"Transporte e instalación", "₡0,00", ""},
            {"Otros", "₡0,00", ""},
            {"Subtotal", "₡0,00", ""},
            {"IVA", "₡0,00", ""},
            {"Total", "₡0,00", ""},
            {"B. Costo del Sobre o Encimera IVI", "", ""},
            {"Sobre o Encimera (mL)", "₡0,00", ""},
            {".Salpicadero alto (mL)", "₡0,00", ""},
            {"Sobre de Isla (mL)", "₡0,00", ""},
            {".Cascada (mL)", "₡0,00", ""},
            {".Contratapa (mL)", "₡0,00", ""},
            {"Hueco Brillado", "₡0,00", ""},
            {"Transporte", "₡0,00", ""},
            {"Total", "₡0,00", ""},
            {"TOTAL GENERAL", "₡0,00", ""}
        };

        String[] columnas = {"Descripción", "Monto", ""};
        cliente = new DefaultTableModel(datos, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tablaCotizacion = new JTable(cliente);
        tablaCotizacion.setRowHeight(25);

        tablaCotizacion.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(LEFT);
                setFont(new Font("Segoe UI", Font.PLAIN, 12));
                setBackground(Color.WHITE);
                setForeground(Color.BLACK);
                String text = table.getValueAt(row, 0).toString();
                if (text.startsWith("A.") || text.startsWith("B.")) {
                    setFont(new Font("Segoe UI", Font.BOLD, 13));
                    setBackground(new Color(200, 200, 200));
                } else if (text.equals("Total") || text.equals("TOTAL GENERAL")) {
                    setFont(new Font("Segoe UI", Font.BOLD, 13));
                    setBackground(new Color(255, 221, 153));
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(tablaCotizacion);
        scroll.setBounds(30, 400, 700, 300); // Ajusta la posición según tu diseño
        this.add(scroll);
    }*/

private void calcularCajonDesdePanel() {
    try {
        if (materialCatalog == null) {
            materialCatalog = new MaterialCatalog(new File("data/materials.json"));
        }

        BoxModel b = new BoxModel();
        b.anchoMm = Integer.parseInt(txt_anchoMm.getText().trim());
        b.altoMm  = Integer.parseInt(txt_altoMm.getText().trim());
        b.fondoMm = Integer.parseInt(txt_fondoMm.getText().trim());
        b.espesorMm = Integer.parseInt(txt_espesorMm.getText().trim());
        b.holguraMm = Integer.parseInt(txt_holguraMm.getText().trim());

        b.lateralIzq = chkLI.isSelected();
        b.lateralDer = chkLD.isSelected();
        b.piso = chkPiso.isSelected();
        b.techo = chkTecho.isSelected();
        b.fondo = chkFondo.isSelected();

        b.estantesActivos = chkEst.isSelected();
        b.numEstantes = Integer.parseInt(txt_estantes.getText().trim());

        Material mE = (Material) cmbEstructura.getSelectedItem();
        Material mF = (Material) cmbFondo.getSelectedItem();
        b.materialEstructuraId = mE.getId();
        b.materialFondoId = mF.getId();

        // Generar piezas
        BoxPieceGenerator gen = new BoxPieceGenerator();
        List<Piece> piezas = gen.generar(b);

        // Calcular costo
        CostCalculator cc = new CostCalculator();
        CostCalculator.CostSummary sum = cc.calcular(piezas, materialCatalog);

        double subtotal = sum.totalCosto;
        double iva = subtotal * 0.13;
        double total = subtotal + iva;

        // Tabla interna (AK)
        DefaultTableModel modeloAK = (DefaultTableModel) jtbl_tablaAK.getModel();
        modeloAK.setRowCount(0);

        for (Piece pz : piezas) {
            double m2 = pz.areaM2() * pz.cantidad;
            Material mat = materialCatalog.getById(pz.materialId);
            double costoSinIva = m2 * mat.getCostoPorM2();
            double costoConIva = costoSinIva * 1.13;

            modeloAK.addRow(new Object[]{
                    pz.cantidad,
                    pz.nombre + " (" + mat.getNombre() + ")",
                    String.format("%,.3f m²", m2),
                    String.format("₡%,.2f", costoSinIva),
                    String.format("₡%,.2f", costoConIva),
                    String.format("₡%,.2f", costoConIva)
            });
        }

        // Resumen cliente (su tabla actual es 1 columna, entonces metemos el monto en el texto)
        DefaultTableModel modeloCliente = (DefaultTableModel) jtbl_presupuestoCliente.getModel();
        modeloCliente.setValueAt("Mobiliario: ₡" + String.format("%,.2f", subtotal), 2, 0);
        modeloCliente.setValueAt("IVA: ₡" + String.format("%,.2f", iva), 7, 0);
        modeloCliente.setValueAt("Total: ₡" + String.format("%,.2f", total), 8, 0);
        modeloCliente.setValueAt("Total: ₡" + String.format("%,.2f", total), 18, 0);

        lbl_resultado.setText("Total: ₡" + String.format("%,.2f", total));

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error calculando cajón:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}


private void recargarCombosMateriales() {
    try {
        if (materialCatalog == null) return;
        DefaultComboBoxModel<Material> m = new DefaultComboBoxModel<>(
                materialCatalog.list().toArray(new Material[0])
        );
        //cmbEstructura.setModel(m);

        DefaultComboBoxModel<Material> f = new DefaultComboBoxModel<>(
                materialCatalog.list().toArray(new Material[0])
        );
        //cmbFondo.setModel(f);

    } catch (Exception ex) {
        ex.printStackTrace();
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
        txt_metros = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jtbl_tablaAK = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        jtbl_presupuestoCliente = new javax.swing.JTable();
        cbx_cantidad = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        btn_crearPresupuesto = new javax.swing.JButton();
        btn_editarPRecios = new javax.swing.JButton();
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

        txt_metros.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, null));
        txt_metros.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_metrosActionPerformed(evt);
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
        jLabel2.setText("Cantidad:");

        btn_crearPresupuesto.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/crear excel.png")));
        btn_crearPresupuesto.setBorder(null);
        btn_crearPresupuesto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_crearPresupuestoActionPerformed(evt);
            }
        });

        btn_editarPRecios.setText("Editar Precios");
        btn_editarPRecios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_editarPReciosActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 702, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(41, 41, 41)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(cbx_cantidad, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(18, 18, 18)
                                .addComponent(cbx_modulos, javax.swing.GroupLayout.PREFERRED_SIZE, 341, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel1)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txt_metros, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(btn_agregarEnTabla, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lbl_resultado, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 159, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btn_editarPRecios)
                        .addGap(226, 226, 226)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_crearPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(57, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cbx_modulos, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel1)
                                    .addComponent(txt_metros, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lbl_resultado))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(cbx_cantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_agregarEnTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(47, 47, 47)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btn_editarPRecios))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 402, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btn_crearPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)))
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
            .addComponent(jTabbedPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 686, Short.MAX_VALUE)
        );

        jTabbedPane1.getAccessibleContext().setAccessibleName("Cocina");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_agregarEnTablaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_agregarEnTablaActionPerformed
        try {
        Presupuestos seleccionado = (Presupuestos) cbx_modulos.getSelectedItem();
        int cantidad = Integer.parseInt(cbx_cantidad.getSelectedItem().toString());
        String descripcion = cbx_modulos.getSelectedItem().toString();
        double metros = Double.parseDouble(txt_metros.getText());
        double precioMetro = seleccionado.getPrecioMetro();
        double costoIVA = precioMetro * 1.13;
        double total = cantidad * costoIVA;

        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) jtbl_tablaAK.getModel();

        modelo.addRow(new Object[] {
            cantidad,
            descripcion,
            metros + "m",
            String.format("₡%,.2f", precioMetro),
            String.format("₡%,.2f", costoIVA),
            String.format("₡%,.2f", total)
        });

        lbl_resultado.setText("Total: ₡" + String.format("%,.2f", total));
        } catch (Exception e) {
            lbl_resultado.setText("Error al agregar");
        }
    }//GEN-LAST:event_btn_agregarEnTablaActionPerformed

    private void cbx_modulosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbx_modulosActionPerformed
        //actualizarResultado();
        //actualizarTablaCliente();
    }//GEN-LAST:event_cbx_modulosActionPerformed

    private void txt_metrosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_metrosActionPerformed
        
    }//GEN-LAST:event_txt_metrosActionPerformed

    private void btn_crearPresupuestoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_crearPresupuestoActionPerformed
               calcularCajonDesdePanel();



        /*try {
        Presupuestos seleccionado = (Presupuestos) cbx_modulos.getSelectedItem();
        int mobilario = Integer.parseInt(cbx_cantidad.getSelectedItem().toString());
        int descuento = mobilario*0,2;
        double transporte = 0.0;
        double otros = 0.0;
        double subTotal = mobilario+descuento+transporte+otros;
        double iva = subTotal * 0.13;

        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) jtbl_tablaAK.getModel();

        modelo.addRow(new Object[] {
            mobilario,
            descuento,
            transporte + "m",
            String.format("₡%,.2f", otros),
            String.format("₡%,.2f", subTotal),
            String.format("₡%,.2f", iva)
        });

        lbl_resultado.setText("Total: ₡" + String.format("%,.2f", total));
        } catch (Exception e) {
            lbl_resultado.setText("Error al agregar");
        }*/
    }//GEN-LAST:event_btn_crearPresupuestoActionPerformed

    private void btn_editarPReciosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_editarPReciosActionPerformed
         if (materialCatalog == null) return;

    Window w = SwingUtilities.getWindowAncestor(this);
    EditorDeMateriales dlg = new EditorDeMateriales(w, materialCatalog);
    dlg.setVisible(true);

    // IMPORTANTÍSIMO: luego de editar, recargar combos de materiales del panel paramétrico
    recargarCombosMateriales();
    }//GEN-LAST:event_btn_editarPReciosActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_agregarEnTabla;
    private javax.swing.JButton btn_crearPresupuesto;
    private javax.swing.JButton btn_editarPRecios;
    private javax.swing.JComboBox<String> cbx_cantidad;
    private javax.swing.JComboBox<Presupuestos> cbx_modulos;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTabbedPane jTabbedPane2;
    private javax.swing.JTable jtbl_presupuestoCliente;
    private javax.swing.JTable jtbl_tablaAK;
    private javax.swing.JLabel lbl_resultado;
    private javax.swing.JTextField txt_metros;
    // End of variables declaration//GEN-END:variables
}
