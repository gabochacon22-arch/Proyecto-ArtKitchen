package vista.presupuestos;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.presupuestos.ArchivoSeguroUtil;
import modelo.presupuestos.ModuleCatalog;
import modelo.presupuestos.SavedModules;
import modelo.presupuestos.MaterialCatalog;
import modelo.presupuestos.FurnitureCostCalculator;
import modelo.presupuestos.FurnitureCostBreakdown;
import vista.UiUtils;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import modelo.presupuestos.Material;


public class Ifrm_editarBaseDeDatos extends javax.swing.JInternalFrame {

    private ModuleCatalog moduleCatalog;
    private DefaultTableModel model;
    private List<SavedModules> cache = new ArrayList<>();
    private boolean editMode = false;
    private static final double IVA = 0.13;
    private static final double GANANCIA_AK = 2.2;

    private MaterialCatalog materialCatalog;
    private final FurnitureCostCalculator calc = new FurnitureCostCalculator();
    private static final Path EXCEL_DESTINO = ArchivoSeguroUtil.EXCEL_BD_PRECIOS;



    public Ifrm_editarBaseDeDatos() {
        initComponents();
        initData();
        initTable();
        initMenuContextualTabla();
        loadModulesToTable();
        

        // por defecto: no se puede guardar hasta activar edición
        btn_guardarCambios.setEnabled(false);
        UiUtils.hacerDesplazable(this);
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

        if (jTable1.isEditing()) {
            jTable1.getCellEditor().stopCellEditing();
        }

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
                m.incluyeCanto    = boolVal(row, 8);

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

            // Una sola escritura segura y atómica al final
            moduleCatalog.saveAll(cache);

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
    
    private void validarExcelBDPrecios(File excelFile) throws Exception {
        try (java.io.FileInputStream fis = new java.io.FileInputStream(excelFile);
             org.apache.poi.ss.usermodel.Workbook wb = org.apache.poi.ss.usermodel.WorkbookFactory.create(fis)) {

            org.apache.poi.ss.usermodel.Sheet sheet = ArchivoSeguroUtil.buscarHojaBdPrecios(wb);

            if (sheet == null) {
                throw new IllegalArgumentException("El archivo no contiene la hoja 'BD Precios'.");
            }

            // Si quiere ser más estricto, también valide que exista la columna "Precio F AK"
            // (su loader ya lo busca, pero aquí lo detecta antes de reemplazar el archivo).
        }
    }
    
    private void initMenuContextualTabla() {
        JPopupMenu popup = new JPopupMenu();
        JMenuItem itemPropiedades = new JMenuItem("Propiedades");
        itemPropiedades.addActionListener(e -> {
            int viewRow = jTable1.getSelectedRow();
            if (viewRow < 0) {
                return;
            }
            int modelRow = jTable1.convertRowIndexToModel(viewRow);
            if (modelRow >= 0 && modelRow < cache.size()) {
                mostrarPropiedadesModulo(cache.get(modelRow));
            }
        });
        popup.add(itemPropiedades);

        jTable1.addMouseListener(new MouseAdapter() {
            private void mostrarSiEsPopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = jTable1.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        jTable1.setRowSelectionInterval(row, row);
                        popup.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                mostrarSiEsPopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                mostrarSiEsPopup(e);
            }
        });
    }

    private String nombreMaterial(String id) {
        if (id == null || id.isBlank()) {
            return "No asignado";
        }
        if (materialCatalog == null) {
            return id;
        }
        Material mat = materialCatalog.getById(id);
        return (mat != null) ? mat.getNombre() : id;
    }

    private void mostrarPropiedadesModulo(SavedModules m) {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(m.id).append("\n");
        sb.append("Nombre: ").append(m.nombre).append("\n");

        boolean tieneCaja = m.anchoMm > 0 || m.altoMm > 0 || m.fondoMm > 0;
        if (tieneCaja) {
            sb.append("Dimensiones: ").append(m.anchoMm).append(" x ")
                    .append(m.altoMm).append(" x ").append(m.fondoMm).append(" mm\n");
            sb.append("Material exterior: ").append(nombreMaterial(m.materialEstructuraId)).append("\n");
            sb.append("Material interior: ").append(nombreMaterial(m.materialFondoId)).append("\n");
        } else {
            sb.append("Dimensiones: Sin estructura (solo herrajes/decorativos)\n");
        }

        sb.append("\n--- ESTRUCTURA ---\n");
        sb.append("• Lateral izquierdo: ").append(m.lateralIzq ? "Sí" : "No").append("\n");
        sb.append("• Lateral interno: ").append(m.lateralInterno ? "Sí" : "No").append("\n");
        sb.append("• Lateral derecho: ").append(m.lateralDer ? "Sí" : "No").append("\n");
        sb.append("• Piso: ").append(m.piso ? "Sí" : "No").append("\n");
        sb.append("• Techo: ").append(m.techo ? "Sí" : "No").append("\n");
        sb.append("• Respaldo: ").append(m.fondo ? "Sí" : "No").append("\n");
        sb.append("• Refuerzos: ").append(m.refuerzosActivos ? ("Sí (" + m.numRefuerzos + ")") : "No").append("\n");

        sb.append("\n--- COMPONENTES ---\n");
        if (m.estantesActivos && m.numEstantes > 0) {
            sb.append("• Estantes: ").append(m.numEstantes)
                    .append(" | Ext: ").append(nombreMaterial(m.materialEstanteExteriorId))
                    .append(" | Int: ").append(nombreMaterial(m.materialEstanteInteriorId)).append("\n");
        } else {
            sb.append("• Estantes: No\n");
        }

        if (m.puertasActivas && m.numPuertas > 0) {
            sb.append("• Puertas: ").append(m.numPuertas)
                    .append(" | Ext: ").append(nombreMaterial(m.materialPuertaExteriorId))
                    .append(" | Int: ").append(nombreMaterial(m.materialPuertaInteriorId)).append("\n");
        } else {
            sb.append("• Puertas: No\n");
        }

        if (m.gavetasActivas && m.numGavetas > 0) {
            String tipo = (m.tipoGaveta != null) ? m.tipoGaveta.name() : "COCINA";
            sb.append("• Gavetas: ").append(m.numGavetas).append(" (").append(tipo).append(")")
                    .append(" | Ext: ").append(nombreMaterial(m.materialGavetaExteriorId))
                    .append(" | Int: ").append(nombreMaterial(m.materialGavetaInteriorId)).append("\n");
        } else {
            sb.append("• Gavetas: No\n");
        }

        sb.append("\n--- DECORATIVOS ---\n");
        if (m.decorativos != null && !m.decorativos.isEmpty()) {
            for (SavedModules.DecorativoGuardado d : m.decorativos) {
                sb.append("• ").append(d.cantidad).append("x ").append(d.tipo)
                        .append(" (").append(d.materialNombre).append(") ")
                        .append(d.altoMm).append("x").append(d.anchoMm).append("mm\n");
            }
        } else {
            sb.append("• Ninguno\n");
        }

        sb.append("\n--- HERRAJES / EXTRAS DEL EXCEL ---\n");
        if (m.extras != null && !m.extras.isEmpty()) {
            for (SavedModules.ExtraGuardado ex : m.extras) {
                sb.append("• ").append(ex.cantidad).append("x ").append(ex.descripcion).append("\n");
            }
        } else {
            sb.append("• Ninguno\n");
        }

        sb.append("\nCosto materiales (con IVA empresa): ").append(money(m.costoMateriales));

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setCaretPosition(0);

        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(500, 420));

        JOptionPane.showMessageDialog(this, sp, "Propiedades - " + m.nombre, JOptionPane.PLAIN_MESSAGE);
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
        btn_actualizarExcel = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();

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

        btn_actualizarExcel.setText("Actualizar Excel");
        btn_actualizarExcel.addActionListener(this::btn_actualizarExcelActionPerformed);

        jLabel1.setText("Presione el boton para actualizar el excel");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 811, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(69, 69, 69)
                        .addComponent(btn_eliminar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_editar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_guardarCambios))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(86, 86, 86)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(btn_actualizarExcel))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 348, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_actualizarExcel)
                .addGap(46, 46, 46))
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

    private void btn_actualizarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_actualizarExcelActionPerformed
       javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
        fc.setDialogTitle("Seleccione el Excel actualizado (BD Precios)");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel (*.xlsx)", "xlsx"));

        int r = fc.showOpenDialog(this);
        if (r != javax.swing.JFileChooser.APPROVE_OPTION) return;

        File selected = fc.getSelectedFile();
        if (selected == null || !selected.exists()) {
            JOptionPane.showMessageDialog(this, "Archivo inválido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Files.createDirectories(EXCEL_DESTINO.getParent());

            // 1) (Opcional pero recomendado) validar que trae la hoja "BD Precios"
            validarExcelBDPrecios(selected);

            // 2) Copiar y reemplazar el anterior
            Files.copy(selected.toPath(), EXCEL_DESTINO, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            JOptionPane.showMessageDialog(this,
                    "Excel actualizado correctamente.\nSe guardó en:\n" + EXCEL_DESTINO.toString(),
                    "OK", JOptionPane.INFORMATION_MESSAGE);

            // 3) (Opcional) Si quiere, aquí podría notificar a Ifrm_CrearModulos que recargue el combo.
            // En la práctica, con solo reabrir el formulario o volver a entrar, ya carga el nuevo archivo.

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "No se pudo actualizar el Excel:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_actualizarExcelActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_actualizarExcel;
    private javax.swing.JButton btn_editar;
    private javax.swing.JButton btn_eliminar;
    private javax.swing.JButton btn_guardarCambios;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
