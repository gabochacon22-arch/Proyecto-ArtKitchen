
package vista.presupuesto;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import modelo.presupuestos.Material;
import modelo.presupuestos.MaterialCatalog;


public class Ifrm_EditorPreciosMateriales extends javax.swing.JInternalFrame {

    private final MaterialCatalog catalog;
    private final DefaultTableModel model;
    private Runnable onSaved;

    
    public Ifrm_EditorPreciosMateriales() throws IOException {
        initComponents();
        
        Files.createDirectories(Path.of("data"));

        // Carga catálogo (crea JSON si no existe, según su MaterialCatalog)
        catalog = new MaterialCatalog(new File("data/materials.json"));

        // Modelo de tabla editable solo en costo
        model = new DefaultTableModel(new Object[]{"ID", "Nombre", "Espesor (mm)", "₡/m²"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 3; // solo costo
            }
        };

        tbl_materiales.setModel(model);
        tbl_materiales.setRowHeight(24);

        cargarTabla();
        instalarListenerSeleccionTabla();

        // UX: seleccionar primera celda
        SwingUtilities.invokeLater(() -> {
            if (tbl_materiales.getRowCount() > 0) {
                tbl_materiales.requestFocus();
                tbl_materiales.setRowSelectionInterval(0, 0);
                cargarCamposDesdeFila(0);
            }
        });
    }
    
    public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }

    private void cargarTabla() {
        model.setRowCount(0);
        for (Material m : catalog.list()) {
            model.addRow(new Object[]{
                m.getId(),
                m.getNombre(),
                m.getEspesorMm(),
                m.getCostoPorM2()
            });
        }
    }
    
     // Llenar TextFields cuando selecciona una fila
    private void instalarListenerSeleccionTabla() {
        tbl_materiales.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (e.getValueIsAdjusting()) return;
                int row = tbl_materiales.getSelectedRow();
                if (row >= 0) cargarCamposDesdeFila(row);
            }
        });
    }
    
    private void cargarCamposDesdeFila(int row) {
        txt_id.setText(String.valueOf(model.getValueAt(row, 0)));
        txt_nombre.setText(String.valueOf(model.getValueAt(row, 1)));
        txt_espesor.setText(String.valueOf(model.getValueAt(row, 2)));
        txt_precio.setText(String.valueOf(model.getValueAt(row, 3)));
    }

    public boolean guardar() {
        try {
            // asegura que se guarde el último valor editado en la tabla
            if (tbl_materiales.isEditing()) {
                tbl_materiales.getCellEditor().stopCellEditing();
            }

            for (int r = 0; r < model.getRowCount(); r++) {
                String id = String.valueOf(model.getValueAt(r, 0)).trim();
                String nombre = String.valueOf(model.getValueAt(r, 1)).trim();

                double espesorD = parseDoubleSafe(String.valueOf(model.getValueAt(r, 2)));
                int espesor = (int) Math.round(espesorD);

                double costo = parseDoubleSafe(String.valueOf(model.getValueAt(r, 3)));

                catalog.upsert(new Material(id, nombre, espesor, costo));
            }

            catalog.save();

            JOptionPane.showMessageDialog(this,
                    "Precios guardados correctamente.",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);

            return true;

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Hay valores inválidos.\nUse solo números (ej: 70000 o 70000,5).",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el JSON:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    private double parseDoubleSafe(String s) {
        if (s == null) throw new NumberFormatException("Valor vacío");
        s = s.trim();
        if (s.isEmpty()) throw new NumberFormatException("Valor vacío");
        return Double.parseDouble(s.replace(",", "."));
    }

    // Busca material sin depender de getById (evita excepciones)
    private Material findByIdSafe(String id) {
        if (id == null) return null;
        String key = id.trim();
        if (key.isEmpty()) return null;

        for (Material m : catalog.list()) {
            if (m.getId() != null && m.getId().equalsIgnoreCase(key)) return m;
        }
        return null;
    }

    // IMPORTANTE: requiere que MaterialCatalog tenga removeById(String)
    // (si no lo tiene, abajo le digo qué agregar)
    private boolean removeByIdSafe(String id) {
        // si su catalog ya tiene removeById, úselo:
        return catalog.removeById(id);
    }
    
    /*public void setOnSaved(Runnable onSaved) {
        this.onSaved = onSaved;
    }*/
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbl_materiales = new javax.swing.JTable();
        btn_guardar = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txt_id = new javax.swing.JTextField();
        txt_nombre = new javax.swing.JTextField();
        txt_espesor = new javax.swing.JTextField();
        txt_precio = new javax.swing.JTextField();
        btn_agregar = new javax.swing.JButton();
        btn_editar = new javax.swing.JButton();
        btn_eliminar = new javax.swing.JButton();

        setClosable(true);
        setTitle("Editor de Precios");

        tbl_materiales.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        tbl_materiales.setOpaque(false);
        jScrollPane1.setViewportView(tbl_materiales);

        btn_guardar.setText("Guardar");
        btn_guardar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_guardar.addActionListener(this::btn_guardarActionPerformed);

        jLabel1.setText("Id:");

        jLabel2.setText("Nombre");

        jLabel3.setText("Espesor:");

        jLabel4.setText("Precio:");

        btn_agregar.setText("Agregar");
        btn_agregar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_agregar.addActionListener(this::btn_agregarActionPerformed);

        btn_editar.setText("Editar");
        btn_editar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_editar.addActionListener(this::btn_editarActionPerformed);

        btn_eliminar.setText("Eliminar");
        btn_eliminar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_eliminar.addActionListener(this::btn_eliminarActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 617, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(10, 10, 10)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel4)
                                    .addComponent(jLabel3)
                                    .addComponent(jLabel2)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(jLabel1)))
                        .addGap(7, 7, 7)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txt_id, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(txt_precio, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txt_espesor)
                                .addComponent(txt_nombre)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btn_editar)
                            .addComponent(btn_agregar)
                            .addComponent(btn_eliminar)))
                    .addComponent(btn_guardar, javax.swing.GroupLayout.PREFERRED_SIZE, 617, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btn_agregar, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(txt_id, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel1))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2)
                                    .addComponent(txt_nombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel3)
                                    .addComponent(txt_espesor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4)
                                    .addComponent(txt_precio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btn_editar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_eliminar)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_guardar)
                .addContainerGap(56, Short.MAX_VALUE))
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

    private void btn_guardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_guardarActionPerformed
        if (guardar()) {
            if (onSaved != null) onSaved.run();
        }
    }//GEN-LAST:event_btn_guardarActionPerformed

    private void btn_agregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_agregarActionPerformed
        try {
            String id = txt_id.getText().trim();
            String nombre = txt_nombre.getText().trim();

            if (id.isEmpty() || nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "ID y Nombre son obligatorios.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (findByIdSafe(id) != null) {
                JOptionPane.showMessageDialog(this, "Ya existe un material con ese ID.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double espesorD = parseDoubleSafe(txt_espesor.getText());
            int espesor = (int) Math.round(espesorD);
            double precio = parseDoubleSafe(txt_precio.getText());

            catalog.upsert(new Material(id, nombre, espesor, precio));
            catalog.save();

            cargarTabla();

            // seleccionar el nuevo
            seleccionarFilaPorId(id);

            limpiarCamposParaNuevo();

            JOptionPane.showMessageDialog(this, "Material agregado correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);

            if (onSaved != null) onSaved.run();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Espesor y Precio deben ser numéricos.\nEj: 18 o 18,0 y 70000 o 70000,5",
                    "Error", JOptionPane.ERROR_MESSAGE);

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el JSON:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error agregando material:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_agregarActionPerformed

    private void btn_editarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_editarActionPerformed
        int row = tbl_materiales.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un material de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (tbl_materiales.isEditing()) {
                tbl_materiales.getCellEditor().stopCellEditing();
            }

            String id = String.valueOf(model.getValueAt(row, 0)).trim();

            String nombre = txt_nombre.getText().trim();
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre no puede ir vacío.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double espesorD = parseDoubleSafe(txt_espesor.getText());
            int espesor = (int) Math.round(espesorD);
            double precio = parseDoubleSafe(txt_precio.getText());

            catalog.upsert(new Material(id, nombre, espesor, precio));
            catalog.save();

            // refrescar tabla y mantener selección por id
            cargarTabla();
            seleccionarFilaPorId(id);

            if (onSaved != null) onSaved.run();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error editando:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_editarActionPerformed

    private void btn_eliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_eliminarActionPerformed
         int row = tbl_materiales.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un material de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = String.valueOf(model.getValueAt(row, 0)).trim();

        int r = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el material " + id + "?\nEsto lo quitará del catálogo.",
                "Confirmar",
                JOptionPane.YES_NO_OPTION);

        if (r != JOptionPane.YES_OPTION) return;

        try {
            boolean ok = removeByIdSafe(id);
            if (!ok) {
                JOptionPane.showMessageDialog(this, "No existe ese material en el catálogo.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            catalog.save();

            cargarTabla();
            if (tbl_materiales.getRowCount() > 0) {
                tbl_materiales.setRowSelectionInterval(0, 0);
                cargarCamposDesdeFila(0);
            } else {
                limpiarCamposParaNuevo();
            }

            if (onSaved != null) onSaved.run();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error eliminando:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_eliminarActionPerformed

    private void seleccionarFilaPorId(String id) {
        for (int i = 0; i < model.getRowCount(); i++) {
            String rid = String.valueOf(model.getValueAt(i, 0));
            if (rid != null && rid.equalsIgnoreCase(id)) {
                tbl_materiales.setRowSelectionInterval(i, i);
                cargarCamposDesdeFila(i);
                return;
            }
        }
    }

    private void limpiarCamposParaNuevo() {
        txt_id.setText("");
        txt_nombre.setText("");
        txt_espesor.setText("");
        txt_precio.setText("");
        txt_id.requestFocusInWindow();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_agregar;
    private javax.swing.JButton btn_editar;
    private javax.swing.JButton btn_eliminar;
    private javax.swing.JButton btn_guardar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tbl_materiales;
    private javax.swing.JTextField txt_espesor;
    private javax.swing.JTextField txt_id;
    private javax.swing.JTextField txt_nombre;
    private javax.swing.JTextField txt_precio;
    // End of variables declaration//GEN-END:variables
}
