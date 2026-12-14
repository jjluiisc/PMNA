package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class VendedorDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public String vendedor = "";
    public String nombre = "";
    public String status = "";
    public Date modificacion = new Date(0);
    public int idvendedor = 0;

    public VendedorDAO() {
    }

    public VendedorDAO(String compania, String vendedor) {
        this.compania = compania;
        this.vendedor = vendedor;
    }

    @Override
    public String getTable() {
        return "Vendedor";
    }

    @Override
    public String getOrder() {
        return "vendedor";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND vendedor = '"+vendedor+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND vendedor > '"+vendedor+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND vendedor < '"+vendedor+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, vendedor";
    }

    @Override
    public String getOrderLast() {
        return "compania, vendedor DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        vendedor = values[1];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        vendedor = values[1];
    }

    @Override
    public String toString() {
        return compania+";"+vendedor+";"+nombre;
    }
    
    public void add(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.vendedor = (String)json.get("vendedor");
        
        Integer max = (Integer)ds.aggregate(this, "MAX", "idvendedor", "1 = 1");
        if (max==null)
            max = 0;
        
        int nuevo = max + 1;
        
        String idnuevo = String.format("%05d", nuevo);

        this.idvendedor = nuevo;

        this.vendedor = "VD" + idnuevo;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.vendedor = (String)json.get("vendedor");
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
        this.vendedor = (String)json.get("vendedor");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
