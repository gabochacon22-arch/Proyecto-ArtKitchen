package vista.despieces;

import archivoManager.BotonesDespieces;
import modelo.despieces.Despieces;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.beans.PropertyVetoException;
import java.io.IOException;
import javax.swing.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import vista.ifrm_eleccionRuta;
import modelo.despieces.ReglasModulos;
import vista.UiUtils;

public class ifrm_closetsInternas extends javax.swing.JInternalFrame {

    private DefaultListModel<String> listModel;
    private ArrayList<Despieces> modules;
    /*private ArrayList<Despieces> listaInterna;
    private ArrayList<Despieces> listaExterna;*/
    private ArrayList<Integer> cant;
    private HashMap<String, HashMap<String, Integer>> piezasPorModulo = new HashMap<>();
    private JDesktopPane dkp_principal;
    BotonesDespieces botonDespieces = new BotonesDespieces();
    

    public ifrm_closetsInternas(JDesktopPane dkp_principal) {
        initComponents();
        this.dkp_principal = dkp_principal;
        txt_ancho.setBackground(new Color(0, 0, 0, 0));
        txt_altura.setBackground(new Color(0, 0, 0, 0));
        txt_profundidad.setBackground(new Color(0, 0, 0, 0));
        txt_color.setBackground(new Color(0, 0, 0, 0));
        cbx_nomModulo.setBackground(new Color(0, 0, 0, 0));
        
        aplicarPlaceholder(txt_ancho, "222...");
        aplicarPlaceholder(txt_altura, "540...");
        aplicarPlaceholder(txt_profundidad, "100...");
        aplicarPlaceholder(txt_color, "Alaska...");
        
        UiUtils.aplicarEstiloTarjeta(jPanel2, 22, 215); // Panel izquierdo (medidas)
        UiUtils.aplicarEstiloTarjeta(jPanel3, 22, 215); // Panel izquierdo (medidas)
        UiUtils.aplicarEstiloTarjeta(jPanel4, 22, 215); // Panel izquierdo (medidas)
        
        SwingUtilities.invokeLater(() -> getRootPane().requestFocusInWindow());
        
        /*listaInterna = new ArrayList<>();
        listaExterna = new ArrayList<>();*/
        modules = new ArrayList<>();
        inicializarPiezasPorModulo();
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
        UiUtils.hacerDesplazable(this);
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
    
    /*private HashMap<String, Integer> ingresarCantidades(List<String> descripciones) {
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
                        JOptionPane.showMessageDialog(null, "No puede agregar numeros negativos." +"\n"+  "Por favor, agregue un numero igual o superior a 0.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "Ingrese un número válido.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
        return cantidades;
    }*/
    
    private void inicializarPiezasPorModulo() {
        HashMap<String, Integer> colgador = new HashMap<>();
        colgador.put("Piso/Techo", 2);
        colgador.put("Laterales", 2);
        colgador.put("Lateral/Interno", 1);
        colgador.put("Refuerzos", 2);
        colgador.put("Estante movil", 3);
        colgador.put("Rodapie", 1);
        piezasPorModulo.put("colgador", colgador);

        HashMap<String, Integer> closetGav = new HashMap<>();
        closetGav.put("Piso/Techo", 2);
        closetGav.put("Laterales", 2);
        closetGav.put("Refuerzos", 2);
        closetGav.put("Estante movil", 2);
        closetGav.put("Fondo de gaveta", 3);
        closetGav.put("Laterales de gaveta", 6);
        closetGav.put("F/A", 3);
        closetGav.put("F/A cortado", 3);
        closetGav.put("Frente de gaveta", 3);
        closetGav.put("Filler", 1);
        closetGav.put("Rodapie", 1);
        piezasPorModulo.put("closet gav", closetGav);

        HashMap<String, Integer> closet = new HashMap<>();
        closet.put("Techo/Piso", 2);
        closet.put("Lateral", 2);
        closet.put("Estantes Fijos", 1);
        closet.put("Estantes movil", 2);
        closet.put("Lateral divisor", 1);
        closet.put("Refuerzos", 2);
        closet.put("Fondo de gaveta", 3);
        closet.put("Lateral de gaveta", 6);
        closet.put("F/A", 3);
        closet.put("F/A cortado", 3);
        closet.put("Frente de gaveta", 3);
        closet.put("Filler", 1);
        closet.put("Rodapie", 1);
        closet.put("Rodapie lado", 1);
        piezasPorModulo.put("closet", closet);

        HashMap<String, Integer> maletero = new HashMap<>();
        maletero.put("Piso/Techo", 2);
        maletero.put("Puertas", 2);
        maletero.put("Estantes fijos", 2);
        maletero.put("Laterales", 2);
        maletero.put("Puerta", 1);
        maletero.put("Filler", 1);
        maletero.put("Decorativo", 1);
        piezasPorModulo.put("maletero", maletero);
        
        HashMap<String, Integer> zapatera = new HashMap<>();
        zapatera.put("Piso/Techo", 2);
        zapatera.put("Laterales", 2);
        zapatera.put("Estante movil", 8);
        zapatera.put("Refuerzos", 2);
        zapatera.put("Rodapie", 1);
        zapatera.put("Rodapie lado", 1);
        zapatera.put("Filler", 1);
        zapatera.put("Decorativo", 1);
        piezasPorModulo.put("zapatera", zapatera);
        
        HashMap<String, Integer> gavetero = new HashMap<>();
        gavetero.put("Techo pasado", 1);
        gavetero.put("Piso", 1);
        gavetero.put("Laterales", 2);
        gavetero.put("Refuerzos", 2);
        gavetero.put("Fondo de gaveta", 3);
        gavetero.put("Lateral de gaveta", 2);
        gavetero.put("F/A", 1);
        gavetero.put("F/A cortado", 1);
        gavetero.put("Frente de gaveta", 2);
        gavetero.put("Rodapie", 1);
        gavetero.put("Filler", 1);
        gavetero.put("Decorativo", 1);
        piezasPorModulo.put("gavetero", gavetero);
        
        HashMap<String, Integer> coqueta = new HashMap<>();
        coqueta.put("Piso", 1);
        coqueta.put("Laterales", 2);
        coqueta.put("Refuerzos", 4);
        coqueta.put("Fondo de gaveta", 3);
        coqueta.put("Lateral de gaveta", 2);
        coqueta.put("F/A", 2);
        coqueta.put("F/A cortado", 2);
        coqueta.put("Frente de gaveta", 2);
        coqueta.put("Sobre", 1);
        piezasPorModulo.put("coqueta", coqueta);

    }

    private HashMap<String, Integer> obtenerCantidadesAutomaticas(String nombreModulo, List<String> descripciones) {
        String buscado = nombreModulo.toLowerCase().trim();
        HashMap<String, Integer> config = piezasPorModulo.get(buscado);

        if (config == null) {
            for (String clave : piezasPorModulo.keySet()) {
                if (buscado.contains(clave.toLowerCase())) {
                    config = piezasPorModulo.get(clave);
                    break;
                }
            }
        }
        if (config == null) return null;

        HashMap<String, Integer> resultado = new HashMap<>();
        for (String descripcion : descripciones) {
            int cantidad = config.getOrDefault(descripcion, 0);
            // Se incluye aunque la base sea 0 si luego ajustarCantidades la actualiza
            resultado.put(descripcion, cantidad);
        }
        return resultado;
    }
    
    private void actualizarLista(){
        String texto = cbx_nomModulo.getEditor().getItem().toString().toLowerCase().trim();
        listModel.clear();
        
        
        if (texto.toLowerCase().contains("colgador")){
            listModel.addElement("Piso/Techo");
            listModel.addElement("Laterales");
            listModel.addElement("Lateral/Interno");
            listModel.addElement("Refuerzos");
            listModel.addElement("Estante movil");
            listModel.addElement("Rodapie");
            
        } else if (texto.toLowerCase().matches(".*\\d*\\s*closet\\s*\\d*gav.*")){
            listModel.addElement("Piso/Techo");
            listModel.addElement("Laterales");
            listModel.addElement("Refuerzos");
            listModel.addElement("Estante movil");
            listModel.addElement("Fondo de gaveta");
            listModel.addElement("Laterales de gaveta");
            listModel.addElement("F/A");
            listModel.addElement("F/A cortado");
            listModel.addElement("Frente de gaveta");
            listModel.addElement("Filler");
            listModel.addElement("Rodapie");
        
        } else if(texto.toLowerCase().matches(".*\\d*\\s*closet.*")){
            listModel.addElement("Techo/Piso");
            listModel.addElement("Lateral");
            listModel.addElement("Estantes Fijos");
            listModel.addElement("Estantes movil");
            listModel.addElement("Lateral divisor");
            listModel.addElement("Refuerzos");
            listModel.addElement("Fondo de gaveta");
            listModel.addElement("Lateral de gaveta");
            listModel.addElement("F/A");
            listModel.addElement("F/A cortado");
            listModel.addElement("Frente de gaveta");
            listModel.addElement("Filler");
            listModel.addElement("Rodapie");
            listModel.addElement("Rodapie lado");
         
        
        } else if (texto.toLowerCase().matches("maletero")){
            listModel.addElement("Piso/Techo");
            listModel.addElement("Puertas");
            listModel.addElement("Estantes fijos");
            listModel.addElement("Laterales");
            listModel.addElement("Puerta");
            listModel.addElement("Filler");
            listModel.addElement("Decorativos");
        
        } else if(texto.toLowerCase().matches("zapatera")){
            listModel.addElement("Piso/Techo");
            listModel.addElement("Laterales");
            listModel.addElement("Estante movil");
            listModel.addElement("Refuerzos");
            listModel.addElement("Rodapie");
            listModel.addElement("Rodapie lado");
            listModel.addElement("Filler");
            listModel.addElement("Decorativos");
        
        } else if (texto.toLowerCase().matches("gavetero")){
            listModel.addElement("Techo pasado");
            listModel.addElement("Piso");
            listModel.addElement("Laterales");
            listModel.addElement("Refuerzos");
            listModel.addElement("Fondo de gaveta");
            listModel.addElement("Lateral de gaveta");
            listModel.addElement("F/A");
            listModel.addElement("F/A cortado");
            listModel.addElement("Frente de gaveta");
            listModel.addElement("Rodapie");
            listModel.addElement("Filler");
            listModel.addElement("Decorativo");
        
        } else if (texto.toLowerCase().matches("coqueta")){
            listModel.addElement("Piso");
            listModel.addElement("Laterales");
            listModel.addElement("Refuerzos");
            listModel.addElement("Fondo de gaveta");
            listModel.addElement("Lateral de gaveta");
            listModel.addElement("F/A");
            listModel.addElement("F/A cortado");
            listModel.addElement("Frente de gaveta");
            listModel.addElement("Sobre");
        
        } else {
            listModel.addElement("No hay coincidencias");
        }          
    }

    private void agregarModulo() {
        try {
            // Obtener y validar nombre del módulo
            String modulo = cbx_nomModulo.getEditor().getItem().toString().trim();
            if (modulo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre del módulo es obligatorio.");
                return;
            }

            // CAMBIO 1: reemplaza todo el bloque de descripcionUsuario, Pattern y Matcher
            String moduloBase = ReglasModulos.obtenerModuloBase(modulo);
            int cantidadExtraida = ReglasModulos.extraerCantidad(modulo, -1);

            // Obtener medidas
            int ancho = Integer.parseInt(txt_ancho.getText().trim());
            int altura = Integer.parseInt(txt_altura.getText().trim());
            int profundidad = Integer.parseInt(txt_profundidad.getText().trim());

            int riel = 0;

            // Obtener color y grosor
            String color = txt_color.getText().trim();
            String grosor = cbx_grosor.getSelectedItem().toString();

            // Validar opciones seleccionadas
            List<String> opcionesSeleccionadas = listOpciones.getSelectedValuesList();
            if (opcionesSeleccionadas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Seleccione al menos una descripción.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Validar límite de módulos
            if (modules.size() >= 30) {
                JOptionPane.showMessageDialog(this, "Se ha alcanzado el máximo de 30 módulos.");
                return;
            }

            // Obtener cantidades automáticas
            HashMap<String, Integer> cantidades = obtenerCantidadesAutomaticas(moduloBase, opcionesSeleccionadas);
            if (cantidades == null || cantidades.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No se encontraron cantidades automáticas para este módulo.");
                return;
            }

            // CAMBIO 2: reemplaza todo el bloque de piezasBase / piezasFinal / putAll
            if (cantidadExtraida > 0) {
                ReglasModulos.ajustarCantidades(moduloBase, cantidadExtraida, cantidades);
            }
            cantidades.entrySet().removeIf(e -> e.getValue() <= 0);

            // Crear y guardar el objeto Despieces
            Despieces despiece = new Despieces(modulo, grosor, color, ancho, altura, profundidad, riel, opcionesSeleccionadas, cantidades);
            despiece.setCantidades(cantidades);

            modules.add(despiece);

            JOptionPane.showMessageDialog(this, "Módulo agregado. Total de módulos: " + modules.size());

            // Limpiar campos
            txt_ancho.setText("");
            txt_altura.setText("");
            txt_profundidad.setText("");
            listOpciones.clearSelection();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "Ingrese valores numéricos válidos para las medidas.", "Advertencia", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error inesperado: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }    
   @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 =  new javax.swing.JPanel() {
            private Image image;
            {
                try {
                    // Usar la ruta relativa dentro de la carpeta 'src'
                    image = ImageIO.read(getClass().getResource("/Imagenes/closet.jpg"));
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
        btn_crearExcel = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txt_ancho = new javax.swing.JTextField();
        txt_altura = new javax.swing.JTextField();
        txt_profundidad = new javax.swing.JTextField();
        cbx_riel = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        cbx_nomModulo = new javax.swing.JComboBox<>();
        jPanel3 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        listOpciones = new javax.swing.JList<>();
        jPanel4 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        txt_color = new javax.swing.JTextField();
        cbx_grosor = new javax.swing.JComboBox<>();
        btn_agregarModulo = new javax.swing.JButton();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setTitle("Medidas Internas de Closets");

        jPanel1.setForeground(new java.awt.Color(255, 255, 255));

        btn_crearExcel.setBackground(javax.swing.UIManager.getDefaults().getColor("Actions.Green"));
        btn_crearExcel.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        btn_crearExcel.setForeground(new java.awt.Color(255, 255, 255));
        btn_crearExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/excel.png"))); // NOI18N
        btn_crearExcel.setText("<html>Crear<br> Excel</html>");
        btn_crearExcel.setToolTipText("");
        btn_crearExcel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        btn_crearExcel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_crearExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_crearExcelActionPerformed(evt);
            }
        });

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText(".");

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/arrow-diagonal-24.png"))); // NOI18N
        jLabel7.setText("Profundidad del mueble:");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/arrowUp.png"))); // NOI18N
        jLabel6.setText("Altura del mueble (mm):");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/arrowRight.png"))); // NOI18N
        jLabel5.setText("Ancho del mueble (mm):");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/box-32.png"))); // NOI18N
        jLabel2.setText("Nombre del módulo:");

        txt_ancho.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txt_ancho.setForeground(new java.awt.Color(255, 255, 255));
        txt_ancho.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        txt_altura.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txt_altura.setForeground(new java.awt.Color(255, 255, 255));
        txt_altura.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        txt_profundidad.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txt_profundidad.setForeground(new java.awt.Color(255, 255, 255));
        txt_profundidad.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        cbx_riel.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "500", "450", "400", "350" }));
        cbx_riel.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/railway-32.png"))); // NOI18N
        jLabel10.setText("Tamaño del riel:");

        cbx_nomModulo.setEditable(true);
        cbx_nomModulo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-----------------C-----------------", "Closet", "Closet Colgador", "Closet Gav", "Coqueta", "-----------------G-----------------", "Gavetero", "-----------------M----------------", "Maletero", "-----------------Z-----------------", "Zapatera" }));
        cbx_nomModulo.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(0, 102, 204)));
        cbx_nomModulo.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 329, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel7))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txt_profundidad, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txt_altura, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addGap(18, 18, 18)
                                .addComponent(txt_ancho, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 48, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbx_riel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(cbx_nomModulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbx_nomModulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txt_ancho, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 51, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txt_altura, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 52, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txt_profundidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(3, 3, 3)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbx_riel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10))
                .addContainerGap())
        );

        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel8.setText("Descripción PZ");

        listOpciones.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jScrollPane3.setViewportView(listOpciones);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(75, 75, 75)
                        .addComponent(jLabel8))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 264, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(8, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 228, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/profundidad.png"))); // NOI18N
        jLabel3.setText("Grosor de la tapeta:");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/painting-32.png"))); // NOI18N
        jLabel4.setText("Color de la tapeta:");

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/info-32.png"))); // NOI18N
        jLabel1.setText("<html>Los valores en 0, se calculan <br> en la hoja de excel</html>");

        txt_color.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txt_color.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        cbx_grosor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Delgada", "Gruesa" }));
        cbx_grosor.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        btn_agregarModulo.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btn_agregarModulo.setText("<html><center>Añadir modulo<br>a despiezar</center></html> ");
        btn_agregarModulo.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btn_agregarModulo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_agregarModuloActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(cbx_grosor, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel3)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txt_color, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4)))))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap(28, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btn_agregarModulo, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(28, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbx_grosor, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txt_color, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btn_agregarModulo, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(45, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(17, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(183, 183, 183)
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 17, Short.MAX_VALUE)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 17, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btn_crearExcel)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(63, 63, 63)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel9)
                            .addComponent(btn_crearExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_crearExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_crearExcelActionPerformed
        ifrm_eleccionRuta ruta = new ifrm_eleccionRuta(modules, "closetsInternas");
        dkp_principal.add(ruta);
        ruta.setVisible(true);

        try {
            ruta.setSelected(true);
        } catch (PropertyVetoException ex) {
            ex.printStackTrace();
        }
    }//GEN-LAST:event_btn_crearExcelActionPerformed

    private void btn_agregarModuloActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_agregarModuloActionPerformed
        agregarModulo();
    }//GEN-LAST:event_btn_agregarModuloActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_agregarModulo;
    private javax.swing.JButton btn_crearExcel;
    private javax.swing.JComboBox<String> cbx_grosor;
    private javax.swing.JComboBox<String> cbx_nomModulo;
    private javax.swing.JComboBox<String> cbx_riel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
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
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JList<String> listOpciones;
    private javax.swing.JTextField txt_altura;
    private javax.swing.JTextField txt_ancho;
    private javax.swing.JTextField txt_color;
    private javax.swing.JTextField txt_profundidad;
    // End of variables declaration//GEN-END:variables
}
