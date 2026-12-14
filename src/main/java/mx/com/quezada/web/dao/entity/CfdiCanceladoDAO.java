
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import java.util.Date;

/**
 *
 * @author BURGU
 */
public class CfdiCanceladoDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String uuid = "";
    public String rfc = "";
    public byte[] xml = null;
    public Date fecancelacion = new Date(0);

    public CfdiCanceladoDAO() {
    }

    public CfdiCanceladoDAO(String compania, String uuid) {
        this.compania = compania;
        this.uuid = uuid;
    }

    @Override
    public String getTable() {
        return "CfdiCancelado";
    }

    @Override
    public String getOrder() {
        return "compania, uuid";
    }

    @Override
    public String getOrderFirst() {
        return "compania, uuid";
    }

    @Override
    public String getOrderLast() {
        return "compania, uuid DESC";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND uuid > '"+uuid+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND uuid < '"+uuid+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public void setKey(String[] values) {
        compania = values[0];
        uuid = values[1];
    }

    @Override
    public void setValues(String[] values) {
        compania = values[0];
        uuid = values[1];
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND uuid = '"+uuid+"'";
    }

    @Override
    public String toString() {
        return compania+";"+uuid;
    }
}
