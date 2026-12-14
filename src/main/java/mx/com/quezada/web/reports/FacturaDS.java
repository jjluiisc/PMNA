package mx.com.quezada.web.reports;

import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.to.FacturaDetalleTO;

public class FacturaDS extends ReporteadorDS {

    public void getDataFactura(DatabaseServices ds, String compania, String flfactura) throws Exception {
        StringBuilder sql = new StringBuilder();
        
        sql.append("SELECT F.compania,C.razonsocial AS razonsocial_Emisor, C.rfc AS rfc_Emisor, CONCAT(C.regimenfiscal,' ', RFE.nombre) AS regimenfiscal_Emisor, ") 
            .append("CONCAT(DE.calle,' No. Ext. ', DE.noexterior, ' No. Int. ', DE.nointerior, ' Col. ',COE.nombre, ', C.P. ', DE.codigopostal, ', ', POE.nombre, ', ', EE.nombre, ', ' ,PSE.nombre ) AS direccion_emisor, ") 
            .append("CONCAT(DE.calle,' No. Ext. ', DE.noexterior, ' No. Int. ', DE.nointerior, ' Col. ',COE.nombre, ', C.P. ', DE.codigopostal, ', ' ,PSE.nombre ) AS emitido_emisor, ") 
            .append("CL.nombre AS razonsocial_Cliente, CL.rfc AS rfc_Cliente, CONCAT(CL.regimenfiscal,' ', RFC.nombre) AS regimenfiscal_Cliente, ") 
            .append("CONCAT(DC.calle,' No. Ext. ', DC.noexterior, ' No. Int. ', DC.nointerior, ' Col. ',COC.nombre, ', C.P. ', DC.codigopostal, ', ', POC.nombre, ', ', EC.nombre, ', ' ,PSC.nombre ) AS direccion_cliente, ") 
            .append("F.CVE_OBS AS observaciones, ")
            .append("CF.NO_SERIE AS serie, F.FOLIO AS folio, CF.FECHA_CERT AS fecha, CONCAT('(',F.FORMADEPAGOSAT,') ',FPS.descripcion) AS formapago, CONCAT('(',F.METODODEPAGO,') ',MPS.descripcion) AS metodopago, CONCAT('(',F.USO_CFDI,') ',UCS.descripcion) AS usocfdi, ") 
            .append("extractValue(CF.XML,'//cfdi:Comprobante/@Version') AS versioncfdi, PF.CANT AS cantidad, PF.UNI_VENTA AS unidad,   PF.CVE_ART AS clave, PR.descripcioncorta AS descripcion,  PF.DESC1 AS descuento, (PF.TOT_PARTIDA * (PF.DESC1/100)) AS importedescuento, PF.PREC AS precio, PF.TOT_PARTIDA AS importe, PF.CUOTA_IEPS AS ieps, PF.IMPU4 AS iva, ((PF.TOT_PARTIDA - (PF.TOT_PARTIDA * (PF.DESC1/100))) * (PF.IMPU4/100)) AS importeiva, ") 
            .append("((PF.TOT_PARTIDA - (PF.TOT_PARTIDA * (PF.DESC1/100))) * (1 + (PF.IMPU4/100))) AS importepartida, CF.XML, CF.UUID AS foliofiscal, extractValue(CF.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@SelloCFD') AS sellodigitalcfdi, extractValue(CF.XML,'//cfdi:Comprobante/@NoCertificado') AS numeroseriecertificadosello, '' AS cadenaoriginalcomplemento, extractValue(CF.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@SelloSAT') AS sellodigitalsat, extractValue(CF.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@FechaTimbrado') AS fechahoracertificacion, extractValue(CF.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@NoCertificadoSAT') AS numeroseriecertificadosat, ") 
            .append("extractValue(CF.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@RfcProvCertif') AS rfcpac, CONCAT('https://verificacfdi.facturaelectronica.sat.gob.mx/default.aspx?id=',CF.UUID,'&re=',C.rfc,'&rr=',CL.rfc,'&tt=',extractValue(CF.XML,'//cfdi:Comprobante/@Total'),'&fe=',SUBSTRING(extractValue(CF.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@SelloCFD'),-8)) AS qrfactura ")
            .append("FROM factf F ") 
            .append("INNER JOIN cfdi CF ON F.compania = CF.compania AND F.TIP_DOC = CF.TIPO_DOC AND F.CVE_DOC = CF.CVE_DOC ") 
            .append("INNER JOIN par_factf PF ON F.compania = PF.compania AND F.flfactura = PF.flfactura ") 
            .append("INNER JOIN producto PR ON PF.CVE_ART = PR.codigo AND PF.compania = PR.compania ") 
            .append("INNER JOIN compania C ON F.compania = C.compania ") 
            .append("INNER JOIN direccionfiscal DE ON C.direccion = DE.direccion ") 
            .append("INNER JOIN regimenfiscal RFE ON C.regimenfiscal = RFE.regimen ") 
            .append("INNER JOIN cliente CL ON F.CVE_CLPV = CL.cliente AND F.compania = CL.compania ") 
            .append("INNER JOIN regimenfiscal RFC ON CL.regimenfiscal = RFC.regimen ") 
            .append("INNER JOIN direccionfiscal DC ON F.DAT_ENVIO = DC.direccion ") 
            .append("LEFT OUTER JOIN c_formapago FPS ON F.FORMADEPAGOSAT = FPS.c_formapago ")
            .append("LEFT OUTER JOIN c_metodopago MPS ON F.METODODEPAGO = MPS.c_metodopago ")
            .append("LEFT OUTER JOIN c_usocfdi UCS ON F.USO_CFDI = UCS.c_usocfdi ")
            .append("LEFT OUTER JOIN colonia COC ON DC.colonia = COC.colonia ") 
            .append("LEFT OUTER JOIN poblacion POC ON DC.poblacion = POC.poblacion ") 
            .append("LEFT OUTER JOIN entidadfederativa EC ON DC.entidadfederativa = EC.entidadfederativa ") 
            .append("LEFT OUTER JOIN pais PSC ON DC.pais = PSC.pais ") 
            .append("LEFT OUTER JOIN colonia COE ON DE.colonia = COE.colonia ") 
            .append("LEFT OUTER JOIN poblacion POE ON DE.poblacion = POE.poblacion ") 
            .append("LEFT OUTER JOIN entidadfederativa EE ON DE.entidadfederativa = EE.entidadfederativa ")
            .append("LEFT OUTER JOIN pais PSE ON DE.pais = PSE.pais ") 
            .append("WHERE PF.compania ='").append(compania).append("' AND PF.flfactura = ").append(flfactura);

        datos = ds.collection(new FacturaDetalleTO(), sql.toString());

        companiaDAO = new CompaniaDAO(compania);
        ds.exists(companiaDAO);
    }
}
