package mx.com.quezada.web.collection.surtido;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author joelbecerram
 */
public class OrdenesSurtidoDetalleCollection implements CollectionRecord {
    public String compania = "";
    public int flsurtido = 0;
    public int flpedido = 0;
    public int florden = 0;
    public String referencia = "";
    public String status = "";
    public Date fechastatus = new Date(0);
    public String usuario = "";
    public Date fecha = new Date(0);
    public long tiempo = 0l;
    public String equipo = "";
    public String surtidor = "";
    public Date fechainicio = null;
    public Date fechatermino = null;
    public String documento = "";
    public String cliente = "";
    public String nombrecliente = "";
    public Date fecreacion = null;
    public Date femodificacion = null;    
    public int fldsurtido = 0;
    public String codigo = "";
    public String descripcion = "";
    public String ubicacion = "";
    public double piezas = 0.0;
    public double precio = 0.0;
    public double total = 0.0;
    public double surtidas = 0.0;
    
    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT os.compania, os.flsurtido, os.flpedido, os.florden, os.referencia, os.status, os.fechastatus, os.usuario, ")
            .append("os.fecha, os.tiempo, os.equipo, os.surtidor, os.fechainicio, os.fechatermino, ")
            .append("os.documento, p.cliente, p.nombrecliente, p.fecreacion, p.femodificacion, ")
            .append("osd.fldsurtido, osd.codigo, osd.descripcion, osd.ubicacion, osd.piezas, osd.precio, osd.total, osd.surtidas ")
            .append("FROM OrdenSurtido os INNER JOIN Pedido p ")
            .append("ON os.compania = p.compania AND os.flpedido = p.flpedido ")
            .append("LEFT JOIN OrdenSurtidoDetalle osd ")
            .append("ON os.compania = osd.compania AND os.flsurtido = osd.flsurtido ")
            .append("WHERE ").append(where).append(" ")
            .append("ORDER BY osd.flsurtido, osd.fldsurtido");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "os.compania = '"+compania+"' AND os.flsurtido = "+flsurtido;
    }
}
