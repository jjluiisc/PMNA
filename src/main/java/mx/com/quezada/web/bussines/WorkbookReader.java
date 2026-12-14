package mx.com.quezada.web.bussines;

import java.nio.charset.Charset;
import org.apache.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

/**
 *
 * @author joelbecerram
 */
public class WorkbookReader {
    static Logger log = Logger.getLogger(WorkbookReader.class);
    
    public String getUTF8CellValue(Sheet sheet, int rowNumber, int colNumber) {
        String value = null;
        Row row = sheet.getRow(rowNumber);
        if (row==null)
            return value;
        Cell cell = row.getCell(colNumber);
        return new String(cell.getRichStringCellValue().getString().getBytes(Charset.forName("UTF-8"))); 
    }

    public String getCellValue(Sheet sheet, int rowNumber, int colNumber) {
        String value = null;
        Row row = sheet.getRow(rowNumber);
        if (row==null)
            return value;
        Cell cell = row.getCell(colNumber);
        return getCellValue(cell);
    }

    public String getCellValue(Cell cell) {
        String value = null;
        if (cell==null)
            return value;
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
        log.debug("Cell ("+cell.getRowIndex()+","+cell.getColumnIndex()+") ["+value+"]");
        return value.trim();
    }    
}
