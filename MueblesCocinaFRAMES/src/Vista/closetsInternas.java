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

public class closetsInternas extends javax.swing.JInternalFrame {

    private DefaultListModel<String> listModel;
    private ArrayList<Despieces> modules;
    //private HashMap<String, HashMap<String, Integer>> cantidadesPorModulo;
    private ArrayList<Integer> cant;
    
    /*private class ModuleEntry {
        String modulo;     
        int ancho, altura, profundidad, riel;
        List<String> descripciones;
        String grosor, color;  
        HashMap<String, Integer> cantidades;
        

        public ModuleEntry(String modulo, int ancho, int altura, int profundidad, int riel, List<String> descripciones, String grosor, String color) {
            this.modulo = modulo;
            this.ancho = ancho;
            this.altura = altura;
            this.profundidad = profundidad;
            this.riel = riel;
            this.descripciones = descripciones;
            this.grosor = grosor;
            this.color = color;
        }
    }*/

    public closetsInternas() {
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
                        JOptionPane.showMessageDialog(null, "Ingrese un número válido.", "Aviso", JOptionPane.WARNING_MESSAGE);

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
                        JOptionPane.showMessageDialog(null, "No puede agregar numeros negativos." +"\n"+  "Por favor, agregue un numero igual o superior a 0.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "Ingrese un número válido.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
        return cantidades;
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
            String modulo = cbx_nomModulo.getEditor().getItem().toString().trim();
            int ancho = Integer.parseInt(txt_ancho.getText().trim());
            int altura = Integer.parseInt(txt_altura.getText().trim());
            int profundidad = Integer.parseInt(txt_profundidad.getText().trim());
            Object selectedRiel = cbx_riel.getSelectedItem();
            int riel = 0;  // Valor por defecto en caso de que no haya selección válida

            if (selectedRiel != null) {
                try {
                    riel = Integer.parseInt(selectedRiel.toString()); // Convierte a entero
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Valor de riel no válido. Por favor, ingrese un número.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione un valor para el riel.", "Información", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String color = txt_color.getText().trim();
            String grosor = cbx_grosor.getSelectedItem().toString();
            List<String> opcionesSeleccionadas = listOpciones.getSelectedValuesList();

            if (modulo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre del módulo es obligatorio.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (opcionesSeleccionadas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Seleccione al menos una descripción.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (modules.size() >= 25) {
                JOptionPane.showMessageDialog(this, "Se ha alcanzado el máximo de 25 módulos.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            //Esto es para que salga la ventana de cantidad
            HashMap<String, Integer> cantidades = ingresarCantidades(opcionesSeleccionadas);
            if (cantidades == null) return;

            Despieces despiece = new Despieces(modulo, grosor, color, ancho, altura, profundidad, riel, opcionesSeleccionadas, cantidades);
            despiece.setCantidades(cantidades); // Asignar las cantidades al módulo
            modules.add(despiece);
            
            JOptionPane.showMessageDialog(this, "Módulo agregado. Total módulos: " + modules.size()); //Personalizar JOption a futuro

            // Limpiar campos
            txt_ancho.setText("");
            txt_altura.setText("");
            txt_profundidad.setText("");
            listOpciones.clearSelection();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese valores numéricos válidos para las medidas.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void generarCSV() {
    String archivoCSV = "Medidas_Closet.csv";
    int item = 1;
    char letra = 'A';
        
    try (FileWriter writer = new FileWriter(archivoCSV)) {
        writer.append("Medidas en mm; Cantos a Tapetear; Modulo; Detalles de pieza; Detalles de Tapeta; Color Tapeta\n");
        writer.append("ITEM; Largo mm; Ancho mm; Cant; L; L; A; A; Modulo; DESCRIPCION PZ; Tapeta Grosor; Color Tapeta\n");

        for (Despieces me: modules) {
            boolean primeraFilaModulo = true;

            for (String descripcion : me.getDescripcion()) {
                int largoModulo = 0;
                int anchoModulo = 0;
                String modName = me.getModulo();
                
                    if (modName.toLowerCase().contains("closet")) {
                        if (descripcion.equalsIgnoreCase("Techo/piso")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Lateral")) {
                            largoModulo = me.getAltura()-36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Estantes Fijos")) {
                            largoModulo = me.getAncho() -36;
                            anchoModulo = me.getProfundidad();
                        }else if (descripcion.equalsIgnoreCase("Estantes Movil")) {
                            largoModulo = me.getAncho()-36;
                            anchoModulo = me.getProfundidad()-2;
                        } else if (descripcion.equalsIgnoreCase("Lateral Divisor")) {
                            largoModulo = me.getAltura()-36;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                            largoModulo = me.getAncho()-36;
                            anchoModulo = 10;
                        } else if (descripcion.equalsIgnoreCase("Fondo de gaveta")) {
                            largoModulo = me.getRiel()+10-36;
                            anchoModulo = me.getAncho()-36-12-36;
                        } else if (descripcion.equalsIgnoreCase("Lateral de gaveta")) {
                            largoModulo = me.getRiel()+10-36;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("F/A")) {
                            largoModulo = me.getAncho()-12-36;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("F/A cortado")) {
                            largoModulo = me.getAncho()-12-36;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Frente de Gaveta")) {
                            largoModulo = me.getAncho()-36-6;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = me.getAltura()+100;
                            anchoModulo = 80;
                        } else if (descripcion.equalsIgnoreCase("Rodapie")) {
                            largoModulo = 0;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Rodapie Lado")) {
                            largoModulo = me.getProfundidad();
                            anchoModulo = 10;
                        }
                    }

                    //Closet #colgador Xmm
                    if (modName.toLowerCase().matches("closet\\s*\\d*colgador.*")) {
                        if (descripcion.equalsIgnoreCase("Piso/Techo")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura()-36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Lateral/Interno")) {
                            largoModulo = me.getAncho()-36; 
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                            largoModulo = me.getAncho()-36;
                            anchoModulo = 10;
                        } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                            largoModulo = me.getAncho()-36;
                            anchoModulo = me.getProfundidad()-2;
                        } else if (descripcion.equalsIgnoreCase("Rodapie")) {
                            largoModulo = 0;
                            anchoModulo = 0;
                        } 
                    }
                    //Closet #gavetas Xmm
                    if(modName.toLowerCase().matches(".*\\d*\\s*closet\\s*\\d*gav.*")){
                        if (descripcion.equalsIgnoreCase("Piso/Techo")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura()-36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Refuerzo")){
                            largoModulo = me.getAncho()-36;
                            anchoModulo = 100;
                        } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                            largoModulo = me.getAltura()-36;
                            anchoModulo = me.getAncho()-36;
                        } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                            largoModulo = me.getAncho()-36;
                            anchoModulo = me.getProfundidad()-2;
                        } else if (descripcion.equalsIgnoreCase("Fondo de gaveta")) {
                            largoModulo = me.getRiel()+10-36;
                            anchoModulo = me.getAncho()-36-12-36;
                        } else if (descripcion.equalsIgnoreCase("Laterales de gaveta")) {
                            largoModulo = me.getRiel()+10-36;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("F/A")) {
                            largoModulo = me.getAncho()-12-36;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("F/A cortado")) {
                            largoModulo = me.getAncho()-12-36;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Frente de gaveta")) {
                            largoModulo = me.getAncho()-36-6; 
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = me.getAltura()+100;
                            anchoModulo = 80;
                        } else if (descripcion.equalsIgnoreCase("Rodapie")) {
                            largoModulo = 0;
                            anchoModulo = 0;
                        } 
                    }

                    //Maletero
                    if (modName.toLowerCase().matches("maletero")) {
                        if (descripcion.equalsIgnoreCase("Piso/Techo")) {
                           largoModulo = me.getAncho();
                           anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Estantes Fijos")) {
                            largoModulo = me.getAncho() -36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura()-36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Puerta")) {
                            largoModulo = me.getAltura()-2;
                            anchoModulo = me.getAncho()-3;
                        } else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = me.getAltura()+100;
                            anchoModulo = 80; 
                        } else if (descripcion.equalsIgnoreCase("Decorativos")){
                            largoModulo = me.getAltura()+10;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Puertas")){
                            largoModulo = me.getAltura()-2;
                            anchoModulo = (me.getAncho()-6)/2;
                        }

                    }

                    //Zapatera
                    if (modName.toLowerCase().matches("zapatera")) {
                        if (descripcion.equalsIgnoreCase("Piso/Techo")) {
                           largoModulo = me.getAncho();
                           anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura()-36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                            largoModulo = me.getAncho()-36;
                            anchoModulo = me.getProfundidad()-2;
                        } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                            largoModulo = me.getAncho()-36;
                            anchoModulo = 10;
                        } else if (descripcion.equalsIgnoreCase("Rodapie")) {
                            largoModulo = 0;
                            anchoModulo = 0;
                        }   else if (descripcion.equalsIgnoreCase("Rodapie lado")) {
                            largoModulo = 0;
                            anchoModulo = 0;
                        }  else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = me.getAltura()+100;
                            anchoModulo = 80; 
                        } else if (descripcion.equalsIgnoreCase("Decorativos")){
                            largoModulo = me.getAltura()+10;
                            anchoModulo = me.getProfundidad();
                        }
                    }

                    if (modName.toLowerCase().matches("gavetero")) {
                        if (descripcion.equalsIgnoreCase("Techo pasado")) {
                            largoModulo = 0; 
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Piso")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura()-36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                            largoModulo = me.getAncho()-36;
                            anchoModulo = 10;
                        } else if (descripcion.equalsIgnoreCase("Fondo de gaveta")) {
                            largoModulo = 0;
                            anchoModulo = me.getAncho()-36-12-36;
                        }   else if (descripcion.equalsIgnoreCase("Lateral de gaveta")) {
                            largoModulo = me.getRiel()+10-36;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("F/A")) {
                            largoModulo = me.getAncho()-12-36;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("F/A cortado")) {
                            largoModulo = me.getAncho()-12-36;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Frente de Gaveta")) {
                            largoModulo = me.getAncho()-36-6; 
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Rodapie")) {
                            largoModulo = 0;
                            anchoModulo = 0;
                        }  else if (descripcion.equalsIgnoreCase("Filler")) {
                            largoModulo = me.getAltura()+100;
                            anchoModulo = 80; 
                        } else if (descripcion.equalsIgnoreCase("Decorativos")){
                            largoModulo = me.getAltura()+10;
                            anchoModulo = me.getProfundidad();
                        }
                    }

                    if (modName.toLowerCase().matches("coqueta")) {
                        if (descripcion.equalsIgnoreCase("Piso")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura()-36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                            largoModulo = me.getAncho()-36;
                            anchoModulo = 10; 
                        } else if (descripcion.equalsIgnoreCase("Fondo de gaveta")) {
                            largoModulo = 0;
                            anchoModulo = me.getAncho()-36-12-36;
                        } else if (descripcion.equalsIgnoreCase("Lateral de gaveta")) {
                            largoModulo = me.getRiel()+10-36;
                            anchoModulo = 0;
                        }   else if (descripcion.equalsIgnoreCase("F/A")) {
                            largoModulo = me.getAncho()-12-36;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("F/A cortado")) {
                            largoModulo = me.getAncho()-12-36;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Frente de gaveta")) {
                            largoModulo = me.getAncho()-36-6; 
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("Sobre")) {
                            largoModulo = me.getAncho(); 
                            anchoModulo = me.getProfundidad();
                        }
                    }

                int cantidad = me.getCantidades().getOrDefault(descripcion, 0); // Obtener la cantidad directamente de la propiedad 'cantidades' del módulo
                String letraModulo = String.valueOf(letra);
                String descripcionLetra = letraModulo + ". " + descripcion;
                String moduloLetra = primeraFilaModulo ? (letraModulo + ". " + modName) : "";
                    
                
                writer.append(item + ";")
                      .append(largoModulo + ";")
                      .append(anchoModulo + ";")
                      .append(cantidad + ";") 
                      .append("x;x;x;x;")
                      .append(moduloLetra + ";")
                      .append(descripcionLetra + "." + ";")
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

        jPanel3 = new javax.swing.JPanel() {
            private java.awt.Image image;

            {
                try {
                    // Cargar la imagen desde la URL
                    image = javax.imageio.ImageIO.read(new java.net.URL("https://img.freepik.com/fotos-premium/superficie-madera-sobre-fondo-borroso-armario-apartamento_77211-1141.jpg"));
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

        // Code of sub-components - not shown here

        // Layout setup code - not shown here

        // Code adding the component to the parent container - not shown here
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
        jLabel9 = new javax.swing.JLabel();
        cbx_riel = new javax.swing.JComboBox<>();
        cbx_nomModulo = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);
        setTitle("Medidas Internas de Closets");

        btn_crearExcel.setFont(new java.awt.Font("Segoe UI", 3, 24)); // NOI18N
        btn_crearExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/excel icono.png"))); // NOI18N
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

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("Tamaño del riel:");

        cbx_riel.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "500", "450", "400", "350" }));
        cbx_riel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        cbx_nomModulo.setEditable(true);
        cbx_nomModulo.setMaximumRowCount(18);
        cbx_nomModulo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-----------------C-----------------", "Closet", "Closet Colgador", "Closet Gav", "Coqueta", "-----------------G-----------------", "Gavetero", "-----------------M----------------", "Maletero", "-----------------Z-----------------", "Zapatera" }));
        cbx_nomModulo.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(153, 51, 0)));
        cbx_nomModulo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        cbx_nomModulo.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbx_nomModuloItemStateChanged(evt);
            }
        });

        jLabel1.setText("*Los valores en 0, se calculan");

        jLabel10.setText("manualmente en el excel");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(38, 38, 38)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel5)
                            .addComponent(jLabel2)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cbx_nomModulo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txt_ancho)
                            .addComponent(txt_altura)
                            .addComponent(txt_profundidad)))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(60, 60, 60)
                        .addComponent(btn_agregarModulo)))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel8)
                        .addGap(97, 97, 97))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(86, 86, 86)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(btn_crearExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(52, 52, 52)
                                        .addComponent(cbx_grosor, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(24, 24, 24)
                                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel3)
                                            .addComponent(txt_color, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addComponent(jLabel1)
                                    .addComponent(jLabel10)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(30, 30, 30)
                                        .addComponent(jLabel4))))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(89, 89, 89)
                                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 207, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(49, 49, 49)))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9)
                    .addComponent(cbx_riel, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(164, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(cbx_nomModulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(txt_ancho, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(txt_altura, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(txt_profundidad, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(btn_agregarModulo, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(jLabel9))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(cbx_riel, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 217, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(62, 62, 62)
                                .addComponent(jLabel4))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbx_grosor, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(37, 37, 37)
                                .addComponent(txt_color, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btn_crearExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel10)
                        .addGap(42, 42, 42))))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_crearExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_crearExcelActionPerformed
        //generarCSV();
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
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JList<String> listOpciones;
    private javax.swing.JTextField txt_altura;
    private javax.swing.JTextField txt_ancho;
    private javax.swing.JTextField txt_color;
    private javax.swing.JTextField txt_profundidad;
    // End of variables declaration//GEN-END:variables
}
