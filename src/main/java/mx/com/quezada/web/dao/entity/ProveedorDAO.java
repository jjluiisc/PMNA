package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class ProveedorDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String proveedor = "";
    public String razonsocial = "";
    public String rfc = "";
    
    public String calle = "";
    public String interior = "";
    public String exterior = "";
    public String colonia = "";
    public String localidad = "";
    public String poblacion = "";
    public String entidadfederativa = "";
    public String pais = "";
    public String codigopostal = "";
    public String telefono = "";
    public String email = "";
    public String credito = "";
    public int diasplazo = 0;
    public double saldo = 0.0;
    public double limitecredito = 0.0;
    public int idproveedor = 0;

    public ProveedorDAO() {
    }

    public ProveedorDAO(String compania, String proveedor) {
        this.compania = compania;
        this.proveedor = proveedor;
    }

    @Override
    public String getTable() {
        return "Proveedor";
    }

    @Override
    public String getOrder() {
        return "compania, proveedor";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND proveedor = '"+proveedor+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND proveedor = '"+proveedor+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND proveedor > '"+proveedor+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND proveedor < '"+proveedor+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND proveedor = '"+proveedor+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, proveedor";
    }

    @Override
    public String getOrderLast() {
        return "compania, proveedor DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        proveedor = values[1];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        proveedor = values[1];
    }

    @Override
    public String toString() {
        return compania+";"+proveedor;
    }
    
    public void add(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.proveedor = (String)json.get("proveedor");
        
        Integer max = (Integer)ds.aggregate(this, "MAX", "idproveedor", "1 = 1");
        if (max==null)
            max = 0;
        
        int nuevo = max + 1;
        
        String idnuevo = String.format("%05d", nuevo);

        this.idproveedor = nuevo;

        this.proveedor = "PV" + idnuevo;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.proveedor = (String)json.get("proveedor");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.update(this);
        } else {
            //long count = (Long)ds.aggregate(new DireccionDAO(), "COUNT", "direccion", "compania = '"+this.compania+"'") + 1;
            //this.direccion = F.f(count, 10, F.ZF);

            ds.insert(this);
        }
    }
    
    public void delete(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.proveedor = (String)json.get("proveedor");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
