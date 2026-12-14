
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.ServletUtilities;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author lenovo
 */
public class MultialmacenDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public String codigo = "";    
    public int almacen = 0;
    public String descripcion = "";
    public String status = "";
    public String ubicacion = "";
    public Double existencia = 0.0;
    
    public MultialmacenDAO(){}
    
    public MultialmacenDAO(String compania, String codigo, int almacen) {
        this.compania = compania;
        this.codigo = codigo;
        this.almacen = almacen;
    }

    @Override
    public String getTable() {
        return "Multialmacen";
    }

    @Override
    public String getOrder() {
        return "compania, codigo, almacen";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND codigo = '"+codigo+"'"+" AND almacen = "+almacen+"";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND codigo > '"+codigo+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND codigo < '"+codigo+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, codigo";
    }

    @Override
    public String getOrderLast() {
        return "compania, codigo DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        codigo = values[1];
        almacen = Numero.getIntFromString(values[2]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        codigo = values[1];
        almacen = Numero.getIntFromString(values[2]);
    }

    @Override
    public String toString() {
        return compania+";"+codigo+";"+almacen;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.codigo = (String)json.get("codigo");
        this.almacen = Numero.getIntFromString(json.get("almacen").toString());
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.update(this);
        } else {
            ds.insert(this);
        }
        
        /*ProductoDAO productoDAO = new ProductoDAO();
        productoDAO.compania = this.compania;
        productoDAO.codigo = this.codigo;
        if(ds.exists(productoDAO)){
            String sql = "UPDATE Producto SET existencia = " +
                         "(SELECT SUM(existencia) FROM Multialmacen WHERE codigo = '"+this.codigo+"' AND compania = '"+this.compania+"')" +
                         "WHERE codigo = '"+this.codigo+"' AND compania = '"+this.compania+"'";
            ds.update(sql);
        }*/
    }

    public void delete(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.codigo = (String)json.get("codigo");
        this.almacen = Numero.getIntFromString(json.get("almacen").toString());
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
        
        /*ProductoDAO productoDAO = new ProductoDAO();
        productoDAO.compania = this.compania;
        productoDAO.codigo = this.codigo;
        if(ds.exists(productoDAO)){
            String sql = "UPDATE Producto SET existencia = " +
                         "(SELECT SUM(existencia) FROM Multialmacen WHERE codigo = '"+this.codigo+"' AND compania = '"+this.compania+"')" +
                         "WHERE codigo = '"+this.codigo+"' AND compania = '"+this.compania+"'";
            ds.update(sql);
        }*/
    }
}
