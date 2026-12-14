
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author Usuario
 */
public class CuentaPorCobrarDetalleDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String documento = "";
    public String clave = "";
    public String descripcion = "";
    public String unidadmedida = "";
    public String claveproductoservicio = "";
    public Double cantidad = 0.0;
    public Double precio = 0.0;
    public Double prIesps = 0.0;
    public Double totIesps = 0.0;
    public Double importe = 0.0;
    public Double prDescuento = 0.0;
    public Double descuento = 0.0;
    public Double prIva = 0.0;
    public Double totIva = 0.0;

    public CuentaPorCobrarDetalleDAO() {
    }

    public CuentaPorCobrarDetalleDAO(String compania, String documento) {
        this.compania = compania;
        this.documento = documento;
    }

    @Override
    public String getTable() {
        return "CuentaPorCobrarDetalle";
    }

    @Override
    public String getOrder() {
        return "compania, documento";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND documento = '"+documento+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND documento > '"+documento+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND documento < '"+documento+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, documento";
    }

    @Override
    public String getOrderLast() {
        return "compania, documento DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        documento = values[1];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        documento = values[1];
    }

    @Override
    public String toString() {
        return compania+";"+documento;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.documento = (String)json.get("documento");
        
        ServletUtilities.fromJSON(this, json);
        
        CuentaPorCobrarDetalleDAO cuentaPorCobrarDetalleDAO = new CuentaPorCobrarDetalleDAO(this.compania, this.documento);
        boolean existe = ds.exists(cuentaPorCobrarDetalleDAO);
        
        if (existe) {
            ds.update(this);
        } else {
            ds.insert(this); 
        }
    }  
}