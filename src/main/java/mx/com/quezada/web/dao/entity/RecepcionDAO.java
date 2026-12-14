package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.bussines.RecepcionBussines;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.util.ServletUtilities;
import com.atcloud.web.WebException;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class RecepcionDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int flrecepcion = 0;
    public int flcompra = 0;
    public String proveedor = "";
    public Date fecreacion = null;
    public String status = "";
    public Date femodificacion = null;
    public String usuario = "";
    public String referencia = "";
    public int almacen = 0;

    public RecepcionDAO() {
    }

    public RecepcionDAO(String compania, int flrecepcion) {
        this.compania = compania;
        this.flrecepcion = flrecepcion;
    }

    @Override
    public String getTable() {
        return "Recepcion";
    }

    @Override
    public String getOrder() {
        return "compania, flrecepcion";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flrecepcion = "+flrecepcion;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND flrecepcion > "+flrecepcion;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND flrecepcion < "+flrecepcion;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, flrecepcion";
    }

    @Override
    public String getOrderLast() {
        return "compania, flrecepcion DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        flrecepcion = Numero.getIntFromString(values[1]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        flrecepcion = Numero.getIntFromString(values[1]);
    }

    @Override
    public String toString() {
        return compania+";"+flrecepcion;
    }

    public void agrega(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.proveedor = (String)json.get("proveedor");
        this.compania = (String)json.get("compania");
        this.usuario = (String)json.get("usuario");
        this.almacen = Numero.getIntFromString(json.get("almacen").toString());
        this.flcompra = Numero.getIntFromString(json.get("flcompra").toString());

        String pasarcompra = (String)json.get("pasarcompra");

        RecepcionBussines recepcionBussines = new RecepcionBussines();
        RecepcionDAO recepcionDAO = recepcionBussines.agregaRecepcion(ds, proveedor, compania, usuario, flcompra, pasarcompra, almacen);

        Reflector.copyAllFields(recepcionDAO, this);
    }

    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flrecepcion = Numero.getIntFromString((String)json.get("flrecepcion"));
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        RecepcionBussines recepcionBussines = new RecepcionBussines();
        RecepcionDAO recepcionDAO = recepcionBussines.guardaRecepcion(ds, this);

        Reflector.copyAllFields(recepcionDAO, this);
    }

    public void borra(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flrecepcion = Integer.parseInt(json.get("flrecepcion").toString());
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Recepcion ["+this+"] no existe.");

        this.usuario = (String)json.get("usuario");

        RecepcionBussines recepcionBussines = new RecepcionBussines();
        recepcionBussines.borraRecepcion(ds, this);
    }

    public void finaliza(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flrecepcion = Integer.parseInt(json.get("flrecepcion").toString());
        String usuario = (String)json.get("usuario");
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Recepcion ["+this+"] no existe.");

        this.usuario = (String)json.get("usuario");

        RecepcionBussines recepcionBussines = new RecepcionBussines();
        recepcionBussines.finalizaRecepcion(ds, this, usuario);
    }
}
