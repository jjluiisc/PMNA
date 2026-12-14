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
 * @author Usuario
 */
public class DevolucionesVentaCollection implements CollectionRecord {
    public String compania = "";
    public Integer flventadevolucion = 0;
    public String cliente = "";
    public String nombre = "";
    public String seriedocumento = "";
    public String documento = "";
    public Date fecreacion = new Date(0);
    public String referencia = "";
    public Integer almacen = 0;
    public String usuario = "";
    public String uuid = "";

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT dv.compania, dv.flventadevolucion, dv.cliente, cl.nombre, dv.seriedocumento, dv.documento, dv.fecreacion, dv.referencia, dv.almacen, dv.usuario, dv.uuid ")
            .append("FROM devolucionventa dv ")
            .append("LEFT OUTER JOIN cliente cl ON dv.compania = cl.compania AND dv.cliente = cl.cliente ")
            .append("WHERE ").append(where).append(" ")
            .append("ORDER BY dv.documento, dv.flventadevolucion ASC");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "dv.compania = '"+compania+"' AND dv.status = 'FI'";
    }
}
