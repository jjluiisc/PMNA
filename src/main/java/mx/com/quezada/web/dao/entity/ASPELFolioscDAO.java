package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordASPEL;
import java.util.Date;

public class ASPELFolioscDAO implements DatabaseRecord, DatabaseRecordASPEL, java.io.Serializable {
    protected String empresa = "";
    public String TIP_DOC = "";
    public Integer FOLIODESDE = 0;
    public Integer FOLIOHASTA = 0;
    public String SERIE = "";
    public Integer ULT_DOC = 0;
    public Date FECH_ULT_DOC = new Date(0);
    public String STATUS = "";

    public ASPELFolioscDAO() {
    }

    public ASPELFolioscDAO(String TIP_DOC, int FOLIODESDE, String SERIE) {
        this.TIP_DOC = TIP_DOC;
        this.FOLIODESDE = FOLIODESDE;
        this.SERIE = SERIE;
    }

    @Override
    public String getTable() {
        return "FOLIOSC"+empresa;
    }

    @Override
    public String getOrder() {
        return "TIP_DOC, FOLIODESDE, SERIE";
    }

    @Override
    public String getWhere() {
        return "TIP_DOC = '"+TIP_DOC+"' AND FOLIODESDE = "+FOLIODESDE+" AND SERIE = '"+SERIE+"'";
    }

    @Override
    public String toString() {
        return TIP_DOC+";"+FOLIODESDE+";"+SERIE;
    }

    @Override
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }
}
