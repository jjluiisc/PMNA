package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class ClaveUnidadSatDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String claveunidadsat = "";
    public String nombre = "";

    public ClaveUnidadSatDAO() {
    }

    public ClaveUnidadSatDAO(String claveunidadsat) {
        this.claveunidadsat = claveunidadsat;
    }

    @Override
    public String getTable() {
        return "ClaveUnidadSat";
    }

    @Override
    public String getOrder() {
        return "claveunidadsat";
    }

    @Override
    public String getWhere() {
        return "claveunidadsat = '"+claveunidadsat+"'";
    }

    @Override
    public String getWhereFirst() {
        return "1 = 1";
    }

    @Override
    public String getWhereNext() {
        return "claveunidadsat > '"+claveunidadsat+"'";
    }

    @Override
    public String getWherePrev() {
        return "claveunidadsat < '"+claveunidadsat+"'";
    }

    @Override
    public String getWhereLast() {
        return "1 = 1";
    }

    @Override
    public String getOrderFirst() {
        return "claveunidadsat";
    }

    @Override
    public String getOrderLast() {
        return "claveunidadsat DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        claveunidadsat = values[0];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        claveunidadsat = values[0];
    }

    @Override
    public String toString() {
        return claveunidadsat+";"+nombre;
    }


    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.claveunidadsat = (String)json.get("claveunidadsat");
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

        this.claveunidadsat = (String)json.get("claveunidadsat");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
