package Vista;

import Modelo.Despieces;
import javax.swing.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class cocinasExternas extends javax.swing.JInternalFrame {
    private DefaultListModel<String> listModel;
    private ArrayList<Despieces> modules;
    //private HashMap<String, HashMap<String, Integer>> cantidadesPorModulo;
    private ArrayList<Integer> cant;
    
   /* private class ModuleEntry{
        String modulo;
        int ancho, altura, profundidad;
        List<String> descripciones;
        String grosor, color;
        HashMap<String, Integer> cantidades;
        
        public ModuleEntry(String modulo, int ancho, int altura, int profundidad, List<String> descripciones, String grosor, String color){
            this.modulo = modulo;
            this.ancho = ancho;
            this.altura = altura;
            this.profundidad = profundidad;
            this.descripciones = descripciones;
            this.grosor = grosor;
            this.color = color;
        }
    }*/
    
    public cocinasExternas() {
        initComponents();
        
        modules = new ArrayList<>();
        //cantidadesPorModulo = new HashMap<>();

       // Inicializar el modelo del JList
        listModel = new DefaultListModel<>();
        listOpciones.setModel(listModel);
        cant = new ArrayList<>();
        
        listModel.addElement("Seleccione una opción");
        
        // Permitir seleccionar/deseleccionar con un solo clic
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
            listModel.addElement("Fondo de gaveta");
            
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
            listModel.addElement("Piso");
            listModel.addElement("Laterales");
            listModel.addElement("Estante movil");
            listModel.addElement("Respaldo");
            listModel.addElement("Refuerzo");
            
        } else {
            listModel.addElement("No hay coincidencias");
        }
    }  
    private void agregarModulo(){
        try{
            String modulo = cbx_nomModulo.getEditor().getItem().toString().trim();
            int ancho = Integer.parseInt(txt_ancho.getText().trim());
            int altura = Integer.parseInt(txt_altura.getText().trim());
            int profundidad = Integer.parseInt(txt_profundidad.getText().trim());
            String color = txt_color.getText().trim();
            String grosor = cbx_grosor.getSelectedItem().toString();
            List<String> opcionesSeleccionadas = listOpciones.getSelectedValuesList();
            int riel = 0;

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
                
                JOptionPane.showMessageDialog(this, "Modulo agregado. Total de módulos: " + modules.size());
                txt_ancho.setText("");
                txt_altura.setText("");
                txt_profundidad.setText("");
                listOpciones.clearSelection();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese valores numéricos válidos para las medidas.");
        }
    }
    
    private void generarCSV() {
        // Nombre del archivo CSV
        String archivoCSV = "Medidas_CocinaExterior.csv";
        int item = 1;
        char letra = 'A';
       
        try (FileWriter writer = new FileWriter(archivoCSV)) {
            writer.append("Medidas en mm; Cantos a Tapetear; Modulo; Detalles de pieza; Detalles de Tapeta; Color Tapeta\n");
            writer.append("ITEM; Largo mm; Ancho mm; Cant; L; L; A; A; Modulo; DESCRIPCION PZ; Tapeta Grosor; Color Tapeta\n");
            for (Despieces me: modules){
                boolean primeraFilaModulo = true;
            
                for(String descripcion : me.getDescripcion()){
                    
                    int largoModulo = 0;
                    int anchoModulo = 0;
                    String modName = me.getModulo();
                    
                    //Los if's & else's para calcular las medidas del despiece de los muebles 
                    if (modName.toLowerCase().matches("modulo\\s*\\d*p.*")) {        
                        if (descripcion.equalsIgnoreCase("Puertas")) {
                            largoModulo = 0;
                            anchoModulo = (me.getAncho() - 6) / 2;
                        } else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = me.getAltura() + 100;
                            anchoModulo = 80;
                        } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                            largoModulo = me.getAltura() + 100; 
                            anchoModulo = me.getProfundidad() + 20;
                        }
                    }
                    if (modName.toLowerCase().matches("modulo\\s*\\d*gav.*")) {        
                        if (descripcion.equalsIgnoreCase("Frente de gaveta superior")) {
                            largoModulo = 0;
                            anchoModulo = me.getAncho() -3;
                        } else if (descripcion.equalsIgnoreCase("Frente de gaveta inferior")) {
                            largoModulo = 0;
                            anchoModulo = me.getAncho() -3;
                        } else if (descripcion.equalsIgnoreCase("Frente de gaveta interno")) {
                            largoModulo = 0;
                            anchoModulo = me.getAncho() -36-6;
                        } else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = me.getAltura() + 100;
                            anchoModulo = 80;
                        } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                            largoModulo = me.getAltura() + 100; 
                            anchoModulo = me.getProfundidad() + 20;
                        }
                    }
                    if (modName.toLowerCase().matches(".*\\d*\\s*aereo\\s*\\d*p.*")) {
                        if (descripcion.equalsIgnoreCase("Puertas")) {
                            largoModulo = 0;
                            anchoModulo = (me.getAncho() - 6) / 2;
                        } else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = me.getAltura();
                            anchoModulo = 80;
                        } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                            largoModulo = me.getAltura(); 
                            anchoModulo = me.getProfundidad() + 20;
                        }
                    }

                    if (modName.toLowerCase().contains("torre de hornos")) {   
                        if (descripcion.equalsIgnoreCase("Puertas")) {
                            largoModulo = 0;
                            anchoModulo = (me.getAncho() - 6) / 2;
                        } else if (descripcion.equalsIgnoreCase("Frente de gaveta")) {
                            largoModulo = 0;
                            anchoModulo = me.getAncho()-3;
                        } else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = me.getAltura() + 100;
                            anchoModulo = 80;
                        } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                            largoModulo = me.getAltura() + 100; 
                            anchoModulo = me.getProfundidad() + 20;
                        }
                     }

                    if (modName.toLowerCase().contains("modulo refri")) {
                        if(descripcion.equalsIgnoreCase("Puertas")){
                            largoModulo = 0;
                            anchoModulo = (me.getAncho() - 6) / 2;
                        } else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = me.getAltura() + 100;
                            anchoModulo = 80;
                        } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                            largoModulo = me.getAltura() + 100; 
                            anchoModulo = me.getProfundidad() + 20;
                        }
                    }


                    if(modName.toLowerCase().matches( ".*\\d*\\s*alacena\\s*\\d*gav.*")){
                        if(descripcion.equalsIgnoreCase("Puerta")){
                            largoModulo = 0;
                            anchoModulo = (me.getAncho() - 6) / 2;
                        } else  if(descripcion.equalsIgnoreCase("Puertas inferiores")){
                            largoModulo = 0;
                            anchoModulo = (me.getAncho()-6)/2;
                        } else if (descripcion.equalsIgnoreCase("Puertas inferior")){
                            largoModulo = 0;
                            anchoModulo = me.getAncho()-3;   
                        } else if(descripcion.equalsIgnoreCase("Puertas superiores")){
                            largoModulo = 0;
                            anchoModulo = (me.getAncho()-6)/2;
                        } else if (descripcion.equalsIgnoreCase("Puertas superior")){
                            largoModulo = 0;
                            anchoModulo =  me.getAncho()-3;
                        } else if (descripcion.equalsIgnoreCase("Frente de gaveta interno")) {
                            largoModulo = 0;
                            anchoModulo = me.getAncho() -36-6;
                        } else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = me.getAltura() + 100;
                            anchoModulo = 80;
                        } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                            largoModulo = me.getAltura() + 100; 
                            anchoModulo = me.getProfundidad() + 20;
                        } 
                    }

                    //Mismas medidas de modulo puertas
                    if(modName.toLowerCase().contains("modulo esquinero")){
                        if (descripcion.equalsIgnoreCase("Puerta")) {
                            largoModulo = 0;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Frente falso")) {
                            largoModulo = 0 ;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = 0;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 5;
                        }   
                    }
                    //estante fijo con gola
                    if(modName.toLowerCase().contains("aereo hk_xs")){
                        if (descripcion.equalsIgnoreCase("Puerta")) {
                            largoModulo = 0;
                            anchoModulo = (me.getAncho()-6)/2;
                        } else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = me.getAltura();
                            anchoModulo = 80;
                        } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                            largoModulo = me.getAltura();
                            anchoModulo = me.getProfundidad() +20;
                        } 
                    }
                    //estante fijo con gola
                    if(modName.toLowerCase().contains("aereo hf")){
                        if (descripcion.equalsIgnoreCase("Puerta")) {
                            largoModulo = 0;
                            anchoModulo = (me.getAncho()-6)/2;
                        } else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = me.getAltura();
                            anchoModulo = 80;
                        } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                            largoModulo = me.getAltura();
                            anchoModulo = me.getProfundidad() +20;
                        }  
                    }
                    //mismo de gavetas
                    if(modName.toLowerCase().contains("especiero")){
                        if (descripcion.equalsIgnoreCase("Puerta")) {
                            largoModulo = 0;
                            anchoModulo = me.getAncho()-3;
                        } else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = me.getAltura();
                            anchoModulo = 80;
                        } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                            largoModulo = me.getAltura();
                            anchoModulo = me.getProfundidad() +20;
                        }  
                    }

                    if(modName.toLowerCase().contains("aereo esquinero")){
                        if (descripcion.equalsIgnoreCase("Puerta")) {
                            largoModulo = me.getAltura()-2;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Frente falso")) {
                            largoModulo = 0 ;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = 0;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 5;
                        }
                    }

                    if(modName.toLowerCase().contains("marco aereo")){
                        if(descripcion.equalsIgnoreCase("Puerta")){
                            largoModulo = me.getAltura()-2;
                            anchoModulo = me.getAncho()-3;
                        } else if (descripcion.equalsIgnoreCase("Frente falso")) {
                            largoModulo = me.getAltura()-2;
                            anchoModulo = me.getAncho()-3;
                        } else if (descripcion.equalsIgnoreCase("Filler")){
                            largoModulo = me.getAltura();
                            anchoModulo = 80;
                        }
                    }

                    if(modName.toLowerCase().contains("modulo canastas isla")){
                        if(descripcion.equalsIgnoreCase("piso")){
                            largoModulo = me.getAncho(); 
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("laterales")){
                            largoModulo = me.getAltura()-18;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Refuerzos")){
                            largoModulo = me.getAncho()-36;
                            anchoModulo = 100;
                        } else if (descripcion.equalsIgnoreCase("Respaldo")){
                            largoModulo = me.getAltura()-36;
                            anchoModulo = me.getAncho()-36;
                        }
                    }

                    if(modName.toLowerCase().contains("modulo horno")){
                        if(descripcion.equalsIgnoreCase("Frente Falso")){
                            largoModulo = me.getAncho()-3;
                            anchoModulo = 0;
                        } 
                    }
                    if(modName.toLowerCase().matches(".*\\d*\\s*nicho decorativo.*")){
                        if(descripcion.equalsIgnoreCase("Piso")){
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Laterales")){
                            largoModulo = me.getAltura()-18;
                            anchoModulo = 80;
                        } else if (descripcion.equalsIgnoreCase("Estante movil")){
                            largoModulo = me.getAncho()-38;
                            anchoModulo = me.getProfundidad()-20;
                        } else if (descripcion.equalsIgnoreCase("Respaldo")){
                            largoModulo = me.getAncho()-36;
                            anchoModulo = me.getAltura()-36;
                        } else if (descripcion.equalsIgnoreCase("Refuerzo")){
                            largoModulo = me.getAncho()-36;
                            anchoModulo = 100;
                        }
                    }
                    
                    int cantidad = me.getCantidades().getOrDefault(descripcion, 0); // Obtener la cantidad directamente de la propiedad 'cantidades' del módulo
                    String letraModulo = String.valueOf(letra);
                    String descripcionLetra = letraModulo + ". " + descripcion;
                    String moduloLetra = primeraFilaModulo ? (letraModulo + ". " + modName) : "";
                    
                    writer.append(item + ";")
                        .append(String.valueOf(largoModulo) + ";")
                        .append(String.valueOf(anchoModulo) + ";")  
                        .append(cantidad + ";")
                        .append("x;x;x;x;") 
                        .append(moduloLetra + ";")
                        .append(descripcionLetra + ";")
                        .append(me.getGrosor() + ";") 
                        .append(me.getColor())
                        .append("\n");  
                    item++;
                    primeraFilaModulo = false;
                }
                letra++;
            }
            writer.flush();
            JOptionPane.showMessageDialog(this, "El archivo CSV ha sido creado con éxito: " + archivoCSV);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error al escribir el archivo CSV: " + e.getMessage());
        }
    }

 
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel() {
            private java.awt.Image image;

            {
                try {
                    // Cargar la imagen desde la URL
                    image = javax.imageio.ImageIO.read(new java.net.URL("https://png.pngtree.com/thumb_back/fh260/background/20230706/pngtree-contemporary-black-kitchen-decor-with-stylish-furnishings-and-appliances-visualized-in-image_3779437.jpg"));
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
        ;
        btn_crearExcel = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        cbx_grosor = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        txt_color = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txt_ancho = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txt_altura = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txt_profundidad = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jScrollPane2 = new javax.swing.JScrollPane();
        listOpciones = new javax.swing.JList<>();
        btn_agregarModulo = new javax.swing.JButton();
        cbx_nomModulo = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setTitle("Medidas Exterior de Cocina");
        setToolTipText("");
        setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        setPreferredSize(new java.awt.Dimension(1167, 716));

        btn_crearExcel.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        btn_crearExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/excel icono.png"))); // NOI18N
        btn_crearExcel.setBorderPainted(false);
        btn_crearExcel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn_crearExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_crearExcelActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Nombre del módulo:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Grosor de la tapeta:");

        cbx_grosor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Delgada", "Gruesa" }));
        cbx_grosor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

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

        listOpciones.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jScrollPane2.setViewportView(listOpciones);

        jScrollPane3.setViewportView(jScrollPane2);

        btn_agregarModulo.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btn_agregarModulo.setText("Añadir modulo extra");
        btn_agregarModulo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_agregarModuloActionPerformed(evt);
            }
        });

        cbx_nomModulo.setEditable(true);
        cbx_nomModulo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-----------------A-----------------", "Aereo P", "Aereo esquinero", "Aereo hf", "Aereo hk_xs", "Alacena gav", "-----------------E-----------------", "Especiero", "-----------------M-----------------", "Marco Aereo", "Modulo Canastas Islas", "Modulo Esquinero", "Modulo Gav", "Modulo P", "Modulo Horno", "Modulo Refri", "-----------------N----------------", "Nicho Decorativo", "-----------------R-----------------", "Respaldo", "-----------------T-----------------", "Torre de hornos" }));
        cbx_nomModulo.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(153, 51, 0)));
        cbx_nomModulo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cbx_nomModulo.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbx_nomModuloItemStateChanged(evt);
            }
        });

        jLabel1.setText("*Los valores en 0, se calculan");

        jLabel10.setText("manualmente en el excel");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbx_nomModulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(124, 124, 124)
                        .addComponent(jLabel8))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btn_agregarModulo)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(321, 321, 321)
                                        .addComponent(cbx_grosor, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(290, 290, 290)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(txt_color, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(jLabel4)
                                                .addComponent(jLabel3))))))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel7)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txt_profundidad, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel6)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txt_altura, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel5)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txt_ancho, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(96, 96, 96)
                                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 207, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(btn_crearExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel10))))
                .addGap(99, 442, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(cbx_nomModulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(17, 17, 17)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(txt_ancho, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txt_altura, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel7)
                                    .addComponent(txt_profundidad, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_agregarModulo, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbx_grosor, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txt_color, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btn_crearExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10)
                .addContainerGap(112, Short.MAX_VALUE))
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
        generarCSV();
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
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JList<String> listOpciones;
    private javax.swing.JTextField txt_altura;
    private javax.swing.JTextField txt_ancho;
    private javax.swing.JTextField txt_color;
    private javax.swing.JTextField txt_profundidad;
    // End of variables declaration//GEN-END:variables
}
