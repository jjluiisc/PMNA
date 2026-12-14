package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordASPEL;

public class ASPELMultiAlmacenDAO implements DatabaseRecord, DatabaseRecordASPEL, java.io.Serializable {
    protected String empresa = "";
    public String CVE_ART = "";
    public Integer CVE_ALM = 0;
    public Double EXIST = 0.0;
    
        
    public ASPELMultiAlmacenDAO() {
    }
    
    public ASPELMultiAlmacenDAO(String CVE_ART, Integer CVE_ALM) {
        this.CVE_ART = CVE_ART;
        this.CVE_ALM = CVE_ALM;
    }
    
    @Override
    public String getTable() {
        return "MULT"+empresa;
    }
    
    @Override
    public String getOrder() {
        return "CVE_ART, CVE_ALM";
    }
    
    @Override
    public String getWhere() {
        return "CVE_ART = '"+CVE_ART+"' AND CVE_ALM = "+CVE_ALM;
    }
    
    @Override
    public String toString() {
        return CVE_ART+";"+CVE_ALM+";";
    }

    @Override
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }
}
