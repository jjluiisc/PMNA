package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import java.util.Date;

public class CuentaPorPagarDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String proveedor = "";
    public String documento = "";
    public Date fedocumento = new Date(0);
    public Date fevencimiento = new Date(0);
    public double total = 0.0d;
    public double pagado = 0.0d;
    public double saldo = 0.0d;
    public Date fecreacion = new Date(0);
    public String usuario = "";

    public CuentaPorPagarDAO() {
    }

    public CuentaPorPagarDAO(String compania, String proveedor, String documento) {
        this.compania = compania;
        this.proveedor = proveedor;
        this.documento = documento;
    }

    @Override
    public String getTable() {
        return "CuentaPorPagar";
    }

    @Override
    public String getOrder() {
        return "compania, proveedor, documento";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND proveedor = '"+proveedor+"' AND documento = '"+documento+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND proveedor = '"+proveedor+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND proveedor = '"+proveedor+"' AND documento > '"+documento+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND proveedor = '"+proveedor+"' AND documento < '"+documento+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND proveedor = '"+proveedor+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, proveedor, documento";
    }

    @Override
    public String getOrderLast() {
        return "compania, proveedor, documento DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        proveedor = values[1];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        proveedor = values[1];
    }

    @Override
    public String toString() {
        return compania+";"+proveedor;
    }
}
