package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.util.Numero;

public class ObservacionesDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int flobservaciones = 0;
    public String observaciones = "";
    public String usuario = "";

    public ObservacionesDAO() {
    }

    public ObservacionesDAO(String compania, int flobservaciones) {
        this.compania = compania;
        this.flobservaciones = flobservaciones;
    }

    @Override
    public String getTable() {
        return "Observaciones";
    }

    @Override
    public String getOrder() {
        return "compania, flobservaciones";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flobservaciones = "+flobservaciones;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND flobservaciones > "+flobservaciones;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND flobservaciones < "+flobservaciones;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, flobservaciones";
    }

    @Override
    public String getOrderLast() {
        return "compania, flobservaciones DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        flobservaciones = Numero.getIntFromString(values[1]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        flobservaciones = Numero.getIntFromString(values[1]);
    }

    @Override
    public String toString() {
        return compania+";"+flobservaciones;
    }
}
