package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class LineaDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public String linea = "";
    public String descripcion = "";
    public String status = "";
    public Date modificacion = new Date(0);
    public int idlinea = 0;

    public LineaDAO() {
    }

    public LineaDAO(String compania, String linea) {
        this.compania = compania;
        this.linea = linea;
    }

    @Override
    public String getTable() {
        return "Linea";
    }

    @Override
    public String getOrder() {
        return "compania, linea";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND linea = '"+linea+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND linea > '"+linea+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND linea < '"+linea+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, linea";
    }

    @Override
    public String getOrderLast() {
        return "compania, linea DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        linea = values[1];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        linea = values[1];
    }

    @Override
    public String toString() {
        return compania+";"+linea+";"+descripcion;
    }
    
    public void add(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.linea = (String)json.get("linea");
        
        Integer max = (Integer)ds.aggregate(this, "MAX", "idlinea", "1 = 1");
        if (max==null)
            max = 0;
        
        int nuevo = max + 1;
        
        String idnuevo = String.format("%05d", nuevo);

        this.idlinea = nuevo;

        this.linea = "LN" + idnuevo;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.linea = (String)json.get("linea");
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
        this.linea = (String)json.get("linea");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
