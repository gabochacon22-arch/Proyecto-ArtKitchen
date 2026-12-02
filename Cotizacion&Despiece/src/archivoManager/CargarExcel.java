
package archivoManager;

import modelo.despieces.Presupuestos;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class CargarExcel {

    public static List<Presupuestos> obtenerModulosDesdeExcel(String ruta) {
    List<Presupuestos> modulos = new ArrayList<>();

    try (FileInputStream fis = new FileInputStream(new File(ruta)); Workbook libro = new XSSFWorkbook(fis)) {

        Sheet hoja = libro.getSheetAt(3); // Hoja 3 (índice 3 = hoja #4)
        for (Row fila : hoja) {
            if (fila.getRowNum() == 0) continue; // Saltar encabezado

            Cell celdaDescripcion = fila.getCell(3); // Columna "Descripción"
            Cell celdaPrecio = fila.getCell(4);      // Columna "Precio s/IVA"

            if (celdaDescripcion == null || celdaPrecio == null) continue;

            String descripcion = celdaDescripcion.toString().trim();
            String precioStr = celdaPrecio.toString().replace("₡", "").replace(",", "").trim();

            try {
                double precio = Double.parseDouble(precioStr);

                // Buscar dimensiones en la descripción (ej: 2.44x2.1 o 2.44 x 2.1)
                Pattern patron = Pattern.compile("(\\d+(\\.\\d+)?)\\s*[xX]\\s*(\\d+(\\.\\d+)?)");
                Matcher matcher = patron.matcher(descripcion);

                if (matcher.find()) {
                    double ancho = Double.parseDouble(matcher.group(1));
                    double alto = Double.parseDouble(matcher.group(3));
                    double area = ancho * alto;

                    if (area > 0) {
                        double precioMetro = precio / area;
                        modulos.add(new Presupuestos(descripcion, precioMetro));
                    }
                } else {
                    // Si no hay dimensiones, igual puedes guardar el precio base (opcional)
                    modulos.add(new Presupuestos(descripcion, precio)); // <- Esto es opcional
                }
            } catch (NumberFormatException ex) {
                // Saltar si no se puede convertir el precio
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    System.out.println("Total módulos cargados: " + modulos.size());
    return modulos;
    }
}

