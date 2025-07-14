
package ArchivoManager;

import Modelo.Presupuestos;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class TesteoPresupuestos {

    public List<Presupuestos> obtenerModulosDesdeExcel(String ruta) {
        List<Presupuestos> modulos = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(new File(ruta)); Workbook libro = new XSSFWorkbook(fis)) {

            Sheet hoja = libro.getSheetAt(3);
            for (Row fila : hoja) {
                if (fila.getRowNum() == 0) {
                    continue; // Saltar encabezado
                }
                Cell celdaNombre = fila.getCell(0);
                Cell celdaPrecio = fila.getCell(1);

                if (celdaNombre != null && celdaPrecio != null && celdaPrecio.getCellType() == CellType.NUMERIC) {
                    String nombre = celdaNombre.getStringCellValue();
                    double precio = celdaPrecio.getNumericCellValue();
                    modulos.add(new Presupuestos(nombre, precio));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return modulos;
    }
}

