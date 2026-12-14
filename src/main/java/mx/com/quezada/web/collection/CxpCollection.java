/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;

/**
 *
 * @author Usuario
 */
public class CxpCollection implements CollectionRecord {
    public String compania = "";
    public String proveedor = "";
    public String nombre = "";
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
        sql.append("SELECT pv.compania, pv.proveedor, pv.razonsocial AS nombre, pv.diasplazo AS plazo, ") 
            .append("IF(ISNULL((SELECT SUM(cxp.saldo) FROM cuentaporpagar cxp WHERE cxp.compania = pv.compania AND cxp.proveedor = pv.proveedor AND cxp.fevencimiento BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL 15 DAY) GROUP BY cxp.proveedor)),0,(SELECT SUM(cxp.saldo) FROM cuentaporpagar cxp WHERE cxp.compania = pv.compania AND cxp.proveedor = pv.proveedor AND cxp.fevencimiento BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL 15 DAY) GROUP BY cxp.proveedor)) AS vence15dias, ") 
            .append("IF(ISNULL((SELECT SUM(cxp.saldo) FROM cuentaporpagar cxp WHERE cxp.compania = pv.compania AND cxp.proveedor = pv.proveedor AND cxp.fevencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 16 DAY) AND DATE_ADD(NOW(), INTERVAL 30 DAY) GROUP BY cxp.proveedor)),0,(SELECT SUM(cxp.saldo) FROM cuentaporpagar cxp WHERE cxp.compania = pv.compania AND cxp.proveedor = pv.proveedor AND cxp.fevencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 16 DAY) AND DATE_ADD(NOW(), INTERVAL 30 DAY) GROUP BY cxp.proveedor)) AS vence30dias, ")
            .append("IF(ISNULL((SELECT SUM(cxp.saldo) FROM cuentaporpagar cxp WHERE cxp.compania = pv.compania AND cxp.proveedor = pv.proveedor AND cxp.fevencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 31 DAY) AND DATE_ADD(NOW(), INTERVAL 45 DAY) GROUP BY cxp.proveedor)),0,(SELECT SUM(cxp.saldo) FROM cuentaporpagar cxp WHERE cxp.compania = pv.compania AND cxp.proveedor = pv.proveedor AND cxp.fevencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 31 DAY) AND DATE_ADD(NOW(), INTERVAL 45 DAY) GROUP BY cxp.proveedor)) AS vence45dias, ") 
            .append("IF(ISNULL((SELECT SUM(cxp.saldo) FROM cuentaporpagar cxp WHERE cxp.compania = pv.compania AND cxp.proveedor = pv.proveedor AND cxp.fevencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 46 DAY) AND DATE_ADD(NOW(), INTERVAL 60 DAY) GROUP BY cxp.proveedor)),0,(SELECT SUM(cxp.saldo) FROM cuentaporpagar cxp WHERE cxp.compania = pv.compania AND cxp.proveedor = pv.proveedor AND cxp.fevencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 46 DAY) AND DATE_ADD(NOW(), INTERVAL 60 DAY) GROUP BY cxp.proveedor)) AS vence60dias, ") 
            .append("IF(ISNULL((SELECT SUM(cxp.saldo) FROM cuentaporpagar cxp WHERE cxp.compania = pv.compania AND cxp.proveedor = pv.proveedor AND cxp.fevencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 66 DAY) AND DATE_ADD(NOW(), INTERVAL 90 DAY) GROUP BY cxp.proveedor)),0,(SELECT SUM(cxp.saldo) FROM cuentaporpagar cxp WHERE cxp.compania = pv.compania AND cxp.proveedor = pv.proveedor AND cxp.fevencimiento BETWEEN DATE_ADD(NOW(), INTERVAL 66 DAY) AND DATE_ADD(NOW(), INTERVAL 90 DAY) GROUP BY cxp.proveedor)) AS vence90dias, ")
            .append("IF(ISNULL((SELECT SUM(cxp.saldo) FROM cuentaporpagar cxp WHERE cxp.compania = pv.compania AND cxp.proveedor = pv.proveedor AND cxp.fevencimiento < NOW() GROUP BY cxp.proveedor)),0,(SELECT SUM(cxp.saldo) FROM cuentaporpagar cxp WHERE cxp.compania = pv.compania AND cxp.proveedor = pv.proveedor AND cxp.fevencimiento < NOW() GROUP BY cxp.proveedor)) AS vencidas, ") 
            .append("pv.saldo ")
            .append("FROM proveedor pv ")
            .append("WHERE ").append(where).append(" ")
            .append("ORDER BY pv.compania, pv.proveedor ");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "pv.compania = '"+compania+"'";
    }
}
