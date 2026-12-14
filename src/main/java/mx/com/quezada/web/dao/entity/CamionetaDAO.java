
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author lenovo
 */
public class CamionetaDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String camioneta = "";
    public String placa = "";
    public String almacen = "";
    public String modelo = "";
    public String anio = "";
    public String estado = "";
    public int idcamioneta = 0;
    
    public CamionetaDAO(){}
    
    public CamionetaDAO(String compania, String camioneta) {
        this.compania = compania;
        this.camioneta = camioneta;
    }

    @Override
    public String getTable() {
        return "Camioneta";
    }

    @Override
    public String getOrder() {
        return "compania, camioneta";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND camioneta = '"+camioneta+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND camioneta = '"+camioneta+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND camioneta > '"+camioneta+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND camioneta < '"+camioneta+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND camioneta = '"+camioneta+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, camioneta";
    }

    @Override
    public String getOrderLast() {
        return "compania, camioneta DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        camioneta = values[1];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        camioneta = values[1];
    }

    @Override
    public String toString() {
        return compania+";"+camioneta;
    }
    
    public void add(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.camioneta = (String)json.get("camioneta");
        
        Integer max = (Integer)ds.aggregate(this, "MAX", "idcamioneta", "1 = 1");
        if (max==null)
            max = 0;
        
        int nuevo = max + 1;
        
        String idnuevo = String.format("%05d", nuevo);

        this.idcamioneta = nuevo;

        this.camioneta = "CM" + idnuevo;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.camioneta = (String)json.get("camioneta");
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
        this.camioneta = (String)json.get("camioneta");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
