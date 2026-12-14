/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author lenovo
 */
public class TraspasosCollection implements CollectionRecord {
    public String compania = "";
    public int fltraspaso = 0;
    public Date fecreacion = null;
    public String status = "";
    public Date femodificacion = null;
    public String usuario = "";
    public int numalmacenorigen = 0;
    public String almacenorigen = "";
    public int numalmacendestino = 0;
    public String almacendestino = "";
    public long detalles = 0;
    public double cantidad = 0.0;
    public double surtido = 0.0;
    public double recibido = 0.0;
    
    
    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.compania, p.fltraspaso, p.fecreacion, p.status, ")
            .append("p.femodificacion, p.usuario, p.numalmacenorigen, p.almacenorigen, p.numalmacendestino, p.almacendestino, ")
            .append("COALESCE(COUNT(pd.codigo),0) AS detalles, COALESCE(SUM(pd.cantidad),0) AS cantidad, ")
            .append("COALESCE(SUM(pd.surtido),0) AS surtido, COALESCE(SUM(pd.recibido),0) AS recibido ")
            .append("FROM Traspaso p ")
            .append("LEFT JOIN TraspasoDetalle pd ON pd.compania = p.compania AND pd.fltraspaso = p.fltraspaso ")
            .append("WHERE ").append(where).append(" ")
            .append("GROUP BY p.compania, p.fltraspaso, p.fecreacion, p.status, p.femodificacion, p.usuario, p.numalmacenorigen, p.almacenorigen, p.numalmacendestino, p.almacendestino ")
            .append("ORDER BY p.compania, p.fltraspaso");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "p.compania = '"+compania+"' AND p.fltraspaso = "+fltraspaso;
    }
    
}
