/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.util.Numero;
import java.util.Date;

/**
 *
 * @author Usuario
 */
public class SaldoDocumentoDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable  {
    public String compania = "";
    public String cliente = "";
    public String documento = "";
    public double saldoinicial = 0.0d;
    public double aplicado = 0.0d;
    public double saldofinal = 0.0d;
    public double saldocliente = 0.0d;
    public String motivo = "";
    public String usuario = "";
    public Date fecha = new Date(0);

    public SaldoDocumentoDAO() {
    }

    public SaldoDocumentoDAO(String compania, String cliente, String documento) {
        this.compania = compania;
        this.cliente = cliente;
        this.documento = documento;
    }

    @Override
    public String getTable() {
        return "SaldoDocumento";
    }

    @Override
    public String getOrder() {
        return "compania, cliente, documento";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND documento = '"+documento+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND documento = '"+documento+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND documento = '"+documento+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND documento = '"+documento+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND cliente = '"+cliente+"' AND documento = '"+documento+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, cliente, documento";
    }

    @Override
    public String getOrderLast() {
        return "compania, cliente, documento DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        cliente = values[1];
        documento = values[2];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        cliente = values[1];
        documento = values[2];
    }

    @Override
    public String toString() {
        return compania+";"+cliente+";"+documento;
    }
}
