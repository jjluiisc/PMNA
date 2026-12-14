package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class ClaveProductoServicioDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String claveproductoservicio = "";
    public String nombre = "";

    public ClaveProductoServicioDAO() {
    }

    public ClaveProductoServicioDAO(String claveproductoservicio) {
        this.claveproductoservicio = claveproductoservicio;
    }

    @Override
    public String getTable() {
        return "ClaveProductoServicio";
    }

    @Override
    public String getOrder() {
        return "claveproductoservicio";
    }

    @Override
    public String getWhere() {
        return "claveproductoservicio = '"+claveproductoservicio+"'";
    }

    @Override
    public String getWhereFirst() {
        return "1 = 1";
    }

    @Override
    public String getWhereNext() {
        return "claveproductoservicio > '"+claveproductoservicio+"'";
    }

    @Override
    public String getWherePrev() {
        return "claveproductoservicio < '"+claveproductoservicio+"'";
    }

    @Override
    public String getWhereLast() {
        return "1 = 1";
    }

    @Override
    public String getOrderFirst() {
        return "claveproductoservicio";
    }

    @Override
    public String getOrderLast() {
        return "claveproductoservicio DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        claveproductoservicio = values[0];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        claveproductoservicio = values[0];
    }

    @Override
    public String toString() {
        return claveproductoservicio+";"+nombre;
    }


    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.claveproductoservicio = (String)json.get("claveproductoservicio");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.update(this);
        } else {
            ds.insert(this);
        }
    }

    public void delete(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.claveproductoservicio = (String)json.get("claveproductoservicio");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
}
