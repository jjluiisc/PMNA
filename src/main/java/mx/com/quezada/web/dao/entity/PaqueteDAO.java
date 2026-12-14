package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.ServletUtilities;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class PaqueteDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public Integer idpaquete = 0;
    public String codigo = "";
    public String clavelinea = "";
    public String descripcion = "";
    public double precio = 0.0d;
    public String status = "";
    public Date femodificacion = new Date(0);
    public String usuario = "";
    public String activo = "";
    public String verificado = "";
    public String fecha = "";
    public String hora = "";

    public PaqueteDAO() {
    }

    public PaqueteDAO(int idpaquete) {
        this.idpaquete = idpaquete;
    }

    @Override
    public String getTable() {
        return "Paquete";
    }

    @Override
    public String getOrder() {
        return "idpaquete";
    }

    @Override
    public String getWhere() {
        return "idpaquete = "+idpaquete;
    }

    @Override
    public String getWhereFirst() {
        return "idpaquete = "+idpaquete;
    }

    @Override
    public String getWhereNext() {
        return "idpaquete > "+idpaquete;
    }

    @Override
    public String getWherePrev() {
        return "idpaquete < "+idpaquete;
    }

    @Override
    public String getWhereLast() {
        return "idpaquete > "+idpaquete;
    }

    @Override
    public String getOrderFirst() {
        return "idpaquete";
    }

    @Override
    public String getOrderLast() {
        return "idpaquete DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        idpaquete = Numero.getIntFromString(values[0]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        idpaquete = Numero.getIntFromString(values[0]);
    }

    @Override
    public String toString() {
        return idpaquete+";"+compania+";"+codigo+";"+clavelinea+";";
    }

    public void add(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        
        Integer max = (Integer)ds.aggregate(this, "MAX", "idpaquete", "1 = 1");
        if (max==null)
            max = 0;

        this.idpaquete = max + 1;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.idpaquete = Numero.getIntFromString(json.get("idpaquete").toString());
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        this.femodificacion = new Date();

        if (existe) {
            ds.update(this);
        } else {
            ds.insert(this);
        }
    }

    public void delete(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.idpaquete = Numero.getIntFromString(json.get("idpaquete").toString());
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
