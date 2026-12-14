package mx.com.quezada.web.collection.surtido;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author joelbecerram
 */
public class OrdenesSurtidoCollection implements CollectionRecord {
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
    public String validacion = "";
    public Integer observaciones = 0;
    public Integer observacionesprecios = 0;
    public Integer observacionescredito = 0;
    public Double prcomision = 0.0;
    public String direccion = "";
    public String enlazado = "";
    public Double piezas = 0.0;
    public Double total = 0.0;
    public Double surtidas = 0.0;

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT os.compania, os.flsurtido, os.flpedido, os.florden, os.referencia, os.status, os.fechastatus, os.usuario, ")
            .append("os.fecha, os.tiempo, os.equipo, os.surtidor, os.fechainicio, os.fechatermino, ")
            .append("os.documento, p.cliente, p.nombrecliente, p.fecreacion, p.femodificacion, p.validacion, ")
            .append("p.observaciones, p.observacionesprecios, p.observacionescredito, p.prcomision,")
            .append("MAX(CONCAT(d.calle,' No. Ext. ', d.noexterior, ' No. Int. ', d.nointerior, ' ',c.nombre, ', ', po.nombre, ', ', e.nombre, ', ' ,ps.nombre )) AS direccion, ")                
            .append("p.enlazado, ")                
            .append("SUM(osd.piezas) AS piezas, SUM(osd.total) AS total, SUM(osd.surtidas) AS surtidas ")
            .append("FROM OrdenSurtido os INNER JOIN Pedido p ")
            .append("ON os.compania = p.compania AND os.flpedido = p.flpedido ")
            .append("LEFT JOIN OrdenSurtidoDetalle osd ")
            .append("ON os.compania = osd.compania AND os.flsurtido = osd.flsurtido ")                
            .append("LEFT OUTER JOIN direccion d ON p.direccion = d.direccion ")
            .append("LEFT OUTER JOIN colonia c ON d.colonia = c.colonia ")
            .append("LEFT OUTER JOIN poblacion po ON d.poblacion = po.poblacion ")
            .append("LEFT OUTER JOIN entidadfederativa e ON d.entidadfederativa = e.entidadfederativa ")
            .append("LEFT OUTER JOIN pais ps ON d.pais = ps.pais ")
            .append("WHERE ").append(where).append(" ")
            .append("GROUP BY os.compania, os.flsurtido ")
            .append("ORDER BY os.florden");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "os.compania = '"+compania+"' AND os.flsurtido = "+flsurtido;
    }
}
