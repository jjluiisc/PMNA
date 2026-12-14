package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author joelbecerram
 */
public class ListaPreciosDetalleCollection implements CollectionRecord {
    public String compania = "";
    public String codigo = "";
    public String descripcion = "";
    public int listaprecio = 0;
    public double precio = 0.0d;
    public Date modificacion = null;

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        return "SELECT l.compania, l.codigo, p.descripcion, l.listaprecio, l.precio, l.modificacion "
            +"FROM ListaPrecio l LEFT JOIN Producto p USING (compania, codigo) "
            +"WHERE "+where;
    }

    @Override
    public String getWhere() {
        return "l.compania = '"+compania+"' AND l.codigo = '"+codigo+"'";
    }
}
