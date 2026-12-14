package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordASPEL;

public class ASPELRecepcionDetalleDAO implements DatabaseRecord, DatabaseRecordASPEL, java.io.Serializable {
    protected String empresa = "";
    public String CVE_DOC = "";
    public Integer NUM_PAR = 0;
    public String CVE_ART = "";
    public Double CANT = 0.0;
    public Double PXR = 0.0;
    public Double PREC = 0.0;
    public Double COST = 0.0;
    public Double IMPU1 = 0.0;
    public Double IMPU2 = 0.0;
    public Double IMPU3 = 0.0;
    public Double IMPU4 = 0.0;
    public Integer IMP1APLA = 0;
    public Integer IMP2APLA = 0;
    public Integer IMP3APLA = 0;
    public Integer IMP4APLA = 0;
    public Double TOTIMP1 = 0.0;
    public Double TOTIMP2 = 0.0;
    public Double TOTIMP3 = 0.0;
    public Double TOTIMP4 = 0.0;
    public Double DESCU = 0.0;
    public String ACT_INV = "";
    public Double TIP_CAM = 0.0;
    public String UNI_VENTA = "";
    public String TIPO_ELEM = "";
    public String TIPO_PROD = "";
    public Integer CVE_OBS = 0;
    public Integer REG_SERIE = 0;
    public Integer E_LTPD = 0;
    public Double FACTCONV = 0.0;
    public Double COST_DEV = 0.0;
    public Integer NUM_ALM = 0;
    public Double MINDIRECTO = 0.0;
    public Integer NUM_MOV = 0;
    public Double TOT_PARTIDA = 0.0;
    public String MAN_IEPS = "";
    public Double MTO_PORC = 0.0;
    public Double MTO_CUOTA = 0.0;
    public Integer CVE_ESQ = 0;
    public String DESCR_ART = "";
    public Double IMPU5 = 0.0;
    public Double IMPU6 = 0.0;
    public Double IMPU7 = 0.0;
    public Double IMPU8 = 0.0;
    public Integer IMP5APLA = 0;
    public Integer IMP6APLA = 0;
    public Integer IMP7APLA = 0;
    public Integer IMP8APLA = 0;
    public Double TOTIMP5 = 0.0;
    public Double TOTIMP6 = 0.0;
    public Double TOTIMP7 = 0.0;
    public Double TOTIMP8 = 0.0;
    
        
    public ASPELRecepcionDetalleDAO() {
    }
    
    public ASPELRecepcionDetalleDAO(String CVE_DOC, Integer NUM_PAR) {
        this.CVE_DOC = CVE_DOC;
        this.NUM_PAR = NUM_PAR;
    }
    
    @Override
    public String getTable() {
        return "PAR_COMPR"+empresa;
    }
    
    @Override
    public String getOrder() {
        return "CVE_DOC, NUM_PAR";
    }
    
    @Override
    public String getWhere() {
        return "CVE_DOC = '"+CVE_DOC+"' AND NUM_PAR = "+NUM_PAR;
    }
    
    @Override
    public String toString() {
        return CVE_DOC+";"+NUM_PAR+";"+CVE_ART;
    }

    @Override
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }
}
