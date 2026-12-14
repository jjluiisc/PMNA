
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import java.util.Date;

/**
 *
 * @author lenovo
 */
public class TraspasoBitacoraDAO implements DatabaseRecord, java.io.Serializable {
    public String compania = "";
    public int fltraspaso = 0;
    public String status = "";
    public Date fechabitacora = new Date(0);
    public String usuario = "";
    
    public TraspasoBitacoraDAO(){}
    
    public TraspasoBitacoraDAO(String compania, int fltraspaso, String status) {
        this.compania = compania;
        this.fltraspaso = fltraspaso;
        this.status = status;
    }

    @Override
    public String getTable() {
        return "TraspasoBitacora";
    }

    @Override
    public String getOrder() {
        return "compania, fltraspaso, status";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND fltraspaso = "+fltraspaso+" AND status = '"+status+"'";
    }

    @Override
    public String toString() {
        return compania+";"+fltraspaso+";"+status;
    }
    
}
