package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordASPEL;
import java.util.Date;

public class ASPELCuentasPorPagarDAO implements DatabaseRecord, DatabaseRecordASPEL, java.io.Serializable {
    protected String empresa = "";
    public String CVE_PROV = "";
    public String REFER = "";
    public Integer NUM_CARGO = 0;
    public Integer NUM_CPTO = 0;
    public String CVE_FOLIO = "";
    public Integer CVE_OBS = 0;
    public String NO_FACTURA = "";
    public String DOCTO = "";
    public Double IMPORTE = 0.0;
    public Date FECHA_APLI = new Date(0);
    public Date FECHA_VENC =  new Date(0);
    public String AFEC_COI = "";
    public Integer NUM_MONED = 0;
    public Double TCAMBIO = 0.0;
    public Double IMPMON_EXT = 0.0;
    public Date FECHAELAB = new Date(0);
    public Integer CTLPOL = 0;
    public String TIPO_MOV = "";
    public Integer CVE_BITA = 0;
    public Integer SIGNO = 0;
    public Integer CVE_AUT = 0;
    //public Integer USUARIO = 0;
    public String ENTREGADA = "";
    public Date FECHA_ENTREGA = new Date(0); 
    public String REF_SIST = "";
    public String STATUS = "";
    
        
    public ASPELCuentasPorPagarDAO() {
    }
    
    public ASPELCuentasPorPagarDAO(String CVE_PROV, Integer NUM_CARGO, Integer NUM_CPTO, String REFER) {
        this.CVE_PROV = CVE_PROV;
        this.NUM_CARGO = NUM_CARGO;
        this.NUM_CPTO = NUM_CPTO;
        this.REFER = REFER;
    }
    
    @Override
    public String getTable() {
        return "PAGA_M"+empresa;
    }
    
    @Override
    public String getOrder() {
        return "CVE_PROV, NUM_CARGO, NUM_CPTO, REFER";
    }
    
    @Override
    public String getWhere() {
        return "CVE_PROV = '"+CVE_PROV+"' AND NUM_CARGO = "+CVE_PROV+" AND NUM_CPTO = "+NUM_CPTO+" AND REFER = '"+REFER+"' ";
    }
    
    @Override
    public String toString() {
        return CVE_PROV+";"+CVE_PROV+";"+NUM_CPTO+";"+REFER;
    }

    @Override
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }
}
