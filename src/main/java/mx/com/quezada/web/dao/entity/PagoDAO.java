package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class PagoDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String pago = "";
    public String descripcion = "";
    public String puntos = "";
    public String credito = "";
    public String imagen = "";

    public PagoDAO() {
    }

    public PagoDAO(String compania, String pago) {
        this.compania = compania;
        this.pago = pago;
    }

    @Override
    public String getTable() {
        return "Pago";
    }

    @Override
    public String getOrder() {
        return "compania, pago";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND pago = '"+pago+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND pago = '"+pago+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND pago > '"+pago+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND pago < '"+pago+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND pago = '"+pago+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, pago";
    }

    @Override
    public String getOrderLast() {
        return "compania, pago DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        pago = values[1];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        pago = values[1];
    }

    @Override
    public String toString() {
        return compania+";"+pago;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.pago = (String)json.get("pago");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.update(this);
        } else {
            ds.insert(this);
        }
    }

    public void delete(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.pago = (String)json.get("pago");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
