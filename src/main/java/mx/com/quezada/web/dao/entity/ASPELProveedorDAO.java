package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordASPEL;
import java.util.Date;

public class ASPELProveedorDAO implements DatabaseRecord, DatabaseRecordASPEL, java.io.Serializable {
    protected String empresa = "";
    public String CLAVE = "";
    public String STATUS = "";
    public String NOMBRE = "";
    public String RFC = "";
    public String CALLE = "";
    public String NUMINT = "";
    public String NUMEXT = "";
    public String CRUZAMIENTOS = "";
    public String CRUZAMIENTOS2 = "";
    public String COLONIA = "";
    public String CODIGO = "";
    public String LOCALIDAD = "";
    public String MUNICIPIO = "";
    public String ESTADO = "";
    public String CVE_PAIS = "";
    public String NACIONALIDAD = "";
    public String TELEFONO = "";
    public String CLASIFIC = "";
    public String FAX = "";
    public String PAG_WEB = "";
    public String CURP = "";
    public String CVE_ZONA = "";
    public String CON_CREDITO = "";
    public Integer DIASCRED = 0;
    public Double LIMCRED = 0.0;
    public Integer CVE_BITA = 0;
    public String ULT_PAGOD = "";
    public Double ULT_PAGOM = 0.0;
    public Date ULT_PAGOF = new Date(0);
    public String ULT_COMPD = "";
    public Double ULT_COMPM = 0.0;
    public Date ULT_COMPF = new Date(0);
    public Double SALDO = 0.0;
    public Double VENTAS = 0.0;
    public Double DESCUENTO = 0.0;
    public Integer TIP_TERCERO = 0;
    public Integer TIP_OPERA = 0;
    public Integer CVE_OBS = 0;
    public String CUENTA_CONTABLE = "";
    public Integer FORMA_PAGO = 0;
    public String BENEFICIARIO = "";
    public String TITULAR_CUENTA = "";
    public String BANCO = "";
    public String SUCURSAL_BANCO = "";
    public String CUENTA_BANCO = "";
    public String CLABE = "";
    public String DESC_OTROS = "";
    public String IMPRIR = "";
    public String MAIL = "";
    public Integer NIVELSEC = 0;
    public String ENVIOSILEN = "";
    public String EMAILPRED = "";
    public String MODELO = "";
    public Double LAT = 0.0;
    public Double LON = 0.0;
    public Integer VAL_RFC = 0;
    public String REG_FISC = "";

    public ASPELProveedorDAO() {
    }

    public ASPELProveedorDAO(String CLAVE) {
        this.CLAVE = CLAVE;
    }
    
    @Override
    public String getTable() {
        return "PROV"+empresa;
    }

    @Override
    public String getOrder() {
        return "CLAVE";
    }

    @Override
    public String getWhere() {
        return "CLAVE = '"+CLAVE+"'";
    }

    @Override
    public String toString() {
        return CLAVE+";"+STATUS+";"+NOMBRE;
    }

    @Override
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }
}
