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
public class OrdenesTraspasoCollection implements CollectionRecord {
    public String compania = "";
    public int fltraspaso = 0;        
    public String status = "";
    public String usuario = "";
    public Date fecha = new Date(0);
    public Date fechacreacion = new Date(0);
    public Date fechatermino = new Date(0);
    public String equipo = "";
    public String surtidor = "";    
    public String almacenorigen = "";
    public String almacendestino = "";

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT t.compania, t.fltraspaso, t.status, t.fecreacion AS fecha, ")
            .append("t.fecreacion AS fechacreacion, t.femodificacion AS fechatermino, t.usuario, '' AS equipo, '' AS surtidor, ")
            .append("t.almacenorigen, t.almacendestino ")
            .append("FROM Traspaso t ")
            .append("WHERE ").append(where).append(" ")
            .append("ORDER BY t.fltraspaso");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "t.compania = '"+compania+"' AND t.fltraspaso = "+fltraspaso;
    }
}

/*
SELECT * FROM traspaso t;
SELECT t.compania, t.numalmacenorigen, t.numalmacendestino,  t.fltraspaso, t.fltraspaso AS foliosurtidotraspaso, t.status, t.fecreacion AS fecha, t.fecreacion AS fechacreacion, t.femodificacion AS fechatermino, t.usuario, '' AS equipo, '' AS surtidor, t.almacenorigen, t.almacendestino, 0 AS cajas FROM traspaso t;

SELECT * FROM traspasodetalle;
SELECT td.compania, td.codigo, 0 AS linea, td.descripcion, td.cantidad AS piezas, 0 AS surtidas FROM traspasodetalle td;
*/