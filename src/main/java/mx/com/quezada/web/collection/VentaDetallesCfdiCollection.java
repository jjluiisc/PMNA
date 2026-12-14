
package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;
import mx.com.quezada.web.cfdi.entity.ConceptoCFD;
import mx.com.quezada.web.cfdi.entity.InformacionAduaneraCFD;
import mx.gob.sat.sitioInternet.cfd.catalogos.CClaveUnidad;
import mx.gob.sat.sitioInternet.cfd.catalogos.CObjetoImp;

/**
 *
 * @author BURGU
 */
public class VentaDetallesCfdiCollection implements CollectionRecord, ConceptoCFD {
    public String compania = "";
    public String factura = "";
    public String codigo = "";
    public String descripcion = "";
    public String descripcioncorta = "";
    public double cantidad = 0.0d;
    public double precio = 0.0d;
    public double importe = 0.0d;
    public double prdescuento = 0.0d;
    public double descuento = 0.0d;
    public double prieps = 0.0d;
    public double ieps = 0.0d;
    public double priva = 0.0d;
    public double iva = 0.0d;
    public double total = 0.0d;
    public Date femodificacion = null;
    public double costopromedio = 0.0d;
    public double totalcosto = 0.0d;
    public String unidadmedida = "";
    public String claveprodserv = "";

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        return "SELECT fd.compania, fd.CVE_DOC AS factura, fd.CVE_ART AS codigo, fd.DESCR_ART AS descripcion, p.descripcioncorta, fd.CANT AS cantidad, fd.PREC AS precio, fd.TOT_PARTIDA AS importe, "
            +"(fd.DESC1/100) AS prdescuento, ((fd.DESC1/100) * fd.TOT_PARTIDA) AS descuento, (p.ieps/100) AS prieps, (p.ieps * (fd.TOT_PARTIDA * (1 - (fd.DESC1/100)))) AS ieps, (FD.IMPU4 / 100) AS priva, fd.TOTIMP4 AS iva, ((fd.TOT_PARTIDA * (1 - (fd.DESC1/100))) + fd.TOTIMP4) AS total, f.VERSION_SINC AS femodificacion, "
            +"p.costopromedio, (fd.CANT * fd.COST) AS totalcosto, p.unidadmedida, p.claveproductoservicio AS claveprodserv "
            +"FROM PAR_FACTF fd INNER JOIN FACTF f ON fd.compania = f.compania AND fd.CVE_DOC = f.CVE_DOC INNER JOIN Producto p ON p.compania = fd.compania AND p.codigo = fd.CVE_ART "
            +"WHERE "+where;
    }

    @Override
    public String getWhere() {
        return "fd.compania = '"+compania+"' AND fd.factura = "+factura;
    }
    @Override
    public String getNoIdentificacion() {
        return codigo.trim();
    }

    @Override
    public String getDescripcion() {
        return descripcioncorta;
    }

    @Override
    public String getEAN() {
        return null;
    }

    @Override
    public String getSKU() {
        return codigo;
    }

    @Override
    public double getCantidad() {
        return cantidad;
    }

    @Override
    public String getUnidad() {
        return unidadmedida;
    }

    @Override
    public String getClaveProductoServicio() {
        return claveprodserv;
    }

    @Override
    public CClaveUnidad.Enum getClaveUnidad() {
        return CClaveUnidad.EA;
    }

    @Override
    public double getValorUnitario() {
        return precio;
    }

    @Override
    public double getPrIesps() {
        return prieps;
    }

    @Override
    public double getIesps() {
        return ieps;
    }

    @Override
    public double getPrIva() {
        return priva;
    }

    @Override
    public double getIva() {
        return iva;
    }

    @Override
    public double getImporte() {
        return importe;
    }

    @Override
    public double getPrDescuento() {
        return prdescuento;
    }

    @Override
    public double getDescuento() {
        return descuento;
    }

    @Override
    public double getTotal() {
        return total;
    }

    @Override
    public InformacionAduaneraCFD getInformacionAduanera() {
        return null;
    }

    @Override
    public CObjetoImp.Enum getObjetoImp() {
        return priva>0.0d ? CObjetoImp.X_02 : CObjetoImp.X_01;
    }
}
