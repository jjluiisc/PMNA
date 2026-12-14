package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author joelbecerram
 */
public class PedidosDetalleCollection implements CollectionRecord {
    public String compania = "";
    public int flpedido = 0;
    public String vendedor = "";
    public String cliente = "";
    public String nombrecliente = "";
    public String clavepais = "";
    public String validarprecios = "";
    public String clasificacion = "";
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
    public Double prcomision = 0.0;
    public String direccion = "";
    public String enlazado = "";
    
    public String codigo = "";
    public String clave = "";
    public String descripcion = "";
    public Double costo = 0.0;
    public Double cantidad = 0.0;
    public Double precio = 0.0;
    public Double importe = 0.0;
    public Double prdescuento = 0.0;
    public Double descuento = 0.0;
    public Double prieps = 0.0;
    public Double ieps = 0.0;
    public Double priva = 0.0;
    public Double iva = 0.0;
    public Double total = 0.0;
    public Double surtidas = 0.0;

    public String nombrevendedor = "";
    
    public Double existencia = 0.0;
    public String documentoPedido = "";
    public String documentoFactura = "";

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.compania, p.flpedido, p.vendedor, p.cliente, p.nombrecliente, p.clavepais, p.validarprecios, p.clasificacion, p.fecreacion, p.status, ")
            .append("p.femodificacion, p.usuario, p.referencia, p.validacion, p.documento, p.observaciones, p.observacionesprecios, ")
            .append("p.observacionescredito, p.prcomision, p.direccion, p.enlazado, ")
            .append("pd.codigo, pd.clave, pd.descripcion, pd.costo, pd.cantidad, pd.precio, pd.importe, ")
            .append("pd.prdescuento, pd.descuento, pd.prieps, pd.ieps, pd.priva, pd.iva, pd.total, pd.surtidas, ")                
            .append("v.nombre AS nombrevendedor, pr.existencia, p.documento AS documentoPedido, '' AS documentoFactura  ")
            .append("FROM Pedido p ")
            .append("INNER JOIN PedidoDetalle pd ON pd.compania = p.compania AND pd.flpedido = p.flpedido ")
            .append("LEFT JOIN Vendedor v ON v.compania = p.compania AND v.vendedor = p.vendedor ")
            .append("LEFT JOIN Producto pr ON pd.compania = pr.compania AND pd.codigo = pr.codigo ")
            .append("WHERE ").append(where).append(" ")
            .append("ORDER BY p.compania, p.flpedido");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "p.compania = '"+compania+"' AND p.flpedido = "+flpedido;
    }
}
