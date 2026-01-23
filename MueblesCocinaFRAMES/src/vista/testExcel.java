package vista;

import java.io.File;
import java.io.FileInputStream;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class testExcel {

    public static void leerExcel(String rutaArchivo) {
        try (FileInputStream fis = new FileInputStream(new File(rutaArchivo));
             Workbook libro = new XSSFWorkbook(fis)) {

            Sheet hoja = libro.getSheetAt(3); // Primera hoja

            for (Row fila : hoja) {
                for (Cell celda : fila) {
                    switch (celda.getCellType()) {
                        case STRING:
                            System.out.print(celda.getStringCellValue() + "\t");
                            break;
                        case NUMERIC:
                            if (DateUtil.isCellDateFormatted(celda)) {
                                System.out.print(celda.getDateCellValue() + "\t");
                            } else {
                                System.out.print(celda.getNumericCellValue() + "\t");
                            }
                            break;
                        case BOOLEAN:
                            System.out.print(celda.getBooleanCellValue() + "\t");
                            break;
                        case FORMULA:
                            System.out.print(celda.getCellFormula() + "\t");
                            break;
                        default:
                            System.out.print(" \t");
                    }
                }
                System.out.println(); // salto de línea
            }

        } catch (Exception e) {
            System.err.println("Error al leer el archivo Excel:");
            e.printStackTrace();
        }
    }

}
