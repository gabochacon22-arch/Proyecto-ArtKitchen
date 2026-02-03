package vista.presupuestos;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.presupuestos.ModuleCatalog;
import modelo.presupuestos.SavedModules;
import modelo.presupuestos.MaterialCatalog;
import modelo.presupuestos.FurnitureCostCalculator;
import modelo.presupuestos.FurnitureCostBreakdown;


public class Ifrm_editarBaseDeDatos extends javax.swing.JInternalFrame {

    private ModuleCatalog moduleCatalog;
    private DefaultTableModel model;
    private List<SavedModules> cache = new ArrayList<>();
    private boolean editMode = false;
    private static final double IVA = 0.13;
    private static final double GANANCIA_AK = 2.2;

    private MaterialCatalog materialCatalog;
    private final FurnitureCostCalculator calc = new FurnitureCostCalculator();


    public Ifrm_editarBaseDeDatos() {
        initComponents();
        initData();
        initTable();
        loadModulesToTable();

        // por defecto: no se puede guardar hasta activar edición
        btn_guardarCambios.setEnabled(false);
    }
    
    private String money(double v) {
        return "₡" + String.format("%,.2f", v);
    }

    private void initData() {
        try {
            Files.createDirectories(Path.of("data"));
            moduleCatalog = new ModuleCatalog(new File("data/modules.json"));
            materialCatalog = new MaterialCatalog(new File("data/materials.json"));
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "No se pudo cargar data:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initTable() {
        model = new DefaultTableModel(
            new Object[]{
                "ID", "Nombre", "Ancho(mm)", "Alto(mm)", "Fondo(mm)",
                "Desperdicio", "ManoObra", "Canto(ml)", "IncluyeCanto",
                "Costo sin IVA", "Costo post IVA", "Ganancia empresa"
            },
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                if (!editMode) return false;

                // No editar: ID (0) ni columnas calculadas (9,10,11)
                if (col == 0) return false;
                if (col >= 9) return false;

                return true;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 8) return Boolean.class; // checkbox
                return Object.class;
            }
        };

        jTable1.setModel(model);
    }


    private void loadModulesToTable() {
        if (moduleCatalog == null) return;

        cache = moduleCatalog.list();

        model.setRowCount(0);

        for (SavedModules m : cache) {

            // 1) Empresa post IVA (ideal: usar el costo guardado; si no existe, calcularlo)
            double empresaPostIva = 0.0;

            if (m.costoMateriales > 0) {
                // En su sistema esto suele ser "empresa con IVA"
                empresaPostIva = m.costoMateriales;
            } else if (materialCatalog != null) {
                // Fallback: calcular con materiales actuales
                FurnitureCostBreakdown r = calc.calcular(m.toFurnitureModule(), materialCatalog);
                // Normalmente r.total = con IVA (según su implementación previa)
                empresaPostIva = r.total;
            }

            // 2) Empresa sin IVA
            double empresaSinIva = (empresaPostIva > 0) ? (empresaPostIva / (1.0 + IVA)) : 0.0;

            // 3) Ganancia empresa (lo que “gana” al aplicar factor GANANCIA_AK)
            // (si usted lo maneja diferente, me dice y lo ajusto)
            double precioConGanancia = empresaPostIva * GANANCIA_AK;
            double gananciaEmpresa = precioConGanancia - empresaPostIva;

            model.addRow(new Object[]{
                m.id,
                m.nombre,
                m.anchoMm,
                m.altoMm,
                m.fondoMm,
                m.desperdicioPct,
                m.manoObraPct,
                m.costoCantoPorMl,
                m.incluyeCanto,

                money(empresaSinIva),
                money(empresaPostIva),
                money(gananciaEmpresa)
            });
        }
    }


    private void setEditMode(boolean enabled) {
        editMode = enabled;
        jTable1.repaint();
        btn_guardarCambios.setEnabled(enabled);
    }

    private void onGuardarCambios() {
        if (moduleCatalog == null) return;

        try {
            for (int row = 0; row < model.getRowCount(); row++) {
                SavedModules m = cache.get(row);

                m.nombre = str(row, 1);

                m.anchoMm = intVal(row, 2, "Ancho");
                m.altoMm  = intVal(row, 3, "Alto");
                m.fondoMm = intVal(row, 4, "Fondo");

                m.desperdicioPct  = dblVal(row, 5, "Desperdicio");
                m.manoObraPct     = dblVal(row, 6, "Mano de obra");
                m.costoCantoPorMl = dblVal(row, 7, "Canto");

                m.incluyeCanto = boolVal(row, 8);

                // Validaciones mínimas
                if (m.nombre == null || m.nombre.trim().isEmpty()) {
                    throw new IllegalArgumentException("El nombre no puede quedar vacío (fila " + (row + 1) + ").");
                }
                if (m.anchoMm <= 0 || m.altoMm <= 0 || m.fondoMm <= 0) {
                    throw new IllegalArgumentException("Dimensiones inválidas (fila " + (row + 1) + ").");
                }
                if (m.desperdicioPct < 0 || m.desperdicioPct > 1) {
                    throw new IllegalArgumentException("Desperdicio debe estar entre 0 y 1 (fila " + (row + 1) + ").");
                }
                if (m.manoObraPct < 0 || m.manoObraPct > 1) {
                    throw new IllegalArgumentException("Mano de obra debe estar entre 0 y 1 (fila " + (row + 1) + ").");
                }
            }

            // Guardar (uno por uno, conservando IDs)
            for (SavedModules m : cache) {
                moduleCatalog.addOrUpdate(m);
            }

            setEditMode(false);
            loadModulesToTable();

            JOptionPane.showMessageDialog(this,
                    "Cambios guardados en data/modules.json",
                    "OK", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onEliminar() {
        if (moduleCatalog == null) return;

        int row = jTable1.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un módulo en la tabla.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String id = String.valueOf(model.getValueAt(row, 0));
        String nombre = String.valueOf(model.getValueAt(row, 1));

        int op = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el módulo?\n" + nombre,
                "Confirmar", JOptionPane.YES_NO_OPTION);

        if (op != JOptionPane.YES_OPTION) return;

        try {
            moduleCatalog.removeById(id);
            loadModulesToTable();
            JOptionPane.showMessageDialog(this, "Módulo eliminado.", "OK", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===== Helpers lectura segura =====
    private String str(int row, int col) {
        Object v = model.getValueAt(row, col);
        return v == null ? "" : v.toString().trim();
    }

    private int intVal(int row, int col, String campo) {
        String s = str(row, col);
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            throw new IllegalArgumentException(campo + " inválido en fila " + (row + 1));
        }
    }

    private double dblVal(int row, int col, String campo) {
        String s = str(row, col).replace(",", ".");
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            throw new IllegalArgumentException(campo + " inválido en fila " + (row + 1));
        }
    }

    private boolean boolVal(int row, int col) {
        Object v = model.getValueAt(row, col);
        if (v instanceof Boolean) return (Boolean) v;
        return "true".equalsIgnoreCase(String.valueOf(v));
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        btn_eliminar = new javax.swing.JButton();
        btn_editar = new javax.swing.JButton();
        btn_guardarCambios = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setTitle("Base de Datos");

        btn_eliminar.setBackground(javax.swing.UIManager.getDefaults().getColor("ToggleButton.tab.underlineColor"));
        btn_eliminar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_eliminar.setForeground(new java.awt.Color(255, 255, 255));
        btn_eliminar.setText("Eliminar");
        btn_eliminar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_eliminar.addActionListener(this::btn_eliminarActionPerformed);

        btn_editar.setBackground(javax.swing.UIManager.getDefaults().getColor("ToggleButton.tab.underlineColor"));
        btn_editar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_editar.setForeground(new java.awt.Color(255, 255, 255));
        btn_editar.setText("Editar");
        btn_editar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_editar.addActionListener(this::btn_editarActionPerformed);

        btn_guardarCambios.setBackground(javax.swing.UIManager.getDefaults().getColor("ToggleButton.tab.underlineColor"));
        btn_guardarCambios.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_guardarCambios.setForeground(new java.awt.Color(255, 255, 255));
        btn_guardarCambios.setText("Guardar cambios");
        btn_guardarCambios.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_guardarCambios.addActionListener(this::btn_guardarCambiosActionPerformed);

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

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(69, 69, 69)
                .addComponent(btn_eliminar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_editar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_guardarCambios)
                .addContainerGap(463, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_eliminar)
                    .addComponent(btn_editar)
                    .addComponent(btn_guardarCambios))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 445, Short.MAX_VALUE)
                .addContainerGap())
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

    private void btn_eliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_eliminarActionPerformed
        onEliminar();
    }//GEN-LAST:event_btn_eliminarActionPerformed

    private void btn_editarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_editarActionPerformed
        setEditMode(true);
        JOptionPane.showMessageDialog(this,
                "Edición habilitada. Modifique y luego presione 'Guardar cambios'.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btn_editarActionPerformed

    private void btn_guardarCambiosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_guardarCambiosActionPerformed
        onGuardarCambios();
    }//GEN-LAST:event_btn_guardarCambiosActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_editar;
    private javax.swing.JButton btn_eliminar;
    private javax.swing.JButton btn_guardarCambios;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
