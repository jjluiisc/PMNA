/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author Usuario
 */
public class ClaveEmbalajeDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String embalaje = "";
    public String descrpcionembalaje = "";

    public ClaveEmbalajeDAO() {
    }

    public ClaveEmbalajeDAO(String embalaje) {
        this.embalaje = embalaje;
    }

    @Override
    public String getTable() {
        return "c_embalaje";
    }

    @Override
    public String getOrder() {
        return "embalaje";
    }

    @Override
    public String getWhere() {
        return "embalaje = '"+embalaje+"'";
    }

    @Override
    public String getWhereFirst() {
        return "1 = 1";
    }

    @Override
    public String getWhereNext() {
        return "embalaje > '"+embalaje+"'";
    }

    @Override
    public String getWherePrev() {
        return "embalaje < '"+embalaje+"'";
    }

    @Override
    public String getWhereLast() {
        return "1 = 1";
    }

    @Override
    public String getOrderFirst() {
        return "embalaje";
    }

    @Override
    public String getOrderLast() {
        return "embalaje DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        embalaje = values[0];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        embalaje = values[0];
    }

    @Override
    public String toString() {
        return embalaje+";"+descrpcionembalaje;
    }


    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.embalaje = (String)json.get("embalaje");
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

        this.embalaje = (String)json.get("embalaje");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
