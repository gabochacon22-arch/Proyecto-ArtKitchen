package vista.presupuestos;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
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


public class Ifrm_ModulosCreados extends javax.swing.JInternalFrame {

    private static final double IVA = 0.13;
    private static final double GANANCIA_AK = 2.2;
    private static final double DESCUENTO_PCT = 0.20;
    private double totalEmpresaConIvaAcumulado = 0.0;


    private MaterialCatalog materialCatalog;
    private ModuleCatalog moduleCatalog;
    private DefaultTableModel modeloCliente;

    private DefaultTableModel model;

    public Ifrm_ModulosCreados() {
        initComponents();
        initData();
        initTable();
        recargarCombo();
        hookButtons();
        modelo.presupuestos.GasolinaStore.load();
        modeloCliente = PersonalizacionTablas.formatoCotizacion(jtbl_presupuestoCliente);
        
        txt_transpXkmRecorrido.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
        private void run() { 
            recalcularTodo(); 
        }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { run(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { run(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { run(); }
        });
    }

    private String money(double v) {
        return "₡" + String.format("%,.2f", v);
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
        double km = 0.0;
        try {
            km = parseKm(txt_transpXkmRecorrido.getText());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double precioGasConIva = modelo.presupuestos.GasolinaStore.getPrecioConIva();
        double transporte = km * precioGasConIva;

        totalEmpresaConIvaAcumulado = sumarColumnaComoDouble(4); // Total (empresa con IVA)
        actualizarResumenCliente(totalEmpresaConIvaAcumulado, transporte);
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
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        jTable1.setModel(model);
    }

    private void recargarCombo() {
        if (moduleCatalog == null) return;
        List<SavedModules> mods = moduleCatalog.list();
        jComboBox1.setModel(new DefaultComboBoxModel<>(mods.toArray(new SavedModules[0])));
    }

    private void hookButtons() {
        btn_agregar.addActionListener(e -> onAgregar());
        btn_eliminar.addActionListener(e -> onEliminar());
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
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btn_agregar = new javax.swing.JButton();
        btn_eliminar = new javax.swing.JButton();
        jComboBox1 = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        jtbl_presupuestoCliente = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        txt_transpXkmRecorrido = new javax.swing.JTextField();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setTitle("Modulos creados");

        jLabel1.setText("Nombre del módulo:");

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
        btn_agregar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_agregar.setForeground(new java.awt.Color(255, 255, 255));
        btn_agregar.setText("Agregar");
        btn_agregar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_agregar.addActionListener(this::btn_agregarActionPerformed);

        btn_eliminar.setBackground(javax.swing.UIManager.getDefaults().getColor("ToggleButton.tab.underlineColor"));
        btn_eliminar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_eliminar.setForeground(new java.awt.Color(255, 255, 255));
        btn_eliminar.setText("Eliminar");
        btn_eliminar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        jComboBox1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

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

        jLabel2.setText("Transporte x km recorrido:");

        txt_transpXkmRecorrido.addActionListener(this::txt_transpXkmRecorridoActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 633, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btn_agregar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jComboBox1, 0, 130, Short.MAX_VALUE)
                            .addComponent(jLabel1)
                            .addComponent(btn_eliminar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txt_transpXkmRecorrido, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(29, 29, 29)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(120, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 309, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txt_transpXkmRecorrido)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btn_agregar, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btn_eliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(292, Short.MAX_VALUE))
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

    private void txt_transpXkmRecorridoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_transpXkmRecorridoActionPerformed
        recalcularTodo();
    }//GEN-LAST:event_txt_transpXkmRecorridoActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_agregar;
    private javax.swing.JButton btn_eliminar;
    private javax.swing.JComboBox<SavedModules> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jtbl_presupuestoCliente;
    private javax.swing.JTextField txt_transpXkmRecorrido;
    // End of variables declaration//GEN-END:variables
}
