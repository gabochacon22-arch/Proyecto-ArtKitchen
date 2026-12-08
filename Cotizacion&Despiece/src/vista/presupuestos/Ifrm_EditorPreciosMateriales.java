
package vista.presupuestos;

import java.awt.Graphics;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import modelo.presupuestos.Material;
import modelo.presupuestos.MaterialCatalog;
import vista.UiUtils;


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
        
        modelo.presupuestos.GasolinaStore.load();
        refrescarPanelGasolina();
        modelo.presupuestos.GasolinaStore.load();
        modelo.presupuestos.DolarStore.load();
        refrescarPanelGasolina();
        refrescarPanelDolar();
        refrescarPanelDolar();
        jTextField1.setEditable(false);
        jTextField2.setEditable(false);
        jTextField3.setEditable(false);


        // UX: seleccionar primera celda
        SwingUtilities.invokeLater(() -> {
            tbl_materiales.clearSelection();
            tbl_materiales.setRowSelectionAllowed(true);   // sigue permitiendo seleccionar
            tbl_materiales.setColumnSelectionAllowed(false); // opcional: evita selección de columnas
            limpiarCamposParaNuevo();
        });
        UiUtils.hacerDesplazable(this);
    }
    private void refrescarPanelDolar() {
        double tc = modelo.presupuestos.DolarStore.getTipoCambio();
        jTextField3.setText(modelo.presupuestos.DolarStore.moneyCRC(tc));
    }

    
    private void refrescarPanelGasolina() {
        double sin = modelo.presupuestos.GasolinaStore.getPrecioSinIva();
        double con = modelo.presupuestos.GasolinaStore.getPrecioConIva();

        jTextField1.setText(modelo.presupuestos.GasolinaStore.moneyCRC(sin));
        jTextField2.setText(modelo.presupuestos.GasolinaStore.moneyCRC(con));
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

        jLabel5 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel(){
            private Image image;
            {
                try {
                    // Usar la ruta relativa dentro de la carpeta 'src'
                    image = ImageIO.read(getClass().getResource("/imagenes/fondoEditorMateriales.jpg"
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
        jScrollPane1 = new javax.swing.JScrollPane();
        tbl_materiales = new javax.swing.JTable();
        btn_guardar = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txt_id = new javax.swing.JTextField();
        txt_nombre = new javax.swing.JTextField();
        btn_agregar = new javax.swing.JButton();
        txt_espesor = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txt_precio = new javax.swing.JTextField();
        btn_eliminar = new javax.swing.JButton();
        btn_editar = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        btn_modificarPrecioGasolina = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        btn_modificarPrecioDolar = new javax.swing.JButton();

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Añadir nuevo material");

        setClosable(true);
        setResizable(true);
        setTitle("Editor de materiales");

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

        btn_guardar.setBackground(javax.swing.UIManager.getDefaults().getColor("ToggleButton.tab.underlineColor"));
        btn_guardar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_guardar.setForeground(new java.awt.Color(255, 255, 255));
        btn_guardar.setText("Guardar");
        btn_guardar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_guardar.addActionListener(this::btn_guardarActionPerformed);

        jPanel2.setBackground(javax.swing.UIManager.getDefaults().getColor("Tree.dropLineColor"));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Añadir nuevo material", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Arial", 1, 14), new java.awt.Color(255, 255, 255))); // NOI18N
        jPanel2.setForeground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Id material:");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Nombre:");

        btn_agregar.setText("Agregar");
        btn_agregar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_agregar.addActionListener(this::btn_agregarActionPerformed);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Espesor:");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Precio:");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btn_agregar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txt_nombre, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txt_id, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txt_espesor, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txt_precio, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(0, 0, 0))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_id, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txt_espesor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_nombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txt_precio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btn_agregar, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        btn_eliminar.setBackground(javax.swing.UIManager.getDefaults().getColor("ToggleButton.tab.underlineColor"));
        btn_eliminar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_eliminar.setForeground(new java.awt.Color(255, 255, 255));
        btn_eliminar.setText("Eliminar material");
        btn_eliminar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_eliminar.addActionListener(this::btn_eliminarActionPerformed);

        btn_editar.setBackground(javax.swing.UIManager.getDefaults().getColor("ToggleButton.tab.underlineColor"));
        btn_editar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn_editar.setForeground(new java.awt.Color(255, 255, 255));
        btn_editar.setText("Editar material");
        btn_editar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_editar.addActionListener(this::btn_editarActionPerformed);

        jPanel3.setBackground(javax.swing.UIManager.getDefaults().getColor("Tree.dropLineColor"));
        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Precio actual de la gasolina", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Arial", 1, 14), new java.awt.Color(255, 255, 255))); // NOI18N
        jPanel3.setForeground(new java.awt.Color(255, 255, 255));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Costo actual sin IVA:");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Costo actual con IVA:");

        btn_modificarPrecioGasolina.setText("Modificar Precio Gasolina");
        btn_modificarPrecioGasolina.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_modificarPrecioGasolina.addActionListener(this::btn_modificarPrecioGasolinaActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jTextField1, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 166, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(jTextField2)
                        .addContainerGap())
                    .addComponent(jLabel8)))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(btn_modificarPrecioGasolina, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jLabel8))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btn_modificarPrecioGasolina, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel4.setBackground(javax.swing.UIManager.getDefaults().getColor("Tree.dropLineColor"));
        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Precio actual del dolar", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Arial", 1, 14), new java.awt.Color(255, 255, 255))); // NOI18N
        jPanel4.setForeground(new java.awt.Color(255, 255, 255));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("Costo actual");

        btn_modificarPrecioDolar.setText("Modificar Precio Dolar");
        btn_modificarPrecioDolar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_modificarPrecioDolar.addActionListener(this::btn_modificarPrecioDolarActionPerformed);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(btn_modificarPrecioDolar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jTextField3, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.LEADING))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btn_modificarPrecioDolar, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(btn_editar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_eliminar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btn_guardar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 591, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 448, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_guardar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_eliminar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_editar))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(309, 309, 309)
                                .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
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

    private void btn_modificarPrecioGasolinaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_modificarPrecioGasolinaActionPerformed
        try {
            String actual = String.valueOf(modelo.presupuestos.GasolinaStore.getPrecioSinIva());
            String input = JOptionPane.showInputDialog(
                    this,
                    "Digite el precio SIN IVA que desea utilizar para la gasolina:",
                    actual
            );

            if (input == null) return; // canceló

            double sinIva = parseDoubleSafe(input); // ya soporta coma o punto

            if (sinIva < 0) {
                JOptionPane.showMessageDialog(this, "El precio no puede ser negativo.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            modelo.presupuestos.GasolinaStore.save(sinIva);
            refrescarPanelGasolina();

            JOptionPane.showMessageDialog(this, "Precio de gasolina actualizado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Precio inválido. Use números como 734,32 o 734.32",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "No se pudo guardar el precio:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_modificarPrecioGasolinaActionPerformed

    private void btn_modificarPrecioDolarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_modificarPrecioDolarActionPerformed
        try {
            String actual = String.valueOf(modelo.presupuestos.DolarStore.getTipoCambio());
            String input = JOptionPane.showInputDialog(
                    this,
                    "Digite el tipo de cambio (USD -> CRC).\nEj: 540,50",
                    actual
            );

            if (input == null) return; // canceló

            double tipoCambio = parseDoubleSafe(input);

            if (tipoCambio <= 0) {
                JOptionPane.showMessageDialog(this,
                        "El tipo de cambio debe ser mayor a 0.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            modelo.presupuestos.DolarStore.save(tipoCambio);
            refrescarPanelDolar();

            JOptionPane.showMessageDialog(this,
                    "Tipo de cambio actualizado.",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);

            // Si su app recalcula costos en otras pantallas cuando cambie el dólar:
            if (onSaved != null) onSaved.run();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Valor inválido. Use números como 540,50 o 540.50",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el tipo de cambio:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_modificarPrecioDolarActionPerformed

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
    private javax.swing.JButton btn_modificarPrecioDolar;
    private javax.swing.JButton btn_modificarPrecioGasolina;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTable tbl_materiales;
    private javax.swing.JTextField txt_espesor;
    private javax.swing.JTextField txt_id;
    private javax.swing.JTextField txt_nombre;
    private javax.swing.JTextField txt_precio;
    // End of variables declaration//GEN-END:variables
}
