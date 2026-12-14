/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;

/**
 *
 * @author lenovo
 */
public class OrdenesTraspasoDetallesCollection implements CollectionRecord {
    public String compania = "";
    public int fltraspaso = 0;        
    public String codigo = ""; 
    public String descripcion = "";
    public double piezas = 0;
    public double surtido = 0;
    public double recibido = 0;
    

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT td.compania, td.fltraspaso, td.codigo, td.descripcion, td.cantidad AS piezas, td.surtido, td.recibido ")
            .append("FROM TraspasoDetalle td ")
            .append("WHERE ").append(where).append(" ")
            .append("ORDER BY td.fltraspaso");
        return sql.toString();
    }
 
    @Override
    public String getWhere() {
        return "td.compania = '"+compania+"' AND td.fltraspaso = "+fltraspaso;
    }
}