package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class VerificadorDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String verificador = "";
    public String password = "";
    public String equipo = "";
    public String estado = "";
    public String nombre = "";

    public VerificadorDAO() {
    }

    public VerificadorDAO(String compania, String verificador) {
        this.compania = compania;
        this.verificador = verificador;
    }

    @Override
    public String getTable() {
        return "Verificador";
    }

    @Override
    public String getOrder() {
        return "compania, verificador";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND verificador = '"+verificador+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND verificador = '"+verificador+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND verificador > '"+verificador+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND verificador < '"+verificador+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND verificador = '"+verificador+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, verificador";
    }

    @Override
    public String getOrderLast() {
        return "compania, verificador DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        verificador = values[1];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        verificador = values[1];
    }

    @Override
    public String toString() {
        return compania+";"+verificador;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.verificador = (String)json.get("verificador");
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
        this.verificador = (String)json.get("verificador");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
