/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;
import modelo.presupuestos.Material;
import modelo.presupuestos.MaterialCatalog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
public class EditorDeMateriales extends JDialog {

    private final MaterialCatalog catalog;
    private final DefaultTableModel model;

    public EditorDeMateriales(Window owner, MaterialCatalog catalog) {
        super(owner, "Editar precios de materiales", ModalityType.APPLICATION_MODAL);
        this.catalog = catalog;

        model = new DefaultTableModel(new Object[]{"ID", "Nombre", "Espesor (mm)", "₡/m²"}, 0) {
            @Override public boolean isCellEditable(int row, int col) {
                // Solo editable costo (col 3). Si quiere editar nombre también, ponga: (col==1 || col==3)
                return col == 3;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(24);

        cargarTabla();

        JButton btnGuardar = new JButton("Guardar");
        JButton btnCerrar = new JButton("Cerrar");

        btnGuardar.addActionListener(e -> guardarCambios());
        btnCerrar.addActionListener(e -> dispose());

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(btnGuardar);
        south.add(btnCerrar);

        setLayout(new BorderLayout(8, 8));
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        setSize(700, 350);
        setLocationRelativeTo(owner);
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

    private void guardarCambios() {
        try {
            for (int r = 0; r < model.getRowCount(); r++) {
                String id = String.valueOf(model.getValueAt(r, 0));
                String nombre = String.valueOf(model.getValueAt(r, 1));
                double espesor = Double.parseDouble(String.valueOf(model.getValueAt(r, 2)));
                double costo = Double.parseDouble(String.valueOf(model.getValueAt(r, 3)));

                catalog.upsert(new Material(id, nombre, espesor, costo));
            }
            catalog.save();

            JOptionPane.showMessageDialog(this, "Precios guardados correctamente.", "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Hay valores inválidos en la columna ₡/m².\nRevise números y decimales.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el archivo JSON:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
}
