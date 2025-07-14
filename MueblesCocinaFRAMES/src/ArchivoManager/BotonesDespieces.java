
package ArchivoManager;

import Modelo.Despieces;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class BotonesDespieces {

    public void cocinasInternasCSV(List<Despieces> modules) {
        String archivoCSV = "Medidas_CocinaInterior.csv";
        int item = 1;
        char letra = 'A';

        try (FileWriter writer = new FileWriter(archivoCSV)) {
            writer.append("Medidas en mm; Cantos a Tapetear; Modulo; Detalles de pieza; Detalles de Tapeta; Color Tapeta\n");
            writer.append("ITEM; Largo mm; Ancho mm; Cant; L; L; A; A; Modulo; DESCRIPCION PZ; Tapeta Grosor; Color Tapeta\n");

            for (Despieces me : modules) {
                boolean primeraFilaModulo = true;

                for (String descripcion : me.getDescripcion()) {

                    int largoModulo = 0;
                    int anchoModulo = 0;
                    String modName = me.getModulo();

                    if (modName.toLowerCase().matches(".*\\d*\\s*modulo\\s*\\d*p.*")) {
                        if (descripcion.equalsIgnoreCase("Piso")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura() - 18;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 5;
                        } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = 100;
                        } else if (descripcion.equalsIgnoreCase("Fondo de gaveta")) {
                            largoModulo = me.getAncho() - 36 - 75;
                            anchoModulo = 493;
                        } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                            largoModulo = me.getAltura() - 36;
                            anchoModulo = me.getAncho() - 36;
                        }
                    }

                    if (modName.toLowerCase().matches(".*\\d*\\s*modulo\\s*\\d*gav.*")) {
                        if (descripcion.equalsIgnoreCase("Piso")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura() - 18;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = 100;
                        } else if (descripcion.equalsIgnoreCase("Estante movil con respaldo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 18;
                        } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Estante fijo con respaldo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 18;
                        } else if (descripcion.equalsIgnoreCase("Estante fijo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                            largoModulo = me.getAltura() - 36;
                            anchoModulo = me.getAncho() - 36;
                        } else if (descripcion.equalsIgnoreCase("Fondo de gaveta")) {
                            largoModulo = me.getAncho() - 36 - 75;
                            anchoModulo = 493;
                        } else if (descripcion.equalsIgnoreCase("F/A alta")) {
                            largoModulo = me.getAncho() - 36 - 87;
                            anchoModulo = 182;
                        } else if (descripcion.equalsIgnoreCase("F/A baja")) {
                            largoModulo = me.getAncho() - 36 - 87;
                            anchoModulo = 70;
                        }
                    }

                    if (modName.toLowerCase().contains("modulo aereo")) {
                        if (descripcion.equalsIgnoreCase("estante fijo superior")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("estante fijo gola")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 20;
                        } else if (descripcion.equalsIgnoreCase("respaldo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getAltura() - 36;
                        } else if (descripcion.equalsIgnoreCase("laterales")) {
                            largoModulo = me.getAltura();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("estante movil")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 20;
                        } else if (descripcion.equalsIgnoreCase("estante fijo con tipon")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 4;
                        } else if (descripcion.equalsIgnoreCase("refuerzos")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = 10;
                        }
                    }

                    if (modName.toLowerCase().contains("torre de hornos")) {
                        if (descripcion.equalsIgnoreCase("laterales")) {
                            largoModulo = me.getAltura() - 36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("refuerzos")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = 100;
                        } else if (descripcion.equalsIgnoreCase("estante movil")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 18 - 2;
                        } else if (descripcion.equalsIgnoreCase("fondo de gaveta")) {
                            largoModulo = me.getAncho() - 36 - 75;
                            anchoModulo = 493;
                        } else if (descripcion.equalsIgnoreCase("techo/piso")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("respaldo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getAltura() - 36;
                        } else if (descripcion.equalsIgnoreCase("F/A alta")) {
                            largoModulo = me.getAncho() - 36 - 87;
                            anchoModulo = 182;
                        } else if (descripcion.equalsIgnoreCase("Estante movil con respaldo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 18;
                        } else if (descripcion.equalsIgnoreCase("Estante fijo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Estante fijo con respaldo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 18;
                        }
                    }

                    if (modName.toLowerCase().contains("modulo refri")) {
                        if (descripcion.equalsIgnoreCase("Estante fijo con tipon")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 4;
                        } else if (descripcion.equalsIgnoreCase("estante fijo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getAltura() - 36;
                        } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 20;
                        }
                    }

                    if (modName.toLowerCase().matches(".*\\d*\\s*alacena\\s*\\d*gav.*")) {
                        if (descripcion.equalsIgnoreCase("Piso")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura() - 18;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = 100;
                        } else if (descripcion.equalsIgnoreCase("Fondo de Gaveta")) {
                            largoModulo = me.getRiel() + 10 - 36;
                            anchoModulo = me.getAncho() - 36 - 12 - 36;
                        } else if (descripcion.equalsIgnoreCase("Lateral de Gaveta")) {
                            largoModulo = me.getRiel() + 10 - 36;
                            anchoModulo = 0;
                        } else if (descripcion.equalsIgnoreCase("F/A")) {
                            largoModulo = 0;
                            anchoModulo = me.getAncho() - 12 - 36;
                        } else if (descripcion.equalsIgnoreCase("F/A cortado")) {
                            largoModulo = 0;
                            anchoModulo = me.getAncho() - 12 - 36 - 12;
                        } else if (descripcion.equalsIgnoreCase("Techo/piso")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("estante movil")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("estante movil con respaldo")) {
                            largoModulo = me.getAncho() - 18;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("estante fijo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("estante fijo con respaldo")) {
                            largoModulo = me.getAncho() - 18;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("respaldo")) {
                            largoModulo = me.getAltura() - 36;
                            anchoModulo = me.getAncho() - 36;
                        }
                    } else if (modName.toLowerCase().contains("alacena")) {
                        if (descripcion.equalsIgnoreCase("Techo/Piso")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura() - 36;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 20;
                        } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                            largoModulo = me.getAltura() - 36;
                            anchoModulo = me.getAncho() - 36;
                        } else if (descripcion.equalsIgnoreCase("Estante Fijo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 18;
                        }
                    }

                    if (modName.toLowerCase().contains("modulo esquinero recto")) {
                        if (descripcion.equalsIgnoreCase("Piso")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura() - 18;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = 100;
                        } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getProfundidad() - 40;
                        } else if (descripcion.equalsIgnoreCase("Filler bisagra")) {
                            anchoModulo = 40;
                            largoModulo = me.getAltura() - 36;
                        } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                            largoModulo = me.getAltura() - 36;
                            anchoModulo = me.getAncho() - 36;
                        }
                    }

                    if (modName.toLowerCase().contains("aereo hk_xs")) {
                        if (descripcion.equalsIgnoreCase("Estante fijo superior")) {
                            largoModulo = me.getProfundidad();
                            anchoModulo = me.getAncho() - 36;
                        } else if (descripcion.equalsIgnoreCase("Estante fijo gola")) {
                            largoModulo = me.getProfundidad() - 20;
                            anchoModulo = me.getAncho() - 36;
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                            largoModulo = me.getProfundidad() - 20;
                            anchoModulo = me.getAncho() - 36;
                        } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                            largoModulo = me.getAltura() - 36;
                            anchoModulo = me.getAncho() - 36;
                        }
                    }

                    if (modName.toLowerCase().contains("aereo hf")) {
                        if (descripcion.equalsIgnoreCase("Estante fijo superior")) {
                            largoModulo = me.getProfundidad();
                            anchoModulo = me.getAncho() - 36;
                        } else if (descripcion.equalsIgnoreCase("Estante fijo gola")) {
                            largoModulo = me.getProfundidad() - 20;
                            anchoModulo = me.getAncho() - 36;
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                            largoModulo = me.getProfundidad() - 20;
                            anchoModulo = me.getAncho() - 36;
                        } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                            largoModulo = me.getAltura() - 36;
                            anchoModulo = me.getAncho() - 36;
                        }
                    }

                    if (modName.toLowerCase().contains("especiero")) {
                        if (descripcion.equalsIgnoreCase("Piso")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura() - 18;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = 100;
                        } else if (descripcion.equalsIgnoreCase("Fondo de gaveta")) {
                            largoModulo = me.getAncho() - 36 - 75;
                            anchoModulo = 493;
                        } else if (descripcion.equalsIgnoreCase("F/A bajo")) {
                            largoModulo = me.getAncho() - 36 - 87;
                            anchoModulo = 70;
                        } else if (descripcion.equalsIgnoreCase("F/A alto")) {
                            largoModulo = me.getAncho() - 36 - 87;
                            anchoModulo = 182;
                        } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                            largoModulo = me.getAltura() - 36;
                            anchoModulo = me.getAncho() - 36;
                        }
                    }

                    if (modName.toLowerCase().contains("aereo esquinero")) {
                        if (descripcion.equalsIgnoreCase("Estantes fijo")) {
                            largoModulo = 330;
                            anchoModulo = me.getAncho() - 36;
                        } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = me.getAltura() - 36;
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                            largoModulo = me.getProfundidad() - 20;
                            anchoModulo = me.getAncho() - 36;
                        } else if (descripcion.equalsIgnoreCase("Filler bisagra")) {
                            anchoModulo = me.getAltura() - 36;
                            largoModulo = 4;
                        } else if (descripcion.equalsIgnoreCase("Frente falso")) {
                            largoModulo = 0;
                            anchoModulo = 0;
                        }
                    }

                    if (modName.toLowerCase().contains("marco aereo")) {
                        if (descripcion.equalsIgnoreCase("Estante fijo")) {
                            largoModulo = 100;
                            anchoModulo = me.getAncho() - 36;
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura() - 18;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                            largoModulo = me.getAltura() - 36;
                            anchoModulo = me.getAncho() - 36;
                        }
                    }

                    if (modName.toLowerCase().contains("modulo horno")) {
                        if (descripcion.equalsIgnoreCase("piso")) {
                            largoModulo = me.getAncho();
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("laterales")) {
                            largoModulo = me.getAltura() - 18;
                            anchoModulo = me.getProfundidad();
                        } else if (descripcion.equalsIgnoreCase("refuerzos")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = 100;
                        } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                            largoModulo = me.getAltura() - 36;
                            anchoModulo = me.getAncho() - 36;
                        }
                    }
                    if (modName.toLowerCase().contains("modulo lava platos")) {
                        if (descripcion.equalsIgnoreCase("tapa")) {
                            largoModulo = 0;
                            anchoModulo = 0;
                        }
                    }

                    if (modName.toLowerCase().contains("refuerzo refri")) {
                        if (descripcion.equalsIgnoreCase("Techo/Piso")) {
                            largoModulo = me.getAncho();
                            anchoModulo = 200;
                        } else if (descripcion.equalsIgnoreCase("Laterales")) {
                            largoModulo = me.getAltura() - 36;
                            anchoModulo = 200;
                        } else if (descripcion.equalsIgnoreCase("Estante fijo")) {
                            largoModulo = me.getAncho() - 36;
                            anchoModulo = 200;
                        }
                    }
                    if (modName.toLowerCase().contains("refuerzo de piedra")) {
                        if (descripcion.equalsIgnoreCase("Refuerzo")) {
                            largoModulo = 0;
                            anchoModulo = 0;
                        }
                    }

                    int cantidad = me.getCantidades().getOrDefault(descripcion, 0); // Obtener la cantidad directamente de la propiedad 'cantidades' del módulo
                    String letraModulo = String.valueOf(letra);
                    String descripcionLetra = letraModulo + ". " + descripcion;
                    String moduloLetra = primeraFilaModulo ? (letraModulo + ". " + modName) : "";

                    writer.append(item + ";")
                            .append(largoModulo + ";")
                            .append(anchoModulo + ";")
                            .append(cantidad + ";") // Usar la cantidad desde 'me.cantidades'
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
            JOptionPane.showMessageDialog(null, "El archivo CSV ha sido creado con éxito: " + archivoCSV);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al escribir el archivo CSV: " + e.getMessage());
        }
    }
    
    private void cocinasExternasCSVCSV(List<Despieces> modules) {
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
            JOptionPane.showMessageDialog(null, "El archivo CSV ha sido creado con éxito: " + archivoCSV);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al escribir el archivo CSV: " + e.getMessage());
        }
    }
    
    
    
}

