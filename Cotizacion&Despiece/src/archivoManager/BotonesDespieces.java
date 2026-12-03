package archivoManager;

import modelo.despieces.Despieces;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import javax.swing.JOptionPane;
import modelo.despieces.ReglasModulos;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFFont;

public class BotonesDespieces {
    
    public void cocinasInternasCSV(/*List<Despieces> listaInterior, List<Despieces> listaExterior,*/List<Despieces> modules, File archivoDestino) {
        for (Despieces me : modules) {
            me.getLargos().clear();
            me.getAnchos().clear();
            
            for (String descripcion : me.getDescripcion()) {
                System.out.println("DEBUG -> Modulo: '" + me.getModulo() + "' | Descripcion: '" + descripcion + "'");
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
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Estante movil con respaldo")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = me.getProfundidad() - 18;
                    } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = 100;
                    } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                        largoModulo = me.getAltura() - 36;
                        anchoModulo = me.getAncho() - 36;
                    }
                }
                    // AGREGAR AQUI LO De 2 O TRES GAVETAS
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
                        largoModulo = me.getAltura();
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
                        largoModulo = 500 - 26;
                        anchoModulo = me.getAncho() - 36 - 48;
                    } else if (descripcion.equalsIgnoreCase("F/A bajo")) {
                        largoModulo = 83;
                        anchoModulo = me.getAncho() - 36- 48;
                    } else if (descripcion.equalsIgnoreCase("F/A alto")) {
                        largoModulo = 184;
                        anchoModulo = me.getAncho() - 36- 48;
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
                        largoModulo = 40;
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
                        largoModulo = me.getAltura();
                        anchoModulo = 10;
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
                me.getLargos().put(descripcion, largoModulo);
                me.getAnchos().put(descripcion, anchoModulo);
            }        
        }
        //generarExcelConDosHojas(listaInterior, listaExterior, archivoDestino);
        formatoExcelInterior(modules, archivoDestino);
    }
    
    public void cocinasExternasCSV(/*List<Despieces> listaInterior, List<Despieces> listaExterior,*/List<Despieces> modules, File archivoDestino) {
        for (Despieces me : modules) {
            me.getLargos().clear();
            me.getAnchos().clear();
            
            for (String descripcion : me.getDescripcion()) {
                System.out.println("DEBUG -> Modulo: '" + me.getModulo() + "' | Descripcion: '" + descripcion + "'");
                int largoModulo = 0;
                int anchoModulo = 0;
                String modName = me.getModulo();

                if (modName.toLowerCase().matches(".*\\d*\\s*modulo\\s*\\d*p.*")) {
                    int cantPuertas = ReglasModulos.extraerCantidad(modName, 1);
                    if (descripcion.equalsIgnoreCase("Puertas") || descripcion.equalsIgnoreCase("Puerta")) {
                        largoModulo = 739;
                        anchoModulo = ReglasModulos.calcularAnchoPuerta(me.getAncho(), cantPuertas);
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
                        anchoModulo = me.getAncho() - 3;
                    } else if (descripcion.equalsIgnoreCase("Frente de gaveta inferior")) {
                        largoModulo = 0;
                        anchoModulo = me.getAncho() - 3;
                    } else if (descripcion.equalsIgnoreCase("Frente de gaveta interno")) {
                        largoModulo = 0;
                        anchoModulo = me.getAncho() - 36 - 6;
                    } else if (descripcion.equalsIgnoreCase("Filler")) {
                        largoModulo = me.getAltura() + 100;
                        anchoModulo = 80;
                    } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                        largoModulo = me.getAltura() + 100;
                        anchoModulo = me.getProfundidad() + 20;
                    }
                }
                if (modName.toLowerCase().matches(".*\\d*\\s*aereo\\s*\\d*p.*")) {
                    int cantPuertas = ReglasModulos.extraerCantidad(modName, 1);
                    if (descripcion.equalsIgnoreCase("Puertas") || descripcion.equalsIgnoreCase("Puerta")) {
                        largoModulo = 0;
                        anchoModulo = ReglasModulos.calcularAnchoPuerta(me.getAncho(), cantPuertas);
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
                        anchoModulo = me.getAncho() - 3;
                    } else if (descripcion.equalsIgnoreCase("Filler")) {
                        largoModulo = me.getAltura() + 100;
                        anchoModulo = 80;
                    } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                        largoModulo = me.getAltura() + 100;
                        anchoModulo = me.getProfundidad() + 20;
                    }
                }

                if (modName.toLowerCase().contains("modulo refri")) {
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

                if (modName.toLowerCase().matches(".*\\d*\\s*alacena\\s*\\d*gav.*")) {
                    if (descripcion.equalsIgnoreCase("Puerta")) {
                        largoModulo = 0;
                        anchoModulo = (me.getAncho() - 6) / 2;
                    } else if (descripcion.equalsIgnoreCase("Puertas inferiores")) {
                        largoModulo = 0;
                        anchoModulo = (me.getAncho() - 6) / 2;
                    } else if (descripcion.equalsIgnoreCase("Puertas inferior")) {
                        largoModulo = 0;
                        anchoModulo = me.getAncho() - 3;
                    } else if (descripcion.equalsIgnoreCase("Puertas superiores")) {
                        largoModulo = 0;
                        anchoModulo = (me.getAncho() - 6) / 2;
                    } else if (descripcion.equalsIgnoreCase("Puertas superior")) {
                        largoModulo = 0;
                        anchoModulo = me.getAncho() - 3;
                    } else if (descripcion.equalsIgnoreCase("Frente de gaveta interno")) {
                        largoModulo = 0;
                        anchoModulo = me.getAncho() - 36 - 6;
                    } else if (descripcion.equalsIgnoreCase("Filler")) {
                        largoModulo = me.getAltura() + 100;
                        anchoModulo = 80;
                    } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                        largoModulo = me.getAltura() + 100;
                        anchoModulo = me.getProfundidad() + 20;
                    }
                }

                //Mismas medidas de modulo puertas
                if (modName.toLowerCase().contains("modulo esquinero")) {
                    if (descripcion.equalsIgnoreCase("Puerta")) {
                        largoModulo = 0;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Frente falso")) {
                        largoModulo = 0;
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
                if (modName.toLowerCase().contains("aereo hk_xs")) {
                    if (descripcion.equalsIgnoreCase("Puerta")) {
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
                //estante fijo con gola
                if (modName.toLowerCase().contains("aereo hf")) {
                    if (descripcion.equalsIgnoreCase("Puerta")) {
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
                //mismo de gavetas
                if (modName.toLowerCase().contains("especiero")) {
                    if (descripcion.equalsIgnoreCase("Puerta")) {
                        largoModulo = 0;
                        anchoModulo = me.getAncho() - 3;
                    } else if (descripcion.equalsIgnoreCase("Filler")) {
                        largoModulo = me.getAltura();
                        anchoModulo = 80;
                    } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                        largoModulo = me.getAltura();
                        anchoModulo = me.getProfundidad() + 20;
                    }
                }

                if (modName.toLowerCase().contains("aereo esquinero")) {
                    if (descripcion.equalsIgnoreCase("Puerta")) {
                        largoModulo = me.getAltura() - 2;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Frente falso")) {
                        largoModulo = 0;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Filler")) {
                        largoModulo = 0;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = me.getProfundidad() - 5;
                    }
                }

                if (modName.toLowerCase().contains("marco aereo")) {
                    if (descripcion.equalsIgnoreCase("Puerta")) {
                        largoModulo = me.getAltura() - 2;
                        anchoModulo = me.getAncho() - 3;
                    } else if (descripcion.equalsIgnoreCase("Frente falso")) {
                        largoModulo = me.getAltura() - 2;
                        anchoModulo = me.getAncho() - 3;
                    } else if (descripcion.equalsIgnoreCase("Filler")) {
                        largoModulo = me.getAltura();
                        anchoModulo = 80;
                    }
                }

                if (modName.toLowerCase().contains("modulo canastas isla")) {
                    if (descripcion.equalsIgnoreCase("piso")) {
                        largoModulo = me.getAncho();
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("laterales")) {
                        largoModulo = me.getAltura() - 18;
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = 100;
                    } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                        largoModulo = me.getAltura() - 36;
                        anchoModulo = me.getAncho() - 36;
                    }
                }

                if (modName.toLowerCase().contains("modulo horno")) {
                    if (descripcion.equalsIgnoreCase("Frente Falso")) {
                        largoModulo = me.getAncho() - 3;
                        anchoModulo = 0;
                    }
                }
                if (modName.toLowerCase().matches(".*\\d*\\s*nicho decorativo.*")) {
                    if (descripcion.equalsIgnoreCase("Techo/Piso")) {
                        largoModulo = me.getAncho();
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Laterales")) {
                        largoModulo = me.getAltura() - 18;
                        anchoModulo = 80;
                    } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                        largoModulo = me.getAncho() - 38;
                        anchoModulo = me.getProfundidad() - 20;
                    } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = me.getAltura() - 36;
                    } else if (descripcion.equalsIgnoreCase("Refuerzo")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = 100;
                    }
                }
                me.getLargos().put(descripcion, largoModulo);
                me.getAnchos().put(descripcion, anchoModulo);
            }        
        }
        formatoExcelExterior(modules, archivoDestino);
    }
       
    public void bañosInternasCSV(/*List<Despieces> listaInterior, List<Despieces> listaExterior,*/List<Despieces> modules, File archivoDestino) {

        for (Despieces me : modules) {
            me.getLargos().clear();
            me.getAnchos().clear();

            for (String descripcion : me.getDescripcion()) {
                System.out.println("DEBUG -> Modulo: '" + me.getModulo() + "' | Descripcion: '" + descripcion + "'");
                int largoModulo = 0;
                int anchoModulo = 0;
                String modName = me.getModulo();

                if (modName.toLowerCase().matches("modulo\\s*\\d*p.*")) {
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
                        anchoModulo = me.getProfundidad() - 5;
                    }
                }

                if (modName.toLowerCase().matches("modulo\\s*\\d*gav.*")) {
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
                        anchoModulo = me.getProfundidad() - 5;
                    } else if (descripcion.contains("Fondo de gaveta oc")) {
                        largoModulo = me.getRiel() + 10 - 36;
                        anchoModulo = me.getAncho() - 36 - 12 - 36;
                    } else if (descripcion.contains("Fondo de gaveta pirzul")) {
                        largoModulo = me.getAncho() - 36 - 75;
                        anchoModulo = 493;
                    } else if (descripcion.contains("Lateral de gaveta")) {
                        largoModulo = me.getRiel() + 10 - 36;
                        anchoModulo = 0;
                    } else if (descripcion.contains("F/A")) {
                        largoModulo = me.getAncho() - 12 - 36;
                        anchoModulo = 0;
                    } else if (descripcion.contains("F/A cortado")) {
                        largoModulo = me.getAncho() - 12 - 36;
                        anchoModulo = 0;
                    }
                }

                me.getLargos().put(descripcion, largoModulo);
                me.getAnchos().put(descripcion, anchoModulo);
            }

        }
        formatoExcelInterior(modules, archivoDestino);
    }

    public void bañosExternasCSV(/*List<Despieces> listaInterior, List<Despieces> listaExterior,*/ List<Despieces> modules, File archivoDestino) {
        for (Despieces me : modules) {
            me.getLargos().clear();
            me.getAnchos().clear();
            for (String descripcion : me.getDescripcion()) {
            System.out.println("DEBUG -> Modulo: '" + me.getModulo() + "' | Descripcion: '" + descripcion + "'");
                
            int largoModulo = 0;
            int anchoModulo = 0;
                
            String modName = me.getModulo();
                if (modName.toLowerCase().matches("modulo\\s*\\d*p.*")) {
                    if (descripcion.equalsIgnoreCase("puerta")) {
                        largoModulo = 0;
                        anchoModulo = me.getAncho() - 3;
                    }
                    if (descripcion.equalsIgnoreCase("puertas")) {
                        largoModulo = 0;
                        anchoModulo = (me.getAncho() - 6) / 2;
                    } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                        largoModulo = me.getAltura();
                        anchoModulo = me.getProfundidad() + 20;
                    } else if (descripcion.equalsIgnoreCase("Filler")) {
                        largoModulo = me.getAltura();
                        anchoModulo = 80;
                    }
                }

                if (modName.toLowerCase().matches(".*\\d*\\s*modulo\\s*\\d*gav.*")) {
                    if (descripcion.equalsIgnoreCase("Frente de gaveta sup")) {
                        largoModulo = me.getAncho() - 3;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("frente de gaveta inf")) {
                        largoModulo = me.getAncho() - 3;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                        largoModulo = me.getAltura();
                        anchoModulo = me.getProfundidad() + 20;
                    } else if (descripcion.equalsIgnoreCase("Filler")) {
                        largoModulo = me.getAltura();
                        anchoModulo = 80;
                    }
                }

                if (modName.toLowerCase().matches(".*\\d*\\s*estantes\\s*\\d*flotantes.*")) {
                    if (descripcion.equalsIgnoreCase("Puertas")) {
                        largoModulo = 0;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Filler")) {
                        largoModulo = 0;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Decorativo")) {
                        largoModulo = 0;
                        anchoModulo = 0;
                    }
                }
                if (modName.toLowerCase().matches(".*\\d*\\s*nicho decorativo.*")) {
                    if (descripcion.equalsIgnoreCase("Piso")) {
                        largoModulo = me.getAncho();
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Laterales")) {
                        largoModulo = me.getAltura() - 18;
                        anchoModulo = 80;
                    } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                        largoModulo = me.getAncho() - 38;
                        anchoModulo = me.getProfundidad() - 20;
                    } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = me.getAltura() - 36;
                    } else if (descripcion.equalsIgnoreCase("Refuerzo")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = 80;
                    }
                }
                me.getLargos().put(descripcion, largoModulo);
                me.getAnchos().put(descripcion, anchoModulo);
            }
        }
        formatoExcelExterior(modules, archivoDestino);
    }
    
    public void closetsCSV(/*List<Despieces> listaInterior, List<Despieces> listaExterior,*/ List<Despieces> modules, File archivoDestino) {
        for (Despieces me : modules) {
            me.getLargos().clear();
            me.getAnchos().clear();

            for (String descripcion : me.getDescripcion()) {
                System.out.println("DEBUG -> Modulo: '" + me.getModulo() + "' | Descripcion: '" + descripcion + "'");
                int largoModulo = 0;
                int anchoModulo = 0;
                String modName = me.getModulo();

                if (modName.toLowerCase().contains("closet")) {
                    if (descripcion.equalsIgnoreCase("Techo/piso")) {
                        largoModulo = me.getAncho();
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Lateral")) {
                        largoModulo = me.getAltura() - 36;
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Estantes Fijos")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Estantes Movil")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = me.getProfundidad() - 2;
                    } else if (descripcion.equalsIgnoreCase("Lateral Divisor")) {
                        largoModulo = me.getAltura() - 36;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = 10;
                    } else if (descripcion.equalsIgnoreCase("Fondo de gaveta")) {
                        largoModulo = me.getRiel() + 10 - 36;
                        anchoModulo = me.getAncho() - 36 - 12 - 36;
                    } else if (descripcion.equalsIgnoreCase("Lateral de gaveta")) {
                        largoModulo = me.getRiel() + 10 - 36;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("F/A")) {
                        largoModulo = me.getAncho() - 12 - 36;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("F/A cortado")) {
                        largoModulo = me.getAncho() - 12 - 36;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Frente de Gaveta")) {
                        largoModulo = me.getAncho() - 36 - 6;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Filler")) {
                        largoModulo = me.getAltura() + 100;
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
                        largoModulo = me.getAltura() - 36;
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Lateral/Interno")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = 10;
                    } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = me.getProfundidad() - 2;
                    } else if (descripcion.equalsIgnoreCase("Rodapie")) {
                        largoModulo = 0;
                        anchoModulo = 0;
                    }
                }
                //Closet #gavetas Xmm
                if (modName.toLowerCase().matches(".*\\d*\\s*closet\\s*\\d*gav.*")) {
                    if (descripcion.equalsIgnoreCase("Piso/Techo")) {
                        largoModulo = me.getAncho();
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Laterales")) {
                        largoModulo = me.getAltura() - 36;
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Refuerzo")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = 100;
                    } else if (descripcion.equalsIgnoreCase("Respaldo")) {
                        largoModulo = me.getAltura() - 36;
                        anchoModulo = me.getAncho() - 36;
                    } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = me.getProfundidad() - 2;
                    } else if (descripcion.equalsIgnoreCase("Fondo de gaveta")) {
                        largoModulo = me.getRiel() + 10 - 36;
                        anchoModulo = me.getAncho() - 36 - 12 - 36;
                    } else if (descripcion.equalsIgnoreCase("Laterales de gaveta")) {
                        largoModulo = me.getRiel() + 10 - 36;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("F/A")) {
                        largoModulo = me.getAncho() - 12 - 36;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("F/A cortado")) {
                        largoModulo = me.getAncho() - 12 - 36;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Frente de gaveta")) {
                        largoModulo = me.getAncho() - 36 - 6;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Filler")) {
                        largoModulo = me.getAltura() + 100;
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
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Laterales")) {
                        largoModulo = me.getAltura() - 36;
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Puerta")) {
                        largoModulo = me.getAltura() - 2;
                        anchoModulo = me.getAncho() - 3;
                    } else if (descripcion.equalsIgnoreCase("Filler")) {
                        largoModulo = me.getAltura() + 100;
                        anchoModulo = 80;
                    } else if (descripcion.equalsIgnoreCase("Decorativos")) {
                        largoModulo = me.getAltura() + 10;
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Puertas")) {
                        largoModulo = me.getAltura() - 2;
                        anchoModulo = (me.getAncho() - 6) / 2;
                    }

                }

                //Zapatera
                if (modName.toLowerCase().matches("zapatera")) {
                    if (descripcion.equalsIgnoreCase("Piso/Techo")) {
                        largoModulo = me.getAncho();
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Laterales")) {
                        largoModulo = me.getAltura() - 36;
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Estante movil")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = me.getProfundidad() - 2;
                    } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = 10;
                    } else if (descripcion.equalsIgnoreCase("Rodapie")) {
                        largoModulo = 0;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Rodapie lado")) {
                        largoModulo = 0;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Filler")) {
                        largoModulo = me.getAltura() + 100;
                        anchoModulo = 80;
                    } else if (descripcion.equalsIgnoreCase("Decorativos")) {
                        largoModulo = me.getAltura() + 10;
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
                        largoModulo = me.getAltura() - 36;
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = 10;
                    } else if (descripcion.equalsIgnoreCase("Fondo de gaveta")) {
                        largoModulo = 0;
                        anchoModulo = me.getAncho() - 36 - 12 - 36;
                    } else if (descripcion.equalsIgnoreCase("Lateral de gaveta")) {
                        largoModulo = me.getRiel() + 10 - 36;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("F/A")) {
                        largoModulo = me.getAncho() - 12 - 36;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("F/A cortado")) {
                        largoModulo = me.getAncho() - 12 - 36;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Frente de Gaveta")) {
                        largoModulo = me.getAncho() - 36 - 6;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Rodapie")) {
                        largoModulo = 0;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Filler")) {
                        largoModulo = me.getAltura() + 100;
                        anchoModulo = 80;
                    } else if (descripcion.equalsIgnoreCase("Decorativos")) {
                        largoModulo = me.getAltura() + 10;
                        anchoModulo = me.getProfundidad();
                    }
                }

                if (modName.toLowerCase().matches("coqueta")) {
                    if (descripcion.equalsIgnoreCase("Piso")) {
                        largoModulo = me.getAncho();
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Laterales")) {
                        largoModulo = me.getAltura() - 36;
                        anchoModulo = me.getProfundidad();
                    } else if (descripcion.equalsIgnoreCase("Refuerzos")) {
                        largoModulo = me.getAncho() - 36;
                        anchoModulo = 10;
                    } else if (descripcion.equalsIgnoreCase("Fondo de gaveta")) {
                        largoModulo = 0;
                        anchoModulo = me.getAncho() - 36 - 12 - 36;
                    } else if (descripcion.equalsIgnoreCase("Lateral de gaveta")) {
                        largoModulo = me.getRiel() + 10 - 36;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("F/A")) {
                        largoModulo = me.getAncho() - 12 - 36;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("F/A cortado")) {
                        largoModulo = me.getAncho() - 12 - 36;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Frente de gaveta")) {
                        largoModulo = me.getAncho() - 36 - 6;
                        anchoModulo = 0;
                    } else if (descripcion.equalsIgnoreCase("Sobre")) {
                        largoModulo = me.getAncho();
                        anchoModulo = me.getProfundidad();
                    }
                }
                me.getLargos().put(descripcion, largoModulo);
                me.getAnchos().put(descripcion, anchoModulo);
            }
        }
        //generarExcelConDosHojas(listaInterior, listaExterior, archivoDestino);
        formatoExcelInterior(modules, archivoDestino);
    }
    
    
    private XSSFCellStyle colorCremita(XSSFWorkbook workbook, XSSFCellStyle estiloBase) {
        XSSFCellStyle estiloColorCrema = workbook.createCellStyle();
        estiloColorCrema.cloneStyleFrom(estiloBase);
        XSSFColor colorCremita = new XSSFColor(new java.awt.Color(255, 242, 204), new DefaultIndexedColorMap());
        estiloColorCrema.setFillForegroundColor(colorCremita);
        estiloColorCrema.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return estiloColorCrema;
    }
    
    private XSSFCellStyle colorCremoso(XSSFWorkbook workbook, XSSFCellStyle estiloBase) {
        XSSFCellStyle estiloColorCrema = workbook.createCellStyle();
        estiloColorCrema.cloneStyleFrom(estiloBase);
        XSSFColor colorCremoso = new XSSFColor(new java.awt.Color(255, 230, 153), new DefaultIndexedColorMap());
        estiloColorCrema.setFillForegroundColor(colorCremoso);
        estiloColorCrema.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return estiloColorCrema;
    }
    
    private XSSFCellStyle colorRojo(XSSFWorkbook workbook, XSSFCellStyle estiloBase) {
        XSSFCellStyle estiloColorRojo = workbook.createCellStyle();
        estiloColorRojo.cloneStyleFrom(estiloBase);
        XSSFColor colorRojo = new XSSFColor(new java.awt.Color(255, 0, 0), new DefaultIndexedColorMap());
        estiloColorRojo.setFillForegroundColor(colorRojo);
        estiloColorRojo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return estiloColorRojo;
    }
    
    private XSSFCellStyle colorAzul(XSSFWorkbook workbook, XSSFCellStyle estiloBase) {
        XSSFCellStyle estiloColorRojo = workbook.createCellStyle();
        estiloColorRojo.cloneStyleFrom(estiloBase);
        XSSFColor colorAzul = new XSSFColor(new java.awt.Color(0, 112, 192), new DefaultIndexedColorMap());
        estiloColorRojo.setFillForegroundColor(colorAzul);
        estiloColorRojo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return estiloColorRojo;
    }
    
    private XSSFCellStyle colorVerde(XSSFWorkbook workbook, XSSFCellStyle estiloBase) {
        XSSFCellStyle estiloColorRojo = workbook.createCellStyle();
        estiloColorRojo.cloneStyleFrom(estiloBase);
        XSSFColor colorVerde = new XSSFColor(new java.awt.Color(146, 208, 80), new DefaultIndexedColorMap());
        estiloColorRojo.setFillForegroundColor(colorVerde);
        estiloColorRojo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return estiloColorRojo;
    }
    
    private XSSFCellStyle colorAmarillo(XSSFWorkbook workbook, XSSFCellStyle estiloBase) {
        XSSFCellStyle estiloColorRojo = workbook.createCellStyle();
        estiloColorRojo.cloneStyleFrom(estiloBase);
        XSSFColor colorAmarillo = new XSSFColor(new java.awt.Color(255, 217, 102), new DefaultIndexedColorMap());
        estiloColorRojo.setFillForegroundColor(colorAmarillo);
        estiloColorRojo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return estiloColorRojo;
    }
    
    private XSSFCellStyle colorCeleste(XSSFWorkbook workbook, XSSFCellStyle estiloBase) {
        XSSFCellStyle estiloColorCeleste = workbook.createCellStyle();
        estiloColorCeleste.cloneStyleFrom(estiloBase);
        XSSFColor colorCeleste = new XSSFColor(new java.awt.Color(217, 225, 242), new DefaultIndexedColorMap());
        estiloColorCeleste.setFillForegroundColor(colorCeleste);
        estiloColorCeleste.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return estiloColorCeleste;
    }
    
    private static CellStyle centradoArial(XSSFWorkbook workbook) {
        CellStyle estilo = workbook.createCellStyle();
        Font fuente = workbook.createFont();
        fuente.setFontName("Arial");
        fuente.setFontHeightInPoints((short) 9);
        estilo.setFont(fuente);
        estilo.setAlignment(HorizontalAlignment.CENTER);
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);
        return estilo;
    }
    
    private static CellStyle centradoCalibri(XSSFWorkbook workbook) {
        CellStyle estilo = workbook.createCellStyle();
        Font fuente = workbook.createFont();
        fuente.setFontName("Calibri");
        fuente.setBold(true);
        fuente.setFontHeightInPoints((short) 11);
        XSSFColor celesteLetra = new XSSFColor(new java.awt.Color(68, 114, 196), new DefaultIndexedColorMap());
        ((XSSFFont) fuente).setColor(celesteLetra);
        estilo.setFont(fuente);
        estilo.setAlignment(HorizontalAlignment.CENTER);
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);
        return estilo;
    }
    
    private void formatoExcelInterior(List<Despieces> modules, File archivoDestino){
        int item = 1;
        char letra = 'A';

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Blanco HR");
            
            //========== Ajustes del tamaño de las columnas ==========
            sheet.setColumnWidth(0, (int) ((5 + 0.71) * 256));       // A
            sheet.setColumnWidth(1, (int) ((8.14 + 0.71) * 256));    // B
            sheet.setColumnWidth(2, (int) ((8.14 + 0.71) * 256));    // C
            for (int i = 3; i <= 7; i++) {                 
                sheet.setColumnWidth(i, (int) ((6 + 0.71) * 256)); // D-H
            }
            sheet.setColumnWidth(8, (int) ((24.86 + 0.71) * 256));   // I
            sheet.setColumnWidth(9, (int) ((19.14 + 0.71) * 256));   // J
            sheet.setColumnWidth(10, (int) ((13.71 + 0.71) * 256));  // K
            sheet.setColumnWidth(11, (int) ((11.57 + 0.71) * 256));  // L

            // ========= FUENTES Y ESTILOS ==========
            Font fuente11 = workbook.createFont(); //Fuente 11
            fuente11.setBold(true);
            fuente11.setFontHeightInPoints((short) 11);
            fuente11.setFontName("Univers Condensed Light");
            CellStyle estilo11 = workbook.createCellStyle();
            estilo11.setFont(fuente11);
            estilo11.setAlignment(HorizontalAlignment.LEFT);
            estilo11.setVerticalAlignment(VerticalAlignment.TOP);
            
            Font fuente11centrado = workbook.createFont(); //Fuente 11 centrada
            fuente11centrado.setBold(true);
            fuente11centrado.setFontHeightInPoints((short) 11);
            fuente11centrado.setFontName("Univers Condensed Light");
            CellStyle estilo11centrado = workbook.createCellStyle();
            estilo11centrado.setFont(fuente11centrado);
            estilo11centrado.setAlignment(HorizontalAlignment.CENTER);
            estilo11centrado.setVerticalAlignment(VerticalAlignment.CENTER);
            
            Font fuente10 = workbook.createFont(); //Fuente 10
            fuente10.setBold(true);
            fuente10.setFontName("Arial");
            fuente10.setFontHeightInPoints((short) 10);
            XSSFCellStyle estiloNormal = workbook.createCellStyle();
            estiloNormal.setFont(fuente10);
            CellStyle estilo10 = workbook.createCellStyle();
            estilo10.setFont(fuente10);
            estilo10.setAlignment(HorizontalAlignment.CENTER);
            estilo10.setVerticalAlignment(VerticalAlignment.CENTER);
            
            Font fuente9 = workbook.createFont(); //Fuente 9
            fuente9.setBold(true);
            fuente9.setFontName("Univers Condensed Light");
            fuente9.setFontHeightInPoints((short) 9); 
            XSSFCellStyle estiloPequeño = workbook.createCellStyle();
            estiloPequeño.setFont(fuente9);
            CellStyle estilo9 = workbook.createCellStyle();
            estilo9.setFont(fuente9);
            estilo9.setAlignment(HorizontalAlignment.LEFT);
            estilo9.setVerticalAlignment(VerticalAlignment.TOP);
            
            Font fuente9centrado = workbook.createFont(); //Fuente 9 centrada
            fuente9centrado.setBold(true);
            fuente9centrado.setFontName("Univers Condensed Light");
            fuente9.setFontHeightInPoints((short) 9); 
            XSSFCellStyle estiloPequeñoCentrado = workbook.createCellStyle();
            estiloPequeñoCentrado.setFont(fuente9);
            CellStyle estilo9centrado = workbook.createCellStyle();
            estilo9centrado.setFont(fuente9);
            estilo9centrado.setAlignment(HorizontalAlignment.CENTER);
            estilo9centrado.setVerticalAlignment(VerticalAlignment.CENTER);
            
            Font fuente8 = workbook.createFont(); //Fuente 8
            fuente8.setBold(true);
            fuente8.setFontName("Arial");
            fuente8.setFontHeightInPoints((short) 8);
            XSSFCellStyle estiloPequeñito = workbook.createCellStyle();
            estiloPequeñito.setFont(fuente8);
            CellStyle estilo8 = workbook.createCellStyle();
            estilo8.setFont(fuente8);
            estilo8.setAlignment(HorizontalAlignment.CENTER);
            estilo8.setVerticalAlignment(VerticalAlignment.CENTER);
            
            // ====================== Inicialización de los colores de las casillas =======================
            XSSFCellStyle colorCremita = colorCremita(workbook, (XSSFCellStyle) estilo11);
            XSSFCellStyle colorCremita9 = colorCremita(workbook, (XSSFCellStyle) estilo9);
            XSSFCellStyle colorCremita9centrado = colorCremita(workbook, (XSSFCellStyle) estilo9centrado);
            XSSFCellStyle colorCremoso = colorCremoso(workbook, (XSSFCellStyle) estilo9);
            XSSFCellStyle colorRojo = colorRojo(workbook, (XSSFCellStyle) estilo9);
            XSSFCellStyle colorAzul = colorAzul(workbook, (XSSFCellStyle) estilo9centrado);
            XSSFCellStyle colorVerde = colorVerde(workbook, (XSSFCellStyle)estilo9centrado);
            XSSFCellStyle colorAmarillo = colorAmarillo(workbook, (XSSFCellStyle) estilo9centrado);
            XSSFCellStyle colorCeleste = colorCeleste(workbook, (XSSFCellStyle) estilo8);
            
            CellStyle arialC = centradoArial(workbook);
            CellStyle calibriC = centradoCalibri(workbook);

            // ==== ESTRUCTURA SUPERIOR (Filas 1 a 5) ====
            for (int i = 0; i <= 6; i++) {
                sheet.createRow(i);
            }
            
            // FILA 1
            Row fila0 = sheet.getRow(0);
            fila0.createCell(0).setCellValue("Cliente");
            fila0.getCell(0).setCellStyle(colorCremita); //Color cremita
            fila0.createCell(2).setCellValue("ARTKITCHEN");
            fila0.getCell(2).setCellStyle(estiloPequeñoCentrado);
            fila0.createCell(8).setCellValue("PROYECTO");
            fila0.getCell(8).setCellStyle(colorCremoso); //Color cremoso
            fila0.createCell(9).setCellStyle(colorRojo); //Color rojo
           
            // FILA 2
            Row fila1 = sheet.getRow(1);
            fila1.createCell(0).setCellValue("Dirección");
            fila1.getCell(0).setCellStyle(colorCremita); //Color cremita
            fila1.createCell(2).setCellValue("Grecia, Frente Parque Activa, Radial Arnoldo Kopper");
            fila1.getCell(2).setCellStyle(estilo9); //Fuente de tamaño 9

            // FILA 3
            Row fila2 = sheet.getRow(2);
            fila2.createCell(0).setCellValue("Tablero Color");
            fila2.getCell(0).setCellStyle(colorCremita9); //Color cremita9

            fila2.createCell(6).setCellValue("ESPESOR:");
            fila2.getCell(6).setCellStyle(colorCremita9centrado); //Color cremita
            fila2.createCell(8).setCellValue("");
            fila2.getCell(8).setCellStyle(colorCremita); //Color cremita
            fila2.createCell(9).setCellValue("18 mm");
            fila2.getCell(9).setCellStyle(estilo11centrado);

            // FILA 4
            Row fila3 = sheet.getRow(3);
            fila3.createCell(0).setCellValue("Tapeta Color");
            fila3.getCell(0).setCellStyle(colorCremita9); //Color cremita
            fila3.createCell(6).setCellValue("ESPESOR:");
            fila3.getCell(6).setCellStyle(colorCremita9centrado); //Color cremita
            fila3.createCell(8).setCellValue("");
            fila3.getCell(8).setCellStyle(colorCremita); //Color cremita
            fila3.createCell(9).setCellValue("Gruesa");
            fila3.getCell(9).setCellStyle(estilo11centrado);

            // FILA 5
            Row fila4 = sheet.getRow(4);
            fila4.createCell(0).setCellValue("Medidas en mm");
            fila4.getCell(0).setCellStyle(colorAzul); //Color azul
            fila4.createCell(4).setCellValue("Cantos a Tapetear");
            fila4.getCell(4).setCellStyle(colorVerde); //Color verde
            fila4.createCell(8).setCellValue("Módulo");
            fila4.getCell(8).setCellStyle(colorAmarillo); //Color amarillo
            fila4.createCell(9).setCellValue("Detalles de Pieza");
            fila4.getCell(9).setCellStyle(colorAmarillo); //Color amarillo
            fila4.createCell(10).setCellValue("Detalles de Tapeta");
            fila4.getCell(10).setCellStyle(colorAmarillo); //Color amarillo
            fila4.createCell(11).setCellValue("Color Tapeta");
            fila4.getCell(11).setCellStyle(colorAmarillo); //Color amarillo
            fila4.createCell(12).setCellValue("Diseño");
            fila4.getCell(12).setCellStyle(colorAmarillo);
            fila4.createCell(13).setCellValue("Armado");
            fila4.getCell(13).setCellStyle(colorAmarillo);
            
            //FILA 6
            Row fila5 = sheet.getRow(5);
            fila5.createCell(0).setCellValue("ITÉM");
            fila5.getCell(0).setCellStyle(colorCeleste);
            fila5.createCell(1).setCellValue("Largo mm");
            fila5.getCell(1).setCellStyle(estilo8);
            fila5.createCell(2).setCellValue("Ancho mm");
            fila5.getCell(2).setCellStyle(estilo8);
            fila5.createCell(3).setCellValue("Cant.");
            fila5.getCell(3).setCellStyle(estilo8);
            fila5.createCell(4).setCellValue("L");
            fila5.getCell(4).setCellStyle(estilo10);
            fila5.createCell(5).setCellValue("L");
            fila5.getCell(5).setCellStyle(estilo10);
            fila5.createCell(6).setCellValue("A");
            fila5.getCell(6).setCellStyle(estilo10);
            fila5.createCell(7).setCellValue("A");
            fila5.getCell(7).setCellStyle(estilo10);
            fila5.createCell(8).setCellValue("Módulo");
            fila5.getCell(8).setCellStyle(estilo10);
            fila5.createCell(9).setCellValue("DESCRIPCION PZ");
            fila5.getCell(9).setCellStyle(estilo10);
            fila5.createCell(10).setCellValue("Tapeta Grosor");
            fila5.getCell(10).setCellStyle(estilo10);
            fila5.createCell(11).setCellValue("Color Tapeta");
            fila5.getCell(11).setCellStyle(estilo10);

            // ========================== FUSIONES ===========================
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1));  // A1:B1
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 1));  // A2:B2
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 1));  // A3:B3
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 0, 1));  // A4:B4
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 2, 7));  // C1:H1
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 9, 10)); // J1:K1
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 2, 10)); // C2:K2
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 2, 5)); // C3:F3
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 9, 10)); //J2:K2
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 9, 10)); //J3:K3
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 2, 5)); //C4:F4
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 6, 7));  // G3:H3
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 6, 7));  // G3:H3 //Fila 3, Columna 6 y 7
            sheet.addMergedRegion(new CellRangeAddress(4, 4, 0, 3));  // A5:D5
            sheet.addMergedRegion(new CellRangeAddress(4, 4, 4, 7));  // E5:H5

            // ==== DATOS DESPUÉS DE FILA 5 ====
            int rowIndex = 6;
            for (Despieces me : modules) {
                boolean primeraFilaModulo = true;

                for (String descripcion : me.getDescripcion()) {
                    int largoModulo = me.getLargos().getOrDefault(descripcion, 0);
                    int anchoModulo = me.getAnchos().getOrDefault(descripcion, 0);

                    String modName = me.getModulo();

                    // Condiciones para largo/ancho según el tipo de módulo y descripción
                    int cantidad = me.getCantidades().getOrDefault(descripcion, 0);
                    String letraModulo = String.valueOf(letra);
                    String descripcionLetra = letraModulo + ". " + descripcion;
                    String moduloLetra = primeraFilaModulo ? (letraModulo + ". " + me.getModulo()) : "";

                    Row row = sheet.createRow(rowIndex++);
                    int col = 0;
                    Cell celdaItem = row.createCell(col++);
                    celdaItem.setCellValue(item++);
                    celdaItem.setCellStyle(colorCeleste);
                    
                    // Resto de columnas centradas
                    Cell celdaLargo = row.createCell(col++);
                    celdaLargo.setCellValue(largoModulo);
                    celdaLargo.setCellStyle(arialC);

                    Cell celdaAncho = row.createCell(col++);
                    celdaAncho.setCellValue(anchoModulo);
                    celdaAncho.setCellStyle(arialC);

                    Cell celdaCantidad = row.createCell(col++);
                    celdaCantidad.setCellValue(cantidad);
                    celdaCantidad.setCellStyle(arialC);

                    for (int i = 0; i < 4; i++) { // columnas de "x"
                        Cell celdaX = row.createCell(col++);
                        celdaX.setCellValue("x");
                        celdaX.setCellStyle(arialC);
                    }

                    // Módulo
                    Cell celdaModulo = row.createCell(col++);
                    celdaModulo.setCellValue(moduloLetra);
                    celdaModulo.setCellStyle(calibriC);

                    // Descripción
                    Cell celdaDescripcion = row.createCell(col++);
                    celdaDescripcion.setCellValue(descripcionLetra + ".");
                    celdaDescripcion.setCellStyle(arialC);

                    // Grosor
                    Cell celdaGrosor = row.createCell(col++);
                    celdaGrosor.setCellValue(me.getGrosor());
                    if(me.getGrosor().equals("Gruesa")){
                        Font fuente = workbook.createFont();
                        fuente.setBold(true);
                        celdaGrosor.setCellStyle(arialC);
                    }
                    celdaGrosor.setCellStyle(arialC);

                    // Color
                    Cell celdaColor = row.createCell(col++);
                    celdaColor.setCellValue(me.getColor());
                    celdaColor.setCellStyle(arialC);

                    primeraFilaModulo = false;
                }
                letra++;
            }

            // Bordes para A1 hasta K4
            for (int rowIdx = 0; rowIdx <= 3; rowIdx++) {
                Row fila = sheet.getRow(rowIdx);
                if (fila == null) {
                    fila = sheet.createRow(rowIdx);
                }

                for (int colIdx = 0; colIdx <= 10; colIdx++) { // A-K => 0-10
                    Cell celda = fila.getCell(colIdx);
                    if (celda == null) {
                        celda = fila.createCell(colIdx);
                    }
                    CellStyle estiloOriginal = celda.getCellStyle();
                    XSSFCellStyle estiloConBordes = workbook.createCellStyle();
                    if (estiloOriginal != null) {
                        estiloConBordes.cloneStyleFrom(estiloOriginal);
                    }
                    estiloConBordes.setBorderTop(BorderStyle.THIN);
                    estiloConBordes.setBorderBottom(BorderStyle.THIN);
                    estiloConBordes.setBorderLeft(BorderStyle.THIN);
                    estiloConBordes.setBorderRight(BorderStyle.THIN);
                    celda.setCellStyle(estiloConBordes);
                }
            }

            // Bordes para A5 hasta L91
            for (int rowIdx = 4; rowIdx <= 90; rowIdx++) {
                Row fila = sheet.getRow(rowIdx);
                if (fila == null) {
                    fila = sheet.createRow(rowIdx);
                }
                for (int colIdx = 0; colIdx <= 13; colIdx++) { // A-L => 0-11
                    Cell celda = fila.getCell(colIdx);
                    if (celda == null) {
                        celda = fila.createCell(colIdx);
                    }
                    CellStyle estiloOriginal = celda.getCellStyle();
                    XSSFCellStyle estiloConBordes = workbook.createCellStyle();
                    if (estiloOriginal != null) {
                        estiloConBordes.cloneStyleFrom(estiloOriginal);
                    }
                    estiloConBordes.setBorderTop(BorderStyle.THIN);
                    estiloConBordes.setBorderBottom(BorderStyle.THIN);
                    estiloConBordes.setBorderLeft(BorderStyle.THIN);
                    estiloConBordes.setBorderRight(BorderStyle.THIN);
                    celda.setCellStyle(estiloConBordes);
                }
            }
            
            try (FileOutputStream out = new FileOutputStream(archivoDestino)) {
                workbook.write(out);
                JOptionPane.showMessageDialog(null, "Archivo Excel creado con éxito.");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al crear el Excel: " + e.getMessage());
        }
    }
    
    private void formatoExcelExterior(List<Despieces> modules, File archivoDestino){
        int item = 1;
        char letra = 'A';

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Color 2");
            
            //========== Ajustes del tamaño de las columnas ==========
            sheet.setColumnWidth(0, (int) ((3.56 + 0.71) * 256));       // A
            sheet.setColumnWidth(1, (int) ((7.22 + 0.71) * 256));    // B
            sheet.setColumnWidth(2, (int) ((7.56 + 0.71) * 256));    // C
            for (int i = 3; i <= 7; i++) {                 
                sheet.setColumnWidth(i, (int) ((6 + 0.71) * 256)); // D-H
            }
            sheet.setColumnWidth(8, (int) ((28.33 + 0.71) * 256));   // I
            sheet.setColumnWidth(9, (int) ((17.56 + 0.71) * 256));   // J
            sheet.setColumnWidth(10, (int) ((13.67 + 0.71) * 256));  // K
            sheet.setColumnWidth(11, (int) ((11.56 + 0.71) * 256));  // L

            // ========= FUENTES Y ESTILOS ==========
            Font fuente11 = workbook.createFont(); //Fuente 11
            fuente11.setBold(true);
            fuente11.setFontHeightInPoints((short) 11);
            fuente11.setFontName("Univers Condensed Light");
            CellStyle estilo11 = workbook.createCellStyle();
            estilo11.setFont(fuente11);
            estilo11.setAlignment(HorizontalAlignment.LEFT);
            estilo11.setVerticalAlignment(VerticalAlignment.TOP);
            
            Font fuente11centrado = workbook.createFont(); //Fuente 11 centrada
            fuente11centrado.setBold(true);
            fuente11centrado.setFontHeightInPoints((short) 11);
            fuente11centrado.setFontName("Univers Condensed Light");
            CellStyle estilo11centrado = workbook.createCellStyle();
            estilo11centrado.setFont(fuente11centrado);
            estilo11centrado.setAlignment(HorizontalAlignment.CENTER);
            estilo11centrado.setVerticalAlignment(VerticalAlignment.CENTER);
            
            Font fuente10 = workbook.createFont(); //Fuente 10
            fuente10.setBold(true);
            fuente10.setFontName("Arial");
            fuente10.setFontHeightInPoints((short) 10);
            XSSFCellStyle estiloNormal = workbook.createCellStyle();
            estiloNormal.setFont(fuente10);
            CellStyle estilo10 = workbook.createCellStyle();
            estilo10.setFont(fuente10);
            estilo10.setAlignment(HorizontalAlignment.CENTER);
            estilo10.setVerticalAlignment(VerticalAlignment.CENTER);
            
            Font fuente9 = workbook.createFont(); //Fuente 9
            fuente9.setBold(true);
            fuente9.setFontName("Univers Condensed Light");
            fuente9.setFontHeightInPoints((short) 9); 
            XSSFCellStyle estiloPequeño = workbook.createCellStyle();
            estiloPequeño.setFont(fuente9);
            CellStyle estilo9 = workbook.createCellStyle();
            estilo9.setFont(fuente9);
            estilo9.setAlignment(HorizontalAlignment.LEFT);
            estilo9.setVerticalAlignment(VerticalAlignment.TOP);
            
            Font fuente9centrado = workbook.createFont(); //Fuente 9 centrada
            fuente9centrado.setBold(true);
            fuente9centrado.setFontName("Univers Condensed Light");
            fuente9.setFontHeightInPoints((short) 9); 
            XSSFCellStyle estiloPequeñoCentrado = workbook.createCellStyle();
            estiloPequeñoCentrado.setFont(fuente9);
            CellStyle estilo9centrado = workbook.createCellStyle();
            estilo9centrado.setFont(fuente9);
            estilo9centrado.setAlignment(HorizontalAlignment.CENTER);
            estilo9centrado.setVerticalAlignment(VerticalAlignment.CENTER);
            
            Font fuente8 = workbook.createFont(); //Fuente 8
            fuente8.setBold(true);
            fuente8.setFontName("Arial");
            fuente8.setFontHeightInPoints((short) 8);
            XSSFCellStyle estiloPequeñito = workbook.createCellStyle();
            estiloPequeñito.setFont(fuente8);
            CellStyle estilo8 = workbook.createCellStyle();
            estilo8.setFont(fuente8);
            estilo8.setAlignment(HorizontalAlignment.CENTER);
            estilo8.setVerticalAlignment(VerticalAlignment.CENTER);
            
            // ====================== Inicialización de los colores de las casillas =======================
            XSSFCellStyle colorCremita = colorCremita(workbook, (XSSFCellStyle) estilo11);
            XSSFCellStyle colorCremita9 = colorCremita(workbook, (XSSFCellStyle) estilo9);
            XSSFCellStyle colorCremita9centrado = colorCremita(workbook, (XSSFCellStyle) estilo9centrado);
            XSSFCellStyle colorCremoso = colorCremoso(workbook, (XSSFCellStyle) estilo9);
            XSSFCellStyle colorRojo = colorRojo(workbook, (XSSFCellStyle) estilo9);
            XSSFCellStyle colorAzul = colorAzul(workbook, (XSSFCellStyle) estilo9centrado);
            XSSFCellStyle colorVerde = colorVerde(workbook, (XSSFCellStyle)estilo9centrado);
            XSSFCellStyle colorAmarillo = colorAmarillo(workbook, (XSSFCellStyle) estilo9centrado);
            XSSFCellStyle colorCeleste = colorCeleste(workbook, (XSSFCellStyle) estilo8);
            
            CellStyle arialC = centradoArial(workbook);
            CellStyle calibriC = centradoCalibri(workbook);

            // ==== ESTRUCTURA SUPERIOR (Filas 1 a 5) ====
            for (int i = 0; i <= 8; i++) {
                sheet.createRow(i);
            }
            
            // FILA 1
            Row fila0 = sheet.getRow(0);
            fila0.createCell(0).setCellValue("Fecha");
            fila0.getCell(0).setCellStyle(colorCremita); //Color cremita
            fila0.createCell(2).setCellFormula("NOW()");
            fila0.getCell(2).setCellStyle(estilo9);

            // FILA 2
            Row fila1 = sheet.getRow(1);
            fila1.createCell(0).setCellValue("Cliente");
            fila1.getCell(0).setCellStyle(colorCremita); //Color cremita
            fila1.createCell(2).setCellValue("ARTKITCHEN");
            fila1.getCell(2).setCellStyle(estiloPequeñoCentrado);
            fila1.createCell(8).setCellValue("PROYECTO");
            fila1.getCell(8).setCellStyle(colorCremoso); //Color cremoso
            fila1.createCell(9).setCellStyle(colorRojo); //Color rojo
           
            // FILA 3
            Row fila2 = sheet.getRow(2);
            fila2.createCell(0).setCellValue("Dirección");
            fila2.getCell(0).setCellStyle(colorCremita); //Color cremita
            fila2.createCell(2).setCellValue("Grecia, Frente Parque Activa, Radial Arnoldo Kopper");
            fila2.getCell(2).setCellStyle(estilo9); //Fuente de tamaño 9

            // FILA 4
            Row fila3 = sheet.getRow(3);
            fila3.createCell(0).setCellValue("Teléfono:");
            fila3.getCell(0).setCellStyle(colorCremita);
            fila3.createCell(2).setCellValue("8844-4667 y 7071-2167");
            fila3.getCell(2).setCellStyle(estilo9);
            
            // FILA 5
            Row fila4 = sheet.getRow(4);
            fila4.createCell(0).setCellValue("Tablero Color");
            fila4.getCell(0).setCellStyle(colorCremita9); //Color cremita9
            fila4.createCell(6).setCellValue("ESPESOR:");
            fila4.getCell(6).setCellStyle(colorCremita9centrado); //Color cremita
            fila4.createCell(8).setCellValue("");
            fila4.getCell(8).setCellStyle(colorCremita); //Color cremita
            fila4.createCell(9).setCellValue("18 mm");
            fila4.getCell(9).setCellStyle(estilo11centrado);

            // FILA 6
            Row fila5 = sheet.getRow(5);
            fila5.createCell(0).setCellValue("Tapeta Color");
            fila5.getCell(0).setCellStyle(colorCremita9); //Color cremita
            fila5.createCell(6).setCellValue("ESPESOR:");
            fila5.getCell(6).setCellStyle(colorCremita9centrado); //Color cremita
            fila5.createCell(8).setCellValue("");
            fila5.getCell(8).setCellStyle(colorCremita); //Color cremita
            fila5.createCell(9).setCellValue("Delgada");
            fila5.getCell(9).setCellStyle(estilo11centrado);

            // FILA 7
            Row fila6 = sheet.getRow(6);
            fila6.createCell(0).setCellValue("Medidas en mm");
            fila6.getCell(0).setCellStyle(colorAzul); //Color azul
            fila6.createCell(4).setCellValue("Cantos a Tapetear");
            fila6.getCell(4).setCellStyle(colorVerde); //Color verde
            fila6.createCell(8).setCellValue("Módulo");
            fila6.getCell(8).setCellStyle(colorAmarillo); //Color amarillo
            fila6.createCell(9).setCellValue("Detalles de Pieza");
            fila6.getCell(9).setCellStyle(colorAmarillo); //Color amarillo
            fila6.createCell(10).setCellValue("Detalles de Tapeta");
            fila6.getCell(10).setCellStyle(colorAmarillo); //Color amarillo
            fila6.createCell(11).setCellValue("Color Tapeta");
            fila6.getCell(11).setCellStyle(colorAmarillo); //Color amarillo
            fila6.createCell(12).setCellValue("Diseño");
            fila6.getCell(12).setCellStyle(colorAmarillo);
            fila6.createCell(13).setCellValue("Armado");
            fila6.getCell(13).setCellStyle(colorAmarillo);
            
            //FILA 8
            Row fila7 = sheet.getRow(7);
            fila7.createCell(0).setCellValue("ITÉM");
            fila7.getCell(0).setCellStyle(colorCeleste);
            fila7.createCell(1).setCellValue("Largo mm");
            fila7.getCell(1).setCellStyle(estilo8);
            fila7.createCell(2).setCellValue("Ancho mm");
            fila7.getCell(2).setCellStyle(estilo8);
            fila7.createCell(3).setCellValue("Cant.");
            fila7.getCell(3).setCellStyle(estilo8);
            fila7.createCell(4).setCellValue("L");
            fila7.getCell(4).setCellStyle(estilo10);
            fila7.createCell(5).setCellValue("L");
            fila7.getCell(5).setCellStyle(estilo10);
            fila7.createCell(6).setCellValue("A");
            fila7.getCell(6).setCellStyle(estilo10);
            fila7.createCell(7).setCellValue("A");
            fila7.getCell(7).setCellStyle(estilo10);
            fila7.createCell(8).setCellValue("Módulo");
            fila7.getCell(8).setCellStyle(estilo10);
            fila7.createCell(9).setCellValue("DESCRIPCION PZ");
            fila7.getCell(9).setCellStyle(estilo10);
            fila7.createCell(10).setCellValue("Tapeta Grosor");
            fila7.getCell(10).setCellStyle(estilo10);
            fila7.createCell(11).setCellValue("Color Tapeta");
            fila7.getCell(11).setCellStyle(estilo10);

            // ========================== FUSIONES ===========================
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1)); //A1:B1
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 2, 10)); //C1:K1
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 1)); // A2:B2
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 2, 7)); // C2:H2
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 9, 10)); //J2:K2
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 1)); // A3:B3
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 0, 1)); // A4:B4
            sheet.addMergedRegion(new CellRangeAddress(4, 4, 0, 1)); // A5:B5
            sheet.addMergedRegion(new CellRangeAddress(5, 5, 0, 1)); // A6:B6
            
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 2, 10));  // C3:K3
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 2, 10)); // C4:K4
            sheet.addMergedRegion(new CellRangeAddress(4, 4, 2, 5)); // C5:F5
            sheet.addMergedRegion(new CellRangeAddress(4, 4, 9, 10)); //J4:K4
            sheet.addMergedRegion(new CellRangeAddress(5, 5, 9, 10)); //J5:K5
            sheet.addMergedRegion(new CellRangeAddress(5, 5, 2, 5)); //C6:F6
            sheet.addMergedRegion(new CellRangeAddress(4, 4, 6, 7));  // G5:H5
            sheet.addMergedRegion(new CellRangeAddress(5, 5, 6, 7));  // G5:H5 //Fila 5, Columna 6 y 7
            sheet.addMergedRegion(new CellRangeAddress(6, 6, 0, 3));  // A7:D7
            sheet.addMergedRegion(new CellRangeAddress(6, 6, 4, 7));  // E7:H7

            // ==== DATOS DESPUÉS DE FILA 6 ====
            int rowIndex = 8;
            for (Despieces me : modules) {
                boolean primeraFilaModulo = true;

                for (String descripcion : me.getDescripcion()) {
                    int largoModulo = me.getLargos().getOrDefault(descripcion, 0);
                    int anchoModulo = me.getAnchos().getOrDefault(descripcion, 0);

                    String modName = me.getModulo();

                    // Condiciones para largo/ancho según el tipo de módulo y descripción
                    int cantidad = me.getCantidades().getOrDefault(descripcion, 0);
                    String letraModulo = String.valueOf(letra);
                    String descripcionLetra = letraModulo + ". " + descripcion;
                    String moduloLetra = primeraFilaModulo ? (letraModulo + ". " + me.getModulo()) : "";

                    Row row = sheet.createRow(rowIndex++);
                    int col = 0;
                    Cell celdaItem = row.createCell(col++);
                    celdaItem.setCellValue(item++);
                    celdaItem.setCellStyle(colorCeleste);
                    
                    // Resto de columnas centradas
                    Cell celdaLargo = row.createCell(col++);
                    celdaLargo.setCellValue(largoModulo);
                    celdaLargo.setCellStyle(arialC);

                    Cell celdaAncho = row.createCell(col++);
                    celdaAncho.setCellValue(anchoModulo);
                    celdaAncho.setCellStyle(arialC);

                    Cell celdaCantidad = row.createCell(col++);
                    celdaCantidad.setCellValue(cantidad);
                    celdaCantidad.setCellStyle(arialC);

                    for (int i = 0; i < 4; i++) { // columnas de "x"
                        Cell celdaX = row.createCell(col++);
                        celdaX.setCellValue("x");
                        celdaX.setCellStyle(arialC);
                    }

                    // Módulo
                    Cell celdaModulo = row.createCell(col++);
                    celdaModulo.setCellValue(moduloLetra);
                    celdaModulo.setCellStyle(calibriC);

                    // Descripción
                    Cell celdaDescripcion = row.createCell(col++);
                    celdaDescripcion.setCellValue(descripcionLetra + ".");
                    celdaDescripcion.setCellStyle(arialC);

                    // Grosor
                    Cell celdaGrosor = row.createCell(col++);
                    celdaGrosor.setCellValue(me.getGrosor());
                    if(me.getGrosor().equals("Gruesa")){
                        Font fuente = workbook.createFont();
                        fuente.setBold(true);
                        celdaGrosor.setCellStyle(arialC);
                    }
                    celdaGrosor.setCellStyle(arialC);

                    // Color
                    Cell celdaColor = row.createCell(col++);
                    celdaColor.setCellValue(me.getColor());
                    celdaColor.setCellStyle(arialC);

                    primeraFilaModulo = false;
                }
                letra++;
            }

            // Bordes para A1 hasta K5
            for (int rowIdx = 0; rowIdx <= 5; rowIdx++) {
                Row fila = sheet.getRow(rowIdx);
                if (fila == null) {
                    fila = sheet.createRow(rowIdx);
                }

                for (int colIdx = 0; colIdx <= 10; colIdx++) { // A-K => 0-10
                    Cell celda = fila.getCell(colIdx);
                    if (celda == null) {
                        celda = fila.createCell(colIdx);
                    }
                    CellStyle estiloOriginal = celda.getCellStyle();
                    XSSFCellStyle estiloConBordes = workbook.createCellStyle();
                    if (estiloOriginal != null) {
                        estiloConBordes.cloneStyleFrom(estiloOriginal);
                    }
                    estiloConBordes.setBorderTop(BorderStyle.THIN);
                    estiloConBordes.setBorderBottom(BorderStyle.THIN);
                    estiloConBordes.setBorderLeft(BorderStyle.THIN);
                    estiloConBordes.setBorderRight(BorderStyle.THIN);
                    celda.setCellStyle(estiloConBordes);
                }
            }

            // Bordes para A7 hasta L27
            for (int rowIdx = 6; rowIdx <= 26; rowIdx++) {
                Row fila = sheet.getRow(rowIdx);
                if (fila == null) {
                    fila = sheet.createRow(rowIdx);
                }
                for (int colIdx = 0; colIdx <= 13; colIdx++) { // A-L => 0-11
                    Cell celda = fila.getCell(colIdx);
                    if (celda == null) {
                        celda = fila.createCell(colIdx);
                    }
                    CellStyle estiloOriginal = celda.getCellStyle();
                    XSSFCellStyle estiloConBordes = workbook.createCellStyle();
                    if (estiloOriginal != null) {
                        estiloConBordes.cloneStyleFrom(estiloOriginal);
                    }
                    estiloConBordes.setBorderTop(BorderStyle.THIN);
                    estiloConBordes.setBorderBottom(BorderStyle.THIN);
                    estiloConBordes.setBorderLeft(BorderStyle.THIN);
                    estiloConBordes.setBorderRight(BorderStyle.THIN);
                    celda.setCellStyle(estiloConBordes);
                }
            }
            try (FileOutputStream out = new FileOutputStream(archivoDestino)) {
                workbook.write(out);
                JOptionPane.showMessageDialog(null, "Archivo Excel creado con éxito.");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al crear el Excel: " + e.getMessage());
        }
            
            
    }
    
    
    /*public void generarExcelConDosHojas(List<Despieces> listaInterior, List<Despieces> listaExterior, File archivoDestino) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            formatoHojaInterior(workbook, listaInterior, "Blanco HR");
            formatoHojaExterior(workbook, listaExterior, "Color 2");

            try (FileOutputStream fileOut = new FileOutputStream(archivoDestino)) {
                workbook.write(fileOut);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }*/
    
    
    /*public void formatoHojaInterior(XSSFWorkbook workbook, List<Despieces> modules, String nombreHoja) {
        XSSFSheet sheet = workbook.createSheet(nombreHoja);
        int item = 1;
        char letra = 'A';

       
            //========== Ajustes del tamaño de las columnas ==========
            sheet.setColumnWidth(0, (int) ((5 + 0.71) * 256));       // A
            sheet.setColumnWidth(1, (int) ((8.14 + 0.71) * 256));    // B
            sheet.setColumnWidth(2, (int) ((8.14 + 0.71) * 256));    // C
            for (int i = 3; i <= 7; i++) {                 
                sheet.setColumnWidth(i, (int) ((6 + 0.71) * 256)); // D-H
            }
            sheet.setColumnWidth(8, (int) ((24.86 + 0.71) * 256));   // I
            sheet.setColumnWidth(9, (int) ((19.14 + 0.71) * 256));   // J
            sheet.setColumnWidth(10, (int) ((13.71 + 0.71) * 256));  // K
            sheet.setColumnWidth(11, (int) ((11.57 + 0.71) * 256));  // L

            // ========= FUENTES Y ESTILOS ==========
            Font fuente11 = workbook.createFont(); //Fuente 11
            fuente11.setBold(true);
            fuente11.setFontHeightInPoints((short) 11);
            fuente11.setFontName("Univers Condensed Light");
            CellStyle estilo11 = workbook.createCellStyle();
            estilo11.setFont(fuente11);
            estilo11.setAlignment(HorizontalAlignment.LEFT);
            estilo11.setVerticalAlignment(VerticalAlignment.TOP);
            
            Font fuente11centrado = workbook.createFont(); //Fuente 11 centrada
            fuente11centrado.setBold(true);
            fuente11centrado.setFontHeightInPoints((short) 11);
            fuente11centrado.setFontName("Univers Condensed Light");
            CellStyle estilo11centrado = workbook.createCellStyle();
            estilo11centrado.setFont(fuente11centrado);
            estilo11centrado.setAlignment(HorizontalAlignment.CENTER);
            estilo11centrado.setVerticalAlignment(VerticalAlignment.CENTER);
            
            Font fuente10 = workbook.createFont(); //Fuente 10
            fuente10.setBold(true);
            fuente10.setFontName("Arial");
            fuente10.setFontHeightInPoints((short) 10);
            XSSFCellStyle estiloNormal = workbook.createCellStyle();
            estiloNormal.setFont(fuente10);
            CellStyle estilo10 = workbook.createCellStyle();
            estilo10.setFont(fuente10);
            estilo10.setAlignment(HorizontalAlignment.CENTER);
            estilo10.setVerticalAlignment(VerticalAlignment.CENTER);
            
            Font fuente9 = workbook.createFont(); //Fuente 9
            fuente9.setBold(true);
            fuente9.setFontName("Univers Condensed Light");
            fuente9.setFontHeightInPoints((short) 9); 
            XSSFCellStyle estiloPequeño = workbook.createCellStyle();
            estiloPequeño.setFont(fuente9);
            CellStyle estilo9 = workbook.createCellStyle();
            estilo9.setFont(fuente9);
            estilo9.setAlignment(HorizontalAlignment.LEFT);
            estilo9.setVerticalAlignment(VerticalAlignment.TOP);
            
            Font fuente9centrado = workbook.createFont(); //Fuente 9 centrada
            fuente9centrado.setBold(true);
            fuente9centrado.setFontName("Univers Condensed Light");
            fuente9.setFontHeightInPoints((short) 9); 
            XSSFCellStyle estiloPequeñoCentrado = workbook.createCellStyle();
            estiloPequeñoCentrado.setFont(fuente9);
            CellStyle estilo9centrado = workbook.createCellStyle();
            estilo9centrado.setFont(fuente9);
            estilo9centrado.setAlignment(HorizontalAlignment.CENTER);
            estilo9centrado.setVerticalAlignment(VerticalAlignment.CENTER);
            
            Font fuente8 = workbook.createFont(); //Fuente 8
            fuente8.setBold(true);
            fuente8.setFontName("Arial");
            fuente8.setFontHeightInPoints((short) 8);
            XSSFCellStyle estiloPequeñito = workbook.createCellStyle();
            estiloPequeñito.setFont(fuente8);
            CellStyle estilo8 = workbook.createCellStyle();
            estilo8.setFont(fuente8);
            estilo8.setAlignment(HorizontalAlignment.CENTER);
            estilo8.setVerticalAlignment(VerticalAlignment.CENTER);
            
            // ====================== Inicialización de los colores de las casillas =======================
            XSSFCellStyle colorCremita = colorCremita(workbook, (XSSFCellStyle) estilo11);
            XSSFCellStyle colorCremita9 = colorCremita(workbook, (XSSFCellStyle) estilo9);
            XSSFCellStyle colorCremita9centrado = colorCremita(workbook, (XSSFCellStyle) estilo9centrado);
            XSSFCellStyle colorCremoso = colorCremoso(workbook, (XSSFCellStyle) estilo9);
            XSSFCellStyle colorRojo = colorRojo(workbook, (XSSFCellStyle) estilo9);
            XSSFCellStyle colorAzul = colorAzul(workbook, (XSSFCellStyle) estilo9centrado);
            XSSFCellStyle colorVerde = colorVerde(workbook, (XSSFCellStyle)estilo9centrado);
            XSSFCellStyle colorAmarillo = colorAmarillo(workbook, (XSSFCellStyle) estilo9centrado);
            XSSFCellStyle colorCeleste = colorCeleste(workbook, (XSSFCellStyle) estilo8);
            
            CellStyle arialC = centradoArial(workbook);
            CellStyle calibriC = centradoCalibri(workbook);

            // ==== ESTRUCTURA SUPERIOR (Filas 1 a 5) ====
            for (int i = 0; i <= 6; i++) {
                sheet.createRow(i);
            }
            
            // FILA 1
            Row fila0 = sheet.getRow(0);
            fila0.createCell(0).setCellValue("Cliente");
            fila0.getCell(0).setCellStyle(colorCremita); //Color cremita
            fila0.createCell(2).setCellValue("ARTKITCHEN");
            fila0.getCell(2).setCellStyle(estiloPequeñoCentrado);
            fila0.createCell(8).setCellValue("PROYECTO");
            fila0.getCell(8).setCellStyle(colorCremoso); //Color cremoso
            fila0.createCell(9).setCellStyle(colorRojo); //Color rojo
           
            // FILA 2
            Row fila1 = sheet.getRow(1);
            fila1.createCell(0).setCellValue("Dirección");
            fila1.getCell(0).setCellStyle(colorCremita); //Color cremita
            fila1.createCell(2).setCellValue("Grecia, Frente Parque Activa, Radial Arnoldo Kopper");
            fila1.getCell(2).setCellStyle(estilo9); //Fuente de tamaño 9

            // FILA 3
            Row fila2 = sheet.getRow(2);
            fila2.createCell(0).setCellValue("Tablero Color");
            fila2.getCell(0).setCellStyle(colorCremita9); //Color cremita9

            fila2.createCell(6).setCellValue("ESPESOR:");
            fila2.getCell(6).setCellStyle(colorCremita9centrado); //Color cremita
            fila2.createCell(8).setCellValue("");
            fila2.getCell(8).setCellStyle(colorCremita); //Color cremita
            fila2.createCell(9).setCellValue("18 mm");
            fila2.getCell(9).setCellStyle(estilo11centrado);

            // FILA 4
            Row fila3 = sheet.getRow(3);
            fila3.createCell(0).setCellValue("Tapeta Color");
            fila3.getCell(0).setCellStyle(colorCremita9); //Color cremita
            fila3.createCell(6).setCellValue("ESPESOR:");
            fila3.getCell(6).setCellStyle(colorCremita9centrado); //Color cremita
            fila3.createCell(8).setCellValue("");
            fila3.getCell(8).setCellStyle(colorCremita); //Color cremita
            fila3.createCell(9).setCellValue("Gruesa");
            fila3.getCell(9).setCellStyle(estilo11centrado);

            // FILA 5
            Row fila4 = sheet.getRow(4);
            fila4.createCell(0).setCellValue("Medidas en mm");
            fila4.getCell(0).setCellStyle(colorAzul); //Color azul
            fila4.createCell(4).setCellValue("Cantos a Tapetear");
            fila4.getCell(4).setCellStyle(colorVerde); //Color verde
            fila4.createCell(8).setCellValue("Módulo");
            fila4.getCell(8).setCellStyle(colorAmarillo); //Color amarillo
            fila4.createCell(9).setCellValue("Detalles de Pieza");
            fila4.getCell(9).setCellStyle(colorAmarillo); //Color amarillo
            fila4.createCell(10).setCellValue("Detalles de Tapeta");
            fila4.getCell(10).setCellStyle(colorAmarillo); //Color amarillo
            fila4.createCell(11).setCellValue("Color Tapeta");
            fila4.getCell(11).setCellStyle(colorAmarillo); //Color amarillo
            fila4.createCell(12).setCellValue("Diseño");
            fila4.getCell(12).setCellStyle(colorAmarillo);
            fila4.createCell(13).setCellValue("Armado");
            fila4.getCell(13).setCellStyle(colorAmarillo);
            
            //FILA 6
            Row fila5 = sheet.getRow(5);
            fila5.createCell(0).setCellValue("ITÉM");
            fila5.getCell(0).setCellStyle(colorCeleste);
            fila5.createCell(1).setCellValue("Largo mm");
            fila5.getCell(1).setCellStyle(estilo8);
            fila5.createCell(2).setCellValue("Ancho mm");
            fila5.getCell(2).setCellStyle(estilo8);
            fila5.createCell(3).setCellValue("Cant.");
            fila5.getCell(3).setCellStyle(estilo8);
            fila5.createCell(4).setCellValue("L");
            fila5.getCell(4).setCellStyle(estilo10);
            fila5.createCell(5).setCellValue("L");
            fila5.getCell(5).setCellStyle(estilo10);
            fila5.createCell(6).setCellValue("A");
            fila5.getCell(6).setCellStyle(estilo10);
            fila5.createCell(7).setCellValue("A");
            fila5.getCell(7).setCellStyle(estilo10);
            fila5.createCell(8).setCellValue("Módulo");
            fila5.getCell(8).setCellStyle(estilo10);
            fila5.createCell(9).setCellValue("DESCRIPCION PZ");
            fila5.getCell(9).setCellStyle(estilo10);
            fila5.createCell(10).setCellValue("Tapeta Grosor");
            fila5.getCell(10).setCellStyle(estilo10);
            fila5.createCell(11).setCellValue("Color Tapeta");
            fila5.getCell(11).setCellStyle(estilo10);

            // ========================== FUSIONES ===========================
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1));  // A1:B1
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 1));  // A2:B2
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 1));  // A3:B3
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 0, 1));  // A4:B4
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 2, 7));  // C1:H1
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 9, 10)); // J1:K1
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 2, 10)); // C2:K2
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 2, 5)); // C3:F3
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 9, 10)); //J2:K2
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 9, 10)); //J3:K3
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 2, 5)); //C4:F4
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 6, 7));  // G3:H3
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 6, 7));  // G3:H3 //Fila 3, Columna 6 y 7
            sheet.addMergedRegion(new CellRangeAddress(4, 4, 0, 3));  // A5:D5
            sheet.addMergedRegion(new CellRangeAddress(4, 4, 4, 7));  // E5:H5

            // ==== DATOS DESPUÉS DE FILA 5 ====
            int rowIndex = 6;
            for (Despieces me : modules) {
                boolean primeraFilaModulo = true;

                for (String descripcion : me.getDescripcion()) {
                    int largoModulo = me.getLargos().getOrDefault(descripcion, 0);
                    int anchoModulo = me.getAnchos().getOrDefault(descripcion, 0);

                    String modName = me.getModulo();

                    // Condiciones para largo/ancho según el tipo de módulo y descripción
                    int cantidad = me.getCantidades().getOrDefault(descripcion, 0);
                    String letraModulo = String.valueOf(letra);
                    String descripcionLetra = letraModulo + ". " + descripcion;
                    String moduloLetra = primeraFilaModulo ? (letraModulo + ". " + me.getModulo()) : "";

                    Row row = sheet.createRow(rowIndex++);
                    int col = 0;
                    Cell celdaItem = row.createCell(col++);
                    celdaItem.setCellValue(item++);
                    celdaItem.setCellStyle(colorCeleste);
                    
                    // Resto de columnas centradas
                    Cell celdaLargo = row.createCell(col++);
                    celdaLargo.setCellValue(largoModulo);
                    celdaLargo.setCellStyle(arialC);

                    Cell celdaAncho = row.createCell(col++);
                    celdaAncho.setCellValue(anchoModulo);
                    celdaAncho.setCellStyle(arialC);

                    Cell celdaCantidad = row.createCell(col++);
                    celdaCantidad.setCellValue(cantidad);
                    celdaCantidad.setCellStyle(arialC);

                    for (int i = 0; i < 4; i++) { // columnas de "x"
                        Cell celdaX = row.createCell(col++);
                        celdaX.setCellValue("x");
                        celdaX.setCellStyle(arialC);
                    }

                    // Módulo
                    Cell celdaModulo = row.createCell(col++);
                    celdaModulo.setCellValue(moduloLetra);
                    celdaModulo.setCellStyle(calibriC);

                    // Descripción
                    Cell celdaDescripcion = row.createCell(col++);
                    celdaDescripcion.setCellValue(descripcionLetra + ".");
                    celdaDescripcion.setCellStyle(arialC);

                    // Grosor
                    Cell celdaGrosor = row.createCell(col++);
                    celdaGrosor.setCellValue(me.getGrosor());
                    if(me.getGrosor().equals("Gruesa")){
                        Font fuente = workbook.createFont();
                        fuente.setBold(true);
                        celdaGrosor.setCellStyle(arialC);
                    }
                    celdaGrosor.setCellStyle(arialC);

                    // Color
                    Cell celdaColor = row.createCell(col++);
                    celdaColor.setCellValue(me.getColor());
                    celdaColor.setCellStyle(arialC);

                    primeraFilaModulo = false;
                }
                letra++;
            }

            // Bordes para A1 hasta K4
            for (int rowIdx = 0; rowIdx <= 3; rowIdx++) {
                Row fila = sheet.getRow(rowIdx);
                if (fila == null) {
                    fila = sheet.createRow(rowIdx);
                }

                for (int colIdx = 0; colIdx <= 10; colIdx++) { // A-K => 0-10
                    Cell celda = fila.getCell(colIdx);
                    if (celda == null) {
                        celda = fila.createCell(colIdx);
                    }
                    CellStyle estiloOriginal = celda.getCellStyle();
                    XSSFCellStyle estiloConBordes = workbook.createCellStyle();
                    if (estiloOriginal != null) {
                        estiloConBordes.cloneStyleFrom(estiloOriginal);
                    }
                    estiloConBordes.setBorderTop(BorderStyle.THIN);
                    estiloConBordes.setBorderBottom(BorderStyle.THIN);
                    estiloConBordes.setBorderLeft(BorderStyle.THIN);
                    estiloConBordes.setBorderRight(BorderStyle.THIN);
                    celda.setCellStyle(estiloConBordes);
                }
            }

            // Bordes para A5 hasta L91
            for (int rowIdx = 4; rowIdx <= 90; rowIdx++) {
                Row fila = sheet.getRow(rowIdx);
                if (fila == null) {
                    fila = sheet.createRow(rowIdx);
                }
                for (int colIdx = 0; colIdx <= 13; colIdx++) { // A-L => 0-11
                    Cell celda = fila.getCell(colIdx);
                    if (celda == null) {
                        celda = fila.createCell(colIdx);
                    }
                    CellStyle estiloOriginal = celda.getCellStyle();
                    XSSFCellStyle estiloConBordes = workbook.createCellStyle();
                    if (estiloOriginal != null) {
                        estiloConBordes.cloneStyleFrom(estiloOriginal);
                    }
                    estiloConBordes.setBorderTop(BorderStyle.THIN);
                    estiloConBordes.setBorderBottom(BorderStyle.THIN);
                    estiloConBordes.setBorderLeft(BorderStyle.THIN);
                    estiloConBordes.setBorderRight(BorderStyle.THIN);
                    celda.setCellStyle(estiloConBordes);
                }
            }
            
    }
    */
    /*private void formatoHojaExterior(XSSFWorkbook workbook, List<Despieces> modules, String nombreHoja){
        int item = 1;
        char letra = 'A';

        XSSFSheet sheet = workbook.createSheet(nombreHoja);
            
            //========== Ajustes del tamaño de las columnas ==========
            sheet.setColumnWidth(0, (int) ((3.56 + 0.71) * 256));       // A
            sheet.setColumnWidth(1, (int) ((7.22 + 0.71) * 256));    // B
            sheet.setColumnWidth(2, (int) ((7.56 + 0.71) * 256));    // C
            for (int i = 3; i <= 7; i++) {                 
                sheet.setColumnWidth(i, (int) ((6 + 0.71) * 256)); // D-H
            }
            sheet.setColumnWidth(8, (int) ((28.33 + 0.71) * 256));   // I
            sheet.setColumnWidth(9, (int) ((17.56 + 0.71) * 256));   // J
            sheet.setColumnWidth(10, (int) ((13.67 + 0.71) * 256));  // K
            sheet.setColumnWidth(11, (int) ((11.56 + 0.71) * 256));  // L

            // ========= FUENTES Y ESTILOS ==========
            Font fuente11 = workbook.createFont(); //Fuente 11
            fuente11.setBold(true);
            fuente11.setFontHeightInPoints((short) 11);
            fuente11.setFontName("Univers Condensed Light");
            CellStyle estilo11 = workbook.createCellStyle();
            estilo11.setFont(fuente11);
            estilo11.setAlignment(HorizontalAlignment.LEFT);
            estilo11.setVerticalAlignment(VerticalAlignment.TOP);
            
            Font fuente11centrado = workbook.createFont(); //Fuente 11 centrada
            fuente11centrado.setBold(true);
            fuente11centrado.setFontHeightInPoints((short) 11);
            fuente11centrado.setFontName("Univers Condensed Light");
            CellStyle estilo11centrado = workbook.createCellStyle();
            estilo11centrado.setFont(fuente11centrado);
            estilo11centrado.setAlignment(HorizontalAlignment.CENTER);
            estilo11centrado.setVerticalAlignment(VerticalAlignment.CENTER);
            
            Font fuente10 = workbook.createFont(); //Fuente 10
            fuente10.setBold(true);
            fuente10.setFontName("Arial");
            fuente10.setFontHeightInPoints((short) 10);
            XSSFCellStyle estiloNormal = workbook.createCellStyle();
            estiloNormal.setFont(fuente10);
            CellStyle estilo10 = workbook.createCellStyle();
            estilo10.setFont(fuente10);
            estilo10.setAlignment(HorizontalAlignment.CENTER);
            estilo10.setVerticalAlignment(VerticalAlignment.CENTER);
            
            Font fuente9 = workbook.createFont(); //Fuente 9
            fuente9.setBold(true);
            fuente9.setFontName("Univers Condensed Light");
            fuente9.setFontHeightInPoints((short) 9); 
            XSSFCellStyle estiloPequeño = workbook.createCellStyle();
            estiloPequeño.setFont(fuente9);
            CellStyle estilo9 = workbook.createCellStyle();
            estilo9.setFont(fuente9);
            estilo9.setAlignment(HorizontalAlignment.LEFT);
            estilo9.setVerticalAlignment(VerticalAlignment.TOP);
            
            Font fuente9centrado = workbook.createFont(); //Fuente 9 centrada
            fuente9centrado.setBold(true);
            fuente9centrado.setFontName("Univers Condensed Light");
            fuente9.setFontHeightInPoints((short) 9); 
            XSSFCellStyle estiloPequeñoCentrado = workbook.createCellStyle();
            estiloPequeñoCentrado.setFont(fuente9);
            CellStyle estilo9centrado = workbook.createCellStyle();
            estilo9centrado.setFont(fuente9);
            estilo9centrado.setAlignment(HorizontalAlignment.CENTER);
            estilo9centrado.setVerticalAlignment(VerticalAlignment.CENTER);
            
            Font fuente8 = workbook.createFont(); //Fuente 8
            fuente8.setBold(true);
            fuente8.setFontName("Arial");
            fuente8.setFontHeightInPoints((short) 8);
            XSSFCellStyle estiloPequeñito = workbook.createCellStyle();
            estiloPequeñito.setFont(fuente8);
            CellStyle estilo8 = workbook.createCellStyle();
            estilo8.setFont(fuente8);
            estilo8.setAlignment(HorizontalAlignment.CENTER);
            estilo8.setVerticalAlignment(VerticalAlignment.CENTER);
            
            // ====================== Inicialización de los colores de las casillas =======================
            XSSFCellStyle colorCremita = colorCremita(workbook, (XSSFCellStyle) estilo11);
            XSSFCellStyle colorCremita9 = colorCremita(workbook, (XSSFCellStyle) estilo9);
            XSSFCellStyle colorCremita9centrado = colorCremita(workbook, (XSSFCellStyle) estilo9centrado);
            XSSFCellStyle colorCremoso = colorCremoso(workbook, (XSSFCellStyle) estilo9);
            XSSFCellStyle colorRojo = colorRojo(workbook, (XSSFCellStyle) estilo9);
            XSSFCellStyle colorAzul = colorAzul(workbook, (XSSFCellStyle) estilo9centrado);
            XSSFCellStyle colorVerde = colorVerde(workbook, (XSSFCellStyle)estilo9centrado);
            XSSFCellStyle colorAmarillo = colorAmarillo(workbook, (XSSFCellStyle) estilo9centrado);
            XSSFCellStyle colorCeleste = colorCeleste(workbook, (XSSFCellStyle) estilo8);
            
            CellStyle arialC = centradoArial(workbook);
            CellStyle calibriC = centradoCalibri(workbook);

            // ==== ESTRUCTURA SUPERIOR (Filas 1 a 5) ====
            for (int i = 0; i <= 8; i++) {
                sheet.createRow(i);
            }
            
            // FILA 1
            Row fila0 = sheet.getRow(0);
            fila0.createCell(0).setCellValue("Fecha");
            fila0.getCell(0).setCellStyle(colorCremita); //Color cremita
            fila0.createCell(2).setCellFormula("NOW()");
            fila0.getCell(2).setCellStyle(estilo9);

            // FILA 2
            Row fila1 = sheet.getRow(1);
            fila1.createCell(0).setCellValue("Cliente");
            fila1.getCell(0).setCellStyle(colorCremita); //Color cremita
            fila1.createCell(2).setCellValue("ARTKITCHEN");
            fila1.getCell(2).setCellStyle(estiloPequeñoCentrado);
            fila1.createCell(8).setCellValue("PROYECTO");
            fila1.getCell(8).setCellStyle(colorCremoso); //Color cremoso
            fila1.createCell(9).setCellStyle(colorRojo); //Color rojo
           
            // FILA 3
            Row fila2 = sheet.getRow(2);
            fila2.createCell(0).setCellValue("Dirección");
            fila2.getCell(0).setCellStyle(colorCremita); //Color cremita
            fila2.createCell(2).setCellValue("Grecia, Frente Parque Activa, Radial Arnoldo Kopper");
            fila2.getCell(2).setCellStyle(estilo9); //Fuente de tamaño 9

            // FILA 4
            Row fila3 = sheet.getRow(3);
            fila3.createCell(0).setCellValue("Teléfono:");
            fila3.getCell(0).setCellStyle(colorCremita);
            fila3.createCell(2).setCellValue("8844-4667 y 7071-2167");
            fila3.getCell(2).setCellStyle(estilo9);
            
            // FILA 5
            Row fila4 = sheet.getRow(4);
            fila4.createCell(0).setCellValue("Tablero Color");
            fila4.getCell(0).setCellStyle(colorCremita9); //Color cremita9
            fila4.createCell(6).setCellValue("ESPESOR:");
            fila4.getCell(6).setCellStyle(colorCremita9centrado); //Color cremita
            fila4.createCell(8).setCellValue("");
            fila4.getCell(8).setCellStyle(colorCremita); //Color cremita
            fila4.createCell(9).setCellValue("18 mm");
            fila4.getCell(9).setCellStyle(estilo11centrado);

            // FILA 6
            Row fila5 = sheet.getRow(5);
            fila5.createCell(0).setCellValue("Tapeta Color");
            fila5.getCell(0).setCellStyle(colorCremita9); //Color cremita
            fila5.createCell(6).setCellValue("ESPESOR:");
            fila5.getCell(6).setCellStyle(colorCremita9centrado); //Color cremita
            fila5.createCell(8).setCellValue("");
            fila5.getCell(8).setCellStyle(colorCremita); //Color cremita
            fila5.createCell(9).setCellValue("Delgada");
            fila5.getCell(9).setCellStyle(estilo11centrado);

            // FILA 7
            Row fila6 = sheet.getRow(6);
            fila6.createCell(0).setCellValue("Medidas en mm");
            fila6.getCell(0).setCellStyle(colorAzul); //Color azul
            fila6.createCell(4).setCellValue("Cantos a Tapetear");
            fila6.getCell(4).setCellStyle(colorVerde); //Color verde
            fila6.createCell(8).setCellValue("Módulo");
            fila6.getCell(8).setCellStyle(colorAmarillo); //Color amarillo
            fila6.createCell(9).setCellValue("Detalles de Pieza");
            fila6.getCell(9).setCellStyle(colorAmarillo); //Color amarillo
            fila6.createCell(10).setCellValue("Detalles de Tapeta");
            fila6.getCell(10).setCellStyle(colorAmarillo); //Color amarillo
            fila6.createCell(11).setCellValue("Color Tapeta");
            fila6.getCell(11).setCellStyle(colorAmarillo); //Color amarillo
            fila6.createCell(12).setCellValue("Diseño");
            fila6.getCell(12).setCellStyle(colorAmarillo);
            fila6.createCell(13).setCellValue("Armado");
            fila6.getCell(13).setCellStyle(colorAmarillo);
            
            //FILA 8
            Row fila7 = sheet.getRow(7);
            fila7.createCell(0).setCellValue("ITÉM");
            fila7.getCell(0).setCellStyle(colorCeleste);
            fila7.createCell(1).setCellValue("Largo mm");
            fila7.getCell(1).setCellStyle(estilo8);
            fila7.createCell(2).setCellValue("Ancho mm");
            fila7.getCell(2).setCellStyle(estilo8);
            fila7.createCell(3).setCellValue("Cant.");
            fila7.getCell(3).setCellStyle(estilo8);
            fila7.createCell(4).setCellValue("L");
            fila7.getCell(4).setCellStyle(estilo10);
            fila7.createCell(5).setCellValue("L");
            fila7.getCell(5).setCellStyle(estilo10);
            fila7.createCell(6).setCellValue("A");
            fila7.getCell(6).setCellStyle(estilo10);
            fila7.createCell(7).setCellValue("A");
            fila7.getCell(7).setCellStyle(estilo10);
            fila7.createCell(8).setCellValue("Módulo");
            fila7.getCell(8).setCellStyle(estilo10);
            fila7.createCell(9).setCellValue("DESCRIPCION PZ");
            fila7.getCell(9).setCellStyle(estilo10);
            fila7.createCell(10).setCellValue("Tapeta Grosor");
            fila7.getCell(10).setCellStyle(estilo10);
            fila7.createCell(11).setCellValue("Color Tapeta");
            fila7.getCell(11).setCellStyle(estilo10);

            // ========================== FUSIONES ===========================
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1)); //A1:B1
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 2, 10)); //C1:K1
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 1)); // A2:B2
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 2, 7)); // C2:H2
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 9, 10)); //J2:K2
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 1)); // A3:B3
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 0, 1)); // A4:B4
            sheet.addMergedRegion(new CellRangeAddress(4, 4, 0, 1)); // A5:B5
            sheet.addMergedRegion(new CellRangeAddress(5, 5, 0, 1)); // A6:B6
            
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 2, 10));  // C3:K3
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 2, 10)); // C4:K4
            sheet.addMergedRegion(new CellRangeAddress(4, 4, 2, 5)); // C5:F5
            sheet.addMergedRegion(new CellRangeAddress(4, 4, 9, 10)); //J4:K4
            sheet.addMergedRegion(new CellRangeAddress(5, 5, 9, 10)); //J5:K5
            sheet.addMergedRegion(new CellRangeAddress(5, 5, 2, 5)); //C6:F6
            sheet.addMergedRegion(new CellRangeAddress(4, 4, 6, 7));  // G5:H5
            sheet.addMergedRegion(new CellRangeAddress(5, 5, 6, 7));  // G5:H5 //Fila 5, Columna 6 y 7
            sheet.addMergedRegion(new CellRangeAddress(6, 6, 0, 3));  // A7:D7
            sheet.addMergedRegion(new CellRangeAddress(6, 6, 4, 7));  // E7:H7

            // ==== DATOS DESPUÉS DE FILA 6 ====
            int rowIndex = 8;
            for (Despieces me : modules) {
                boolean primeraFilaModulo = true;

                for (String descripcion : me.getDescripcion()) {
                    int largoModulo = me.getLargos().getOrDefault(descripcion, 0);
                    int anchoModulo = me.getAnchos().getOrDefault(descripcion, 0);

                    String modName = me.getModulo();

                    // Condiciones para largo/ancho según el tipo de módulo y descripción
                    int cantidad = me.getCantidades().getOrDefault(descripcion, 0);
                    String letraModulo = String.valueOf(letra);
                    String descripcionLetra = letraModulo + ". " + descripcion;
                    String moduloLetra = primeraFilaModulo ? (letraModulo + ". " + me.getModulo()) : "";

                    Row row = sheet.createRow(rowIndex++);
                    int col = 0;
                    Cell celdaItem = row.createCell(col++);
                    celdaItem.setCellValue(item++);
                    celdaItem.setCellStyle(colorCeleste);
                    
                    // Resto de columnas centradas
                    Cell celdaLargo = row.createCell(col++);
                    celdaLargo.setCellValue(largoModulo);
                    celdaLargo.setCellStyle(arialC);

                    Cell celdaAncho = row.createCell(col++);
                    celdaAncho.setCellValue(anchoModulo);
                    celdaAncho.setCellStyle(arialC);

                    Cell celdaCantidad = row.createCell(col++);
                    celdaCantidad.setCellValue(cantidad);
                    celdaCantidad.setCellStyle(arialC);

                    for (int i = 0; i < 4; i++) { // columnas de "x"
                        Cell celdaX = row.createCell(col++);
                        celdaX.setCellValue("x");
                        celdaX.setCellStyle(arialC);
                    }

                    // Módulo
                    Cell celdaModulo = row.createCell(col++);
                    celdaModulo.setCellValue(moduloLetra);
                    celdaModulo.setCellStyle(calibriC);

                    // Descripción
                    Cell celdaDescripcion = row.createCell(col++);
                    celdaDescripcion.setCellValue(descripcionLetra + ".");
                    celdaDescripcion.setCellStyle(arialC);

                    // Grosor
                    Cell celdaGrosor = row.createCell(col++);
                    celdaGrosor.setCellValue(me.getGrosor());
                    if(me.getGrosor().equals("Gruesa")){
                        Font fuente = workbook.createFont();
                        fuente.setBold(true);
                        celdaGrosor.setCellStyle(arialC);
                    }
                    celdaGrosor.setCellStyle(arialC);

                    // Color
                    Cell celdaColor = row.createCell(col++);
                    celdaColor.setCellValue(me.getColor());
                    celdaColor.setCellStyle(arialC);

                    primeraFilaModulo = false;
                }
                letra++;
            }

            // Bordes para A1 hasta K5
            for (int rowIdx = 0; rowIdx <= 5; rowIdx++) {
                Row fila = sheet.getRow(rowIdx);
                if (fila == null) {
                    fila = sheet.createRow(rowIdx);
                }

                for (int colIdx = 0; colIdx <= 10; colIdx++) { // A-K => 0-10
                    Cell celda = fila.getCell(colIdx);
                    if (celda == null) {
                        celda = fila.createCell(colIdx);
                    }
                    CellStyle estiloOriginal = celda.getCellStyle();
                    XSSFCellStyle estiloConBordes = workbook.createCellStyle();
                    if (estiloOriginal != null) {
                        estiloConBordes.cloneStyleFrom(estiloOriginal);
                    }
                    estiloConBordes.setBorderTop(BorderStyle.THIN);
                    estiloConBordes.setBorderBottom(BorderStyle.THIN);
                    estiloConBordes.setBorderLeft(BorderStyle.THIN);
                    estiloConBordes.setBorderRight(BorderStyle.THIN);
                    celda.setCellStyle(estiloConBordes);
                }
            }

            // Bordes para A7 hasta L27
            for (int rowIdx = 6; rowIdx <= 26; rowIdx++) {
                Row fila = sheet.getRow(rowIdx);
                if (fila == null) {
                    fila = sheet.createRow(rowIdx);
                }
                for (int colIdx = 0; colIdx <= 13; colIdx++) { // A-L => 0-11
                    Cell celda = fila.getCell(colIdx);
                    if (celda == null) {
                        celda = fila.createCell(colIdx);
                    }
                    CellStyle estiloOriginal = celda.getCellStyle();
                    XSSFCellStyle estiloConBordes = workbook.createCellStyle();
                    if (estiloOriginal != null) {
                        estiloConBordes.cloneStyleFrom(estiloOriginal);
                    }
                    estiloConBordes.setBorderTop(BorderStyle.THIN);
                    estiloConBordes.setBorderBottom(BorderStyle.THIN);
                    estiloConBordes.setBorderLeft(BorderStyle.THIN);
                    estiloConBordes.setBorderRight(BorderStyle.THIN);
                    celda.setCellStyle(estiloConBordes);
                }
            }
            
            
    }*/
}

