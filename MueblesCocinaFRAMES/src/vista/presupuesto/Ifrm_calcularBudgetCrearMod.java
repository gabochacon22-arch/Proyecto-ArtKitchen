package vista.presupuesto;

import vista.presupuesto.Ifrm_EditorPreciosMateriales;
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

public class Ifrm_calcularBudgetCrearMod extends javax.swing.JInternalFrame {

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

    public Ifrm_calcularBudgetCrearMod() {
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
        
        try {
            Files.createDirectories(Path.of("data"));
            moduleCatalog = new ModuleCatalog(new File("data/modules.json"));
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "No se pudo cargar modules.json:\n" + ex.getMessage(),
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
        /*List<Presupuestos> lista = CargarExcel.obtenerModulosDesdeExcel(ruta);

        for (Presupuestos m : lista) {
            cbx_modulos.addItem(m);
        }*/

        for (int i = 1; i < 99; i++) {
            cbx_cantidad.addItem(String.valueOf(i));
        }
        //txt_anchoMm.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
        
        //crearTablaCotizacion();

        modeloCliente = PersonalizacionTablas.formatoCotizacion(jtbl_presupuestoCliente);   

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

        // Si su BoxModel tiene validar(), actívelo:
        // b.validar();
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
        chbx_puertas = new javax.swing.JCheckBox();
        txt_puertas = new javax.swing.JTextField();
        txt_gavetas = new javax.swing.JTextField();
        chbx_gavetas = new javax.swing.JCheckBox();
        jLabel5 = new javax.swing.JLabel();
        jTabbedPane2 = new javax.swing.JTabbedPane();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setTitle("Crear modulos para presupuestos");

        jTabbedPane1.setPreferredSize(new java.awt.Dimension(1172, 660));

        btn_agregarEnTabla.setText("Agregar");
        btn_agregarEnTabla.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_agregarEnTabla.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_agregarEnTablaActionPerformed(evt);
            }
        });

        lbl_resultado.setText("₡ 0,00");
        lbl_resultado.setToolTipText("");
        lbl_resultado.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        txt_anchoMm.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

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

        btn_crearPresupuesto.setText("Añadir a la base de datos");
        btn_crearPresupuesto.setBorder(null);
        btn_crearPresupuesto.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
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

        txt_altoMm.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("Alto:");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("Fondo:");

        txt_fondoMm.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        chbx_LatIzq.setText("Lateral Izquierdo");

        chbx_LatDer.setText("Lateral Derecho");

        chbx_piso.setText("Piso");

        chbx_techo.setText("Techo");

        chbx_fondo.setText("Fondo");

        txt_estanteMm.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        chbx_estante.setText("Estante");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setText("Ancho:");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setText("Material interno:");
        jLabel8.setToolTipText("");

        chbx_puertas.setText("Puertas");

        txt_puertas.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        txt_gavetas.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        chbx_gavetas.setText("Gavetas");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setText("Costo total de los materiales:");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txt_anchoMm, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txt_altoMm, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txt_fondoMm, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(55, 55, 55)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(chbx_estante)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txt_estanteMm, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(chbx_piso)
                                        .addGap(18, 18, 18)
                                        .addComponent(chbx_techo)
                                        .addGap(18, 18, 18)
                                        .addComponent(chbx_fondo))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(chbx_LatIzq)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(chbx_LatDer))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(chbx_puertas)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txt_puertas, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(chbx_gavetas)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txt_gavetas, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(77, 77, 77)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel2)
                                                .addGap(18, 18, 18)
                                                .addComponent(cbx_materialExterior, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel8)
                                                .addGap(18, 18, 18)
                                                .addComponent(cbx_materialInterior, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addGap(0, 81, Short.MAX_VALUE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(btn_editarPrecios)))
                                .addGap(8, 8, 8))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lbl_resultado, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel1))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(cbx_cantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(txt_metros1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(71, 71, 71))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btn_agregarEnTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_crearPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(55, 55, 55))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btn_editarPrecios)
                                .addGap(444, 444, 444)
                                .addComponent(jLabel1))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 402, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btn_crearPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txt_metros1, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(txt_anchoMm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(chbx_LatIzq)
                            .addComponent(chbx_LatDer)
                            .addComponent(cbx_materialExterior, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel3)
                                    .addComponent(txt_altoMm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(chbx_piso)
                                    .addComponent(chbx_techo)
                                    .addComponent(chbx_fondo))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(txt_fondoMm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(chbx_estante)
                                        .addComponent(txt_estanteMm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(cbx_materialInterior, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel8))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(chbx_puertas)
                            .addComponent(txt_puertas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(chbx_gavetas)
                            .addComponent(txt_gavetas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(25, 25, 25)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 389, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_agregarEnTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(lbl_resultado))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbx_cantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(21, Short.MAX_VALUE))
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
            .addComponent(jTabbedPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 705, Short.MAX_VALUE)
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
            actualizarResumenCliente(costoEmpresa);
            costoMateriales = costoEmpresa;

            // Label: debe mostrar costo empresa (fila 44)
            lbl_resultado.setText("Total: " + money(costoEmpresa));


        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_agregarEnTablaActionPerformed

    private void btn_crearPresupuestoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_crearPresupuestoActionPerformed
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

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_crearPresupuestoActionPerformed

    private void btn_editarPreciosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_editarPreciosActionPerformed
        try {
            Ifrm_EditorPreciosMateriales win = new Ifrm_EditorPreciosMateriales();
            win.setOnSaved(() -> {
                try {
                    materialCatalog = new MaterialCatalog(new File("data/materials.json"));
                    recargarCombosMateriales();

                    ventanaEditorPrecios();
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


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_agregarEnTabla;
    private javax.swing.JButton btn_crearPresupuesto;
    private javax.swing.JButton btn_editarPrecios;
    private javax.swing.JComboBox<String> cbx_cantidad;
    private javax.swing.JComboBox cbx_materialExterior;
    private javax.swing.JComboBox cbx_materialInterior;
    private javax.swing.JCheckBox chbx_LatDer;
    private javax.swing.JCheckBox chbx_LatIzq;
    private javax.swing.JCheckBox chbx_estante;
    private javax.swing.JCheckBox chbx_fondo;
    private javax.swing.JCheckBox chbx_gavetas;
    private javax.swing.JCheckBox chbx_piso;
    private javax.swing.JCheckBox chbx_puertas;
    private javax.swing.JCheckBox chbx_techo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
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
    private javax.swing.JTextField txt_estanteMm;
    private javax.swing.JTextField txt_fondoMm;
    private javax.swing.JTextField txt_gavetas;
    private javax.swing.JTextField txt_metros1;
    private javax.swing.JTextField txt_puertas;
    // End of variables declaration//GEN-END:variables
}
