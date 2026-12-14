
package mx.com.quezada.web.reports;

import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.to.DevolucionDetalleTO;
import mx.com.quezada.web.to.OrdenTrabajoTO;

/**
 *
 * @author Usuario
 */
public class OrdenTrabajoDS extends ReporteadorDS {
    public void getDataOrdenTrabajo(DatabaseServices ds, String compania, String flcontenedor) throws Exception {
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT cs.compania, cm.razonsocial, cm.telefono AS telefonocompania, cl.nombre AS nombrecliente, cl.telefono AS telefonocliente, ")
            .append("csd.verificadas, pd.descripcioncorta AS descripcion, cs.flcontenedor, cs.fecha, rs.unidad, rs.placas, su.nombre AS usuario, rs.chofer ")
            .append("FROM contenedorsurtido cs ")
            .append("LEFT OUTER JOIN contenedorsurtidodetalle csd ON cs.compania = csd.compania AND cs.flcontenedor = csd.flcontenedor ")
            .append("LEFT OUTER JOIN pedido p ON cs.compania = p.compania AND cs.flpedido = p.flpedido ")
            .append("LEFT OUTER JOIN producto pd ON csd.compania = pd.compania AND csd.codigo = pd.codigo ")
            .append("LEFT OUTER JOIN cliente cl ON p.compania = cl.compania AND p.cliente = cl.cliente ")
            .append("LEFT OUTER JOIN compania cm ON cs.compania = cm.compania ")
            .append("LEFT OUTER JOIN referenciassurtido rs ON cs.compania = rs.compania AND cs.flsurtido = rs.flsurtido ")
            .append("LEFT OUTER JOIN surtidor su ON cs.compania = su.compania AND cs.usuario = su.surtidor ");
        sql.append("WHERE cs.compania = ").append(compania).append(" ")
            .append("AND cs.flcontenedor = ").append(flcontenedor).append(" ");
        sql.append("ORDER BY pd.descripcioncorta ");

        datos = ds.collection(new OrdenTrabajoTO(), sql.toString());

        companiaDAO = new CompaniaDAO(compania);
        ds.exists(companiaDAO);
    }
}
