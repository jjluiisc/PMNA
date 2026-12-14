package mx.com.quezada.web.dao.entity;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import mx.com.quezada.web.util.Constantes;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class CompraDetallePaqueteDAO implements DatabaseRecord, DatabaseRecordABC {
    public Integer flcompradetallepaquete = 0;
    public Integer flcompra = 0;
    public String compania = "";
    public Integer idpaquete = 0;
    public String status = "";
    public String codigo = "";
    public String descripcion = "";
    public String ubicacion = "";
    public double cantidad = 0.0;

    public CompraDetallePaqueteDAO() {
    }

    public CompraDetallePaqueteDAO(int flcompradetallepaquete) {
        this.flcompradetallepaquete = flcompradetallepaquete;
    }

    @Override
    public String getTable() {
        return "CompraDetallePaquete";
    }

    @Override
    public String getOrder() {
        return "flcompradetallepaquete";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flcompra = "+flcompra+" AND flcompradetallepaquete = "+flcompradetallepaquete;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND flcompra = "+flcompra+"";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND flcompra = "+flcompra+" AND flcompradetallepaquete > "+flcompradetallepaquete;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND flcompra = "+flcompra+" AND flcompradetallepaquete < "+flcompradetallepaquete;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND flcompra = "+flcompra+"";
    }

    @Override
    public String getOrderFirst() {
        return "flcompradetallepaquete";
    }

    @Override
    public String getOrderLast() {
        return "flcompradetallepaquete DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        flcompradetallepaquete = Numero.getIntFromString(values[0]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        flcompradetallepaquete = Numero.getIntFromString(values[0]);
    }

    @Override
    public String toString() {
        return flcompradetallepaquete+";"+compania+";"+flcompra;
    }

    public void agrega(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        JSON.fromJson(json, this);
        this.status = Constantes.ESTADO_PENDIENTE;

        //InventarioCapturaBussines inventarioCapturaBussines = new InventarioCapturaBussines();
        //CompraDetallePaqueteDAO inventarioCapturaDetallePaqueteDAO = inventarioCapturaBussines.agregaInventarioCapturaDetallePaquete(ds, this);

        //Reflector.copyAllFields(inventarioCapturaDetallePaqueteDAO, this);
    }

    public void elimina(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        JSON.fromJson(json, this);

        //InventarioCapturaBussines inventarioCapturaBussines = new InventarioCapturaBussines();
        //inventarioCapturaBussines.borraInventarioCapturaDetallePaquete(ds, this);
    }
}
