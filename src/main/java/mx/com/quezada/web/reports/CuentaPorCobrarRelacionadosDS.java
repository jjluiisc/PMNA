
package mx.com.quezada.web.reports;

import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.to.CuentaPorCobrarRelacionadosTO;

/**
 *
 * @author Usuario
 */
public class CuentaPorCobrarRelacionadosDS extends ReporteadorDS {
    public void getDataComprobanterelacionados(DatabaseServices ds, String compania, String uuid) throws Exception {
        StringBuilder sql = new StringBuilder();
        
        sql.append("SELECT cxcps.compania, cxcr.uuidrelacionado AS idrelacionado, cxcr.moneda AS monedadr, '1' AS equivalenciadr, ") 
            .append("cxcr.numParcialidad AS numparcialidad, ") 
            .append("cxcr.impSaldoAnt as importesaldo_anterior, cxcr.impSaldoInsoluto AS importesaldo_insoluto, '1' AS cantidad, cxcd.unidadmedida AS unidad, cxcd.clave, ") 
            .append("cxcd.descripcion, '0' AS descuento, '0' AS importedescuento, '0' AS precio, '0' AS importe, '0' AS importepartida, cf.FECHA_CERT AS fecha ")
            .append("FROM cuentaporcobrarpagos cxcps ") 
            .append("INNER JOIN cfdi cf ON cxcps.compania = cf.compania AND cxcps.uuid = cf.UUID ") 
            .append("LEFT OUTER JOIN cuentaporcobrarrelacionados cxcr ON cf.compania = cxcr.compania AND cf.CVE_DOC = cxcr.documento ")
            .append("LEFT OUTER JOIN cuentaporcobrardetalle cxcd ON cf.compania = cxcd.compania AND cf.CVE_DOC = cxcd.documento ")
            .append("WHERE cxcps.compania ='").append(compania).append("' AND cxcps.uuid = '").append(uuid).append("' ");

        datos = ds.collection(new CuentaPorCobrarRelacionadosTO(), sql.toString());

        companiaDAO = new CompaniaDAO(compania);
        ds.exists(companiaDAO);
    }
}
