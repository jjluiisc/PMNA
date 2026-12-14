package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.bussines.DevolucionBussines;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.util.ServletUtilities;
import com.atcloud.web.WebException;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class DevolucionDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int fldevolucion = 0;
    public String proveedor = "";
    public Date fecreacion = null;
    public String status = "";
    public Date femodificacion = null;
    public String usuario = "";
    public String referencia = "";
    public int almacen = 0;

    public DevolucionDAO() {
    }

    public DevolucionDAO(String compania, int fldevolucion) {
        this.compania = compania;
        this.fldevolucion = fldevolucion;
    }

    @Override
    public String getTable() {
        return "Devolucion";
    }

    @Override
    public String getOrder() {
        return "compania, fldevolucion";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND fldevolucion = "+fldevolucion;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND fldevolucion > "+fldevolucion;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND fldevolucion < "+fldevolucion;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, fldevolucion";
    }

    @Override
    public String getOrderLast() {
        return "compania, fldevolucion DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        fldevolucion = Numero.getIntFromString(values[1]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        fldevolucion = Numero.getIntFromString(values[1]);
    }

    @Override
    public String toString() {
        return compania+";"+fldevolucion;
    }

    public void agrega(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.proveedor = (String)json.get("proveedor");
        this.usuario = (String)json.get("usuario");
        this.referencia = (String)json.get("referencia");
        this.almacen = Numero.getIntFromString(json.get("almacen").toString());
        int flrecepcion = Numero.getIntFromString(json.get("flrecepcion").toString());

        String pasarrecepcion = (String)json.get("pasarrecepcion");

        DevolucionBussines devolucionBussines = new DevolucionBussines();
        DevolucionDAO devolucionDAO = devolucionBussines.agregaDevolucion(ds, proveedor, compania, usuario, referencia, flrecepcion, pasarrecepcion, almacen);

        Reflector.copyAllFields(devolucionDAO, this);
    }

    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.fldevolucion = Numero.getIntFromString((String)json.get("fldevolucion"));
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        DevolucionBussines devolucionBussines = new DevolucionBussines();
        DevolucionDAO devolucionDAO = devolucionBussines.guardaDevolucion(ds, this);

        Reflector.copyAllFields(devolucionDAO, this);
    }

    public void borra(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.fldevolucion = Integer.parseInt(json.get("fldevolucion").toString());
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Devolución ["+this+"] no existe.");

        this.usuario = (String)json.get("usuario");

        DevolucionBussines devolucionBussines = new DevolucionBussines();
        devolucionBussines.borraDevolucion(ds, this);
    }

    public void finaliza(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.fldevolucion = Integer.parseInt(json.get("fldevolucion").toString());
        String usuario = (String)json.get("usuario");
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Devolución ["+this+"] no existe.");

        this.usuario = (String)json.get("usuario");

        DevolucionBussines devolucionBussines = new DevolucionBussines();
        devolucionBussines.finalizaDevolucion(ds, this, usuario);
    }
}
