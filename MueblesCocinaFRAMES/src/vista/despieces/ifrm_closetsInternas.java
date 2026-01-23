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
        
        btn_crearExcel.setText(null);
        btn_crearExcel.setOpaque(false); // No relleno opaco
        btn_crearExcel.setContentAreaFilled(false); // No fondo
        btn_crearExcel.setBorderPainted(false); // Sin borde
        btn_crearExcel.setFocusPainted(false);
        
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
                    campo.setForeground(Color.WHITE); // Color normal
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
        for (String clave : piezasPorModulo.keySet()) {
            if (nombreModulo.toLowerCase().contains(clave.toLowerCase())) {
                HashMap<String, Integer> config = piezasPorModulo.get(clave);
                HashMap<String, Integer> resultado = new HashMap<>();
                for (String descripcion : descripciones) {
                    Integer cantidad = config.getOrDefault(descripcion, 0);
                    if (cantidad > 0) {
                        resultado.put(descripcion, cantidad);
                    }
                }
                return resultado;
            }
        }
        return null; // No se encontró coincidencia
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

            // Detectar si el nombre contiene un número de puertas (ej: "modulo 2p")
            String descripcionUsuario = cbx_nomModulo.getSelectedItem().toString().toLowerCase().trim();
            String moduloBase = descripcionUsuario;
            int puertasExtraidas = -1;

            Pattern patron = Pattern.compile("(modulo)\\s*(\\d+)p");
            Matcher matcher = patron.matcher(descripcionUsuario);
            if (matcher.find()) {
                moduloBase = matcher.group(1) + " p"; // Resultado: "modulo p"
                puertasExtraidas = Integer.parseInt(matcher.group(2)); // Resultado: número de puertas
            }

            // Obtener medidas
            int ancho = Integer.parseInt(txt_ancho.getText().trim());
            int altura = Integer.parseInt(txt_altura.getText().trim());
            int profundidad = Integer.parseInt(txt_profundidad.getText().trim());

            // Validar riel
            Object selectedRiel = cbx_riel.getSelectedItem();
            int riel = 0;
            if (selectedRiel != null) {
                try {
                    riel = Integer.parseInt(selectedRiel.toString());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Valor de riel no válido. Por favor, seleccione un número.");
                    return;
                }
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione un valor para el riel.");
                return;
            }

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

            // Ajustar cantidades si es un módulo con puertas dinámicas
            HashMap<String, Integer> piezasBase = piezasPorModulo.get(moduloBase);
            if (piezasBase != null) {
                HashMap<String, Integer> piezasFinal = new HashMap<>(piezasBase);
                if (puertasExtraidas > 0 && moduloBase.equals("modulo p")) {
                    piezasFinal.put("Puertas", puertasExtraidas);
                }
                cantidades.putAll(piezasFinal); // Mezclar con las cantidades automáticas
            }

            // Crear y guardar el objeto Despieces
            Despieces despiece = new Despieces(modulo, grosor, color, ancho, altura, profundidad, riel, opcionesSeleccionadas, cantidades);
            despiece.setCantidades(cantidades); // Asignar cantidades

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
        jLabel9 = new javax.swing.JLabel();
        cbx_nomModulo = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        cbx_riel = new javax.swing.JComboBox<>();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setTitle("Medidas Internas de Closets");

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
        txt_altura.setForeground(new java.awt.Color(255, 255, 255));
        txt_altura.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        txt_ancho.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txt_ancho.setForeground(new java.awt.Color(255, 255, 255));
        txt_ancho.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)));

        txt_profundidad.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txt_profundidad.setForeground(new java.awt.Color(255, 255, 255));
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

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText(".");

        cbx_nomModulo.setEditable(true);
        cbx_nomModulo.setForeground(new java.awt.Color(255, 255, 255));
        cbx_nomModulo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-----------------C-----------------", "Closet", "Closet Colgador", "Closet Gav", "Coqueta", "-----------------G-----------------", "Gavetero", "-----------------M----------------", "Maletero", "-----------------Z-----------------", "Zapatera" }));
        cbx_nomModulo.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(0, 102, 204)));
        cbx_nomModulo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cbx_nomModulo.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbx_nomModuloItemStateChanged(evt);
            }
        });

        jLabel1.setText("<html> *Los valores en 0, se calculan <br> en la hoja de excel</html>");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Tamaño del riel:");

        cbx_riel.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "500", "450", "400", "350" }));
        cbx_riel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(37, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cbx_nomModulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(2, 2, 2))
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
                            .addComponent(txt_profundidad, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(40, 40, 40)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(35, 35, 35)
                                .addComponent(jLabel8))
                            .addComponent(jScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 207, Short.MAX_VALUE)
                            .addComponent(btn_crearExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                        .addGap(43, 43, 43)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txt_color)
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btn_agregarModulo, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(cbx_grosor, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(51, 51, 51))
                            .addComponent(cbx_riel, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel10))))
                .addContainerGap(82, Short.MAX_VALUE))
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
                        .addComponent(jLabel9)
                        .addGap(277, 277, 277))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(jLabel3))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btn_crearExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(cbx_grosor, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(20, 20, 20)
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txt_color, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(32, 32, 32)
                                .addComponent(btn_agregarModulo, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel10)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbx_riel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap(24, Short.MAX_VALUE))))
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
        ifrm_eleccionRuta ruta = new ifrm_eleccionRuta(modules, "closetsinternas");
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
    private javax.swing.JScrollPane jScrollPane;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JList<String> listOpciones;
    private javax.swing.JTextField txt_altura;
    private javax.swing.JTextField txt_ancho;
    private javax.swing.JTextField txt_color;
    private javax.swing.JTextField txt_profundidad;
    // End of variables declaration//GEN-END:variables
}
