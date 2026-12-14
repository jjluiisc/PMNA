/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;

/**
 *
 * @author Usuario
 */
public class ReferenciasSurtidoDAO implements DatabaseRecord, java.io.Serializable {
    public String compania = "";
    public int flsurtido = 0;
    public String chofer = "";
    public String placas = "";
    public String unidad = "";

    public ReferenciasSurtidoDAO() {
    }

    public ReferenciasSurtidoDAO(String compania, int flsurtido) {
        this.compania = compania;
        this.flsurtido = flsurtido;
    }

    @Override
    public String getTable() {
        return "ReferenciasSurtido";
    }

    @Override
    public String getOrder() {
        return "compania, flsurtido";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flsurtido = "+flsurtido;
    }

    @Override
    public String toString() {
        return compania+";"+flsurtido;
    }

}
