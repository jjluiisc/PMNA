package mx.com.quezada.web.dao.entity;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import mx.com.quezada.web.bussines.InventarioCapturaBussines;
import mx.com.quezada.web.util.Constantes;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class InventarioCapturaDetallePaqueteDAO implements DatabaseRecord, DatabaseRecordABC {
    public Integer fldcapturainventariopaquete = 0;
    public Integer fldcapturainventario = 0;
    public String compania = "";
    public int flcapturainventario = 0;
    public int flinventario = 0;
    public Integer idpaquete = 0;
    public String status = "";
    public String codigo = "";
    public String descripcion = "";
    public String ubicacion = "";
    public double cantidad = 0.0;

    public InventarioCapturaDetallePaqueteDAO() {
    }

    public InventarioCapturaDetallePaqueteDAO(int fldcapturainventariopaquete) {
        this.fldcapturainventariopaquete = fldcapturainventariopaquete;
    }

    @Override
    public String getTable() {
        return "InventarioCapturaDetallePaquete";
    }

    @Override
    public String getOrder() {
        return "fldcapturainventariopaquete";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND fldcapturainventario = "+fldcapturainventario+" AND fldcapturainventariopaquete = "+fldcapturainventariopaquete;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND fldcapturainventario = "+fldcapturainventario+"";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND fldcapturainventario = "+fldcapturainventario+" AND fldcapturainventariopaquete > "+fldcapturainventariopaquete;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND fldcapturainventario = "+fldcapturainventario+" AND fldcapturainventariopaquete < "+fldcapturainventariopaquete;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND fldcapturainventario = "+fldcapturainventario+"";
    }

    @Override
    public String getOrderFirst() {
        return "fldcapturainventariopaquete";
    }

    @Override
    public String getOrderLast() {
        return "fldcapturainventariopaquete DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        fldcapturainventariopaquete = Numero.getIntFromString(values[0]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        fldcapturainventariopaquete = Numero.getIntFromString(values[0]);
    }

    @Override
    public String toString() {
        return fldcapturainventariopaquete+";"+compania+";"+fldcapturainventario;
    }

    public void agrega(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        JSON.fromJson(json, this);
        this.status = Constantes.ESTADO_PENDIENTE;

        InventarioCapturaBussines inventarioCapturaBussines = new InventarioCapturaBussines();
        InventarioCapturaDetallePaqueteDAO inventarioCapturaDetallePaqueteDAO = inventarioCapturaBussines.agregaInventarioCapturaDetallePaquete(ds, this);

        Reflector.copyAllFields(inventarioCapturaDetallePaqueteDAO, this);
    }

    public void elimina(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        JSON.fromJson(json, this);

        InventarioCapturaBussines inventarioCapturaBussines = new InventarioCapturaBussines();
        inventarioCapturaBussines.borraInventarioCapturaDetallePaquete(ds, this);
    }
}
