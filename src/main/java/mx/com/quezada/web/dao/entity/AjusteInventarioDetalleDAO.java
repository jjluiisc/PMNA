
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
 * @author BURGU
 */
public class AjusteInventarioDetalleDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public int idajuste = 0;
    public String compania = "";
    public String motivoajuste = "";
    public int almacen = 0;
    public String codigo = "";
    public String descripcion = "";
    public double cantidad = 0;
    public double existenciainicialalmacen = 0.0;
    public double existenciafinalalmacen = 0.0;
    public double existenciatotalinicial = 0.0;
    public double existenciatotalfinal = 0.0;

    public AjusteInventarioDetalleDAO() {
    }

    public AjusteInventarioDetalleDAO(String compania, int idajuste) {
        this.compania = compania;
        this.idajuste = idajuste;
    }

    @Override
    public String getTable() {
        return "AjusteInventarioDetalle";
    }

    @Override
    public String getOrder() {
        return "compania, idajuste";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND idajuste = '"+idajuste+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND idajuste = '"+idajuste+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND idajuste > '"+idajuste+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND idajuste < '"+idajuste+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND idajuste = '"+idajuste+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, idajuste";
    }

    @Override
    public String getOrderLast() {
        return "compania, idajuste DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        motivoajuste = values[1];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        motivoajuste = values[1];
    }

    @Override
    public String toString() {
        return compania+";"+idajuste;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.idajuste = (int)json.get("idajuste");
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
        this.idajuste = (int)json.get("idajuste");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
