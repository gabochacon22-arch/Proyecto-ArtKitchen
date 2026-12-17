
package vista;

import vista.presupuestos.Ifrm_ModulosCreados;
import vista.presupuestos.Ifrm_CrearModulos;
import vista.presupuestos.Ifrm_editarBaseDeDatos;
import vista.despieces.ifrm_baños;
import vista.despieces.ifrm_closetsInternas;
import vista.despieces.ifrm_cocinas;
import java.awt.Image;
import java.beans.PropertyVetoException;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.awt.Graphics;
import java.util.function.Supplier;
import javax.swing.JInternalFrame;

public class frm_principal extends javax.swing.JFrame {

    public frm_principal() {
        initComponents();
        this.setMinimumSize(new java.awt.Dimension(960, 600));
        this.setExtendedState(this.MAXIMIZED_BOTH);
        dkp_principal.setLayout(null);
        btn_editarBaseDatos.setVisible(modelo.seguridad.AuthService.esAdmin());

        int altoBarra = jPanel1.getHeight();
        jPanel1.setBounds(0, 0, this.getWidth(), altoBarra);
        jpn_panelMover.setBounds(-264, altoBarra, jpn_panelMover.getWidth(), this.getHeight() - altoBarra);
        jpn_panelDespieces.setBounds(-528, altoBarra, jpn_panelDespieces.getWidth(), this.getHeight() - altoBarra);
        jpn_panelPresupuesto.setBounds(-528, altoBarra, jpn_panelPresupuesto.getWidth(), this.getHeight() - altoBarra);

        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int altoBarra = jPanel1.getHeight();
                int altoDisp = dkp_principal.getHeight() - altoBarra;
                jPanel1.setBounds(0, 0, dkp_principal.getWidth(), altoBarra);
                jpn_panelMover.setBounds(jpn_panelMover.getX(), altoBarra, jpn_panelMover.getWidth(), altoDisp);
                jpn_panelDespieces.setBounds(jpn_panelDespieces.getX(), altoBarra, jpn_panelDespieces.getWidth(), altoDisp);
                jpn_panelPresupuesto.setBounds(jpn_panelPresupuesto.getX(), altoBarra, jpn_panelPresupuesto.getWidth(), altoDisp);

                for (JInternalFrame f : dkp_principal.getAllFrames()) {
                    if (f.isMaximum()) {
                        f.setBounds(0, 0, dkp_principal.getWidth(), dkp_principal.getHeight());
                        f.revalidate();
                    }
                }
            }
        });
    }

    private <T extends JInternalFrame> void abrirVentanaUnica(Class<T> clase, Supplier<T> creador) {
        for (JInternalFrame f : dkp_principal.getAllFrames()) {
            if (clase.isInstance(f)) {
                try {
                    if (f.isIcon()) {
                        f.setIcon(false);
                    }
                    f.toFront();
                    f.setSelected(true);
                    f.setMaximum(true);
                } catch (PropertyVetoException ex) {
                    Logger.getLogger(frm_principal.class.getName()).log(Level.SEVERE, null, ex);
                }
                return;
            }
        }

        T ventana = creador.get();
        dkp_principal.add(ventana);
        ventana.setVisible(true);
        try {
            ventana.setMaximum(true);
            ventana.setSelected(true);
        } catch (PropertyVetoException ex) {
            Logger.getLogger(frm_principal.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrollPane1 = new java.awt.ScrollPane();
        jPopupMenu1 = new javax.swing.JPopupMenu();
        dkp_principal = new javax.swing.JDesktopPane(){
            private Image image;
            {
                try {
                    // Usar la ruta relativa dentro de la carpeta 'src'
                    image = ImageIO.read(getClass().getResource("/imagenes/ArtkitchenLogoOscuro.png"));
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
        jPanel1 = new javax.swing.JPanel();
        btn_menu = new javax.swing.JButton();
        jpn_panelMover = new javax.swing.JPanel();
        btn_despieces = new javax.swing.JButton();
        btn_presupuesto = new javax.swing.JButton();
        btn_usuarios = new javax.swing.JButton();
        jpn_panelDespieces = new javax.swing.JPanel();
        btn_cocinas = new javax.swing.JButton();
        btn_baños = new javax.swing.JButton();
        btn_closets = new javax.swing.JButton();
        jpn_panelPresupuesto = new javax.swing.JPanel();
        btn_calcularPresupuesto = new javax.swing.JButton();
        btn_calcularPresupuesto1 = new javax.swing.JButton();
        btn_editarBaseDatos = new javax.swing.JButton();
        jMenuBar1 = new javax.swing.JMenuBar();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ArtKitchen");

        jPanel1.setBackground(new java.awt.Color(248, 166, 31));
        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 0, 0, new java.awt.Color(0, 0, 0)));

        btn_menu.setBackground(new java.awt.Color(248, 166, 31));
        btn_menu.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/tres_botones-removebg-preview (1).png"))); // NOI18N
        btn_menu.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_menu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_menuActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btn_menu, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(932, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btn_menu, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jpn_panelMover.setBackground(new java.awt.Color(248, 182, 74));

        btn_despieces.setBackground(new java.awt.Color(226, 166, 67));
        btn_despieces.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_despieces.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/despieceIcono-removebg-preview.png"))); // NOI18N
        btn_despieces.setText("Despieces");
        btn_despieces.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_despieces.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_despiecesActionPerformed(evt);
            }
        });

        btn_presupuesto.setBackground(new java.awt.Color(226, 166, 67));
        btn_presupuesto.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_presupuesto.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/dinero.png"))); // NOI18N
        btn_presupuesto.setText("Presupuesto");
        btn_presupuesto.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_presupuesto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_presupuestoActionPerformed(evt);
            }
        });

        btn_usuarios.setBackground(new java.awt.Color(226, 166, 67));
        btn_usuarios.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_usuarios.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/user-48.png"))); // NOI18N
        btn_usuarios.setText("Usuarios");
        btn_usuarios.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_usuarios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_usuariosActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jpn_panelMoverLayout = new javax.swing.GroupLayout(jpn_panelMover);
        jpn_panelMover.setLayout(jpn_panelMoverLayout);
        jpn_panelMoverLayout.setHorizontalGroup(
            jpn_panelMoverLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpn_panelMoverLayout.createSequentialGroup()
                .addContainerGap(36, Short.MAX_VALUE)
                .addGroup(jpn_panelMoverLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btn_presupuesto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_despieces, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_usuarios, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(26, Short.MAX_VALUE))
        );
        jpn_panelMoverLayout.setVerticalGroup(
            jpn_panelMoverLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpn_panelMoverLayout.createSequentialGroup()
                .addContainerGap(55, Short.MAX_VALUE)
                .addComponent(btn_despieces, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 83, Short.MAX_VALUE)
                .addComponent(btn_presupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 83, Short.MAX_VALUE)
                .addComponent(btn_usuarios, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(278, Short.MAX_VALUE))
        );

        jpn_panelDespieces.setBackground(new java.awt.Color(111, 111, 110));

        btn_cocinas.setBackground(new java.awt.Color(94, 94, 93));
        btn_cocinas.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_cocinas.setForeground(new java.awt.Color(255, 255, 255));
        btn_cocinas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/icons8-cocina-60.png"))); // NOI18N
        btn_cocinas.setText("Cocinas");
        btn_cocinas.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_cocinas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_cocinasActionPerformed(evt);
            }
        });

        btn_baños.setBackground(new java.awt.Color(94, 94, 93));
        btn_baños.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_baños.setForeground(new java.awt.Color(255, 255, 255));
        btn_baños.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/baños.png"))); // NOI18N
        btn_baños.setText("Baños");
        btn_baños.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_baños.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_bañosActionPerformed(evt);
            }
        });

        btn_closets.setBackground(new java.awt.Color(94, 94, 93));
        btn_closets.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_closets.setForeground(new java.awt.Color(255, 255, 255));
        btn_closets.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/icons8-armario-60.png"))); // NOI18N
        btn_closets.setText("Closets");
        btn_closets.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_closets.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_closetsActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jpn_panelDespiecesLayout = new javax.swing.GroupLayout(jpn_panelDespieces);
        jpn_panelDespieces.setLayout(jpn_panelDespiecesLayout);
        jpn_panelDespiecesLayout.setHorizontalGroup(
            jpn_panelDespiecesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpn_panelDespiecesLayout.createSequentialGroup()
                .addContainerGap(37, Short.MAX_VALUE)
                .addGroup(jpn_panelDespiecesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btn_cocinas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_baños, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_closets, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(37, Short.MAX_VALUE))
        );
        jpn_panelDespiecesLayout.setVerticalGroup(
            jpn_panelDespiecesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpn_panelDespiecesLayout.createSequentialGroup()
                .addGap(70, 70, 70)
                .addComponent(btn_cocinas, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(136, 136, 136)
                .addComponent(btn_baños, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(130, 130, 130)
                .addComponent(btn_closets, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(212, 212, 212))
        );

        jpn_panelPresupuesto.setBackground(new java.awt.Color(48, 48, 45));
        jpn_panelPresupuesto.setPreferredSize(new java.awt.Dimension(194, 764));

        btn_calcularPresupuesto.setBackground(new java.awt.Color(40, 40, 38));
        btn_calcularPresupuesto.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_calcularPresupuesto.setForeground(new java.awt.Color(255, 255, 255));
        btn_calcularPresupuesto.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/crearModulos.png"))); // NOI18N
        btn_calcularPresupuesto.setText("<html><center>Crear<br>Módulo</center></html> ");
        btn_calcularPresupuesto.setToolTipText("");
        btn_calcularPresupuesto.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_calcularPresupuesto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_calcularPresupuestoActionPerformed(evt);
            }
        });

        btn_calcularPresupuesto1.setBackground(new java.awt.Color(40, 40, 38));
        btn_calcularPresupuesto1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_calcularPresupuesto1.setForeground(new java.awt.Color(255, 255, 255));
        btn_calcularPresupuesto1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/calcularPresupuesto.png"))); // NOI18N
        btn_calcularPresupuesto1.setText("<html><center>Presupuesto<br>Módulos<br>Creados</center></html> ");
        btn_calcularPresupuesto1.setToolTipText("");
        btn_calcularPresupuesto1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_calcularPresupuesto1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_calcularPresupuesto1ActionPerformed(evt);
            }
        });

        btn_editarBaseDatos.setBackground(new java.awt.Color(40, 40, 38));
        btn_editarBaseDatos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_editarBaseDatos.setForeground(new java.awt.Color(255, 255, 255));
        btn_editarBaseDatos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/baseDeDatos.png"))); // NOI18N
        btn_editarBaseDatos.setText("<html><center>Editar<br>Base de<br>Datos</center></html> ");
        btn_editarBaseDatos.setToolTipText("");
        btn_editarBaseDatos.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_editarBaseDatos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_editarBaseDatosActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jpn_panelPresupuestoLayout = new javax.swing.GroupLayout(jpn_panelPresupuesto);
        jpn_panelPresupuesto.setLayout(jpn_panelPresupuestoLayout);
        jpn_panelPresupuestoLayout.setHorizontalGroup(
            jpn_panelPresupuestoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpn_panelPresupuestoLayout.createSequentialGroup()
                .addContainerGap(8, Short.MAX_VALUE)
                .addGroup(jpn_panelPresupuestoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btn_calcularPresupuesto1)
                    .addComponent(btn_editarBaseDatos)
                    .addComponent(btn_calcularPresupuesto))
                .addContainerGap(8, Short.MAX_VALUE))
        );
        jpn_panelPresupuestoLayout.setVerticalGroup(
            jpn_panelPresupuestoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpn_panelPresupuestoLayout.createSequentialGroup()
                .addGap(70, 70, 70)
                .addComponent(btn_calcularPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(130, 130, 130)
                .addComponent(btn_editarBaseDatos, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(130, 130, 130)
                .addComponent(btn_calcularPresupuesto1, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(212, 212, 212))
        );

        dkp_principal.setLayer(jPanel1, javax.swing.JLayeredPane.DEFAULT_LAYER);
        dkp_principal.setLayer(jpn_panelMover, javax.swing.JLayeredPane.DEFAULT_LAYER);
        dkp_principal.setLayer(jpn_panelDespieces, javax.swing.JLayeredPane.DEFAULT_LAYER);
        dkp_principal.setLayer(jpn_panelPresupuesto, javax.swing.JLayeredPane.DEFAULT_LAYER);

        javax.swing.GroupLayout dkp_principalLayout = new javax.swing.GroupLayout(dkp_principal);
        dkp_principal.setLayout(dkp_principalLayout);
        dkp_principalLayout.setHorizontalGroup(
            dkp_principalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(dkp_principalLayout.createSequentialGroup()
                .addComponent(jpn_panelMover, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jpn_panelDespieces, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jpn_panelPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        dkp_principalLayout.setVerticalGroup(
            dkp_principalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dkp_principalLayout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(dkp_principalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jpn_panelMover, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jpn_panelDespieces, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jpn_panelPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        jMenuBar1.setBorder(null);
        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(dkp_principal)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(dkp_principal, javax.swing.GroupLayout.Alignment.TRAILING)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    
    private void btn_menuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_menuActionPerformed
        //Para comprobar la posición exacta del panel para configurarlo después con el if else
        /*int x = jpn_panelPresupuesto.getX();
        int y = jpn_panelPresupuesto.getY();
        System.out.println("El panel está en X: " + x + " Y: " + y);
        */
        int posicion = jpn_panelMover.getX();
        if(posicion > -1){
            Animacion.Animacion.mover_izquierda(0, -264, 2, 2, jpn_panelMover);
            
            if(jpn_panelDespieces.getX() ==224){
                Animacion.Animacion.mover_izquierda(212, -264, 4, 4, jpn_panelDespieces); //Por si el panel secundario está abierto, se vuelve a cerrar apretando de nuevo el boton 
            } 
            if (jpn_panelPresupuesto.getX()==232){
                Animacion.Animacion.mover_izquierda(160, -264, 4, 4, jpn_panelPresupuesto); //Oculta panel prespuesto en caso de volver apretar el boton
            }
        }else{
            Animacion.Animacion.mover_derecha(-264, 0, 2, 2, jpn_panelMover);
        }
    }//GEN-LAST:event_btn_menuActionPerformed

    private void btn_despiecesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_despiecesActionPerformed
        int posicion = jpn_panelDespieces.getX();
        
        if(jpn_panelPresupuesto.getX() ==232){ //Cierra el panel de presupuesto en caso de estar abierto en despieces
            Animacion.Animacion.mover_izquierda(212, -264, 4, 4, jpn_panelPresupuesto);
        }
        
        if(posicion > -1){
            Animacion.Animacion.mover_izquierda(160, -264, 4, 4, jpn_panelDespieces); //Se oculta despieces
            //System.out.println("Posición X del panel presupuesto: " + jpn_panelDespieces.getX());
        }else{
            Animacion.Animacion.mover_derecha(-264, 225, 4, 4, jpn_panelDespieces); //Se abre despieces 
            
        }
    }//GEN-LAST:event_btn_despiecesActionPerformed

    private void btn_cocinasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_cocinasActionPerformed
        ifrm_cocinas ventanaCocinas = new ifrm_cocinas(dkp_principal);
        dkp_principal.add(ventanaCocinas);
        ventanaCocinas.setVisible(true);
        try {
            ventanaCocinas.setMaximum(true);
        } catch (PropertyVetoException ex) {
            ex.printStackTrace();
        }
    }//GEN-LAST:event_btn_cocinasActionPerformed

    private void btn_bañosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_bañosActionPerformed
        ifrm_baños ventanaBaños = new ifrm_baños(dkp_principal);
        dkp_principal.add(ventanaBaños);
        ventanaBaños.show();
        dkp_principal.setSize(this.getSize());
        try {
            ventanaBaños.setMaximum(true);
        } catch (PropertyVetoException ex) {
            Logger.getLogger(frm_principal.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_btn_bañosActionPerformed

    private void btn_closetsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_closetsActionPerformed
        ifrm_closetsInternas ventanaCloset = new ifrm_closetsInternas(dkp_principal);
        dkp_principal.add(ventanaCloset);
        ventanaCloset.show();
        dkp_principal.setSize(this.getSize());
        try{
            ventanaCloset.setMaximum(true);
        } catch(PropertyVetoException ex){
            Logger.getLogger(frm_principal.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_btn_closetsActionPerformed

    private void btn_presupuestoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_presupuestoActionPerformed
        int posicion = jpn_panelPresupuesto.getX();
        
        if(jpn_panelDespieces.getX() ==224){ //Cierra el panel de despieces en caso de estar abierto en presupuesto
            Animacion.Animacion.mover_izquierda(212, -264, 4, 4, jpn_panelDespieces);
        }
        
        if(posicion > -1){
            Animacion.Animacion.mover_izquierda(160, -264, 4, 4, jpn_panelPresupuesto); //Se oculta presupuestos
            //System.out.println("Posición X del panel presupuesto: " + jpn_panelPresupuesto.getX());
        }else{
            Animacion.Animacion.mover_derecha(-264, 235, 4, 4, jpn_panelPresupuesto); //Se abre presupuestos
            //System.out.println("Posición X del panel presupuesto: " + jpn_panelPresupuesto.getX());
        }
        
    }//GEN-LAST:event_btn_presupuestoActionPerformed

    private void btn_calcularPresupuestoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_calcularPresupuestoActionPerformed
        Ifrm_CrearModulos ventanaCrear = new Ifrm_CrearModulos();
        dkp_principal.add(ventanaCrear);
        ventanaCrear.show();
        dkp_principal.setSize(this.getSize());
        
        try {
            ventanaCrear.setMaximum(true);
        } catch (PropertyVetoException ex) {
            Logger.getLogger(frm_principal.class.getName()).log(Level.SEVERE, null, ex);
        } 
    }//GEN-LAST:event_btn_calcularPresupuestoActionPerformed

    private void btn_calcularPresupuesto1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_calcularPresupuesto1ActionPerformed
        Ifrm_ModulosCreados ventanaCreados = new Ifrm_ModulosCreados();
        dkp_principal.add(ventanaCreados);
        ventanaCreados.show();
        dkp_principal.setSize(this.getSize());
        
        try {
            ventanaCreados.setMaximum(true);
        } catch (PropertyVetoException ex) {
            Logger.getLogger(frm_principal.class.getName()).log(Level.SEVERE, null, ex);
        } 
    }//GEN-LAST:event_btn_calcularPresupuesto1ActionPerformed

    private void btn_editarBaseDatosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_editarBaseDatosActionPerformed
        /*boolean ok = modelo.seguridad.AuthService.requireAdmin(this);
        if (!ok) return;
        */
        Ifrm_editarBaseDeDatos ventanaBaseDatos = new Ifrm_editarBaseDeDatos();
        dkp_principal.add(ventanaBaseDatos);
        ventanaBaseDatos.show();
        dkp_principal.setSize(this.getSize());

        try {
            ventanaBaseDatos.setMaximum(true);
        } catch (PropertyVetoException ex) {
            Logger.getLogger(frm_principal.class.getName()).log(Level.SEVERE, null, ex);
        } 
    }//GEN-LAST:event_btn_editarBaseDatosActionPerformed

    private void btn_usuariosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_usuariosActionPerformed
        new vista.seguridad.Dlg_GestionUsuarios(this).setVisible(true);
    }//GEN-LAST:event_btn_usuariosActionPerformed

    public static void main(String args[]) {
        
        try {
            // Aplica FlatLaf ANTES de crear cualquier componente
            UIManager.setLookAndFeel(new FlatMacLightLaf());
        } catch (UnsupportedLookAndFeelException ex) {
            ex.printStackTrace();
        }

        // Solo un bloque para lanzar la ventana principal
        java.awt.EventQueue.invokeLater(() -> {
            if (!modelo.seguridad.HardwareLock.verificarEquipo(null)) {
                System.exit(0);
            }
            if (!modelo.seguridad.AuthService.iniciarSesion(null)) {
                System.exit(0);
            }
            new frm_principal().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_baños;
    private javax.swing.JButton btn_calcularPresupuesto;
    private javax.swing.JButton btn_calcularPresupuesto1;
    private javax.swing.JButton btn_closets;
    private javax.swing.JButton btn_cocinas;
    private javax.swing.JButton btn_despieces;
    private javax.swing.JButton btn_editarBaseDatos;
    private javax.swing.JButton btn_menu;
    private javax.swing.JButton btn_presupuesto;
    private javax.swing.JButton btn_usuarios;
    private javax.swing.JDesktopPane dkp_principal;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JPanel jpn_panelDespieces;
    private javax.swing.JPanel jpn_panelMover;
    private javax.swing.JPanel jpn_panelPresupuesto;
    private java.awt.ScrollPane scrollPane1;
    // End of variables declaration//GEN-END:variables
}
