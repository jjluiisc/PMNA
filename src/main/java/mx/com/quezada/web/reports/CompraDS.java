package mx.com.quezada.web.reports;

import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.to.CompraDetalleFaltanteTO;
import mx.com.quezada.web.to.CompraDetalleTO;

public class CompraDS extends ReporteadorDS {

    public void getDataCompra(DatabaseServices ds, String compania, String flcompra) throws Exception {
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT c.compania, c.flcompra, c.proveedor, c.status, c.fecreacion, c.femodificacion, c.usuario, ")
            .append("cd.codigo, cd.descripcion, cd.cantidad, cd.costo, cd.importe, ")
            .append("cd.prdescuento, cd.descuento, cd.priva, cd.iva, cd.total, ")
            .append("pr.rfc AS rfcproveedor, pr.razonsocial AS razonsocialproveedor, p.clavelinea AS linea, '' AS descripcionlinea ")
            .append("FROM Compra c ")
            .append("INNER JOIN CompraDetalle cd USING (compania, flcompra) ")
            .append("INNER JOIN Proveedor pr USING (compania, proveedor) ")
            .append("INNER JOIN Producto p USING(compania, codigo) ");
            //.append("INNER JOIN Linea l USING (compania, linea) ");
        sql.append("WHERE c.compania = ").append(compania).append(" ")
            .append("AND c.flcompra = ").append(flcompra).append(" ");
        sql.append("ORDER BY c.compania, c.flcompra, p.clavelinea, cd.descripcion");

        datos = ds.collection(new CompraDetalleTO(), sql.toString());

        companiaDAO = new CompaniaDAO(compania);
        ds.exists(companiaDAO);
    }

    public void getDataCompraFaltante(DatabaseServices ds, String compania, String flcompra) throws Exception {
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT c.compania, c.flcompra, c.proveedor, c.femodificacion, c.status, cd.codigo, cd.costo, cd.cantidad, ")
            .append("cd.importe, cd.prdescuento, cd.descuento, cd.priva, cd.iva, cd.total, ")
            .append("COALESCE(rd.cantidad, 0) AS cantidadrecepcion, (cd.cantidad - COALESCE(rd.cantidad, 0)) AS cantidadfaltante, ")
            .append("COALESCE(rd.importe, 0) AS importerecepcion, ")
            .append("(COALESCE(rd.cantidad, 0) / cd.cantidad) AS nivelservicio, ")
            .append("COALESCE((COALESCE(rd.importe, 0) / cd.importe),0) AS nivelservicioimporte, ")
            .append("pr.proveedor, pr.razonsocial AS razonsocialproveedor, p.descripcion, p.clavelinea AS linea, '' AS descripcionlinea ")
            .append("FROM Compra c ")
            .append("INNER JOIN CompraDetalle cd USING (compania, flcompra) ")
            .append("INNER JOIN Proveedor pr USING (compania, proveedor) ")
            .append("INNER JOIN Producto p USING(compania, codigo) ")
            //.append("INNER JOIN Linea l USING (compania, linea) ")
            .append("LEFT JOIN RecepcionDetalle rd USING (compania, flrecepcion, codigo) ");
        sql.append("WHERE c.compania = ").append(compania).append(" ")
            .append("AND c.flcompra = ").append(flcompra).append(" ");
        sql.append("ORDER BY c.compania, c.flcompra, p.clavelinea, p.descripcion");

        datos = ds.collection(new CompraDetalleFaltanteTO(), sql.toString());

        companiaDAO = new CompaniaDAO(compania);
        ds.exists(companiaDAO);
    }
}
