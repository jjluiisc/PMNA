package mx.com.quezada.web.reports;

import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.to.RecepcionDetalleTO;

public class RecepcionDS extends ReporteadorDS {

    public void getDataRecepcion(DatabaseServices ds, String compania, String flrecepcion) throws Exception {
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT r.compania, r.flrecepcion, r.proveedor, r.status, r.fecreacion, r.femodificacion, r.usuario, r.referencia, ")
            .append("rd.codigo, rd.descripcion, rd.cantidad, rd.costo, rd.importe, ")
            .append("rd.prdescuento, rd.descuento, rd.priva, rd.iva, rd.total, ")
            .append("pr.rfc AS rfcproveedor, pr.razonsocial AS razonsocialproveedor, p.clavelinea AS linea, '' AS descripcionlinea ")
            .append("FROM Recepcion r ")
            .append("INNER JOIN RecepcionDetalle rd USING (compania, flrecepcion) ")
            .append("INNER JOIN Proveedor pr USING (compania, proveedor) ")
            .append("INNER JOIN Producto p USING(compania, codigo) ");
            //.append("INNER JOIN Linea l USING (compania, linea) ");
        sql.append("WHERE r.compania = ").append(compania).append(" ")
            .append("AND r.flrecepcion = ").append(flrecepcion).append(" ");
        sql.append("ORDER BY r.compania, r.flrecepcion, p.clavelinea, rd.descripcion");

        datos = ds.collection(new RecepcionDetalleTO(), sql.toString());

        companiaDAO = new CompaniaDAO(compania);
        ds.exists(companiaDAO);
    }
}
