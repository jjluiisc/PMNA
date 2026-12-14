
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.web.WebException;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author lenovo
 */
public class TraspasoDetalleDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int fltraspaso = 0;
    public String codigo = "";
    public String clave = "";
    public String descripcion = "";
    public double cantidad = 0.0d;
    public double surtido = 0.0d;
    public double recibido = 0.0d;
    public Date femodificacion = null;
    
    public TraspasoDetalleDAO(){}
    
    public TraspasoDetalleDAO(String compania, int fltraspaso, String codigo) {
        this.compania = compania;
        this.fltraspaso = fltraspaso;
        this.codigo = codigo;
    }

    @Override
    public String getTable() {
        return "TraspasoDetalle";
    }

    @Override
    public String getOrder() {
        return "compania, fltraspaso, codigo";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND fltraspaso = "+fltraspaso+" AND codigo = '"+codigo+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND fltraspaso = "+fltraspaso;
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND fltraspaso = "+fltraspaso+" AND codigo > '"+codigo+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND fltraspaso = "+fltraspaso+" AND codigo < '"+codigo+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND fltraspaso = "+fltraspaso;
    }

    @Override
    public String getOrderFirst() {
        return "compania, fltraspaso, codigo";
    }

    @Override
    public String getOrderLast() {
        return "compania, fltraspaso, codigo DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        fltraspaso = Integer.parseInt(values[1]);
        codigo = values[2];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        fltraspaso = Integer.parseInt(values[1]);
        codigo = values[2];
    }

    @Override
    public String toString() {
        return compania+";"+fltraspaso+";"+codigo;
    }

    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.fltraspaso = Integer.parseInt(json.get("fltraspaso").toString());
        this.codigo = (String)json.get("codigo");

        boolean existe = ds.exists(this);

        ProductoDAO productoDAO = new ProductoDAO();
        productoDAO.compania = this.compania;
        productoDAO.codigo = this.codigo;

        if (!ds.exists(productoDAO))
            throw new WebException("No existe este Producto ["+productoDAO+"].");

        this.clave = (String)json.get("clave");
        if (clave==null||clave.isEmpty()) {
            ClaveAlternaDAO claveAlternaDAO = (ClaveAlternaDAO)ds.first(new ClaveAlternaDAO(), productoDAO.getWhere());
            this.clave = claveAlternaDAO==null ? "" : claveAlternaDAO.clave;
        }

        this.descripcion = productoDAO.descripcion;
        this.cantidad = Double.parseDouble(json.get("cantidad").toString());
        this.femodificacion = new Date();

        if (existe) {
            ds.update(this);
        } else {
            ds.insert(this);
        }
    }

    public void borra(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.fltraspaso = Integer.parseInt(json.get("fltraspaso").toString());
        this.codigo = (String)json.get("codigo");
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Este Detalle de Traspaso ["+this+"] no existe.");

        ds.delete(this);
    }
}
