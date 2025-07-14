package Vista;

import Modelo.Despieces;
import ArchivoManager.BotonesDespieces;
import java.awt.Color;
import java.awt.Font;
import javax.swing.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class cocinasInternas extends javax.swing.JInternalFrame {
    private DefaultListModel<String> listModel;
    private ArrayList<Despieces> modules;
    private ArrayList<Integer> cant;
    
    BotonesDespieces botonDespiece = new BotonesDespieces();
   
    public cocinasInternas() {
        initComponents();
        txt_ancho.setBackground(new Color(0, 0, 0, 0));
        txt_altura.setBackground(new Color(0, 0, 0, 0));
        txt_profundidad.setBackground(new Color(0, 0, 0, 0));
        txt_color.setBackground(new Color(0, 0, 0, 0));
        cbx_nomModulo.setBackground(new Color(0, 0, 0, 0));
        
        aplicarPlaceholder(txt_ancho, "222...");
        aplicarPlaceholder(txt_altura, "540...");
        aplicarPlaceholder(txt_profundidad, "100...");
        aplicarPlaceholder(txt_color, "Alaska...");
        
        btn_crearExcel.setText(null);
        btn_crearExcel.setOpaque(false); // No relleno opaco
        btn_crearExcel.setContentAreaFilled(false); // No fondo
        btn_crearExcel.setBorderPainted(false); // Sin borde
        btn_crearExcel.setFocusPainted(false);
        
        SwingUtilities.invokeLater(() -> getRootPane().requestFocusInWindow());
        
        modules = new ArrayList<>();
        
        // Inicializar el modelo del JList
        listModel = new DefaultListModel<>();
        listOpciones.setModel(listModel);
        cant = new ArrayList<>();
        
        listModel.addElement("Seleccione una opción");

        // Permitir seleccionar/deseleccionar con un solo clic y capturar cantidad
        listOpciones.setSelectionModel(new DefaultListSelectionModel() {
            @Override
            public void setSelectionInterval(int index0, int index1) {
                if (isSelectedIndex(index0)) {
                    removeSelectionInterval(index0, index1);
                } else {
                    try {
                        while (index0 >= cant.size()) {
                            cant.add(0);
                        }
                        addSelectionInterval(index0, index1);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(null, "Ingrese un número válido.");
                    }
                }
            }
        });

        // Agregar listener para actualizar la lista cuando se escribe en el campo de texto
        ((JTextField) cbx_nomModulo.getEditor().getEditorComponent()).getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarLista();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarLista();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarLista();
            }
        });
    }
    
    private void aplicarPlaceholder(javax.swing.JTextField campo, String textoPlaceholder) {
        Color placeholderColor = new Color(200, 200, 200); // Gris clarito

        // Fuentes
        Font fontNormal = campo.getFont().deriveFont(Font.PLAIN); // Fuente normal
        Font fontBold = campo.getFont().deriveFont(Font.BOLD);    // Fuente en negrita

        // Se coloca el placeholder inicialmente
        campo.setText(textoPlaceholder);
        campo.setForeground(placeholderColor);
        campo.setFont(fontNormal); // Aplica fuente sin negrita

        //Se agrega un FocusListener para reaccionar cuando el campo recibe o pierde el click del usuario
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            
            //Metodo para que cuando el usuario hace click en él
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (campo.getText().equals(textoPlaceholder)) {
                    campo.setText(""); //borra el placeholder
                    campo.setForeground(Color.BLACK); // Color normal
                    campo.setFont(fontBold);
                }
            }
            
            //Método para que cuando el usuario hace clic en otro lugar)
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (campo.getText().isEmpty()) { //si no se escribe nada
                    campo.setText(textoPlaceholder); //se vuelve a poner el texto del placeholder
                    campo.setForeground(placeholderColor); //y cambia el color a gris
                }
            }
        });        
    }
    
    private HashMap<String, Integer> ingresarCantidades(List<String> descripciones) {
    HashMap<String, Integer> cantidades = new HashMap<>();

        for (String descripcion : descripciones) {
            boolean cantidadValida = false;
            int cantidad = 0;

            while (!cantidadValida) {
                String input = JOptionPane.showInputDialog("Ingrese la cantidad para: " + descripcion);
                if (input == null) return null; // Cancelar la acción si el usuario presiona "Cancelar"
                try {
                    cantidad = Integer.parseInt(input);
                    if (cantidad > 0) {
                        cantidadValida = true;
                        cantidades.put(descripcion, cantidad);
                    } else {
                        JOptionPane.showMessageDialog(null, "Ingrese un número mayor que 0.");
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "Ingrese un número válido.");
                }
            }
        }
        return cantidades;
    }

    
    private void actualizarLista(){
        String texto = cbx_nomModulo.getEditor().getItem().toString().toLowerCase().trim();
        listModel.clear();
        
        if (texto.matches(".*\\d*\\s*modulo\\s*\\d*p.*")) {
            listModel.addElement("Piso");
            listModel.addElement("Laterales");
            listModel.addElement("Estante movil");
            listModel.addElement("Refuerzos");
            listModel.addElement("Respaldo");
            listModel.addElement("Fondo de gaveta");
            
          
        } else if (texto.toLowerCase().matches(".*\\d*\\s*modulo\\s*\\d*gav.*")) {
            listModel.addElement("Piso");
            listModel.addElement("Laterales");
            listModel.addElement("Refuerzos");
            listModel.addElement("Fondo de gaveta");
            listModel.addElement("F/A baja");
            listModel.addElement("F/A alta");
            listModel.addElement("Estante movil");
            listModel.addElement("Estante movil con respaldo");
            listModel.addElement("Estante fijo");
            listModel.addElement("Estante fijo con respaldo");
            listModel.addElement("Respaldo");  

        } else if (texto.toLowerCase().contains("modulo aereo")){
            listModel.addElement("Estante fijo superior");
            listModel.addElement("Estante fijo gola");
            listModel.addElement("Estante fijo con tipon");
            listModel.addElement("Laterales");
            listModel.addElement("Estante movil");
            listModel.addElement("Respaldo");
            listModel.addElement("Refuerzos");
            
        } else if (texto.toLowerCase().contains("torre de hornos")){
            listModel.addElement("Techo/Piso");
            listModel.addElement("Laterales");
            listModel.addElement("Estante movil");
            listModel.addElement("Estante movil con respaldo");
            listModel.addElement("Estante fijo");
            listModel.addElement("Estante fijo con respaldo");
            listModel.addElement("Respaldo");
            listModel.addElement("Refuerzos");
            listModel.addElement("Fondo de gaveta");
            listModel.addElement("F/A alta");
            
        } else if (texto.toLowerCase().contains("modulo refri")){
            listModel.addElement("Estante fijo con tipon");
            listModel.addElement("Estante fijo");
            listModel.addElement("Laterales");
            listModel.addElement("Respaldo");
            listModel.addElement("Estante movil");
        
        } else if (texto.toLowerCase().matches(".*\\d*\\s*alacena\\s*\\d*gav.*")) {
            listModel.addElement("Techo/piso");
            listModel.addElement("Piso");
            listModel.addElement("Laterales");
           listModel.addElement("Estante movil");
            listModel.addElement("Estante movil con respaldo");
            listModel.addElement("Estante fijo");
            listModel.addElement("Estante fijo con respaldo");
            
            listModel.addElement("Refuerzos");
           listModel.addElement("Respaldo");
            listModel.addElement("Fondo de gaveta");
            listModel.addElement("Lateral de gaveta");
            listModel.addElement("F/A");
            listModel.addElement("F/A cortado");
            
            
        } else if (texto.toLowerCase().contains("alacena")) {
            listModel.addElement("Techo/Piso");
            listModel.addElement("Laterales");
            listModel.addElement("Estante movil");
            listModel.addElement("Estante Fijo");
            listModel.addElement("Respaldo");
            
        } else if (texto.toLowerCase().contains("modulo esquinero recto")){
            listModel.addElement("Piso");
            listModel.addElement("Laterales");
            listModel.addElement("Estante movil");
            listModel.addElement("Refuerzos");
            listModel.addElement("Filler bisagra");
            listModel.addElement("Respaldo");
            
        } else if (texto.toLowerCase().contains("aereo hk_xs")){
            listModel.addElement("Estante fijo superior");
            listModel.addElement("Estante fijo gola");
            listModel.addElement("Laterales");
            listModel.addElement("Estante movil");
            listModel.addElement("Respaldo");

        } else if (texto.toLowerCase().contains("aereo hf")){
            listModel.addElement("Estante fijo superior");
            listModel.addElement("Estante fijo gola");
            listModel.addElement("Laterales");
            listModel.addElement("Estante movil");
            listModel.addElement("Respaldo");
                
        } else if (texto.toLowerCase().contains("especiero")){
            listModel.addElement("Piso");
            listModel.addElement("Laterales");
            listModel.addElement("Refuerzos");
            listModel.addElement("Fondo de gaveta");
            listModel.addElement("F/A bajo");
            listModel.addElement("F/A alto");
            listModel.addElement("Respaldo");
            
        } else if (texto.toLowerCase().contains("aereo esquinero")){
            listModel.addElement("Estantes fijo");
            listModel.addElement("Laterales");
            listModel.addElement("Estante movil");
            listModel.addElement("Respaldo");
            listModel.addElement("Filler bisagra");
            listModel.addElement("Frente falso");
            
        } else if (texto.toLowerCase().contains("marco aereo")){
            listModel.addElement("Estante fijo");
            listModel.addElement("Laterales");
            listModel.addElement("Respaldo");
            
        } else if (texto.toLowerCase().contains("modulo horno")){
            listModel.addElement("Piso");
            listModel.addElement("Laterales");
            listModel.addElement("Refuerzos");
            listModel.addElement("Respaldo");
            
        } else if (texto.toLowerCase().contains("modulo lava platos")){
            listModel.addElement("Tapa");
            
        } else if (texto.toLowerCase().contains("refuerzo refri")){
            listModel.addElement("Techo/piso");
            listModel.addElement("Laterales");
            listModel.addElement("Estante fijo");
            
        } else if (texto.toLowerCase().contains("refuerzo de piedra")){
            listModel.addElement("Refuerzo");
        
        } else {
            listModel.addElement("No hay coincidencias");
        }
    }
    private void agregarModulo() {
        try {
            String modulo = cbx_nomModulo.getEditor().getItem().toString().trim();
            int ancho = Integer.parseInt(txt_ancho.getText().trim());
            int altura = Integer.parseInt(txt_altura.getText().trim());
            int profundidad = Integer.parseInt(txt_profundidad.getText().trim());
            Object selectedRiel = cbx_riel.getSelectedItem();
            int riel = 0;  
            
            if (selectedRiel != null) {
                try {
                    riel = Integer.parseInt(selectedRiel.toString()); // Convierte a entero
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Valor de riel no válido. Por favor, seleccione un número.");
                    return;
                }
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione un valor para el riel.");
                return;
            }
            String color = txt_color.getText().trim();
            String grosor = cbx_grosor.getSelectedItem().toString();
            List<String> opcionesSeleccionadas = listOpciones.getSelectedValuesList();

            if (modulo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre del módulo es obligatorio.");
                return;
            }
            if (opcionesSeleccionadas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Seleccione al menos una descripción.");
                return;
            }
            if (modules.size() >= 30) {
                JOptionPane.showMessageDialog(this, "Se ha alcanzado el máximo de 30 módulos.");
                return;
            }

            //Esto es para que salga la ventana de cantidad
            HashMap<String, Integer> cantidades = ingresarCantidades(opcionesSeleccionadas);
            if (cantidades == null) return;

            Despieces despiece = new Despieces(modulo, grosor, color, ancho, altura, profundidad, riel, opcionesSeleccionadas, cantidades);
            despiece.setCantidades(cantidades); // Asignar las cantidades al módulo
            modules.add(despiece);

            JOptionPane.showMessageDialog(this, "Módulo agregado. Total de módulos: " + modules.size());

            // Limpiar campos
            txt_ancho.setText("");
            txt_altura.setText("");
            txt_profundidad.setText("");
            listOpciones.clearSelection();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese valores numéricos válidos para las medidas.");
        }
    }
        
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 =  new javax.swing.JPanel() {
            private java.awt.Image image;

            {
                try {
                    // Cargar la imagen desde la URL
                    image = javax.imageio.ImageIO.read(new java.net.URL("https://img.freepik.com/fotos-premium/superficie-madera-sobre-fondo-borroso-cocina-apartamento_77211-1138.jpg"));
                } catch (java.io.IOException e) {
                    e.printStackTrace();
                }
            }

            @Override
            protected void paintComponent(java.awt.Graphics g) {
                super.paintComponent(g);
                if (image != null) {
                    // Dibujar la imagen escalada para llenar todo el JPanel
                    g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txt_color = new javax.swing.JTextField();
        txt_altura = new javax.swing.JTextField();
        txt_ancho = new javax.swing.JTextField();
        txt_profundidad = new javax.swing.JTextField();
        btn_crearExcel = new javax.swing.JButton();
        cbx_grosor = new javax.swing.JComboBox<>();
        jScrollPane = new javax.swing.JScrollPane();
        jScrollPane2 = new javax.swing.JScrollPane();
        listOpciones = new javax.swing.JList<>();
        btn_agregarModulo = new javax.swing.JButton();
        cbx_nomModulo = new javax.swing.JComboBox<>();
        cbx_riel = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setTitle("Medidas Interior de Cocina");
        setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jPanel1.setForeground(new java.awt.Color(255, 255, 255));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Nombre del módulo:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Grosor de la tapeta:");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Color de la tapeta:");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Ancho del mueble (mm):");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Altura del mueble (mm):");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Profunidad del mueble (mm):");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Descripción PZ");

        txt_color.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txt_color.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        txt_altura.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txt_altura.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        txt_ancho.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txt_ancho.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        txt_profundidad.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txt_profundidad.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        btn_crearExcel.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        btn_crearExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/crear excel.png"))); // NOI18N
        btn_crearExcel.setBorder(null);
        btn_crearExcel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_crearExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_crearExcelActionPerformed(evt);
            }
        });

        cbx_grosor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Delgada", "Gruesa" }));
        cbx_grosor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        listOpciones.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jScrollPane2.setViewportView(listOpciones);

        jScrollPane.setViewportView(jScrollPane2);

        btn_agregarModulo.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btn_agregarModulo.setText("<html><center>Añadir modulo<br>extra</center></html> ");
        btn_agregarModulo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_agregarModulo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_agregarModuloActionPerformed(evt);
            }
        });

        cbx_nomModulo.setEditable(true);
        cbx_nomModulo.setMaximumRowCount(22);
        cbx_nomModulo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-----------------A-----------------", "Aereo esquinero", "Aereo hf", "Aereo hk_xs", "Alacena ", "Alacena Gav", "-----------------E-----------------", "Especiero", "-----------------M-----------------", "Marco Aereo", "Modulo Aereo", "Modulo Esquinero Recto", "Modulo Gav", "Modulo Lava Platos", "Modulo P", "Modulo Horno", "Modulo Refri", "-----------------R-----------------", "Refuerzo Refri", "Refuerzo de Piedra", "-----------------T-----------------", "Torre de hornos" }));
        cbx_nomModulo.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 1, 1, 1, new java.awt.Color(0, 0, 0)));
        cbx_nomModulo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cbx_nomModulo.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbx_nomModuloItemStateChanged(evt);
            }
        });

        cbx_riel.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "500", "450", "400", "350" }));
        cbx_riel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("Tamaño del riel:");

        jLabel1.setText("*Los valores en 0, se calculan");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(36, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cbx_nomModulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addGap(18, 18, 18)
                        .addComponent(txt_ancho, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addComponent(jLabel6)
                            .addGap(18, 18, 18)
                            .addComponent(txt_altura, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addGap(18, 18, 18))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addGap(36, 36, 36)))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(txt_profundidad, javax.swing.GroupLayout.DEFAULT_SIZE, 133, Short.MAX_VALUE)
                                .addComponent(cbx_riel, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 40, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addContainerGap(392, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btn_crearExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(35, 35, 35)
                                .addComponent(jLabel8))
                            .addComponent(jScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 207, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 40, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txt_color)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btn_agregarModulo, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap())
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(cbx_grosor, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(126, 126, 126))))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(cbx_nomModulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txt_ancho, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txt_altura, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(txt_profundidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cbx_riel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel9)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(jLabel3))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(cbx_grosor, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(20, 20, 20)
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txt_color, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(32, 32, 32)
                                .addComponent(btn_agregarModulo, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(jScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(52, 52, 52)
                .addComponent(btn_crearExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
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

    private void btn_crearExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_crearExcelActionPerformed
        botonDespiece.cocinasInternasCSV(modules);
    }//GEN-LAST:event_btn_crearExcelActionPerformed

    private void btn_agregarModuloActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_agregarModuloActionPerformed
        agregarModulo();
    }//GEN-LAST:event_btn_agregarModuloActionPerformed

    private void cbx_nomModuloItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbx_nomModuloItemStateChanged
        if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            String seleccionado = (String) cbx_nomModulo.getSelectedItem();

            // Si el usuario selecciona un encabezado se anula la selección
            if (seleccionado != null && seleccionado.startsWith("-----") || seleccionado.startsWith("Seleccione")) {
                SwingUtilities.invokeLater(() -> cbx_nomModulo.setSelectedIndex(-1));
                UIManager.getLookAndFeel().provideErrorFeedback(cbx_nomModulo); // Sonido de error opcional
            }
        }
    }//GEN-LAST:event_cbx_nomModuloItemStateChanged

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_agregarModulo;
    private javax.swing.JButton btn_crearExcel;
    private javax.swing.JComboBox<String> cbx_grosor;
    private javax.swing.JComboBox<String> cbx_nomModulo;
    private javax.swing.JComboBox<String> cbx_riel;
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
    private javax.swing.JScrollPane jScrollPane;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JList<String> listOpciones;
    private javax.swing.JTextField txt_altura;
    private javax.swing.JTextField txt_ancho;
    private javax.swing.JTextField txt_color;
    private javax.swing.JTextField txt_profundidad;
    // End of variables declaration//GEN-END:variables
}