
package mx.com.quezada.web.reports;

import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.to.CuentaPorCobrarComprobanteTO;

/**
 *
 * @author lenovo
 */
public class CuentaPorCobrarDS extends ReporteadorDS {  
    
    public void getDataComprobante(DatabaseServices ds, String compania, String uuid) throws Exception {
        StringBuilder sql = new StringBuilder();
        
        sql.append("SELECT cxcps.compania, c.razonsocial AS razonsocial_emisor, c.rfc AS rfc_emisor, CONCAT(c.regimenfiscal,' ',rfe.nombre) AS regimenfiscal_emisor, ") 
            .append("CONCAT(dfe.calle,' No. Ext. ', dfe.noexterior, ' No. Int. ', dfe.nointerior, ' Col. ',coe.nombre, ', C.P. ', dfe.codigopostal, ', ', poe.nombre, ', ', EE.nombre, ', ' ,pse.nombre ) AS direccion_emisor, ")
            .append("CONCAT(dfe.calle,' No. Ext. ', dfe.noexterior, ' No. Int. ', dfe.nointerior, ' Col. ',coe.nombre, ', C.P. ', dfe.codigopostal, ', ' ,pse.nombre ) AS emitido_emisor, ")
            .append("cl.nombre AS razonsocial_cliente, cl.rfc AS rfc_cliente, CONCAT(cl.regimenfiscal,' ',rfc.nombre) AS regimenfiscal_cliente, ")
            .append("CONCAT(dfc.calle,' No. Ext. ', dfc.noexterior, ' No. Int. ', dfc.nointerior, ' Col. ',coc.nombre, ', C.P. ', dfc.codigopostal, ', ', poc.nombre, ', ', ec.nombre, ', ' ,psc.nombre ) AS direccion_cliente, ")
            .append("cf.CVE_DOC AS folio, extractValue(cf.XML,'//cfdi:Comprobante/@Version') AS versioncfdi, ")
            .append("extractValue(cf.XML,'//cfdi:Complemento/pago20:Pagos/pago20:Pago/@FormaDePagoP') AS formapago, ")
            .append("extractValue(cf.XML,'//cfdi:Complemento/pago20:Pagos/pago20:Pago/@MonedaP') AS moneda, extractValue(cf.XML,'//cfdi:Complemento/pago20:Pagos/pago20:Pago/@Monto') AS monto, ")
            .append("extractValue(cf.XML,'//cfdi:Complemento/pago20:Pagos/pago20:Pago/@TipoCambioP') AS tipocambio, cf.UUID AS foliofiscal, extractValue(cf.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@SelloCFD') AS sellodigitalcfdi, extractValue(cf.XML,'//cfdi:Comprobante/@NoCertificado') AS numeroseriecertificadosello, '' AS cadenaoriginalcomplemento, ")
            .append("extractValue(cf.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@SelloSAT') AS sellodigitalsat, extractValue(cf.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@FechaTimbrado') AS fechahoracertificacion, extractValue(cf.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@NoCertificadoSAT') AS numeroseriecertificadosat, ")
            .append("extractValue(cf.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@RfcProvCertif') AS rfcpac, cxcd.importe ")
            .append("FROM cuentaporcobrarpago cxcp ")
            .append("LEFT OUTER JOIN cuentaporcobrarpagos cxcps ON cxcp.compania = cxcps.compania AND cxcp.idpagos = cxcps.idpagos ")
            .append("INNER JOIN cfdi cf ON cxcps.compania = cf.compania AND cxcps.uuid = cf.UUID ")
            .append("LEFT OUTER JOIN compania c ON cxcps.compania = c.compania ")
            .append("LEFT OUTER JOIN regimenfiscal rfe ON c.regimenfiscal = rfe.regimen ")
            .append("LEFT OUTER JOIN direccionfiscal dfe ON c.direccion = dfe.direccion ")
            .append("LEFT OUTER JOIN cuentaporcobrardetalle cxcd ON cf.compania = cxcd.compania AND cf.CVE_DOC = cxcd.documento ")
            .append("LEFT OUTER JOIN cliente cl ON cxcp.compania = cl.compania AND cxcp.cliente = cl.cliente ")
            .append("LEFT OUTER JOIN regimenfiscal rfc ON cl.regimenfiscal = rfc.regimen ")
            .append("LEFT OUTER JOIN direccionfiscal dfc ON cl.direccion = dfc.direccion ")
            .append("LEFT OUTER JOIN colonia coc ON dfc.colonia = coc.colonia ")
            .append("LEFT OUTER JOIN poblacion poc ON dfc.poblacion = poc.poblacion ")
            .append("LEFT OUTER JOIN entidadfederativa ec ON dfc.entidadfederativa = ec.entidadfederativa ")
            .append("LEFT OUTER JOIN pais psc ON dfc.pais = psc.pais ")
            .append("LEFT OUTER JOIN colonia coe ON dfe.colonia = coe.colonia ")
            .append("LEFT OUTER JOIN poblacion poe ON dfe.poblacion = poe.poblacion ")
            .append("LEFT OUTER JOIN entidadfederativa ee ON dfe.entidadfederativa = ee.entidadfederativa ")
            .append("LEFT OUTER JOIN pais pse ON dfe.pais = pse.pais ")
            .append("WHERE cxcps.compania = '").append(compania).append("' AND cxcps.uuid = '").append(uuid).append("'");

        datos = ds.collection(new CuentaPorCobrarComprobanteTO(), sql.toString());

        companiaDAO = new CompaniaDAO(compania);
        ds.exists(companiaDAO);
    }
}
