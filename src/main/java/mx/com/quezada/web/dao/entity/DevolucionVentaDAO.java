
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.util.ServletUtilities;
import com.atcloud.web.WebException;
import java.util.Date;
import mx.com.quezada.web.bussines.DevolucionBussines;
import mx.com.quezada.web.bussines.DevolucionVentaBussines;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author Usuario
 */
public class DevolucionVentaDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int flventadevolucion = 0;
    public String cliente = "";
    public Date fecreacion = null;
    public String status = "";
    public Date femodificacion = null;
    public String seriedocumento = "";
    public String documento = "";
    public String usuario = "";
    public String referencia = "";
    public int almacen = 0;
    public String uuid = null;
    
    public DevolucionVentaDAO() {
    }

    public DevolucionVentaDAO(String compania, int flventadevolucion) {
        this.compania = compania;
        this.flventadevolucion = flventadevolucion;
    }

    @Override
    public String getTable() {
        return "DevolucionVenta";
    }

    @Override
    public String getOrder() {
        return "compania, flventadevolucion";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flventadevolucion = "+flventadevolucion;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND flventadevolucion > "+flventadevolucion;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND flventadevolucion < "+flventadevolucion;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, flventadevolucion";
    }

    @Override
    public String getOrderLast() {
        return "compania, flventadevolucion DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        flventadevolucion = Numero.getIntFromString(values[1]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        flventadevolucion = Numero.getIntFromString(values[1]);
    }

    @Override
    public String toString() {
        return compania+";"+flventadevolucion;
    }

    public void agrega(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.cliente = (String)json.get("cliente");
        this.seriedocumento = (String)json.get("seriedocumento");
        this.documento = (String)json.get("documento");
        this.usuario = (String)json.get("usuario");
        //this.referencia = (String)json.get("referencia");
        //this.almacen = Numero.getIntFromString(json.get("almacen").toString());
        //this.uuid = (String)json.get("uuid");

        String pasardocumento = (String)json.get("pasardocumento");

        DevolucionVentaBussines devolucionventaBussines = new DevolucionVentaBussines();
        DevolucionVentaDAO devolucionventaDAO = devolucionventaBussines.agregaDevolucionVenta(ds, cliente, compania, usuario, referencia, seriedocumento, documento, pasardocumento, almacen, uuid);

        Reflector.copyAllFields(devolucionventaDAO, this);
    }

    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flventadevolucion = Numero.getIntFromString((String)json.get("flventadevolucion"));
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        DevolucionVentaBussines devolucionventaBussines = new DevolucionVentaBussines();
        DevolucionVentaDAO devolucionventaDAO = devolucionventaBussines.guardaDevolucionVenta(ds, this);

        Reflector.copyAllFields(devolucionventaDAO, this);
    }

    public void borra(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flventadevolucion = Integer.parseInt(json.get("flventadevolucion").toString());
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Devolución ["+this+"] no existe.");

        this.usuario = (String)json.get("usuario");

        DevolucionVentaBussines devolucionventaBussines = new DevolucionVentaBussines();
        devolucionventaBussines.borraDevolucionVenta(ds, this);
    }

    public void finaliza(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flventadevolucion = Integer.parseInt(json.get("flventadevolucion").toString());
        String usuario = (String)json.get("usuario");
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Devolución ["+this+"] no existe.");

        this.usuario = (String)json.get("usuario");

        DevolucionVentaBussines devolucionventaBussines = new DevolucionVentaBussines();
        devolucionventaBussines.finalizaDevolucionVenta(ds, this, usuario);
    }
}
