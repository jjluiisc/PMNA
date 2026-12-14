
package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;

/**
 *
 * @author Usuario
 */
public class CxcCollection implements CollectionRecord {
    public String compania = "";
    public String cliente = "";
    public String nombre = "";
    public String status = "";
    public int plazo = 0;
    public double vence15dias = 0.0d;
    public double vence30dias = 0.0d;
    public double vence45dias = 0.0d;
    public double vence60dias = 0.0d;
    public double vence90dias = 0.0d;
    public double vencidas = 0.0d;
    public double saldo = 0.0d;
    
    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT cl.compania, cl.cliente, cl.nombre, cl.status, cl.plazo, ") 
            .append("IF(ISNULL((SELECT SUM(cxc.saldo) FROM cuentaporcobrar cxc WHERE cxc.compania = cl.compania AND cxc.cliente = cl.cliente AND cxc.vencimiento BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL 15 DAY) GROUP BY cxc.cliente)),0,(SELECT SUM(cxc.saldo) FROM cuentaporcobrar cxc WHERE cxc.compania = cl.compania AND cxc.cliente = cl.cliente AND cxc.vencimiento BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL 15 DAY) GROUP BY cxc.cliente)) AS vence15dias, ") 
            .append("IF(ISNULL((SELECT SUM(cxc.saldo) FROM cuentaporcobrar cxc WHERE cxc.compania = cl.compania AND cxc.cliente = cl.cliente AND cxc.vencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 16 DAY) AND DATE_ADD(NOW(), INTERVAL 30 DAY) GROUP BY cxc.cliente)),0,(SELECT SUM(cxc.saldo) FROM cuentaporcobrar cxc WHERE cxc.compania = cl.compania AND cxc.cliente = cl.cliente AND cxc.vencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 16 DAY) AND DATE_ADD(NOW(), INTERVAL 30 DAY) GROUP BY cxc.cliente)) AS vence30dias, ")
            .append("IF(ISNULL((SELECT SUM(cxc.saldo) FROM cuentaporcobrar cxc WHERE cxc.compania = cl.compania AND cxc.cliente = cl.cliente AND cxc.vencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 31 DAY) AND DATE_ADD(NOW(), INTERVAL 45 DAY) GROUP BY cxc.cliente)),0,(SELECT SUM(cxc.saldo) FROM cuentaporcobrar cxc WHERE cxc.compania = cl.compania AND cxc.cliente = cl.cliente AND cxc.vencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 31 DAY) AND DATE_ADD(NOW(), INTERVAL 45 DAY) GROUP BY cxc.cliente)) AS vence45dias, ") 
            .append("IF(ISNULL((SELECT SUM(cxc.saldo) FROM cuentaporcobrar cxc WHERE cxc.compania = cl.compania AND cxc.cliente = cl.cliente AND cxc.vencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 46 DAY) AND DATE_ADD(NOW(), INTERVAL 60 DAY) GROUP BY cxc.cliente)),0,(SELECT SUM(cxc.saldo) FROM cuentaporcobrar cxc WHERE cxc.compania = cl.compania AND cxc.cliente = cl.cliente AND cxc.vencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 46 DAY) AND DATE_ADD(NOW(), INTERVAL 60 DAY) GROUP BY cxc.cliente)) AS vence60dias, ") 
            .append("IF(ISNULL((SELECT SUM(cxc.saldo) FROM cuentaporcobrar cxc WHERE cxc.compania = cl.compania AND cxc.cliente = cl.cliente AND cxc.vencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 66 DAY) AND DATE_ADD(NOW(), INTERVAL 90 DAY) GROUP BY cxc.cliente)),0,(SELECT SUM(cxc.saldo) FROM cuentaporcobrar cxc WHERE cxc.compania = cl.compania AND cxc.cliente = cl.cliente AND cxc.vencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 66 DAY) AND DATE_ADD(NOW(), INTERVAL 90 DAY) GROUP BY cxc.cliente)) AS vence90dias, ")
            .append("IF(ISNULL((SELECT SUM(cxc.saldo) FROM cuentaporcobrar cxc WHERE cxc.compania = cl.compania AND cxc.cliente = cl.cliente AND cxc.vencimiento < NOW() GROUP BY cxc.cliente)),0,(SELECT SUM(cxc.saldo) FROM cuentaporcobrar cxc WHERE cxc.compania = cl.compania AND cxc.cliente = cl.cliente AND cxc.vencimiento < NOW() GROUP BY cxc.cliente)) AS vencidas, ") 
            .append("cl.saldo ")
            .append("FROM cliente cl ")
            .append("WHERE ").append(where).append(" ")
            .append("ORDER BY cl.compania, cl.cliente ");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "cl.compania = '"+compania+"'";
    }
}
