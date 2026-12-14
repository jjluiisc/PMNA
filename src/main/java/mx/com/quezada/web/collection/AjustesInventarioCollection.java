
package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author Usuario
 */
public class AjustesInventarioCollection implements CollectionRecord {
    public String compania = "";
    public String usuario = "";
    public String motivoajuste = "";
    public Date fechaajuste = new Date(0);
    public String codigo = "";
    public Integer almacen = 0;
    public Double cantidad = 0.0;
    public Double existenciainicialalmacen = 0.0;
    public Double existenciafinalalmacen = 0.0;
    public Double existenciatotalinicial = 0.0;
    public Double existenciatotalfinal = 0.0;

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ai.compania, ai.usuario, aid.motivoajuste, ai.fechaajuste, aid.codigo, aid.almacen, aid.cantidad, ")
            .append("aid.existenciainicialalmacen, aid.existenciafinalalmacen, aid.existenciatotalinicial, aid.existenciatotalfinal ")
            .append("FROM ajusteinventario ai ")
            .append("LEFT OUTER JOIN ajusteinventariodetalle aid ON ai.compania = aid.compania AND ai.idajuste = aid.idajuste ")
            .append("WHERE ").append(where).append(" ");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "ai.compania = '"+compania+"' ";
    }
}
