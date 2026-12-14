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
public class SaldoDetalleCollection implements CollectionRecord {
    public String compania = "";
    public String cliente = "";
    public String documento = "";
    public double saldoinicial = 0.0d;
    public double aplicado = 0.0d;
    public double saldofinal = 0.0d;
    public double saldocliente = 0.0d;
    public String motivo = "";
    public String usuario = "";
    public Date fecha = null;
    
    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT sd.compania, sd.cliente, sd.documento, sd.saldoinicial, sd.aplicado, sd.saldofinal, ")
            .append("sd.saldocliente, sd.motivo, sd.usuario, sd.fecha ")
            .append("FROM saldodocumento sd ")
            .append("WHERE ").append(where).append(" ")
            .append("ORDER BY sd.compania, sd.cliente, sd.documento, sd.fecha ASC");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "sd.compania = '"+compania+"' AND sd.cliente = '"+cliente+"' AND sd.documento = '"+cliente+"'";
    }
}
