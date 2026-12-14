
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author lenovo
 */
public class MotivoAjusteDAO implements DatabaseRecord, DatabaseRecordABC {
    public int idmotivo = 0;
    public String compania = "";
    public String motivo = "";
    public String descripcion = "";

    public MotivoAjusteDAO() {
    }

    public MotivoAjusteDAO(String compania, String motivo) {
        this.compania = compania;
        this.motivo = motivo;
    }

    @Override
    public String getTable() {
        return "MotivosAjuste";
    }

    @Override
    public String getOrder() {
        return "compania, motivo";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND motivo = '"+motivo+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND motivo > '"+motivo+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND motivo < '"+motivo+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, motivo";
    }

    @Override
    public String getOrderLast() {
        return "compania, motivo DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        motivo = values[1];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        motivo = values[1];
    }

    @Override
    public String toString() {
        return compania+";"+motivo+";"+descripcion;
    }
    
    public void add(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.motivo = (String)json.get("motivo");
        
        Integer max = (Integer)ds.aggregate(this, "MAX", "idmotivo", "1 = 1");
        if (max==null)
            max = 0;
        
        int nuevo = max + 1;
        
        String idnuevo = String.format("%05d", nuevo);

        this.idmotivo = nuevo;

        this.motivo = "MA" + idnuevo;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.motivo = (String)json.get("motivo");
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
        this.motivo = (String)json.get("motivo");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
