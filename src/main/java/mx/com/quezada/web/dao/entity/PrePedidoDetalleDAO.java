package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;

public class PrePedidoDetalleDAO implements DatabaseRecord, java.io.Serializable {
    public String compania = "";
    public int flprepedido = 0;
    public String sku = "";
    public String descripcion = "";
    public double piezas = 0.0;
    public double precio = 0.0;
    public double prdescuento = 0.0;
    public double prcomision = 0.0;
    public int flpromocion = 0;
    public String tipopromocion = "";
    public double valorpromocion = 0.0d;

    public PrePedidoDetalleDAO() {
    }

    public PrePedidoDetalleDAO(String compania, int flprepedido, String sku) {
        this.compania = compania;
        this.flprepedido = flprepedido;
        this.sku = sku;
    }

    @Override
    public String getTable() {
        return "PrePedidoDetalle";
    }

    @Override
    public String getOrder() {
        return "compania, flprepedido, sku";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flprepedido = "+flprepedido+" AND sku = '"+sku+"'";
    }

    @Override
    public String toString() {
        return compania+";"+flprepedido+";"+sku;
    }
}