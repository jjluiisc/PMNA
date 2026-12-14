/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.ServletUtilities;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author Usuario
 */
public class CuentaPorCobrarRelacionadosDAO implements DatabaseRecord, DatabaseRecordABC, java.io.Serializable {
    public String compania = "";
    public String documento = "";
    public String uuidrelacionado = "";
    public String moneda = "";
    public String numParcialidad = "";
    public String impSaldoAnt = "";
    public String impPagado = "";
    public String impSaldoInsoluto = "";
    public String objetoImp = "";

    public CuentaPorCobrarRelacionadosDAO() {
    }

    public CuentaPorCobrarRelacionadosDAO(String compania, String documento, String uuidrelacionado) {
        this.compania = compania;
        this.documento = documento;
        this.uuidrelacionado = uuidrelacionado;
    }

    @Override
    public String getTable() {
        return "CuentaPorCobrarRelacionados";
    }

    @Override
    public String getOrder() {
        return "compania, documento";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND documento = '"+documento+"' AND uuidrelacionado = '"+uuidrelacionado+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND documento > '"+documento+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND documento < '"+documento+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, documento";
    }

    @Override
    public String getOrderLast() {
        return "compania, documento DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        documento = values[1];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        documento = values[1];
    }

    @Override
    public String toString() {
        return compania+";"+documento;
    }

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.documento = (String)json.get("documento");
        this.uuidrelacionado = (String)json.get("uuidrelacionado");
        
        ServletUtilities.fromJSON(this, json);
        
        CuentaPorCobrarRelacionadosDAO cuentaPorCobrarRelacionadosDAO = new CuentaPorCobrarRelacionadosDAO(this.compania, this.documento, this.uuidrelacionado);
        boolean existe = ds.exists(cuentaPorCobrarRelacionadosDAO);
        
        if (existe) {
            ds.update(this);
        } else {
            ds.insert(this); 
        }
    }  
}
