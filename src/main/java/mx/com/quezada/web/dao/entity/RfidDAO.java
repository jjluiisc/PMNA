package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.util.Numero;

public class RfidDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public Integer ID = 0;
    public String EPC = "";
    public String FECHA = "";
    public String HORA = "";
    public String ANTENA = "";
    public String STATUS = "";
    

    public RfidDAO() {
    }

    public RfidDAO(int ID) {
        this.ID = ID;
    }

    @Override
    public String getTable() {
        return "rfid";
    }

    @Override
    public String getOrder() {
        return "ID";
    }

    @Override
    public String getWhere() {
        return "ID = "+ID;
    }

    @Override
    public String getWhereFirst() {
        return "ID = "+ID;
    }

    @Override
    public String getWhereNext() {
        return "ID > "+ID;
    }

    @Override
    public String getWherePrev() {
        return "ID < "+ID;
    }

    @Override
    public String getWhereLast() {
        return "ID > "+ID;
    }

    @Override
    public String getOrderFirst() {
        return "idpaquete";
    }

    @Override
    public String getOrderLast() {
        return "ID DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        ID = Numero.getIntFromString(values[0]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        ID = Numero.getIntFromString(values[0]);
    }

    @Override
    public String toString() {
        return ID+";"+EPC+";";
    }

}
