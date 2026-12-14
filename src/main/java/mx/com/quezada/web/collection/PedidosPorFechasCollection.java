package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author joelbecerram
 */
public class PedidosPorFechasCollection implements CollectionRecord {
    public String compania = "";
    public int flpedido = 0;
    public String vendedor = "";
    public String nombrevendedor = "";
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
    public Date fechafinalizado = null;
    public Date fechavalidado = null;
    public Date fechaporsurtir = null;
    public Date fechasurtido = null;
    public Date fechaporverificar = null;
    public Date fechaverificado = null;
    public Date fechafacturado = null;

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
            .append("pbFI.fechabitacora AS fechafinalizado, pbVA.fechabitacora AS fechavalidado, ")
            .append("pbPS.fechabitacora AS fechaporsurtir, pbTS.fechabitacora AS fechasurtido, ")
            .append("pbPV.fechabitacora AS fechaporverificar, pbTE.fechabitacora AS fechaverificado, ")
            .append("pbFA.fechabitacora AS fechafacturado, v.nombre AS nombrevendedor ")
            .append("FROM Pedido p ")
            .append("LEFT JOIN PedidoBitacora pbFI ON p.compania = pbFI.compania AND p.flpedido = pbFI.flpedido AND pbFI.status = 'FI' ")
            .append("LEFT JOIN PedidoBitacora pbVA ON p.compania = pbVA.compania AND p.flpedido = pbVA.flpedido AND pbVA.status = 'VA' ")
            .append("LEFT JOIN PedidoBitacora pbPS ON p.compania = pbPS.compania AND p.flpedido = pbPS.flpedido AND pbPS.status = 'PS' ")
            .append("LEFT JOIN PedidoBitacora pbTS ON p.compania = pbTS.compania AND p.flpedido = pbTS.flpedido AND pbTS.status = 'TS' ")
            .append("LEFT JOIN PedidoBitacora pbPV ON p.compania = pbPV.compania AND p.flpedido = pbPV.flpedido AND pbPV.status = 'PV' ")
            .append("LEFT JOIN PedidoBitacora pbTE ON p.compania = pbTE.compania AND p.flpedido = pbTE.flpedido AND pbTE.status = 'TE' ")
            .append("LEFT JOIN PedidoBitacora pbFA ON p.compania = pbFA.compania AND p.flpedido = pbFA.flpedido AND pbFA.status = 'FA' ")
            .append("LEFT JOIN Vendedor v ON v.compania = p.compania AND v.vendedor = p.vendedor ")
            .append("WHERE ").append(where).append(" ")
            .append("ORDER BY p.compania, p.flpedido");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "p.compania = '"+compania+"' AND p.flpedido = "+flpedido;
    }
}
