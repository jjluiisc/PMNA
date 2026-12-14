package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author joelbecerram
 */
public class PedidosCollection implements CollectionRecord {
    public String compania = "";
    public int flpedido = 0;
    public String vendedor = "";
    public String cliente = "";
    public String nombrecliente = "";
    public Date fecreacion = null;
    public String status = "";
    public Date femodificacion = null;
    public String usuario = "";
    public String referencia = "";
    public String validacion = "";
    public String documento = "";
    public Integer observaciones = 0;
    public Integer observacionesprecios = 0;
    public Integer observacionescredito = 0;
    public double prcomision = 0.0;
    public String direccion = "";
    public String enlazado = "";
    public String surtidor = "";
    public long detalles = 0;
    public double cantidad = 0.0;
    public double total = 0.0;
    public String nombrevendedor = "";
    public Date  fechavalidado = null;

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.compania, p.flpedido, p.vendedor, p.cliente, p.nombrecliente, p.fecreacion, p.status, ")
            .append("p.femodificacion, p.usuario, p.referencia, p.validacion, p.documento, p.observaciones, p.observacionesprecios, ")
            .append("p.observacionescredito, p.prcomision, p.direccion, p.enlazado, p.surtidor, ")
            .append("COALESCE(COUNT(pd.codigo),0) AS detalles, COALESCE(SUM(pd.cantidad),0) AS cantidad, COALESCE(SUM(pd.total),0) AS total, ")
            .append("v.nombre AS nombrevendedor, pb.fechabitacora AS fechavalidado ")
            .append("FROM Pedido p ")
            .append("LEFT JOIN PedidoDetalle pd ON pd.compania = p.compania AND pd.flpedido = p.flpedido ")
            .append("LEFT JOIN Vendedor v ON v.compania = p.compania AND v.vendedor = p.vendedor ")
            .append("LEFT OUTER JOIN PedidoBitacora pb ON p.compania = pb.compania AND p.flpedido = pb.flpedido AND pb.status = 'VA' ")
            .append("WHERE ").append(where).append(" ")
            .append("GROUP BY p.compania, p.flpedido, v.nombre ")
            .append("ORDER BY p.compania, p.flpedido");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "p.compania = '"+compania+"' AND p.flpedido = "+flpedido;
    }
}
