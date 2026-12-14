package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import java.util.Date;

public class PrePedidoDAO implements DatabaseRecord, java.io.Serializable {
    public String compania = "";
    public int flprepedido = 0;
    public int flsubepedido = 0;
    public String status = "";
    public Date fecha = new Date(0);
    public long tiempo = 0l;
    public String clase = "";
    public String cliente = "";
    public String nombrecliente = "";
    public String clavepais = "";
    public String referencia = "";
    public double prcomision = 0.0;
    public double piezas = 0.0;
    public int almacen = 0;

    public PrePedidoDAO() {
    }

    public PrePedidoDAO(String compania, int flprepedido) {
        this.compania = compania;
        this.flprepedido = flprepedido;
    }

    @Override
    public String getTable() {
        return "PrePedido";
    }

    @Override
    public String getOrder() {
        return "compania, flprepedido";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flprepedido = "+flprepedido;
    }

    @Override
    public String toString() {
        return compania+";"+flprepedido;
    }
}