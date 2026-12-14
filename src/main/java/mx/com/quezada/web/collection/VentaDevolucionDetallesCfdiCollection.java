/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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
public class VentaDevolucionDetallesCfdiCollection implements CollectionRecord, ConceptoCFD {
    public String compania = "";
    public int flventadevolucion = 0;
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
    public double precioneto = 0.0d;
    public Date femodificacion = null;
    public String unidadmedida = "";
    public String claveprodserv = "";

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        return "SELECT vd.compania, vd.flventadevolucion, vd.codigo, vd.descripcion, p.descripcioncorta, vd.cantidad, vd.precio, vd.importe, "
            +"vd.prdescuento, vd.descuento, vd.prieps, vd.ieps, vd.priva, vd.iva, vd.total, vd.precioneto, vd.femodificacion, "
            +"p.unidadmedida, p.claveproductoservicio AS claveprodserv "
            +"FROM DevolucionVentaDetalle vd INNER JOIN Producto p ON p.compania = vd.compania AND p.codigo = vd.codigo "
            +"WHERE "+where;
    }

    @Override
    public String getWhere() {
        return "vd.compania = '"+compania+"' AND vd.flventadevolucion = "+flventadevolucion;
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
