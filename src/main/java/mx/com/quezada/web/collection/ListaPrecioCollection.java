package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author joelbecerram
 */
public class ListaPrecioCollection implements CollectionRecord {
    public String compania = "";
    public String codigo = "";
    public int listaprecio = 0;
    public double precio = 0.0d;
    public Date modificacion = null;

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        return "SELECT l.compania, l.codigo, l.listaprecio, l.precio, l.modificacion "
            +"FROM ListaPrecio l "
            +"WHERE "+where;
    }

    @Override
    public String getWhere() {
        return "l.compania = '"+compania+"' AND l.codigo = '"+codigo+"' AND l.listaprecio = "+listaprecio;
    }
}
