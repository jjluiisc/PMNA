package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author joelbecerram
 */
public class RecepcionesDetalleCollection implements CollectionRecord {
    public String compania = "";
    public int flrecepcion = 0;
    public int flcompra = 0;
    public String proveedor = "";
    public Date fecreacion = null;
    public String status = "";
    public Date femodificacion = null;
    public String usuario = "";
    public String referencia = "";

    public String codigo = "";
    public String descripcion = "";
    public double cantidad = 0.0d;
    public double costo = 0.0d;
    public double importe = 0.0d;
    public double prdescuento = 0.0d;
    public double descuento = 0.0d;
    public double prieps = 0.0d;
    public double ieps = 0.0d;
    public double priva = 0.0d;
    public double iva = 0.0d;
    public double total = 0.0d;

    public String razonsocial = "";

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        return "SELECT r.compania, r.flrecepcion, r.flcompra, r.proveedor, r.fecreacion, r.status, r.femodificacion, r.usuario, r.referencia, "
            +"rd.codigo, rd.descripcion, rd.cantidad, rd.costo, rd.importe, rd.prdescuento, rd.descuento, rd.prieps, rd.ieps, rd.priva, rd.iva, rd.iva, rd.total, "
            +"p.razonsocial "
            +"FROM Recepcion r INNER JOIN RecepcionDetalle rd USING (compania, flrecepcion) "
            +"INNER JOIN Proveedor p USING (compania, proveedor) "
            +"WHERE "+where;
    }

    @Override
    public String getWhere() {
        return "r.compania = '"+compania+"' AND r.flrecepcion = "+flrecepcion;
    }
}
