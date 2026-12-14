package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.ServletUtilities;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class AlmacenDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int almacen = 0;
    public String status = "";
    public String descripcion = "";
    public String encargado = "";
    public Date modificacion = new Date(0);

    public AlmacenDAO() {
    }

    public AlmacenDAO(String compania, int almacen) {
        this.compania = compania;
        this.almacen = almacen;
    }

    @Override
    public String getTable() {
        return "Almacen";
    }

    @Override
    public String getOrder() {
        return "compania, almacen";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND almacen = "+almacen;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND almacen > "+almacen;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND almacen < "+almacen;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, almacen";
    }

    @Override
    public String getOrderLast() {
        return "compania, almacen DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        almacen = Numero.getIntFromString(values[1]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        almacen = Numero.getIntFromString(values[1]);
    }

    @Override
    public String toString() {
        return compania+";"+almacen+";"+descripcion;
    }
    
    public void add(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        
        Integer max = (Integer)ds.aggregate(this, "MAX", "almacen", "1 = 1");
        if (max==null)
            max = 0;

        this.almacen = max + 1;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.almacen = Numero.getIntFromString(json.get("almacen").toString());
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
        this.almacen = Numero.getIntFromString(json.get("almacen").toString());
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
