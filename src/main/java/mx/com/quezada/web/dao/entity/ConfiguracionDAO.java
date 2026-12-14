package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import java.util.Date;

public class ConfiguracionDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String configuracion = "";
    public Date femodificacion = null;
    public String usuario = "";

    public ConfiguracionDAO() {
    }

    public ConfiguracionDAO(String compania) {
        this.compania = compania;
    }

    @Override
    public String getTable() {
        return "Configuracion";
    }

    @Override
    public String getOrder() {
        return "compania";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania";
    }

    @Override
    public String getOrderLast() {
        return "compania DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
    }

    @Override
    public String toString() {
        return compania;
    }
}
