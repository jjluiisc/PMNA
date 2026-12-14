package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.F;
import com.atcloud.util.Reflector;
import com.atcloud.util.ServletUtilities;
import com.atcloud.web.WebException;
import java.util.Date;
import mx.com.quezada.web.bussines.ValidarDatosBussines;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class ClienteDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public String cliente = "";
    public String status = "";
    public String nombre = "";
    public String rfc = "";
    public String direccion = "";
    public String telefono = "";
    public String email = "";
    public String credito = "";
    public Integer plazo = 0;
    public String regimenfiscal = "";
    public Double limitecredito = 0.0;
    public Double saldo = 0.0;
    public Double prdescuento = 0.0;
    public String vendedor = "";
    public Integer listaprecio = 0;
    public String clavepais = "";
    public String metododepago = "";
    public String formadepago = "";
    public String usocfdi = "";
    public Double ventasacumuladas = 0.0;
    public Date modificacion = new Date(0);
    public Integer idcliente = 0;

    public ClienteDAO() {
    }

    public ClienteDAO(String compania, String cliente) {
        this.compania = compania;
        this.cliente = cliente;
    }

    @Override
    public String getTable() {
        return "Cliente";
    }

    @Override
    public String getOrder() {
        return "compania, cliente";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND cliente > '"+cliente+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND cliente < '"+cliente+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, cliente";
    }

    @Override
    public String getOrderLast() {
        return "compania, cliente DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        cliente = values[1];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        cliente = values[1];
    }

    @Override
    public String toString() {
        return compania+";"+cliente+";"+nombre;
    }
    
    public void add(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.cliente = (String)json.get("cliente");
        
        Integer max = (Integer)ds.aggregate(this, "MAX", "idcliente", "1 = 1");
        if (max==null)
            max = 0;
        
        int nuevo = max + 1;
        
        String idnuevo = String.format("%05d", nuevo);

        this.idcliente = nuevo;

        this.cliente = "CL" + idnuevo;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.cliente = (String)json.get("cliente");
        this.status = (String)json.get("status");
        this.nombre = (String)json.get("nombre");
        this.rfc = (String)json.get("rfc");
        this.direccion = (String)json.get("direccion");
        this.telefono = (String)json.get("telefono");
        this.email = (String)json.get("email");
        this.credito = (String)json.get("credito");
        this.plazo = Integer.parseInt(json.get("plazo").toString());
        this.regimenfiscal = (String)json.get("regimenfiscal");
        this.limitecredito = Double.parseDouble(json.get("limitecredito").toString());
        this.saldo = Double.parseDouble(json.get("saldo").toString());
        this.prdescuento = Double.parseDouble(json.get("prdescuento").toString());
        this.vendedor = (String)json.get("vendedor");
        this.listaprecio = Integer.parseInt(json.get("listaprecio").toString());
        this.clavepais = (String)json.get("clavepais");
        this.metododepago = (String)json.get("metododepago");
        this.formadepago = (String)json.get("formadepago");
        this.usocfdi = (String)json.get("usocfdi");
        this.ventasacumuladas = Double.parseDouble(json.get("ventasacumuladas").toString());
        this.modificacion = (Date)json.get("modificacion");
        this.idcliente = Integer.parseInt(json.get("idcliente").toString());
        
        ValidarDatosBussines validarDatosBussines = new ValidarDatosBussines();
        ClienteDAO clienteDAO = validarDatosBussines.guardacliente(ds, this.compania, this.cliente, this.status, this.nombre, this.rfc, this.direccion, this.telefono, this.email, this.credito, 
                this.plazo, this.regimenfiscal, this.limitecredito, this.saldo, this.prdescuento, this.vendedor, this.listaprecio, this.clavepais, this.metododepago,
                this.formadepago, this.usocfdi, this.ventasacumuladas, this.modificacion, this.idcliente);
        
        Reflector.copyAllFields(clienteDAO, this);

        //ClienteDAO clienteDAO = new ClienteDAO(this.compania, this.cliente);
        //boolean existe = ds.exists(clienteDAO);

        //ServletUtilities.fromJSON(this, json);

        //if (existe) {
        //    ds.update(this);
        //} else {
        //    long count = (Long)ds.aggregate(new DireccionFiscalDAO(), "COUNT", "direccion") + 1;
        //    this.direccion = F.f(count, 10, F.ZF);
        //    ds.insert(this);
        //}
    }

    public void delete(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = ((String)json.get("compania"));
        this.cliente = ((String)json.get("cliente"));
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
