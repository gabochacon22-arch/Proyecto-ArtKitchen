package vista.despieces;

import java.awt.BorderLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import modelo.despieces.ReglasModulos;
import vista.UiUtils;

public class ifrm_cocinas extends javax.swing.JInternalFrame {
    boolean bloquearTab = false;
    
    public ifrm_cocinas(javax.swing.JDesktopPane dkp_principal) {
        initComponents();
        
        ifrm_cocinasInternas cocinasInternas = new ifrm_cocinasInternas(dkp_principal);
        ifrm_cocinasExterna cocinaExterna = new ifrm_cocinasExterna(dkp_principal);

        cocinasInternas.setBorder(null);
        //eleccionRuta.setBorder(null);

        ((javax.swing.plaf.basic.BasicInternalFrameUI) cocinasInternas.getUI()).setNorthPane(null);
        //((javax.swing.plaf.basic.BasicInternalFrameUI) eleccionRuta.getUI()).setNorthPane(null);

        JPanel panelInterno = new JPanel(new BorderLayout());// Crear paneles para contener el contenido de cada formulario
        panelInterno.add(cocinasInternas.getContentPane(), BorderLayout.CENTER);
        cocinasInternas.setVisible(true);

        JPanel panelExterno = new JPanel(new BorderLayout());
        panelExterno.add(cocinaExterna.getContentPane(), BorderLayout.CENTER);
        panelExterno.setVisible(true);

        jTabbedPane1.addTab("Interior", panelInterno);
        jTabbedPane1.addTab("Exterior", panelExterno);
        UiUtils.envolverTabConScroll(jTabbedPane1, 0);
        
        //cocinaInterna.getContentPane().setPreferredSize(null);
        //cocinaExterna.getContentPane().setPreferredSize(null);

        jTabbedPane1.addTab("+", new JPanel()); 
        
        panelInterno.revalidate();
        panelInterno.repaint();
        panelExterno.revalidate();
        panelExterno.repaint();
        
        // Evento para detectar selección del "+" tab
        jTabbedPane1.addChangeListener(evt -> {
            if (bloquearTab) return;

            int index = jTabbedPane1.getSelectedIndex();
            String title = jTabbedPane1.getTitleAt(index);

            if (title.equals("+")) {
                bloquearTab = true;
                int confirm = JOptionPane.showConfirmDialog(null, "¿Desea abrir una nueva pestaña?", "Confirmar", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    Object[] opciones = {"Interior", "Exterior"};
                    int tipo = JOptionPane.showOptionDialog(null, "¿Qué tipo de pestaña desea agregar?", "Selección",JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);

                    if (tipo == JOptionPane.CLOSED_OPTION) {
                        jTabbedPane1.setSelectedIndex(0);
                        bloquearTab = false;
                        return;
                    }

                    JPanel nuevoPanel = new JPanel(new BorderLayout());
                    int insertIndex = jTabbedPane1.getTabCount() - 1;
                    if (tipo == 0) {
                        ifrm_cocinasInternas nuevaCocinaInt = new ifrm_cocinasInternas(dkp_principal);
                        nuevoPanel.add(nuevaCocinaInt.getContentPane(), BorderLayout.CENTER);
                        jTabbedPane1.insertTab("Interior " + insertIndex, null, nuevoPanel, null, insertIndex);
                        jTabbedPane1.setSelectedIndex(insertIndex);
                    } else {
                        ifrm_cocinasExterna nuevaCocinaExt = new ifrm_cocinasExterna(dkp_principal);
                        nuevoPanel.add(nuevaCocinaExt.getContentPane(), BorderLayout.CENTER);
                        jTabbedPane1.insertTab("Exterior " + insertIndex, null, nuevoPanel, null, insertIndex);
                    jTabbedPane1.setSelectedIndex(insertIndex);
                    }
                } else {
                    jTabbedPane1.setSelectedIndex(0); // Volver a la primera pestaña si cancela
                }
                bloquearTab = false;
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setTitle("Modulo de Cocinas");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 845, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 516, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTabbedPane jTabbedPane1;
    // End of variables declaration//GEN-END:variables
}
