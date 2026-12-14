package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class ClaveAlternaDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public String codigo = "";
    public String clave = "";
    public Date modificacion = new Date(0);

    public ClaveAlternaDAO() {
    }

    public ClaveAlternaDAO(String compania, String codigo, String clave) {
        this.compania = compania;
        this.codigo = codigo;
        this.clave = clave;
    }

    @Override
    public String getTable() {
        return "ClaveAlterna";
    }

    @Override
    public String getOrder() {
        return "compania, codigo, clave";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND codigo = '"+codigo+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND codigo = '"+codigo+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND codigo = '"+codigo+"' AND clave > '"+clave+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND codigo = '"+codigo+"' AND clave < '"+clave+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND codigo = '"+codigo+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, codigo, clave";
    }

    @Override
    public String getOrderLast() {
        return "compania, codigo, clave DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        codigo = values[1];
        clave = values[2];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        codigo = values[1];
        clave = values[2];
    }

    @Override
    public String toString() {
        return compania+";"+codigo+";"+clave;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.codigo = (String)json.get("codigo");
        this.clave = (String)json.get("codigo");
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
        this.codigo = (String)json.get("codigo");
        this.clave = (String)json.get("codigo");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
