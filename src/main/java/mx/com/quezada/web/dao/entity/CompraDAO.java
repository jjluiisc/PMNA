package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.bussines.CompraBussines;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.util.ServletUtilities;
import com.atcloud.web.WebException;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class CompraDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int flcompra = 0;
    public int flrecepcion = 0;
    public String proveedor = "";
    public Date fecreacion = null;
    public String status = "";
    public Date femodificacion = null;
    public String usuario = "";
    public double compradas = 0.0;
    public double recibidas = 0.0;
    public String documento = "";

    public CompraDAO() {
    }

    public CompraDAO(String compania, int flcompra) {
        this.compania = compania;
        this.flcompra = flcompra;
    }

    @Override
    public String getTable() {
        return "Compra";
    }

    @Override
    public String getOrder() {
        return "compania, flcompra";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flcompra = "+flcompra;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND flcompra > "+flcompra;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND flcompra < "+flcompra;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, flcompra";
    }

    @Override
    public String getOrderLast() {
        return "compania, flcompra DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        flcompra = Numero.getIntFromString(values[1]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        flcompra = Numero.getIntFromString(values[1]);
    }

    @Override
    public String toString() {
        return compania+";"+flcompra;
    }

    public void agrega(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.proveedor = (String)json.get("proveedor");
        this.usuario = (String)json.get("usuario");

        String calculo = (String)json.get("calculo");
        String productos = (String)json.get("productos");
        String cproductos;
        switch(productos) {
            default:
            case "T":
                cproductos = "";
                break;
            case "L":
                cproductos = (String)json.get("lineas");
                break;
            case "M":
                cproductos = (String)json.get("marcas");
                break;
        }

        CompraBussines compraBussines = new CompraBussines();
        CompraDAO compraDAO = compraBussines.agregaCompra(ds, proveedor, compania, usuario, calculo, productos, cproductos);

        Reflector.copyAllFields(compraDAO, this);
    }

    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flcompra = Numero.getIntFromString((String)json.get("flcompra"));
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        CompraBussines compraBussines = new CompraBussines();
        CompraDAO compraDAO = compraBussines.guardaCompra(ds, this);

        Reflector.copyAllFields(compraDAO, this);
    }

    public void borra(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flcompra = Integer.parseInt(json.get("flcompra").toString());
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Compra ["+this+"] no existe.");

        this.usuario = (String)json.get("usuario");

        CompraBussines compraBussines = new CompraBussines();
        compraBussines.borraCompra(ds, this);
    }

    public void finaliza(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flcompra = Integer.parseInt(json.get("flcompra").toString());
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Compra ["+this+"] no existe.");

        this.usuario = (String)json.get("usuario");

        CompraBussines compraBussines = new CompraBussines();
        compraBussines.finalizaCompra(ds, this);
    }
}
