package mx.com.quezada.web.bussines;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import mx.com.quezada.web.bussines.entity.ClasePedido;
import org.apache.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 *
 * @author joelbecerram
 */
public class SubePedidoDetector {
    static Logger log = Logger.getLogger(SubePedidoDetector.class);

    public String getClasePedido(String fileName, byte[] datos) throws Exception {
        ClasePedido clasePedido = ClasePedido.Desconocido;

        fileName = fileName.toUpperCase();
        if (fileName.endsWith(".CSV")) {
            String firstLine = getFirstLine(datos);
            log.debug("firstLine ["+firstLine+"]");

            /*if (firstLine!=null) {
                log.debug("firstLine ["+firstLine+"]");
                if (firstLine.compareTo(ENCABEZADO_CSV_SEARS)==0)
                    clasePedido = ClasePedido.Sears;
                else if (firstLine.compareTo(ENCABEZADO_CSV_LIVERPOOL)==0)
                    clasePedido = ClasePedido.Liverpool;
                else if (firstLine.compareTo(ENCABEZADO_CSV_WALMART)==0)
                    clasePedido = ClasePedido.WalMart;
            }*/
        }
        else if (fileName.endsWith(".XLS")) {
            /*ByteArrayInputStream bis = new ByteArrayInputStream(datos);
            Workbook workBook = WorkbookFactory.create(bis);
            Sheet sheet = workBook.getSheetAt(0);
            bis.close();

            String a1 = getCellValue(sheet, 0, 0);
            String a2 = getCellValue(sheet, 1, 0);
            if (a1!=null&&a2!=null
                    &&a1.compareTo("S A N B O R N   H N O S    S. A.")==0&&a2.compareTo("ORDEN DE COMPRA")==0) {
                clasePedido = ClasePedido.Sanborn;
            }*/
        }
        else if (fileName.endsWith(".XLSX")) {
            ByteArrayInputStream bis = new ByteArrayInputStream(datos);
            Workbook workBook = WorkbookFactory.create(bis);
            Sheet sheet = workBook.getSheetAt(0);
            bis.close();

            //
            // Test for Generico
            //
            if (testGenerico(sheet))
                clasePedido = ClasePedido.Generico;
        }

        log.debug("FileName ["+fileName+"] Clase de Pedido: "+clasePedido.name());

        return clasePedido.name();
    }

    private boolean testGenerico(Sheet sheet) {
        log.debug("testGenerico");
        String a1 = getCellValue(sheet, 0, 0);
        String b1 = getCellValue(sheet, 0, 1);
        String c1 = getCellValue(sheet, 0, 2);
        String d1 = getCellValue(sheet, 0, 3);
        String e1 = getCellValue(sheet, 0, 4);
        String f1 = getCellValue(sheet, 0, 5);
        String g1 = getCellValue(sheet, 0, 6);
        String h1 = getCellValue(sheet, 0, 7);
        String i1 = getCellValue(sheet, 0, 8);
        String j1 = getCellValue(sheet, 0, 9);
        String k1 = getCellValue(sheet, 0, 10);

        return a1!=null&&b1!=null&&c1!=null&&d1!=null&&e1!=null&&f1!=null&&g1!=null&&h1!=null&&i1!=null
                &&a1.compareTo("compania")==0
                &&b1.compareTo("cliente")==0&&c1.compareTo("orden de compra")==0&&d1.compareTo("sku")==0&&e1.compareTo("descripcion")==0
                &&f1.compareTo("cantidad")==0&&g1.compareTo("precio")==0&&h1.compareTo("% descuento")==0&&i1.compareTo("% comision")==0
                &&j1.compareTo("preciopromocion")==0&&k1.compareTo("% descuentopromocion")==0;
    }

    private String getCellValue(Sheet sheet, int rowNumber, int colNumber) {
        String value = null;
        Row row = sheet.getRow(rowNumber);
        if (row!=null) {
            Cell cell = row.getCell(colNumber);
            if (cell!=null) {
                switch (cell.getCellType()) {
                    case Cell.CELL_TYPE_NUMERIC:
                        value = String.valueOf(cell.getNumericCellValue());
                        break;
                    case Cell.CELL_TYPE_FORMULA:
                        value = String.valueOf(cell.getCellFormula());
                        break;
                    case Cell.CELL_TYPE_STRING:
                        value = String.valueOf(cell.getRichStringCellValue().getString());
                        break;
                    default:
                        value = cell.toString();
                        break;
                }
            }
        }
        log.debug("Cell ("+rowNumber+","+colNumber+") ["+value+"]");
        return value==null ? null : value.trim();
    }

    private String getFirstLine(byte[] datos) throws Exception {
        String line = null;
        try (Reader reader = new InputStreamReader(new ByteArrayInputStream(datos))) {
            BufferedReader br = new BufferedReader(reader);
            line = br.readLine();
            br.close();
        }
        return line;
    }

}
