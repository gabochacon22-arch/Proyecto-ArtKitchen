package vista.despieces;

import modelo.despieces.Despieces;
import archivoManager.BotonesDespieces;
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

public class ifrm_cocinasInternas extends javax.swing.JInternalFrame {
    private DefaultListModel<String> listModel;
    /*private ArrayList<Despieces> listaInterna;
    private ArrayList<Despieces> listaExterna;*/
    private ArrayList<Despieces> modules;
    private ArrayList<Integer> cant;
    private HashMap<String, HashMap<String, Integer>> piezasPorModulo = new HashMap<>();
    private JDesktopPane dkp_principal;
    BotonesDespieces botonDespiece = new BotonesDespieces();
   
    public ifrm_cocinasInternas(JDesktopPane dkp_principal) {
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
        moduloPuertas.put("Piso", 1);
        moduloPuertas.put("Laterales", 2);
        moduloPuertas.put("Estante movil", 1);
        moduloPuertas.put("Estante movil con respaldo", 1);
        moduloPuertas.put("Refuerzos", 2); //con fregadero lleva 4 refuerzos
        moduloPuertas.put("Respaldo", 1);
        piezasPorModulo.put("modulo p", moduloPuertas);

        HashMap<String, Integer> moduloGavetas = new HashMap<>();
        moduloGavetas.put("Piso", 1);
        moduloGavetas.put("Laterales", 2);
        moduloGavetas.put("Refuerzos", 4);
        moduloGavetas.put("Fondo de gaveta", 3); //y si son 2 gavetas, 2 
        moduloGavetas.put("F/A baja", 2); 
        moduloGavetas.put("F/A alta", 1); //2 si es 2gavetas
        moduloGavetas.put("Estante movil", 0);
        moduloGavetas.put("Estante movil con respaldo", 0);
        moduloGavetas.put("Estante fijo", 0);
        moduloGavetas.put("Estante fijo con respaldo", 0);
        moduloGavetas.put("Respaldo", 0);
        piezasPorModulo.put("modulo gav", moduloGavetas);

        HashMap<String, Integer> aereoPuertas = new HashMap<>();
        aereoPuertas.put("Estante fijo superior", 1);
        aereoPuertas.put("Estante fijo gola", 1);
        aereoPuertas.put("Estante fijo con tipon", 1);
        aereoPuertas.put("Laterales", 2);
        aereoPuertas.put("Estante movil", 2);
        aereoPuertas.put("Respaldo", 1);
        aereoPuertas.put("Refuerzos", 4);
        piezasPorModulo.put("modulo aereo", aereoPuertas);

        HashMap<String, Integer> torreHornos = new HashMap<>();
        torreHornos.put("Techo/piso", 2);
        torreHornos.put("Laterales", 2);
        torreHornos.put("Estante movil", 2);
        torreHornos.put("Estante movil con respaldo", 2);
        torreHornos.put("Estante fijo", 1);
        torreHornos.put("Estante fijo con respaldo", 1);
        torreHornos.put("Respaldo", 1);
        torreHornos.put("Refuerzos", 2);
        torreHornos.put("Fondo de gaveta", 1);
        torreHornos.put("F/A alta", 1);
        piezasPorModulo.put("Torre de hornos", torreHornos);
        
        HashMap<String, Integer> moduloRefri = new HashMap<>();
        moduloRefri.put("Estante fijo con tipon", 2);
        moduloRefri.put("Estante fijo", 1);
        moduloRefri.put("Laterales", 2);
        moduloRefri.put("Respaldo", 1);
        moduloRefri.put("Estante movil", 1);
        piezasPorModulo.put("modulo refri", moduloRefri);
        
        HashMap<String, Integer> alacenaGav = new HashMap<>();
        alacenaGav.put("Techo/Piso", 2);
        alacenaGav.put("Piso", 1);
        alacenaGav.put("Laterales", 2);
        alacenaGav.put("Estante movil", 1);
        alacenaGav.put("Estante movil con respaldo", 1);
        alacenaGav.put("Estante fijo", 1);
        alacenaGav.put("Estante fijo con respaldo", 1);
        alacenaGav.put("Refuerzos", 2);
        alacenaGav.put("Respaldo", 1);
        alacenaGav.put("Fondo de gaveta", 3);
        alacenaGav.put("Lateral de gaveta", 6);
        alacenaGav.put("F/A", 3);
        alacenaGav.put("F/A cortado", 3);
        piezasPorModulo.put("alacena gav", alacenaGav);
        
        HashMap<String, Integer> alacena = new HashMap<>();
        alacena.put("Techo/Piso", 2);
        alacena.put("Laterales", 2);
        alacena.put("Estante movil", 2);
        alacena.put("Estante Fijo", 1);
        alacena.put("Respaldo", 1);
        piezasPorModulo.put("alacena", alacena);

        // Módulo esquinero recto
        HashMap<String, Integer> modEsquinero = new HashMap<>();
        modEsquinero.put("Piso", 1);
        modEsquinero.put("Laterales", 2);
        modEsquinero.put("Estante movil", 1);
        modEsquinero.put("Refuerzos", 4);
        modEsquinero.put("Filler bisagra", 1);
        modEsquinero.put("Respaldo", 1);
        piezasPorModulo.put("modulo esquinero recto", modEsquinero);

        // Aéreo HK_XS
        HashMap<String, Integer> aereoHKXS = new HashMap<>();
        aereoHKXS.put("Estante fijo superior", 1);
        aereoHKXS.put("Estante fijo gola", 1);
        aereoHKXS.put("Laterales", 2);
        aereoHKXS.put("Estante movil", 2);
        aereoHKXS.put("Respaldo", 1);
        piezasPorModulo.put("aereo hk_xs", aereoHKXS);

        // Aéreo HF
        HashMap<String, Integer> aereoHF = new HashMap<>();
        aereoHF.put("Estante fijo superior", 1);
        aereoHF.put("Estante fijo gola", 1);
        aereoHF.put("Laterales", 2);
        aereoHF.put("Estante movil", 2);
        aereoHF.put("Respaldo", 1);
        piezasPorModulo.put("aereo hf", aereoHF);

        // Especiero
        HashMap<String, Integer> especiero = new HashMap<>();
        especiero.put("Piso", 1);
        especiero.put("Laterales", 2);
        especiero.put("Refuerzos", 4);
        especiero.put("Fondo de gaveta", 2);
        especiero.put("F/A bajo", 1);
        especiero.put("F/A alto", 1);
        especiero.put("Respaldo", 1);
        piezasPorModulo.put("especiero", especiero);

        // Aéreo esquinero
        HashMap<String, Integer> aereoEsquinero = new HashMap<>();
        aereoEsquinero.put("Estantes fijo", 2);
        aereoEsquinero.put("Laterales", 2);
        aereoEsquinero.put("Estante movil", 1);
        aereoEsquinero.put("Respaldo", 1);
        aereoEsquinero.put("Filler bisagra", 1);
        aereoEsquinero.put("Frente falso", 1);
        piezasPorModulo.put("aereo esquinero", aereoEsquinero);

        // Marco aéreo
        HashMap<String, Integer> marcoAereo = new HashMap<>();
        marcoAereo.put("Estante fijo", 2);
        marcoAereo.put("Laterales", 2);
        marcoAereo.put("Respaldo", 1);
        piezasPorModulo.put("marco aereo", marcoAereo);

        // Módulo horno
        HashMap<String, Integer> moduloHorno = new HashMap<>();
        moduloHorno.put("Piso", 1);
        moduloHorno.put("Laterales", 2);
        moduloHorno.put("Refuerzos", 4);
        moduloHorno.put("Respaldo", 1);
        piezasPorModulo.put("modulo horno", moduloHorno);

        // Módulo lava platos
        HashMap<String, Integer> moduloLava = new HashMap<>();
        moduloLava.put("Tapa", 1);
        piezasPorModulo.put("modulo lava platos", moduloLava);

        // Refuerzo refri
        HashMap<String, Integer> refri = new HashMap<>();
        refri.put("Techo/piso", 2);
        refri.put("Laterales", 2);
        refri.put("Estante fijo", 2);
        piezasPorModulo.put("refuerzo refri", refri);

        // Refuerzo de piedra
        HashMap<String, Integer> piedra = new HashMap<>();
        piedra.put("Refuerzo", 1);
        piezasPorModulo.put("refuerzo de piedra", piedra);
        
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
        
        if (texto.matches(".*\\d*\\s*modulo\\s*\\d*p.*")) {
            listModel.addElement("Piso");
            listModel.addElement("Laterales");
            listModel.addElement("Estante movil");
            listModel.addElement("Estante movil con respaldo");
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
                    image = ImageIO.read(getClass().getResource("/Imagenes/cocinaInterior.jpg"));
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
        setTitle("Medidas Interior de Cocina");
        setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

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
        cbx_nomModulo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-----------------A-----------------", "Aereo esquinero", "Aereo hf", "Aereo hk_xs", "Alacena ", "Alacena Gav", "-----------------E-----------------", "Especiero", "-----------------M-----------------", "Marco Aereo", "Modulo Aereo", "Modulo Esquinero Recto", "Modulo Gav", "Modulo Lava Platos", "Modulo P", "Modulo Horno", "Modulo Refri", "-----------------R-----------------", "Refuerzo Refri", "Refuerzo de Piedra", "-----------------T-----------------", "Torre de hornos" }));
        cbx_nomModulo.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(0, 102, 204)));
        cbx_nomModulo.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        cbx_nomModulo.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbx_nomModuloItemStateChanged(evt);
            }
        });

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
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(cbx_nomModulo, javax.swing.GroupLayout.PREFERRED_SIZE, 208, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel5))
                                .addGap(18, 18, 18)
                                .addComponent(txt_ancho, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 48, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbx_riel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbx_nomModulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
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
                .addContainerGap(48, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(183, 183, 183)
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 48, Short.MAX_VALUE)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 48, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btn_crearExcel)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(46, Short.MAX_VALUE))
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
        ifrm_eleccionRuta ruta = new ifrm_eleccionRuta(modules, "cocinasinternas");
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