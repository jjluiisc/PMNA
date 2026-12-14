package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author joelbecerram
 */
public class FacturasCollection implements CollectionRecord {
    public String compania = "";
    public int flcontenedor = 0;
    public int flpedido = 0;
    public int florden = 0;
    public String referencia = "";
    public String status = "";
    public Date fechastatus = new Date(0);
    public String usuario = "";
    public Date fecha = new Date(0);
    public long tiempo = 0l;
    public String equipo = "";
    public String verificador = "";
    public Date fechainicio = null;
    public Date fechatermino = null;
    public String documento = "";
    public Integer observaciones = 0;
    public String cliente = "";
    public String nombrecliente = "";
    public String vendedor = "";
    public Date fecreacion = null;
    public Date femodificacion = null;
    public String validacion = "";
    public Integer observacionespedido = 0;
    public Integer observacionesprecios = 0;
    public Integer observacionescredito = 0;
    public Double prcomision = 0.0;
    public String direccion = "";
    public String enlazado = "";
    public Double piezas = 0.0;
    public Double surtidas = 0.0;
    public Double total = 0.0;
    public Double verificadas = 0.0;
    public int flfactura = 0;

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT cs.compania, cs.flcontenedor, cs.flpedido, cs.florden, cs.referencia, cs.status, cs.fechastatus, cs.usuario, ")
            .append("cs.fecha, cs.tiempo, cs.equipo, cs.verificador, cs.fechainicio, cs.fechatermino, ")
            .append("f.CVE_DOC AS documento, cs.observaciones, p.cliente, p.nombrecliente, p.vendedor, p.fecreacion, p.femodificacion, p.validacion, ")
            .append("p.observaciones AS observacionespedido, p.observacionesprecios, p.observacionescredito, p.prcomision, p.direccion, p.enlazado, ")
            .append("SUM(csd.piezas) AS piezas, SUM(csd.surtidas) AS surtidas, SUM(csd.total) AS total, SUM(csd.verificadas) AS verificadas, ")
            .append("f.flfactura ")
            .append("FROM factf f ")
            .append("INNER JOIN Pedido p ON f.CVE_PEDI = p.flpedido AND f.compania = p.compania ")
	    .append("INNER JOIN  ContenedorSurtido cs  ON p.flpedido = cs.flpedido AND p.compania = cs.compania ")
            .append("LEFT JOIN ContenedorSurtidoDetalle csd ON cs.compania = csd.compania AND cs.flcontenedor = csd.flcontenedor ")
            .append("WHERE ").append(where).append(" ")
            .append("GROUP BY cs.compania, f.flfactura, cs.flcontenedor ")
            .append("ORDER BY cs.florden");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "cs.compania = '"+compania+"' AND cs.flcontenedor = "+flcontenedor;
    }
}