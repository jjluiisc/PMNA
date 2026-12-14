
package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author Usuario
 */
public class CuentasPorCobrarPagosCollection implements CollectionRecord {
    public String compania = "";
    public String cliente = "";
    public String nombre = "";
    public String documento = "";
    public Date fecreacion = new Date(0);
    public Integer numpago = 0;
    public Double pago = 0.0;
    public Double saldoinicial = 0.0;
    public Double saldo = 0.0;
    public String uuid = "";

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT cps.compania, cps.cliente, cl.nombre, cp.documento, cps.fecreacion, cp.idpago AS numpago, cp.pago, cp.saldoinicial, cp.saldo, cps.uuid ")
            .append("FROM cuentaporcobrarpagos cps ")
            .append("LEFT OUTER JOIN cuentaporcobrarpago cp ON cps.compania = cp.compania AND cps.cliente = cp.cliente AND cps.idpagos = cp.idpagos ")
            .append("LEFT OUTER JOIN cliente cl ON cps.compania = cl.compania AND cps.cliente = cl.cliente ")
            .append("WHERE ").append(where).append(" ")
            .append("ORDER BY documento, cp.idpago ASC");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "cps.compania = '"+compania+"' cps.uuid IS NOT NULL ";
    }
}
