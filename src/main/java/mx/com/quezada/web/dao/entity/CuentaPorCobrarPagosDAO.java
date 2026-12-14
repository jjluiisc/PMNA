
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


public class CuentaPorCobrarPagosDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String cliente = "";
    public int idpagos = 0;
    public Date fecreacion = new Date(0);
    public String usuario = "";
    public String formapago = "";
    public Date fepago = new Date(0);
    public double pago = 0.0d;
    public String numoperacion = "";
    public String rfcemisor = "";
    public String nombanco = "";
    public String ctaordenante = "";
    public String uuid = "";

    public CuentaPorCobrarPagosDAO() {
    }

    public CuentaPorCobrarPagosDAO(String compania, String cliente, int idpagos) {
        this.compania = compania;
        this.cliente = cliente;
        this.idpagos = idpagos;
    }

    @Override
    public String getTable() {
        return "CuentaPorCobrarPagos";
    }

    @Override
    public String getOrder() {
        return "compania, cliente, idpagos";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND idpagos = "+idpagos;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND idpagos > "+idpagos;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND idpagos < "+idpagos;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, cliente, idpagos";
    }

    @Override
    public String getOrderLast() {
        return "compania, cliente, idpagos DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        cliente = values[1];
        idpagos = Numero.getIntFromString(values[2]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        cliente = values[1];
        idpagos = Numero.getIntFromString(values[2]);
    }

    @Override
    public String toString() {
        return compania+";"+cliente+";"+idpagos;
    }

    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.cliente = (String)json.get("cliente");
        this.formapago = (String)json.get("formapago");
        String sfepago = (String)json.get("fepago");
        this.pago = Numero.getDoubleFromString((String)json.get("pago"));
        this.numoperacion = (String)json.get("numoperacion");
        this.rfcemisor = (String)json.get("rfcemisor");
        this.nombanco = (String)json.get("nombanco");
        this.ctaordenante = (String)json.get("ctaordenante");
        String spagod = (String)json.get("pagod");
        this.usuario = (String)json.get("usuario");

        CuentaPorCobrarBussines cuentaPorCobrarBussines = new CuentaPorCobrarBussines();
        CuentaPorCobrarPagosDAO cuentaPorCobrarPagosDAO = cuentaPorCobrarBussines.guardaPagos(ds, this.compania, this.cliente, this.formapago,
                sfepago, this.pago, this.numoperacion, this.rfcemisor, this.nombanco, this.ctaordenante, spagod, 
                this.usuario);

        Reflector.copyAllFields(cuentaPorCobrarPagosDAO, this);
    }
}
