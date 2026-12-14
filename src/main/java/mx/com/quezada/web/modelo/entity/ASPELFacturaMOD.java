package mx.com.quezada.web.modelo.entity;

import java.io.Serializable;
import mx.com.quezada.web.modelo.MODInteger;
import mx.com.quezada.web.modelo.MODString;

public class ASPELFacturaMOD implements Serializable {
    public MODString CVE_CLPV = new MODString(null, 10);
    public MODInteger NUM_ALMA = new MODInteger(null, 4);
    public MODString CVE_PEDI = new MODString(null, 20);
    public MODInteger ESQUEMA = new MODInteger(null, 4);
    public Double DES_TOT = null;
    public Double DES_FIN = null;
    public MODString CVE_VEND = new MODString(null, 5);
    public Double COM_TOT = null;
    public MODInteger NUM_MONED = new MODInteger(null, 4);
    public Double TIPCAMB = null;
    public MODString STR_OBS = new MODString(null, 255);
    public MODString ENTREGA = new MODString(null, 25);
    public MODString SU_REFER = new MODString(null, 20);
    public Double TOT_IND = null;
    public MODString MODULO = new MODString(null, 4);
    public MODString CONDICION = new MODString(null, 25);
}
