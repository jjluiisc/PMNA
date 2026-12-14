/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import java.util.Date;

/**
 *
 * @author lenovo
 */
public class OrdenTraspasoDAO implements DatabaseRecord, java.io.Serializable {
    public String compania = "";
    public int flsurtidotraspaso = 0;
    public int fltraspaso = 0;
    public int florden = 0;
    public String status = "";
    public Date fechastatus = new Date(0);
    public String usuario = "";
    public String equipo = "";
    public String surtidor = "";
    public Date fechainicio = null;
    public Date fechatermino = null;
    public double piezas = 0.0;
    public double surtidas = 0.0;

    public OrdenTraspasoDAO() {
    }

    public OrdenTraspasoDAO(String compania, int flsurtidotraspaso) {
        this.compania = compania;
        this.flsurtidotraspaso = flsurtidotraspaso;
    }

    @Override
    public String getTable() {
        return "OrdenTraspaso";
    }

    @Override
    public String getOrder() {
        return "compania, flsurtidotraspaso";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flsurtidotraspaso = "+flsurtidotraspaso;
    }

    public String getWhereTraspaso() {
        return "compania = '"+compania+"' AND fltraspaso = "+fltraspaso;
    }

    @Override
    public String toString() {
        return compania+";"+flsurtidotraspaso;
    }
}
