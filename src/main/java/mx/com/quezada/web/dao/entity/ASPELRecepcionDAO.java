package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordASPEL;
import java.util.Date;

public class ASPELRecepcionDAO implements DatabaseRecord, DatabaseRecordASPEL, java.io.Serializable {
    protected String empresa = "";
    public String TIP_DOC = "";
    public String CVE_DOC = "";
    public String CVE_CLPV = "";
    public String STATUS = "";
    public String SU_REFER = "";
    public Date FECHA_DOC = new Date();
    public Date FECHA_REC = new Date();
    public Date FECHA_PAG = new Date();
    public Date FECHA_CANCELA = new Date();
    public Double CAN_TOT = 0.0;
    public Double IMP_TOT1 = 0.0;
    public Double IMP_TOT2 = 0.0;
    public Double IMP_TOT3 = 0.0;
    public Double IMP_TOT4 = 0.0;
    public Double DES_TOT = 0.0;
    public Double DES_FIN = 0.0;
    public Double TOT_IND = 0.0;
    public String OBS_COND = "";
    public Integer CVE_OBS = 0;
    public Integer NUM_ALMA = 0;
    public String ACT_CXP = "";
    public String ACT_COI = "";
    public String ENLAZADO = "";
    public String TIP_DOC_E = "";
    public Integer NUM_MONED = 0;
    public Double TIPCAMB = 0.0;
    public Integer NUM_PAGOS = 0;
    public Date FECHAELAB = new Date(0);
    public String SERIE = "";
    public Integer FOLIO = 0;
    public Integer CTLPOL = 0;
    public String ESCFD = "";
    public String CONTADO = "";
    public String BLOQ = "";
    public Double DES_FIN_PORC = 0.0;
    public Double DES_TOT_PORC = 0.0;
    public Double IMPORTE = 0.0;
    public String TIP_DOC_ANT = "";
    public String DOC_ANT = "";
    public String TIP_DOC_SIG = "";
    public String DOC_SIG = "";
    public String FORMAENVIO = "";
    public String METODODEPAGO = "";
    public Double IMP_TOT8 = 0.0;
    public Double IMP_TOT7 = 0.0;
    public Double IMP_TOT6 = 0.0;
    public Double IMP_TOT5 = 0.0;
        
    public ASPELRecepcionDAO() {
    }
    
    public ASPELRecepcionDAO(String CVE_DOC) {
        this.CVE_DOC = CVE_DOC;
    }
    
    @Override
    public String getTable() {
        return "COMPR"+empresa;
    }
    
    @Override
    public String getOrder() {
        return "CVE_DOC";
    }
    
    @Override
    public String getWhere() {
        return "CVE_DOC = '"+CVE_DOC+"' ";
    }
    
    @Override
    public String toString() {
        return CVE_DOC+";"+STATUS;
    }

    @Override
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }
}
