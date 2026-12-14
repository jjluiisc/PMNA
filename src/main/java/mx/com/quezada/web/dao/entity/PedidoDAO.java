package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.util.ServletUtilities;
import com.atcloud.web.WebException;
import java.util.Date;
import mx.com.quezada.web.bussines.PedidoBussines;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class PedidoDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int flpedido = 0;
    public Integer flsubepedido = 0;
    public String vendedor = "";
    public String cliente = "";
    public String nombrecliente = "";
    public String clavepais = "";
    public Date fecreacion = null;
    public String status = "";
    public Date femodificacion = null;
    public String usuario = "";
    public String referencia = "";
    public String validacion = "";
    public String documento = "";
    public Integer observaciones = 0;
    public Integer observacionesprecios = 0;
    public Integer observacionescredito = 0;
    public double prcomision = 0.0;
    public String direccion = "";
    public String enlazado = "";
    public int flbackorder = 0;
    public String almacen = "";
    public String surtidor = "";
    public String serie = "";

    public PedidoDAO() {
    }

    public PedidoDAO(String compania, int flpedido) {
        this.compania = compania;
        this.flpedido = flpedido;
    }

    @Override
    public String getTable() {
        return "Pedido";
    }

    @Override
    public String getOrder() {
        return "compania, flpedido";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flpedido = "+flpedido;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND flpedido > "+flpedido;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND flpedido < "+flpedido;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, flpedido";
    }

    @Override
    public String getOrderLast() {
        return "compania, flpedido DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        flpedido = Numero.getIntFromString(values[1]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        flpedido = Numero.getIntFromString(values[1]);
    }

    @Override
    public String toString() {
        return compania+";"+flpedido;
    }

    public void agrega(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.cliente = (String)json.get("cliente");
        this.vendedor = (String)json.get("vendedor");
        this.compania = (String)json.get("compania");
        this.usuario = (String)json.get("usuario");
        this.prcomision = 0.0d;

        PedidoBussines pedidoBussines = new PedidoBussines();
        PedidoDAO pedidoDAO = pedidoBussines.agregaPedido(ds, compania, vendedor, cliente, usuario, prcomision);

        Reflector.copyAllFields(pedidoDAO, this);
    }

    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flpedido = Numero.getIntFromString((String)json.get("flpedido"));
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (this.prcomision >= 1.0)
            this.prcomision = Numero.redondea2(this.prcomision / 100.0);

        PedidoBussines pedidoBussines = new PedidoBussines();
        PedidoDAO pedidoDAO = pedidoBussines.guardaPedido(ds, this);

        Reflector.copyAllFields(pedidoDAO, this);
    }

    public void borra(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flpedido = Integer.parseInt(json.get("flpedido").toString());
        String usuario = (String)json.get("usuario");
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Pedido ["+this+"] no existe.");

        this.usuario = (String)json.get("usuario");

        PedidoBussines pedidoBussines = new PedidoBussines();
        pedidoBussines.borraPedido(ds, this, usuario);
    }

    public void finaliza(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flpedido = Integer.parseInt(json.get("flpedido").toString());
        String usuario = (String)json.get("usuario");
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Pedido ["+this+"] no existe.");
        
        if (this.direccion.isEmpty())
            throw new WebException("Favor de seleccionar una direccion");    

        this.usuario = (String)json.get("usuario");

        PedidoBussines pedidoBussines = new PedidoBussines();
        pedidoBussines.reservaExistencias(ds, this, 1.0);
        pedidoBussines.finalizaPedido(ds, this, usuario);
    }
}
