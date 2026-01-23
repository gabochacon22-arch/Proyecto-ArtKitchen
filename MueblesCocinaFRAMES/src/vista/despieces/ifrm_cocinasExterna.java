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

public class ifrm_cocinasExterna extends javax.swing.JInternalFrame {
    private DefaultListModel<String> listModel;
    /*private ArrayList<Despieces> listaExterna;
    private ArrayList<Despieces> listaInterna;*/
    private ArrayList<Despieces> modules;
    private ArrayList<Integer> cant;
    private HashMap<String, HashMap<String, Integer>> piezasPorModulo = new HashMap<>();
    private JDesktopPane dkp_principal;
    BotonesDespieces botonDespiece = new BotonesDespieces();

    public ifrm_cocinasExterna(JDesktopPane dkp_principal) {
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
        
        /*listaExterna = new ArrayList<>();
        listaInterna = new ArrayList<>();*/
        modules = new ArrayList();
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
    //ESTO ES LA VALIDACION DE LAS CANTIDADES, AL FINAL PUEDO CAMBIARLO SI FUNCIONA EL METODO QUE ESTE DEBAJO
   /* private HashMap<String, Integer> ingresarCantidades(List<String> descripciones) {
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
    }*/
    private void inicializarPiezasPorModulo() {
        HashMap<String, Integer> moduloPuertas = new HashMap<>();
        moduloPuertas.put("Puertas", 2);
        moduloPuertas.put("Filler", 1);
        moduloPuertas.put("Decorativo", 1);
        piezasPorModulo.put("modulo p", moduloPuertas);

        HashMap<String, Integer> moduloGavetas = new HashMap<>();
        moduloGavetas.put("Frente de gaveta superior", 2);
        moduloGavetas.put("Frente de gaveta inferior", 1);
        moduloGavetas.put("Frente de gaveta interno", 1);
        moduloGavetas.put("Filler", 1);
        moduloGavetas.put("Decorativo", 1);
        piezasPorModulo.put("modulo gav", moduloGavetas);

        HashMap<String, Integer> aereoPuertas = new HashMap<>();
        aereoPuertas.put("Puertas", 2);
        aereoPuertas.put("Filler", 1);
        aereoPuertas.put("Decorativo", 1);
        piezasPorModulo.put("aereo p", aereoPuertas);

        HashMap<String, Integer> torreHornos = new HashMap<>();
        torreHornos.put("Puertas", 2);
        torreHornos.put("Frente de gaveta", 1);
        torreHornos.put("Filler", 1);
        torreHornos.put("Decorativo", 1);
        piezasPorModulo.put("Torre de hornos", torreHornos);
        
        HashMap<String, Integer> moduloRefri = new HashMap<>();
        moduloRefri.put("Puertas", 2);
        moduloRefri.put("Filler", 1);
        moduloRefri.put("Decorativo", 1);
        piezasPorModulo.put("modulo refri", moduloRefri);
        
        HashMap<String, Integer> alacenaGav = new HashMap<>();
        alacenaGav.put("Puerta", 2);
        alacenaGav.put("Puertas inferiores", 2);
        alacenaGav.put("Puerta inferior", 1);
        alacenaGav.put("Puertas superiores", 2);
        alacenaGav.put("Puerta superior", 1);
        alacenaGav.put("Frente de gaveta interno", 1);
        alacenaGav.put("Filler", 1);
        alacenaGav.put("Decorativo", 1);
        piezasPorModulo.put("alacena gav", alacenaGav);
        
        HashMap<String, Integer> moduloEsquinero = new HashMap<>();
        moduloEsquinero.put("Puertas", 1);
        moduloEsquinero.put("Frente falso", 1);
        moduloEsquinero.put("Filler", 1);
        moduloEsquinero.put("Decorativo", 1);
        piezasPorModulo.put("modulo esquinero", moduloEsquinero);
        
        HashMap<String, Integer> aereoHk_xs = new HashMap<>();
        aereoHk_xs.put("Puertas", 1);
        aereoHk_xs.put("Filler", 1);
        aereoHk_xs.put("Decorativo", 1);
        piezasPorModulo.put("modulo aereo hk_xs", aereoHk_xs);
        
        HashMap<String, Integer> aereoHf = new HashMap<>();
        aereoHf.put("Puertas", 2);
        aereoHf.put("Filler", 1);
        aereoHf.put("Decorativo", 1);
        piezasPorModulo.put("modulo hf", aereoHf);
        
        HashMap<String, Integer> especiero = new HashMap<>();
        especiero.put("Puerta", 1);
        piezasPorModulo.put("especiero", especiero);
        
        HashMap<String, Integer> aereoEsquinero = new HashMap<>();
        aereoEsquinero.put("Puertas", 1);
        aereoEsquinero.put("Frente falso", 1);
        aereoEsquinero.put("Filler", 1);
        piezasPorModulo.put("aereo esquinero", aereoEsquinero);
        
        HashMap<String, Integer> marcoAereo = new HashMap<>();
        marcoAereo.put("Puerta", 2);
        marcoAereo.put("Frente falso", 1);
        marcoAereo.put("Filler", 1);
        piezasPorModulo.put("marco aereo", marcoAereo);
        
        HashMap<String, Integer> moduloCanastasIslas = new HashMap<>();
        moduloCanastasIslas.put("Piso", 1);
        moduloCanastasIslas.put("Laterales", 2);
        moduloCanastasIslas.put("Refuerzos", 2);
        moduloCanastasIslas.put("Respaldo", 1);
        piezasPorModulo.put("modulo canastas isla", moduloCanastasIslas);
        
        HashMap<String, Integer> moduloHorno = new HashMap<>();
        moduloHorno.put("Frente falso", 1);
        piezasPorModulo.put("modulo horno", moduloHorno);
        
        HashMap<String, Integer> nichoDecorativo = new HashMap<>();
        nichoDecorativo.put("Techo/Piso", 2);
        nichoDecorativo.put("Laterales", 2);
        nichoDecorativo.put("Estante movil", 3);
        nichoDecorativo.put("Respaldo", 1);
        nichoDecorativo.put("Refuerzo", 1);
        piezasPorModulo.put("nicho decorativo", nichoDecorativo);
        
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
        
        if (texto.toLowerCase().matches(".*\\d*\\s*modulo\\s*\\d*p.*")) {
            listModel.addElement("Puertas");
            listModel.addElement("Filler");
            listModel.addElement("Decorativo");
            
        } else if (texto.toLowerCase().matches(".*\\d*\\s*modulo\\s*\\d*gav.*")) {
            listModel.addElement("Frente de gaveta superior");
            listModel.addElement("Frente de gaveta inferior");
            listModel.addElement("Frente de gaveta interno");
            listModel.addElement("Filler");
            listModel.addElement("Decorativo");
            
        } else if (texto.toLowerCase().matches(".*\\d*\\s*aereo\\s*\\d*p.*")){
            listModel.addElement("Puertas");
            listModel.addElement("Filler");
            listModel.addElement("Decorativo");
            
        } else if (texto.toLowerCase().contains("torre de hornos")){
            listModel.addElement("Puertas");
            listModel.addElement("Frente de gaveta");
            listModel.addElement("Filler");
            listModel.addElement("Decorativo");
            
        } else if (texto.toLowerCase().contains("modulo refri")){
            listModel.addElement("Puertas");
            listModel.addElement("Filler");
            listModel.addElement("Decorativo");
            
        } else if (texto.toLowerCase().matches(".*\\d*\\s*alacena\\s*\\d*gav.*")){
            listModel.addElement("Puerta");
            listModel.addElement("Puertas inferiores");
            listModel.addElement("Puerta inferior");
            listModel.addElement("Puertas superiores");
            listModel.addElement("Puerta superior");
            listModel.addElement("Frente de gaveta interno");
            listModel.addElement("Filler");
            listModel.addElement("Decorativo");
            
        } else if (texto.toLowerCase().contains("modulo esquinero")){
            listModel.addElement("Puerta");
            listModel.addElement("Frente falso");
            listModel.addElement("Filler");
            listModel.addElement("Decorativo");
            
        } else if (texto.toLowerCase().contains("aereo hk_xs")){
            listModel.addElement("Puerta");
            listModel.addElement("Filler");
            listModel.addElement("Decorativo");
            
        } else if (texto.toLowerCase().contains("aereo hf")){
            listModel.addElement("Puerta");
            listModel.addElement("Filler");
            listModel.addElement("Decorativo");
            
        } else if (texto.toLowerCase().contains("especiero")){
            listModel.addElement("Puerta");
            
        } else if (texto.toLowerCase().contains("aereo esquinero")){
            listModel.addElement("Puerta");
            listModel.addElement("Frente falso");
            listModel.addElement("Filler");
            listModel.addElement("Decorativo");
            
        } else if (texto.toLowerCase().contains("marco aereo")){
            listModel.addElement("Puerta");
            listModel.addElement("Frente falso");
            listModel.addElement("Filler");
            
        } else if (texto.toLowerCase().contains("modulo canastas isla")){
            listModel.addElement("Piso");
            listModel.addElement("Laterales");
            listModel.addElement("Refuerzos");
            listModel.addElement("Respaldo");
            
        } else if (texto.toLowerCase().contains("modulo horno")){
            listModel.addElement("Frente falso");
            
        } else if (texto.toLowerCase().matches(".*\\d*\\s*nicho decorativo.*")){
            listModel.addElement("Techo/Piso");
            listModel.addElement("Laterales");
            listModel.addElement("Estante movil");
            listModel.addElement("Respaldo");
            listModel.addElement("Refuerzo");
            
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
                    image = ImageIO.read(getClass().getResource("/Imagenes/cocinaExterior.jpg"));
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

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setTitle("Medidas Exterior de Cocina");
        setToolTipText("");
        setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        setPreferredSize(new java.awt.Dimension(1167, 716));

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
        cbx_nomModulo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-----------------A-----------------", "Aereo P", "Aereo esquinero", "Aereo hf", "Aereo hk_xs", "Alacena gav", "-----------------E-----------------", "Especiero", "-----------------M-----------------", "Marco Aereo", "Modulo Canastas Islas", "Modulo Esquinero", "Modulo Gav", "Modulo P", "Modulo Horno", "Modulo Refri", "-----------------N----------------", "Nicho Decorativo", "-----------------R-----------------", "Respaldo", "-----------------T-----------------", "Torre de hornos" }));
        cbx_nomModulo.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(0, 102, 204)));
        cbx_nomModulo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cbx_nomModulo.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbx_nomModuloItemStateChanged(evt);
            }
        });

        jLabel1.setText("<html> *Los valores en 0, se calculan <br> en la hoja de excel</html>");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(97, Short.MAX_VALUE)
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
                                .addGap(51, 51, 51)))))
                .addContainerGap(145, Short.MAX_VALUE))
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
                                .addComponent(cbx_grosor, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(20, 20, 20)
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txt_color, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(32, 32, 32)
                                .addComponent(btn_agregarModulo, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(btn_crearExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(185, Short.MAX_VALUE))))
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
        ifrm_eleccionRuta ruta = new ifrm_eleccionRuta(modules, "cocinasexternas");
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
