
package vista;

import archivoManager.BotonesDespieces;
import modelo.despieces.Despieces;
import java.io.File;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ifrm_eleccionRuta extends javax.swing.JInternalFrame {
    private List<Despieces> modules;
    /*private List<Despieces> listaInterior;
    private List<Despieces> listaExterior;*/
    private String tipoSeccion;
    
    public ifrm_eleccionRuta(/*List<Despieces> listaInterior, List<Despieces> listaExterior,*/ List<Despieces> modules, String tipoSeccion) {
        initComponents();
        this.modules = modules;
        /*this.listaInterior = listaInterior;
        this.listaExterior = listaExterior;*/
        this.tipoSeccion = tipoSeccion;
        jfch_guardar.setDialogType(javax.swing.JFileChooser.SAVE_DIALOG);
        jfch_guardar.setApproveButtonText("Guardar");
        jfch_guardar.setFileFilter(new FileNameExtensionFilter("Excel (*.xlsx)", "xlsx"));
        jfch_guardar.setAcceptAllFileFilterUsed(false);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jfch_guardar = new javax.swing.JFileChooser();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 88, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jfch_guardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jfch_guardarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(84, 84, 84)
                .addComponent(jfch_guardar, javax.swing.GroupLayout.PREFERRED_SIZE, 675, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jfch_guardar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(44, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jfch_guardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jfch_guardarActionPerformed
        String comando = evt.getActionCommand();

        if (comando.equals(JFileChooser.APPROVE_SELECTION)) {
            File archivoSeleccionado = jfch_guardar.getSelectedFile();

            // Asegurar que la extensión sea .xlsx
            if (!archivoSeleccionado.getName().toLowerCase().endsWith(".xlsx")) {
                archivoSeleccionado = new File(archivoSeleccionado.getAbsolutePath() + ".xlsx");
            }
            
            if (archivoSeleccionado.exists()) {
                int respuesta = JOptionPane.showConfirmDialog(this,
                        "El archivo ya existe. ¿Deseas reemplazarlo?",
                        "Confirmación",
                        JOptionPane.YES_NO_OPTION);
                if (respuesta != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            try {
                BotonesDespieces bd = new BotonesDespieces();
                switch (tipoSeccion.toLowerCase()) {
                    case "banosexternas":
                        bd.bañosExternasCSV(modules, archivoSeleccionado);
                        break;
                    case "banosinternas":
                        bd.bañosInternasCSV(modules, archivoSeleccionado);
                        break;
                    case "cocinasexternas":
                        bd.cocinasExternasCSV(modules, archivoSeleccionado);
                        break;
                    case "cocinasinternas":
                        bd.cocinasInternasCSV(modules, archivoSeleccionado);
                        break;
                    case "closetsinternas":
                        bd.closetsCSV(modules, archivoSeleccionado);
                        break;
                    default:
                        JOptionPane.showMessageDialog(this, "Seccion no reconocida: " + tipoSeccion);
                        return;
                }
                dispose();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error al exportar el archivo: " + e.getMessage());
            }

        } else if (comando.equals(JFileChooser.CANCEL_SELECTION)) { 
            dispose(); 
        }
        
    }//GEN-LAST:event_jfch_guardarActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel jPanel1;
    private javax.swing.JFileChooser jfch_guardar;
    // End of variables declaration//GEN-END:variables
}
