/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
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
 * @author Usuario
 */
public class DetallesCfdiCollection implements CollectionRecord, ConceptoCFD {
    public String compania = "";
    public int flcontenedor = 0;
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
        return "SELECT csd.compania, cs.flcontenedor, csd.codigo, csd.descripcion AS descripcion, p.descripcioncorta, csd.verificadas AS cantidad, pd.preciocliente AS precio, (csd.verificadas * pd.preciocliente) AS importe, pd.prdescuento, (pd.prdescuento * (csd.verificadas * pd.preciocliente)) AS descuento, "
            +"pd.prieps, (pd.prieps * ((csd.verificadas * pd.preciocliente) * (1 - pd.prdescuento))) AS ieps, pd.priva, (pd.priva * ((csd.verificadas * pd.preciocliente) * (1 - pd.prdescuento))) AS iva, (((csd.verificadas * pd.preciocliente) * (1 - pd.prdescuento)) + (pd.prieps * ((csd.verificadas * pd.preciocliente) * (1 - pd.prdescuento))) + (pd.priva * ((csd.verificadas * pd.preciocliente) * (1 - pd.prdescuento)))) AS total, cs.fechatermino AS femodificacion, " 
            +"p.costopromedio, (csd.verificadas * pd.costo) AS totalcosto, p.unidadmedida, p.claveproductoservicio AS claveprodserv "
            +"FROM contenedorsurtidodetalle csd INNER JOIN contenedorsurtido cs ON csd.compania = cs.compania AND csd.flcontenedor = cs.flcontenedor "
            +"INNER JOIN pedidodetalle pd ON cs.compania = pd.compania AND cs.flpedido = pd.flpedido AND csd.codigo = pd.codigo INNER JOIN producto p ON csd.compania = p.compania AND csd.codigo = p.codigo "
            +"WHERE "+where;
    }

    @Override
    public String getWhere() {
        return "csd.compania = '"+compania+"' AND csd.flcontenedor = "+flcontenedor;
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
