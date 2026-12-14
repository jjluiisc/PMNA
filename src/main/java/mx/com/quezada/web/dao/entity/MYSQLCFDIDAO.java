/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.ServletUtilities;
import com.atcloud.web.WebException;
import mx.com.quezada.web.bussines.GeneraCFDI;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author Luis
 */
public class MYSQLCFDIDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public String TIPO_DOC = null;
    public String CVE_DOC = null;   
    public String UUID = null;
    public String NO_SERIE = null;
    public String FECHA_CERT = null;
    public byte[] XML_DOC = null;
    public String XML = null;
    public String qr = null;
    public String cadenaoriginal = null;

    public MYSQLCFDIDAO() {
    }

    public MYSQLCFDIDAO(String compania, String TIPO_DOC ,String CVE_DOC) {
        this.compania = compania;
        this.TIPO_DOC = TIPO_DOC;
        this.CVE_DOC = CVE_DOC;
    }

    @Override
    public String getTable() {
        return "CFDI";
    }

    @Override
    public String getOrder() {
        return "compania, TIPO_DOC, CVE_DOC";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND TIPO_DOC = '"+TIPO_DOC+"' AND CVE_DOC = '"+CVE_DOC+"'";
    }
    
    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND TIPO_DOC = '"+TIPO_DOC+"' AND CVE_DOC > '"+CVE_DOC+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND TIPO_DOC = '"+TIPO_DOC+"' AND CVE_DOC < '"+CVE_DOC+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, TIPO_DOC, CVE_DOC";
    }

    @Override
    public String getOrderLast() {
        return "compania, TIPO_DOC, CVE_DOC DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        TIPO_DOC = values[1];
        CVE_DOC = values[2];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        TIPO_DOC = values[1];
        CVE_DOC = values[2];
    }

    @Override
    public String toString() {
        return compania+";"+TIPO_DOC+";"+CVE_DOC;
    }    

    public void save(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.TIPO_DOC = (String)json.get("TIPO_DOC");
        this.CVE_DOC = (String)json.get("CVE_DOC");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.update(this);
        } else {
            ds.insert(this);
        }
    }

    public void delete(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.TIPO_DOC = (String)json.get("TIPO_DOC");
        this.CVE_DOC = (String)json.get("CVE_DOC");
        boolean existe = ds.exists(this);

        ServletUtilities.fromJSON(this, json);

        if (existe) {
            ds.delete(this);
        }
    }
    
}
