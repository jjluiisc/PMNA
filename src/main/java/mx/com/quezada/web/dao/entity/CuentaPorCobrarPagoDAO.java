
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import java.util.Date;
import mx.com.quezada.web.bussines.CuentaPorCobrarBussines;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;


public class CuentaPorCobrarPagoDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String cliente = "";
    public String documento = "";
    public int idpago = 0;
    public Date fepago = new Date(0);
    public double saldoinicial = 0.0d;
    public double pago = 0.0d;
    public double aplicado = 0.0d;
    public double saldo = 0.0d;
    public Date fecreacion = new Date(0);
    public String usuario = "";
    public int idpagos = 0;
    public String uuid = "";

    public CuentaPorCobrarPagoDAO() {
    }

    public CuentaPorCobrarPagoDAO(String compania, String cliente, String documento, int idpago) {
        this.compania = compania;
        this.cliente = cliente;
        this.documento = documento;
        this.idpago = idpago;
    }

    @Override
    public String getTable() {
        return "CuentaPorCobrarPago";
    }

    @Override
    public String getOrder() {
        return "compania, cliente, documento, idpago";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND documento = '"+documento+"' AND idpago = "+idpago;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND documento = '"+documento+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND documento = '"+documento+"' AND idpago > "+idpago;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND documento = '"+documento+"' AND idpago < "+idpago;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND documento = '"+documento+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, cliente, documento, idpago";
    }

    @Override
    public String getOrderLast() {
        return "compania, cliente, documento, idpago DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        cliente = values[1];
        documento = values[2];
        idpago = Numero.getIntFromString(values[3]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        cliente = values[1];
        documento = values[2];
        idpago = Numero.getIntFromString(values[3]);
    }

    @Override
    public String toString() {
        return compania+";"+cliente+";"+documento+";"+idpago;
    }

    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.cliente = (String)json.get("cliente");
        this.documento = (String)json.get("documento");
        String sfepago = (String)json.get("fepago");
        this.pago = Numero.getDoubleFromString((String)json.get("pago"));
        this.idpagos = Numero.getIntFromString((String)json.get("idpagos"));
        this.usuario = (String)json.get("usuario");

        CuentaPorCobrarBussines cuentaPorCobrarBussines = new CuentaPorCobrarBussines();
        CuentaPorCobrarPagoDAO cuentaPorCobrarPagoDAO = cuentaPorCobrarBussines.guardaPago(ds, this.compania, this.cliente, this.documento,
                sfepago, this.pago, this.idpagos, this.usuario);

        Reflector.copyAllFields(cuentaPorCobrarPagoDAO, this);
    }
}
