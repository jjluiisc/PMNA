package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.ServletUtilities;
import com.atcloud.web.WebException;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class ListaPrecioDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public String codigo = "";
    public Integer listaprecio = 0;
    public Double precio = 0.0;
    public Date modificacion = new Date(0);

    public ListaPrecioDAO() {
    }

    public ListaPrecioDAO(String compania, String codigo, Integer listaprecio) {
        this.compania = compania;
        this.codigo = codigo;
        this.listaprecio = listaprecio;
    }

    @Override
    public String getTable() {
        return "ListaPrecio";
    }

    @Override
    public String getOrder() {
        return "compania, codigo, listaprecio";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND codigo = '"+codigo+"' AND listaprecio = "+listaprecio;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND codigo = '"+codigo+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND codigo = '"+codigo+"' AND listaprecio > "+listaprecio;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND codigo = '"+codigo+"' AND listaprecio < "+listaprecio;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND codigo = '"+codigo+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, codigo, listaprecio";
    }

    @Override
    public String getOrderLast() {
        return "compania, codigo, listaprecio DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        codigo = values[1];
        listaprecio = Numero.getIntFromString(values[2]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        codigo = values[1];
        listaprecio = Numero.getIntFromString(values[2]);
    }

    @Override
    public String toString() {
        return compania+";"+codigo+";"+listaprecio;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.codigo = (String)json.get("codigo");
        this.listaprecio = Numero.getIntFromString(json.get("listaprecio").toString());
        
        if(this.listaprecio == 0)
            throw new WebException("Esta lista de precios ["+this+"] requiere listaprecio.");
        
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
        this.codigo = (String)json.get("codigo");
        this.listaprecio = Numero.getIntFromString(json.get("listaprecio").toString());
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
