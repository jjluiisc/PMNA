
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.web.WebException;
import java.util.Date;
import mx.com.quezada.web.bussines.GeneraCFDI;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author BURGU
 */
public class CfdiDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String uuid = "";
    public String status = "";
    public String rfc = "";
    public byte[] xml = null;
    public Date fecertificacion = new Date(0);
    public String qr = "";
    public String cadenaoriginal = "";

    public CfdiDAO() {
    }

    public CfdiDAO(String compania, String uuid) {
        this.compania = compania;
        this.uuid = uuid;
    }

    @Override
    public String getTable() {
        return "CfdiPagos";
    }

    @Override
    public String getOrder() {
        return "compania, uuid";
    }

    @Override
    public String getOrderFirst() {
        return "compania, uuid";
    }

    @Override
    public String getOrderLast() {
        return "compania, uuid DESC";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND uuid > '"+uuid+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND uuid < '"+uuid+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public void setKey(String[] values) {
        compania = values[0];
        uuid = values[1];
    }

    @Override
    public void setValues(String[] values) {
        compania = values[0];
        uuid = values[1];
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND uuid = '"+uuid+"'";
    }

    @Override
    public String toString() {
        return compania+";"+uuid;
    }

    public void generaPagosCFDI(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        String cliente = (String)json.get("cliente");
        int idpagos = Numero.getIntFromString(json.get("idpagos").toString());
        String usuario = (String)json.get("usuario");

        GeneraCFDI generaCFDI = new GeneraCFDI();
        generaCFDI.generaPagosCFDI(ds, compania, cliente, idpagos, usuario, this);
    }

    public void generaDevolucionesCFDI(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        String cliente = (String)json.get("cliente");
        String devoluciones = (String)json.get("devoluciones");

        GeneraCFDI generaCFDI = new GeneraCFDI();
        generaCFDI.generaDevolucionCFDI(ds, compania, cliente, devoluciones, this);
    }

    public void generaVentasCFDI(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        String usuario = (String)json.get("usuario");
        String cliente = (String)json.get("cliente");
        String ventas = (String)json.get("ventas");
        String metodo = (String)json.get("metodo");
        String forma = (String)json.get("forma");
        String uso = (String)json.get("uso");

        GeneraCFDI generaCFDI = new GeneraCFDI();
        generaCFDI.generaCFDI(ds, compania, usuario, cliente, ventas, metodo, forma, uso, this);
    }
    
    public void generaNotaVenta(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        String usuario = (String)json.get("usuario");
        String cliente = (String)json.get("cliente");
        String ventas = (String)json.get("ventas");
        String metodo = (String)json.get("metodo");
        String forma = (String)json.get("forma");
        String uso = (String)json.get("uso");

        GeneraCFDI generaCFDI = new GeneraCFDI();
        generaCFDI.generaNotaVenta(ds, compania, usuario, cliente, ventas, metodo, forma, uso, this);
    }

    public void cancelaCFDI(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.uuid = (String)json.get("uuid");
        if (!ds.exists(this))
            throw new WebException("No existe este CFDI ["+this+"].");

        if (this.status.compareTo("C")==0)
            throw new WebException("Este CFDI ya esta Cancelado.");

        GeneraCFDI generaCFDI = new GeneraCFDI();
        generaCFDI.cancelaCFDI(ds, this);
    }
}
