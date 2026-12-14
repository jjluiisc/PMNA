package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import java.util.Date;

public class CuentaPorCobrarDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String cliente = "";
    public String documento = "";
    public Date fecha = new Date(0);
    public Date vencimiento = new Date(0);
    public Double total = 0.0d;
    public Double pagado = 0.0d;
    public Double aplicado = 0.0d;
    public Double saldo = 0.0;
    public Date fecreacion = new Date(0);
    public String usuario = "";

    public CuentaPorCobrarDAO() {
    }

    public CuentaPorCobrarDAO(String compania, String cliente, String documento) {
        this.compania = compania;
        this.cliente = cliente;
        this.documento = documento;
    }

    @Override
    public String getTable() {
        return "CuentaPorCobrar";
    }

    @Override
    public String getOrder() {
        return "compania, cliente";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND documento = '"+documento+"'";
    }
    
    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND documento > '"+documento+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND documento < '"+documento+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, cliente, documento";
    }

    @Override
    public String getOrderLast() {
        return "compania, cliente, documento DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        cliente = values[1];
        documento = values[2];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        cliente = values[1];
        documento = values[2];
    }

    @Override
    public String toString() {
        return compania+";"+cliente+";"+documento;
    }
}
