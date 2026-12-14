package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.bussines.CuentaPorPagarBussines;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class CuentaPorPagarPagoDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String proveedor = "";
    public String documento = "";
    public int idpago = 0;
    public Date fepago = new Date(0);
    public double saldoinicial = 0.0d;
    public double pago = 0.0d;
    public double saldo = 0.0d;
    public Date fecreacion = new Date(0);
    public String usuario = "";
    public String metodopago = "";
    public String referencia = "";

    public CuentaPorPagarPagoDAO() {
    }

    public CuentaPorPagarPagoDAO(String compania, String proveedor, String documento, int idpago) {
        this.compania = compania;
        this.proveedor = proveedor;
        this.documento = documento;
        this.idpago = idpago;
    }

    @Override
    public String getTable() {
        return "CuentaPorPagarPago";
    }

    @Override
    public String getOrder() {
        return "compania, proveedor, documento, idpago";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND proveedor = '"+proveedor+"' AND documento = '"+documento+"' AND idpago = "+idpago;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND proveedor = '"+proveedor+"' AND documento = '"+documento+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND proveedor = '"+proveedor+"' AND documento = '"+documento+"' AND idpago > "+idpago;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND proveedor = '"+proveedor+"' AND documento = '"+documento+"' AND idpago < "+idpago;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND proveedor = '"+proveedor+"' AND documento = '"+documento+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, proveedor, documento, idpago";
    }

    @Override
    public String getOrderLast() {
        return "compania, proveedor, documento, idpago DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        proveedor = values[1];
        documento = values[2];
        idpago = Numero.getIntFromString(values[3]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        proveedor = values[1];
        documento = values[2];
        idpago = Numero.getIntFromString(values[3]);
    }

    @Override
    public String toString() {
        return compania+";"+proveedor+";"+documento+";"+idpago;
    }

    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.proveedor = (String)json.get("proveedor");
        this.documento = (String)json.get("documento");
        String sfepago = (String)json.get("fepago");
        this.pago = Numero.getDoubleFromString((String)json.get("pago"));
        this.usuario = (String)json.get("usuario");
        this.metodopago = (String)json.get("metodopago");
        this.referencia = (String)json.get("referencia");

        CuentaPorPagarBussines cuentaPorPagarBussines = new CuentaPorPagarBussines();
        CuentaPorPagarPagoDAO cuentaPorPagarPagoDAO = cuentaPorPagarBussines.guardaPago(ds, this.compania, this.proveedor, this.documento,
                sfepago, this.pago, this.usuario, this.metodopago, this.referencia);

        Reflector.copyAllFields(cuentaPorPagarPagoDAO, this);
    }
    
    public void borra(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.proveedor = (String)json.get("proveedor");
        this.documento = (String)json.get("documento");
        this.idpago = Integer.parseInt(json.get("idpago").toString());
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Este pago ["+this+"] no existe.");
        
        ProveedorDAO proveedorDAO = new ProveedorDAO(this.compania, this.proveedor);
        if (!ds.exists(proveedorDAO))
            throw new WebException("No existe este Proveedor ["+proveedorDAO+"].");
        
        CuentaPorPagarDAO cuentaPorPagarDAO = new CuentaPorPagarDAO(compania, proveedor, documento);
        if (!ds.exists(cuentaPorPagarDAO))
            throw new WebException("No existe esta Cuenta por Pagar ["+cuentaPorPagarDAO+"].");

        cuentaPorPagarDAO.pagado = Numero.redondea(cuentaPorPagarDAO.pagado - pago);
        cuentaPorPagarDAO.saldo = Numero.redondea(cuentaPorPagarDAO.saldo + pago);

        ds.update(cuentaPorPagarDAO, new String[] {"pagado", "saldo"});
        
        proveedorDAO.saldo = Numero.redondea(proveedorDAO.saldo + this.pago);
        ds.update(proveedorDAO, new String[] {"saldo"});

        ds.delete(this);
    }
}
