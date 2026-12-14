/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import java.util.Date;

/**
 *
 * @author Luis
 */
public class BitacoraFacturacionDAO implements DatabaseRecord, java.io.Serializable {
    
    public Integer id = null;
    public Date fecharegistro = null;
    public String compania = null;
    public String usuario = null;
    public Integer flcontenedor = null;
    public String documentopedidosae = null;
    public Integer flpedido = null;
    public String cliente = null;
    public String tipoProcesoFactura = null;
    public String tipoDetalleFactura = null;
    public Date fechaFactura = null;
    public String serieFactura = null;
    public Integer folioFactura = null;
    public String uuid = null;
    public Date fechaCertificado = null;
    public String status = null;
    public Integer veces = null;
    public String error = null;
    public Integer afectoInventario = null;

    public BitacoraFacturacionDAO() {
    }

    @Override
    public String getTable() {
        return "BitacoraFacturacion";
    }

    @Override
    public String getOrder() {
        return "id";
    }

    @Override
    public String getWhere() {
        return "id = "+ id +" AND compania = '"+compania+"' AND flpedido = "+flpedido;
    }

    @Override
    public String toString() {
        return id+";"+compania+";"+flpedido+";";
    }
    
    public String getCVE_DOC() {
        return serieFactura+""+folioFactura;
    }
}
