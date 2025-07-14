
package Vista;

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
import javax.swing.JOptionPane;


public class SeleccionMenu extends javax.swing.JFrame {

    TestExcel ex = new TestExcel();
    private javax.swing.JPopupMenu popupMenuDespieces;
    private javax.swing.JMenu submenuCocina;
    private javax.swing.JMenu submenuBaños;
    private javax.swing.JMenu submenuClosets; 
    
    public SeleccionMenu() {
        initComponents();
        this.setExtendedState(this.MAXIMIZED_BOTH);
        
        jbtn_cocinaInterior.setVisible(false);
        jbtn_cocinaExterior.setVisible(false);
        
        jbtn_bañoInterior.setVisible(false);
        jbtn_bañoExterior.setVisible(false);
        
        jbtn_closetInterior.setVisible(false);
        

        // Quitar layout para poder mover libremente
        dkp_principal.setLayout(null);
        
        jPanel1.setBounds(0, 0, this.getWidth(), jPanel1.getHeight());

        // Ajustar panel lateral
        jpn_panelMover.setBounds(-264, jPanel1.getHeight(), jpn_panelMover.getWidth(), this.getHeight() - jPanel1.getHeight());

        // Listener que arregla el bug visual del panel superior
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                jPanel1.setBounds(0, 0, getWidth(), jPanel1.getHeight());
                jpn_panelMover.setBounds(jpn_panelMover.getX(), jPanel1.getHeight(), jpn_panelMover.getWidth(), getHeight() - jPanel1.getHeight());
            }
        });
        
        // Ajustar panel lateral
        jpn_panelDespieces.setBounds(-528, jPanel1.getHeight(), jpn_panelDespieces.getWidth(), this.getHeight() - jPanel1.getHeight());
        jpn_panelPresupuesto.setBounds(-528, jPanel1.getHeight(), jpn_panelPresupuesto.getWidth(), this.getHeight() - jPanel1.getHeight());

        // Listener que arregla el bug visual del panel superior
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                jPanel1.setBounds(0, 0, getWidth(), jPanel1.getHeight());
                jpn_panelDespieces.setBounds(jpn_panelDespieces.getX(), jPanel1.getHeight(), jpn_panelDespieces.getWidth(), getHeight() - jPanel1.getHeight());
            }
        });
    
        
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
                    image = ImageIO.read(getClass().getResource("/Imagenes/Artkitchen Logo Oscuro.png"));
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
        jpn_panelDespieces = new javax.swing.JPanel();
        btn_cocinas = new javax.swing.JButton();
        btn_baños = new javax.swing.JButton();
        btn_closets = new javax.swing.JButton();
        jbtn_cocinaInterior = new javax.swing.JRadioButton();
        jbtn_cocinaExterior = new javax.swing.JRadioButton();
        jbtn_bañoInterior = new javax.swing.JRadioButton();
        jbtn_bañoExterior = new javax.swing.JRadioButton();
        jbtn_closetInterior = new javax.swing.JRadioButton();
        jpn_panelPresupuesto = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jMenuBar1 = new javax.swing.JMenuBar();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ArtKitchen");

        jPanel1.setBackground(new java.awt.Color(248, 166, 31));
        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 0, 0, new java.awt.Color(0, 0, 0)));

        btn_menu.setBackground(new java.awt.Color(248, 166, 31));
        btn_menu.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/tres_botones-removebg-preview (1).png"))); // NOI18N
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
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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
        btn_despieces.setText("Despieces");
        btn_despieces.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_despieces.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_despiecesActionPerformed(evt);
            }
        });

        btn_presupuesto.setBackground(new java.awt.Color(226, 166, 67));
        btn_presupuesto.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_presupuesto.setText("Presupuesto");
        btn_presupuesto.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_presupuesto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_presupuestoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jpn_panelMoverLayout = new javax.swing.GroupLayout(jpn_panelMover);
        jpn_panelMover.setLayout(jpn_panelMoverLayout);
        jpn_panelMoverLayout.setHorizontalGroup(
            jpn_panelMoverLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpn_panelMoverLayout.createSequentialGroup()
                .addContainerGap(42, Short.MAX_VALUE)
                .addGroup(jpn_panelMoverLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btn_presupuesto, javax.swing.GroupLayout.DEFAULT_SIZE, 130, Short.MAX_VALUE)
                    .addComponent(btn_despieces, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(42, Short.MAX_VALUE))
        );
        jpn_panelMoverLayout.setVerticalGroup(
            jpn_panelMoverLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpn_panelMoverLayout.createSequentialGroup()
                .addContainerGap(55, Short.MAX_VALUE)
                .addComponent(btn_despieces, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 83, Short.MAX_VALUE)
                .addComponent(btn_presupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(420, Short.MAX_VALUE))
        );

        jpn_panelDespieces.setBackground(new java.awt.Color(111, 111, 110));

        btn_cocinas.setBackground(new java.awt.Color(94, 94, 93));
        btn_cocinas.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btn_cocinas.setForeground(new java.awt.Color(255, 255, 255));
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
        btn_closets.setText("Closets");
        btn_closets.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_closets.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_closetsActionPerformed(evt);
            }
        });

        jbtn_cocinaInterior.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jbtn_cocinaInterior.setForeground(new java.awt.Color(255, 255, 255));
        jbtn_cocinaInterior.setText("Medida Interior");
        jbtn_cocinaInterior.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jbtn_cocinaInterior.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jbtn_cocinaInteriorActionPerformed(evt);
            }
        });

        jbtn_cocinaExterior.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jbtn_cocinaExterior.setForeground(new java.awt.Color(255, 255, 255));
        jbtn_cocinaExterior.setText("Medida Exterior");
        jbtn_cocinaExterior.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jbtn_cocinaExterior.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jbtn_cocinaExteriorActionPerformed(evt);
            }
        });

        jbtn_bañoInterior.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jbtn_bañoInterior.setForeground(new java.awt.Color(255, 255, 255));
        jbtn_bañoInterior.setText("Medida Interior");
        jbtn_bañoInterior.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jbtn_bañoInterior.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jbtn_bañoInteriorActionPerformed(evt);
            }
        });

        jbtn_bañoExterior.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jbtn_bañoExterior.setForeground(new java.awt.Color(255, 255, 255));
        jbtn_bañoExterior.setText("Medida Exterior");
        jbtn_bañoExterior.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jbtn_bañoExterior.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jbtn_bañoExteriorActionPerformed(evt);
            }
        });

        jbtn_closetInterior.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jbtn_closetInterior.setForeground(new java.awt.Color(255, 255, 255));
        jbtn_closetInterior.setText("Medida Interior");
        jbtn_closetInterior.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jbtn_closetInterior.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jbtn_closetInteriorActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jpn_panelDespiecesLayout = new javax.swing.GroupLayout(jpn_panelDespieces);
        jpn_panelDespieces.setLayout(jpn_panelDespiecesLayout);
        jpn_panelDespiecesLayout.setHorizontalGroup(
            jpn_panelDespiecesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpn_panelDespiecesLayout.createSequentialGroup()
                .addContainerGap(37, Short.MAX_VALUE)
                .addGroup(jpn_panelDespiecesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jbtn_bañoExterior, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jbtn_cocinaExterior, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jbtn_bañoInterior, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jbtn_cocinaInterior)
                    .addComponent(jbtn_closetInterior, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_cocinas, javax.swing.GroupLayout.DEFAULT_SIZE, 120, Short.MAX_VALUE)
                    .addComponent(btn_baños, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_closets, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(24, Short.MAX_VALUE))
        );
        jpn_panelDespiecesLayout.setVerticalGroup(
            jpn_panelDespiecesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpn_panelDespiecesLayout.createSequentialGroup()
                .addGap(70, 70, 70)
                .addComponent(btn_cocinas, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jbtn_cocinaInterior)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jbtn_cocinaExterior)
                .addGap(70, 70, 70)
                .addComponent(btn_baños, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jbtn_bañoInterior)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jbtn_bañoExterior)
                .addGap(70, 70, 70)
                .addComponent(btn_closets, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jbtn_closetInterior)
                .addGap(185, 185, 185))
        );

        jpn_panelPresupuesto.setBackground(new java.awt.Color(48, 48, 45));

        jButton1.setText("TestExcel");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jpn_panelPresupuestoLayout = new javax.swing.GroupLayout(jpn_panelPresupuesto);
        jpn_panelPresupuesto.setLayout(jpn_panelPresupuestoLayout);
        jpn_panelPresupuestoLayout.setHorizontalGroup(
            jpn_panelPresupuestoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpn_panelPresupuestoLayout.createSequentialGroup()
                .addGap(51, 51, 51)
                .addComponent(jButton1)
                .addContainerGap(55, Short.MAX_VALUE))
        );
        jpn_panelPresupuestoLayout.setVerticalGroup(
            jpn_panelPresupuestoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpn_panelPresupuestoLayout.createSequentialGroup()
                .addGap(147, 147, 147)
                .addComponent(jButton1)
                .addContainerGap(594, Short.MAX_VALUE))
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jpn_panelDespieces, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jpn_panelPresupuesto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 466, Short.MAX_VALUE))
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
            
            if(jpn_panelDespieces.getX() ==212){
                Animacion.Animacion.mover_izquierda(212, -264, 4, 4, jpn_panelDespieces); //Por si el panel secundario está abierto, se vuelve a cerrar apretando de nuevo el boton
                jbtn_cocinaInterior.setVisible(false);
                jbtn_cocinaExterior.setVisible(false);
                
                jbtn_bañoInterior.setVisible(false);
                jbtn_bañoExterior.setVisible(false);
                
                jbtn_closetInterior.setVisible(false);
                
            } 
            if (jpn_panelPresupuesto.getX()==212){
                Animacion.Animacion.mover_izquierda(160, -264, 4, 4, jpn_panelPresupuesto); //Oculta panel prespuesto en caso de volver apretar el boton
            }
        }else{
            Animacion.Animacion.mover_derecha(-264, 0, 2, 2, jpn_panelMover);
        }
    }//GEN-LAST:event_btn_menuActionPerformed

    private void btn_despiecesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_despiecesActionPerformed
        int posicion = jpn_panelDespieces.getX();
        
        if(jpn_panelPresupuesto.getX() ==212){ //Cierra el panel de presupuesto en caso de estar abierto en despieces
            Animacion.Animacion.mover_izquierda(212, -264, 4, 4, jpn_panelPresupuesto);
            jbtn_cocinaInterior.setVisible(false);
            jbtn_cocinaExterior.setVisible(false);
            jbtn_bañoInterior.setVisible(false);
            jbtn_bañoExterior.setVisible(false);
            jbtn_closetInterior.setVisible(false);
        }
        
        if(posicion > -1){
            Animacion.Animacion.mover_izquierda(160, -264, 4, 4, jpn_panelDespieces); //Se oculta despieces
            jbtn_cocinaInterior.setVisible(false);
            jbtn_cocinaExterior.setVisible(false);
            jbtn_bañoInterior.setVisible(false);
            jbtn_bañoExterior.setVisible(false);
            jbtn_closetInterior.setVisible(false);
        }else{
            Animacion.Animacion.mover_derecha(-264, 215, 4, 4, jpn_panelDespieces); //Se abre despieces 
        }
    }//GEN-LAST:event_btn_despiecesActionPerformed

    private void btn_cocinasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_cocinasActionPerformed
        boolean opcionesCocinasMostradas = false;

        if (!opcionesCocinasMostradas) {
            // Acción cuando se presiona la primera vez
            opcionesCocinasMostradas = true;
            jbtn_cocinaInterior.setVisible(true);
            jbtn_cocinaExterior.setVisible(true);
        } else {
            // Acción cuando se presiona otra vez
            System.out.println("Segunda vez: ocultar opciones");
            opcionesCocinasMostradas = false;
            jbtn_cocinaInterior.setVisible(false);
            jbtn_cocinaExterior.setVisible(false);
        }
    }//GEN-LAST:event_btn_cocinasActionPerformed

    private void btn_bañosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_bañosActionPerformed
        boolean opcionesCocinasMostradas = false;

        if (!opcionesCocinasMostradas) {
            // Acción cuando se presiona la primera vez
            opcionesCocinasMostradas = true;
            jbtn_bañoInterior.setVisible(true);
            jbtn_bañoExterior.setVisible(true);
        } else {
            // Acción cuando se presiona otra vez
            System.out.println("Segunda vez: ocultar opciones");
            opcionesCocinasMostradas = false;
            jbtn_bañoInterior.setVisible(false);
            jbtn_bañoExterior.setVisible(false);
        }
    }//GEN-LAST:event_btn_bañosActionPerformed

    private void btn_closetsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_closetsActionPerformed
        boolean opcionesCocinasMostradas = false;

        if (!opcionesCocinasMostradas) {
            // Acción cuando se presiona la primera vez
            opcionesCocinasMostradas = true;
            jbtn_closetInterior.setVisible(true);
        } else {
            // Acción cuando se presiona otra vez
            System.out.println("Segunda vez: ocultar opciones");
            opcionesCocinasMostradas = false;
            jbtn_closetInterior.setVisible(false);
        }
    }//GEN-LAST:event_btn_closetsActionPerformed

    private void jbtn_cocinaInteriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jbtn_cocinaInteriorActionPerformed
        cocinasInternas ventanaCocinaInterna = new cocinasInternas();
        dkp_principal.add(ventanaCocinaInterna);
        ventanaCocinaInterna.show();
        dkp_principal.setSize(this.getSize());
        
        try {
            ventanaCocinaInterna.setMaximum(true);
        } catch (PropertyVetoException ex) {
            Logger.getLogger(SeleccionMenu.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jbtn_cocinaInteriorActionPerformed

    private void jbtn_cocinaExteriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jbtn_cocinaExteriorActionPerformed
        cocinasExternas ventanaCocinaExterna = new cocinasExternas();
        dkp_principal.add(ventanaCocinaExterna);
        ventanaCocinaExterna.show();
        dkp_principal.setSize(this.getSize());
        try {
            ventanaCocinaExterna.setMaximum(true);
        } catch (PropertyVetoException ex) {
            Logger.getLogger(SeleccionMenu.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jbtn_cocinaExteriorActionPerformed

    private void jbtn_bañoInteriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jbtn_bañoInteriorActionPerformed
        bañosInternas ventanaBañoInterna = new bañosInternas();
        dkp_principal.add(ventanaBañoInterna);
        ventanaBañoInterna.show();
        dkp_principal.setSize(this.getSize());
        
        try {
            ventanaBañoInterna.setMaximum(true);
        } catch (PropertyVetoException ex) {
            Logger.getLogger(SeleccionMenu.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jbtn_bañoInteriorActionPerformed

    private void jbtn_bañoExteriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jbtn_bañoExteriorActionPerformed
        bañosExternas ventanaBañoExterna = new bañosExternas();
        dkp_principal.add(ventanaBañoExterna);
        ventanaBañoExterna.show();
        dkp_principal.setSize(this.getSize());
        
        try {
            ventanaBañoExterna.setMaximum(true);
        } catch (PropertyVetoException ex) {
            Logger.getLogger(SeleccionMenu.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jbtn_bañoExteriorActionPerformed

    private void jbtn_closetInteriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jbtn_closetInteriorActionPerformed
        closetsInternas ventanaClosetsInternos = new closetsInternas();
        dkp_principal.add(ventanaClosetsInternos);
        ventanaClosetsInternos.show();
        dkp_principal.setSize(this.getSize());
        
        try {
            ventanaClosetsInternos.setMaximum(true);
        } catch (PropertyVetoException ex) {
            Logger.getLogger(SeleccionMenu.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jbtn_closetInteriorActionPerformed

    private void btn_presupuestoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_presupuestoActionPerformed
        int posicion = jpn_panelPresupuesto.getX();
        
        if(jpn_panelDespieces.getX() ==212){ //Cierra el panel de despieces en caso de estar abierto en presupuesto
            Animacion.Animacion.mover_izquierda(212, -264, 4, 4, jpn_panelDespieces);
            jbtn_cocinaInterior.setVisible(false);
            jbtn_cocinaExterior.setVisible(false);
            jbtn_bañoInterior.setVisible(false);
            jbtn_bañoExterior.setVisible(false);
            jbtn_closetInterior.setVisible(false);
        }
        
        if(posicion > -1){
            Animacion.Animacion.mover_izquierda(160, -264, 4, 4, jpn_panelPresupuesto); //Se oculta presupuestos
        }else{
            Animacion.Animacion.mover_derecha(-264, 215, 4, 4, jpn_panelPresupuesto); //Se abre presupuestos
        }
        
    }//GEN-LAST:event_btn_presupuestoActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed

        TestExceeel test = new TestExceeel();
        dkp_principal.add(test);
        test.show();
        dkp_principal.setSize(this.getSize());
    }//GEN-LAST:event_jButton1ActionPerformed

    
    public static void main(String args[]) {
        
        try {
            // Aplica FlatLaf ANTES de crear cualquier componente
            UIManager.setLookAndFeel(new FlatMacLightLaf());
        } catch (UnsupportedLookAndFeelException ex) {
            ex.printStackTrace();
        }

        // Solo un bloque para lanzar la ventana principal
        java.awt.EventQueue.invokeLater(() -> {
            new SeleccionMenu().setVisible(true);
        });
    }

    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_baños;
    private javax.swing.JButton btn_closets;
    private javax.swing.JButton btn_cocinas;
    private javax.swing.JButton btn_despieces;
    private javax.swing.JButton btn_menu;
    private javax.swing.JButton btn_presupuesto;
    private javax.swing.JDesktopPane dkp_principal;
    private javax.swing.JButton jButton1;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JRadioButton jbtn_bañoExterior;
    private javax.swing.JRadioButton jbtn_bañoInterior;
    private javax.swing.JRadioButton jbtn_closetInterior;
    private javax.swing.JRadioButton jbtn_cocinaExterior;
    private javax.swing.JRadioButton jbtn_cocinaInterior;
    private javax.swing.JPanel jpn_panelDespieces;
    private javax.swing.JPanel jpn_panelMover;
    private javax.swing.JPanel jpn_panelPresupuesto;
    private java.awt.ScrollPane scrollPane1;
    // End of variables declaration//GEN-END:variables

}
