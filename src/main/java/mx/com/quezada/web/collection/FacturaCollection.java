/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author Usuario
 */
public class FacturaCollection implements CollectionRecord  {
    public String compania = "";
    public int flpedido = 0;
    public String documento = "";
    public int flcontenedor = 0;
    public String cliente = "";
    public String nombrecliente = "";
    public Date fecha = new Date(0);
    public Double piezas = 0.0;
    public Double surtidas = 0.0;
    public Double verificadas = 0.0;
    public Double total = 0.0;
    public int flfactura = 0;
    public String equipo = "";
    public String verificador = "";
    public String uuid = "";

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT cs.compania, cs.flpedido, f.CVE_DOC AS documento, cs.flcontenedor, f.CVE_CLPV AS cliente, cl.nombre AS nombrecliente, cs.fecha, ")
            .append("SUM(csd.piezas) AS piezas, SUM(csd.surtidas) AS surtidas, SUM(csd.verificadas) AS verificadas, SUM(csd.total) AS total, f.flfactura, ")
            .append("cs.equipo, cs.verificador, bf.uuid ")
            .append("FROM factf f ")
            .append("INNER JOIN cliente cl ON f.CVE_CLPV = cl.cliente AND f.compania = cl.compania ")
            .append("INNER JOIN bitacorafacturacion bf ON f.FOLIO = bf.folioFactura AND f.compania = bf.compania ")
            .append("INNER JOIN  ContenedorSurtido cs ON bf.flcontenedor = cs.flcontenedor AND bf.compania = cs.compania ")
            .append("LEFT JOIN ContenedorSurtidoDetalle csd ON cs.compania = csd.compania AND cs.flcontenedor = csd.flcontenedor ")
            .append("WHERE ").append(where).append(" ")
            .append("GROUP BY cs.compania, f.flfactura, cs.flcontenedor, bf.uuid ORDER BY f.CVE_DOC, cs.flcontenedor");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "cs.compania = '"+compania+"' AND cs.flcontenedor = "+flcontenedor;
    }
}
