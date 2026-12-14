package mx.com.quezada.web.modelo.entity;

import java.io.Serializable;
import java.util.Date;
import mx.com.quezada.web.modelo.MODInteger;
import mx.com.quezada.web.modelo.MODString;

public class ASPELDetalleFacturaMOD implements Serializable {
    public Double CANT = null;
    public MODString CVE_ART = new MODString(null, 20);
    public Double DESC1 = null;
    public Double DESC2 = null;
    public Double DESC3 = null;
    public Double IMPU1 = null;
    public Double IMPU2 = null;
    public Double IMPU3 = null;
    public Double IMPU4 = null;
    public Double COMI = null;
    public Double PREC = null;
    public MODInteger NUM_ALM = new MODInteger(null, 4);
    public MODString STR_OBS = new MODString(null, 255);
    public MODInteger REG_GPOPROD = new MODInteger(null, 4);
    public MODInteger REG_KITPROD = new MODInteger(null, 4);
    public MODInteger NUM_REG = new MODInteger(null, 4);
    public Double COSTO = null;
    public MODString TIPO_PROD = new MODString(null, 1);
    public MODString TIPO_ELEM = new MODString(null, 1);
    public Double MINDIRECTO = null;
    public Double TIP_CAM = null;
    public Double FACT_CONV = null;
    public MODString UNI_VENTA = new MODString(null, 10);
    public MODInteger IMP1APLA = new MODInteger(null, 4);
    public MODInteger IMP2APLA = new MODInteger(null, 4);
    public MODInteger IMP3APLA = new MODInteger(null, 4);
    public MODInteger IMP4APLA = new MODInteger(null, 4);
    public Double PREC_SINREDO = null;
    public Double COST_SINREDO = null;
    public MODString LOTE = new MODString(null, 16);
    public MODString PEDIMENTO = new MODString(null, 16);
    public Date FECHCADUC = null;
    public Date FECHADUANA = null;
}
