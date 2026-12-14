package mx.com.quezada.web.collection.surtido;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author joelbecerram
 */
public class ContenedorSurtidoDetalleCollection implements CollectionRecord {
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
    public String cliente = "";
    public String nombrecliente = "";
    public Date fecreacion = null;
    public Date femodificacion = null;
    public Integer observaciones = 0;

    public int fldcontenedor = 0;
    public String codigo = "";
    public String descripcion = "";
    public String ubicacion = "";
    public String contenedor = "";
    public double piezas = 0.0;
    public double surtidas = 0.0;
    public double precio = 0.0;
    public double total = 0.0;
    public double verificadas = 0.0;

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT cs.compania, cs.flcontenedor, cs.flpedido, cs.florden, cs.referencia, cs.status, cs.fechastatus, cs.usuario, ")
            .append("cs.fecha, cs.tiempo, cs.equipo, cs.verificador, cs.fechainicio, cs.fechatermino, ")
            .append("cs.documento, cs.observaciones, p.cliente, p.nombrecliente, p.fecreacion, p.femodificacion, ")
            .append("csd.fldcontenedor, csd.codigo, csd.descripcion, csd.ubicacion, csd.contenedor, ")
            .append("csd.piezas, csd.surtidas, csd.precio, csd.total, csd.verificadas ")
            .append("FROM ContenedorSurtido cs INNER JOIN Pedido p ")
            .append("ON cs.compania = p.compania AND cs.flpedido = p.flpedido ")
            .append("LEFT JOIN ContenedorSurtidoDetalle csd ")
            .append("ON cs.compania = csd.compania AND cs.flcontenedor = csd.flcontenedor ")
            .append("WHERE ").append(where).append(" ")
            .append("ORDER BY csd.flcontenedor, csd.contenedor, csd.fldcontenedor");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "cs.compania = '"+compania+"' AND cs.flcontenedor = "+flcontenedor;
    }
}
