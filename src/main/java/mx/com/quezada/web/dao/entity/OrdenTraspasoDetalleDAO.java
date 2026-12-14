/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;

/**
 *
 * @author lenovo
 */
public class OrdenTraspasoDetalleDAO implements DatabaseRecord, java.io.Serializable {
    public String compania = "";
    public int flsurtidotraspaso = 0;
    public int fldsurtidotraspaso = 0;
    public String status = "";
    public String codigo = "";
    public String descripcion = "";
    public double piezas = 0.0;
    public double surtidas = 0.0;

    public OrdenTraspasoDetalleDAO() {
    }

    public OrdenTraspasoDetalleDAO(String compania, int flsurtidotraspaso, int fldsurtidotraspaso) {
        this.compania = compania;
        this.flsurtidotraspaso = flsurtidotraspaso;
        this.fldsurtidotraspaso = fldsurtidotraspaso;
    }

    @Override
    public String getTable() {
        return "OrdenTraspasoDetalle";
    }

    @Override
    public String getOrder() {
        return "compania, flsurtidotraspaso, fldsurtidotraspaso";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flsurtidotraspaso = "+flsurtidotraspaso+" AND fldsurtidotraspaso = "+fldsurtidotraspaso;
    }

    @Override
    public String toString() {
        return compania+";"+flsurtidotraspaso+";"+fldsurtidotraspaso;
    }
}
