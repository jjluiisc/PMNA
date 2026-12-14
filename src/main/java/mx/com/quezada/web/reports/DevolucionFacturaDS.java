/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.reports;

import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.to.DevolucionFacturaDetalleTO;

/**
 *
 * @author Usuario
 */
public class DevolucionFacturaDS extends ReporteadorDS {
    public void getDataDevolucionFactura(DatabaseServices ds, String compania, String uuid) throws Exception {
        StringBuilder sql = new StringBuilder();
        
        sql.append("SELECT dv.compania, c.razonsocial AS razonsocial_emisor, c.rfc AS rfc_emisor, CONCAT(c.regimenfiscal,' ',rfe.nombre) AS regimenfiscal_emisor, ")
            .append("CONCAT(dfe.calle,' No. Ext. ', dfe.noexterior, ' No. Int. ', dfe.nointerior, ' Col. ',coe.nombre, ', C.P. ', dfe.codigopostal, ', ', poe.nombre, ', ', EE.nombre, ', ' ,pse.nombre ) AS direccion_emisor, ")
            .append("CONCAT(dfe.calle,' No. Ext. ', dfe.noexterior, ' No. Int. ', dfe.nointerior, ' Col. ',coe.nombre, ', C.P. ', dfe.codigopostal, ', ' ,pse.nombre ) AS emitido_emisor, ")
            .append("cl.nombre AS razonsocial_cliente, cl.rfc AS rfc_cliente, CONCAT(cl.regimenfiscal,' ',rfc.nombre) AS regimenfiscal_cliente, ")
            .append("CONCAT(dfc.calle,' No. Ext. ', dfc.noexterior, ' No. Int. ', dfc.nointerior, ' Col. ',coc.nombre, ', C.P. ', dfc.codigopostal, ', ', poc.nombre, ', ', ec.nombre, ', ' ,psc.nombre ) AS direccion_cliente, ")
            .append("dv.flventadevolucion AS folio, cf.FECHA_CERT AS fecha, extractValue(cf.XML,'//cfdi:Comprobante/@Version') AS versioncfdi, ")
            .append("CONCAT(extractValue(cf.XML,'//cfdi:Comprobante/@FormaPago'),' Transferencia electronica de fondos') AS formapago, CONCAT(extractValue(cf.XML,'//cfdi:Comprobante/@MetodoPago'),' Pago en una sola exhibicion') AS metodopago, dvd.cantidad, p.claveunidadsat AS unidad, ")
            .append("dvd.codigo AS clave, p.descripcioncorta AS descripcion, dvd.prdescuento AS descuento, dvd.descuento AS importedescuento, dvd.precio, dvd.importe, extractValue(cf.XML,'//cfdi:CfdiRelacionados/cfdi:CfdiRelacionado/@UUID') AS idrelacionado, ")
            .append("dvd.priva AS iva, dvd.iva AS importeiva, (dvd.importe + dvd.iva) AS importepartida, cf.UUID AS foliofiscal, extractValue(cf.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@SelloCFD') AS sellodigitalcfdi, extractValue(cf.XML,'//cfdi:Comprobante/@NoCertificado') AS numeroseriecertificadosello, '' AS cadenaoriginalcomplemento, ")
            .append("extractValue(cf.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@SelloSAT') AS sellodigitalsat, extractValue(cf.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@FechaTimbrado') AS fechahoracertificacion, extractValue(cf.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@NoCertificadoSAT') AS numeroseriecertificadosat, ")
            .append("extractValue(cf.XML,'//cfdi:Complemento/tfd:TimbreFiscalDigital/@RfcProvCertif') AS rfcpac ")
            .append("FROM devolucionventa dv ")
            .append("LEFT OUTER JOIN devolucionventadetalle dvd ON dv.compania = dvd.compania AND dv.flventadevolucion = dvd.flventadevolucion ")
            .append("LEFT OUTER JOIN producto p ON dvd.compania = p.compania AND dvd.codigo = p.codigo ")
            .append("INNER JOIN cfdi cf ON dv.compania = cf.compania AND dv.uuid = cf.UUID ")
            .append("LEFT OUTER JOIN compania c ON dv.compania = c.compania ")
            .append("LEFT OUTER JOIN regimenfiscal rfe ON c.regimenfiscal = rfe.regimen ")
            .append("LEFT OUTER JOIN direccionfiscal dfe ON c.direccion = dfe.direccion ")
            .append("LEFT OUTER JOIN cliente cl ON dv.compania = cl.compania AND dv.cliente = cl.cliente ")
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
            .append("WHERE dv.compania ='").append(compania).append("' AND cf.UUID = '").append(uuid).append("' ");

        datos = ds.collection(new DevolucionFacturaDetalleTO(), sql.toString());

        companiaDAO = new CompaniaDAO(compania);
        ds.exists(companiaDAO);
    }
}
