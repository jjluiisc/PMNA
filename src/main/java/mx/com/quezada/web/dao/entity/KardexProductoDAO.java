package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import java.util.Date;

public class KardexProductoDAO implements DatabaseRecord {
    public String compania = "";
    public String codigo = "";
    public long id = 0;
    public String tipomovimiento = "";
    public Date femovimiento = new Date(0);
    public double existencia = 0.0;
    public double cantidad = 0.0;
    public double existenciafinal = 0.0;
    public String referencia = "";
    public String usuario = "";

    public KardexProductoDAO() {
    }

    public KardexProductoDAO(String clcompania, String codigo, int clid) {
        this.compania = clcompania;
        this.codigo = codigo;
        this.id = clid;
    }

    @Override
    public String getTable() {
        return "KardexProducto";
    }

    @Override
    public String getOrder() {
        return "compania, codigo, id";
    }

    @Override
    public String getWhere() {
        return "clcompania = "+compania+" AND codigo = '"+codigo+"' AND id = "+id;
    }

    @Override
    public String toString() {
        return compania+";"+codigo+";"+id;
    }
}
