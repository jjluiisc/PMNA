
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import com.atcloud.web.WebException;
import mx.com.quezada.web.bussines.TimbradoFactory;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author BURGU
 */
public class PACDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String pac = "";
    public String implementacion = "";
    public String activo = "";
    public int peso = 0;
    public String propiedades = "";

    public PACDAO() {
    }

    public PACDAO(String compania, String pac) {
        this.compania = compania;
        this.pac = pac;
    }

    @Override
    public String getTable() {
        return "PAC";
    }

    @Override
    public String getOrder() {
        return "compania, pac";
    }

    @Override
    public String getOrderFirst() {
        return "compania, pac";
    }

    @Override
    public String getOrderLast() {
        return "compania, pac DESC";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND pac > '"+pac+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND pac < '"+pac+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public void setKey(String[] values) {
        compania = values[0];
        pac = values[1];
    }

    @Override
    public void setValues(String[] values) {
        compania = values[0];
        pac = values[1];
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND pac = '"+pac+"'";
    }

    @Override
    public String toString() {
        return compania+";"+pac;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.pac = (String)json.get("pac");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (this.propiedades==null||this.propiedades.isEmpty())
            this.propiedades = "[]";

        if (existe) {
            ds.update(this);
        } else {
            ds.insert(this);
        }

        TimbradoFactory.getInstance().init(compania);
    }

    public void delete(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.pac = (String)json.get("pac");
        boolean existe = ds.exists(this);

        if (existe) {
            ds.delete(this);
        }

        TimbradoFactory.getInstance().init(compania);
    }

    public void addProperty(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.pac = (String)json.get("pac");
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("No existe este PAC ["+this+"]");

        if (this.propiedades==null||this.propiedades.isEmpty())
            this.propiedades = "[]";

        String propiedad = (String)json.get("propiedad");
        String valor = (String)json.get("valor");

        JSONObject newPropiedad = new JSONObject();
        newPropiedad.put("propiedad", propiedad);
        newPropiedad.put("valor", valor);

        JSONArray arrayPropiedades = (JSONArray)JSONValue.parse(this.propiedades);
        for (int indx=0; indx<arrayPropiedades.size(); indx++) {
            JSONObject jsonPropiedad = (JSONObject)arrayPropiedades.get(indx);
            String _propiedad = (String)jsonPropiedad.get("propiedad");
            if (_propiedad.compareTo(propiedad)==0) {
                arrayPropiedades.remove(indx);
                break;
            }
        }
        arrayPropiedades.add(newPropiedad);

        this.propiedades = arrayPropiedades.toJSONString();

        ds.update(this, new String[] {"propiedades"});
    }

    public void deleteProperty(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.pac = (String)json.get("pac");
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("No existe este PAC ["+this+"]");

        if (this.propiedades==null||this.propiedades.isEmpty())
            this.propiedades = "[]";

        String propiedad = (String)json.get("propiedad");

        JSONArray arrayPropiedades = (JSONArray)JSONValue.parse(this.propiedades);
        for (int indx=0; indx<arrayPropiedades.size(); indx++) {
            JSONObject jsonPropiedad = (JSONObject)arrayPropiedades.get(indx);
            String _propiedad = (String)jsonPropiedad.get("propiedad");
            if (_propiedad.compareTo(propiedad)==0) {
                arrayPropiedades.remove(indx);
                break;
            }
        }

        this.propiedades = arrayPropiedades.toJSONString();

        ds.update(this, new String[] {"propiedades"});
    }
}
