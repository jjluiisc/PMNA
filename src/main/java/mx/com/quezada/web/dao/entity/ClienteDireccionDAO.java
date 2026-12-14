package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class ClienteDireccionDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public String cliente = "";
    public String direccion = "";

    public ClienteDireccionDAO() {
    }

    public ClienteDireccionDAO(String compania, String cliente, String direccion) {
        this.compania = compania;
        this.cliente = cliente;
        this.direccion = direccion;
    }

    @Override
    public String getTable() {
        return "ClienteDireccion";
    }

    @Override
    public String getOrder() {
        return "compania, cliente, direccion";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND direccion = '"+direccion+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND direccion > '"+direccion+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND direccion < '"+direccion+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, cliente, direccion";
    }

    @Override
    public String getOrderLast() {
        return "compania, cliente, direccion DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        cliente = values[1];
        direccion = values[2];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        cliente = values[1];
        direccion = values[2];
    }

    @Override
    public String toString() {
        return compania+";"+cliente+";"+direccion;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.cliente = (String)json.get("cliente");
        this.direccion = (String)json.get("direccion");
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
        this.cliente = (String)json.get("cliente");
        this.direccion = (String)json.get("direccion");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
