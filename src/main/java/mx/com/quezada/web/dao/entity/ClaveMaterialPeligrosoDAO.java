package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class ClaveMaterialPeligrosoDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String clavematerialpeligroso = "";
    public String nombre = "";

    public ClaveMaterialPeligrosoDAO() {
    }

    public ClaveMaterialPeligrosoDAO(String clavematerialpeligroso) {
        this.clavematerialpeligroso = clavematerialpeligroso;
    }

    @Override
    public String getTable() {
        return "c_materialpeligroso";
    }

    @Override
    public String getOrder() {
        return "clavematerialpeligroso";
    }

    @Override
    public String getWhere() {
        return "clavematerialpeligroso = '"+clavematerialpeligroso+"'";
    }

    @Override
    public String getWhereFirst() {
        return "1 = 1";
    }

    @Override
    public String getWhereNext() {
        return "clavematerialpeligroso > '"+clavematerialpeligroso+"'";
    }

    @Override
    public String getWherePrev() {
        return "clavematerialpeligroso < '"+clavematerialpeligroso+"'";
    }

    @Override
    public String getWhereLast() {
        return "1 = 1";
    }

    @Override
    public String getOrderFirst() {
        return "clavematerialpeligroso";
    }

    @Override
    public String getOrderLast() {
        return "clavematerialpeligroso DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        clavematerialpeligroso = values[0];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        clavematerialpeligroso = values[0];
    }

    @Override
    public String toString() {
        return clavematerialpeligroso+";"+nombre;
    }


    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.clavematerialpeligroso = (String)json.get("clavematerialpeligroso");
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

        this.clavematerialpeligroso = (String)json.get("clavematerialpeligroso");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
