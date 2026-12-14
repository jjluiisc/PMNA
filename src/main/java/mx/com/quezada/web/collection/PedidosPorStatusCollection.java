package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author joelbecerram
 */
public class PedidosPorStatusCollection implements CollectionRecord {
    public Date fecha;
    public Long total;
    public Long cancelados;
    public Long porsurtir;
    public Long surtiendose;
    public Long porverificar;
    public Long verificados;
    public Long facturados;

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT now() AS fecha, ")
            .append("(SELECT COUNT(*) FROM Pedido p WHERE ").append(where).append(") AS total, ")
            .append("(SELECT COUNT(*) FROM Pedido p WHERE ").append(where).append(" AND p.status IN ('CA','BO')) AS cancelados, ")
            .append("(SELECT COUNT(*) FROM Pedido p WHERE ").append(where).append(" AND p.status IN ('PE','FI')) AS porsurtir, ")
            .append("(SELECT COUNT(*) FROM Pedido p WHERE ").append(where).append(" AND p.status IN ('PS','SU','TS')) AS surtiendose, ")
            .append("(SELECT COUNT(*) FROM Pedido p WHERE ").append(where).append(" AND p.status IN ('PV','VF')) AS porverificar, ")
            .append("(SELECT COUNT(*) FROM Pedido p WHERE ").append(where).append(" AND p.status IN ('TE')) AS verificados,")
            .append("(SELECT COUNT(*) FROM Pedido p WHERE ").append(where).append(" AND p.status IN ('FA')) AS facturados")
            ;
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "1 = 1";
    }
}
