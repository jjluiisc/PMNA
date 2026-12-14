package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class RecepcionGastoDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int flrecepcion = 0;
    public int flgasto = 0;
    public String descripcion = "";
    public double importe = 0.0d;
    public String usuario = "";

    public RecepcionGastoDAO() {
    }

    public RecepcionGastoDAO(String compania, int flrecepcion, int flgasto) {
        this.compania = compania;
        this.flrecepcion = flrecepcion;
        this.flgasto = flgasto;
    }

    @Override
    public String getTable() {
        return "RecepcionGasto";
    }

    @Override
    public String getOrder() {
        return "compania, flrecepcion, flgasto";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flrecepcion = "+flrecepcion+" AND flgasto = "+flgasto;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND flrecepcion = "+flrecepcion;
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND flrecepcion = "+flrecepcion+" AND flgasto > "+flgasto;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND flrecepcion = "+flrecepcion+" AND flgasto < "+flgasto;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND flrecepcion = "+flrecepcion;
    }

    @Override
    public String getOrderFirst() {
        return "compania, flrecepcion, flgasto";
    }

    @Override
    public String getOrderLast() {
        return "compania, flrecepcion, flgasto DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        flrecepcion = Integer.parseInt(values[1]);
        flgasto = Integer.parseInt(values[2]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        flrecepcion = Integer.parseInt(values[1]);
        flgasto = Integer.parseInt(values[2]);
    }

    @Override
    public String toString() {
        return compania+";"+flrecepcion+";"+flgasto;
    }

    public void nuevo(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flrecepcion = Integer.parseInt(json.get("flrecepcion").toString());
        this.flgasto = Integer.parseInt(json.get("flgasto").toString());

        Integer maxId = (Integer)ds.aggregate(this, "MAX", "flgasto",
                "compania = '"+this.compania+"' AND flrecepcion = '"+this.flrecepcion+"'");
        if (maxId==null)
            maxId = 0;

        this.flgasto = maxId + 1;
        
        this.descripcion = (String)json.get("descripcion");
        this.importe = Double.parseDouble(json.get("importe").toString());
        this.usuario = (String)json.get("usuario");

        ds.insert(this);
    }

    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flrecepcion = Integer.parseInt(json.get("flrecepcion").toString());
        this.flgasto = Integer.parseInt(json.get("flgasto").toString());
        boolean existe = ds.exists(this);

        this.descripcion = (String)json.get("descripcion");
        this.importe = Double.parseDouble(json.get("importe").toString());
        this.usuario = (String)json.get("usuario");

        if (existe) {
            ds.update(this);
        } else {
            ds.insert(this);
        }
    }

    public void borra(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flrecepcion = Integer.parseInt(json.get("flrecepcion").toString());
        this.flgasto = Integer.parseInt(json.get("flgasto").toString());
        boolean existe = ds.exists(this);

        if (existe) {
            ds.delete(this);
        }
    }
}
