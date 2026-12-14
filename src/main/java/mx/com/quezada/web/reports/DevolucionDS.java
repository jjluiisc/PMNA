package mx.com.quezada.web.reports;

import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.to.DevolucionDetalleTO;

public class DevolucionDS extends ReporteadorDS {

    public void getDataDevolucion(DatabaseServices ds, String compania, String fldevolucion) throws Exception {
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT d.compania, d.fldevolucion, d.proveedor, d.status, d.fecreacion, d.femodificacion, d.usuario, d.referencia, ")
            .append("dd.codigo, dd.descripcion, dd.cantidad, dd.costo, dd.importe, ")
            .append("dd.prdescuento, dd.descuento, dd.priva, dd.iva, dd.total, ")
            .append("pr.rfc AS rfcproveedor, pr.razonsocial AS razonsocialproveedor, IF(ISNULL(p.clavelinea),'',p.clavelinea) AS linea, '' AS descripcionlinea ")
            .append("FROM Devolucion d ")
            .append("INNER JOIN DevolucionDetalle dd USING (compania, fldevolucion) ")
            .append("INNER JOIN Proveedor pr USING (compania, proveedor) ")
            .append("INNER JOIN Producto p USING(compania, codigo) ");
            //.append("INNER JOIN Linea l USING (compania, linea) ");
        sql.append("WHERE d.compania = ").append(compania).append(" ")
            .append("AND d.fldevolucion = ").append(fldevolucion).append(" ");
        sql.append("ORDER BY d.compania, d.fldevolucion, IF(ISNULL(p.clavelinea),'',p.clavelinea), dd.descripcion");

        datos = ds.collection(new DevolucionDetalleTO(), sql.toString());

        companiaDAO = new CompaniaDAO(compania);
        ds.exists(companiaDAO);
    }
}
