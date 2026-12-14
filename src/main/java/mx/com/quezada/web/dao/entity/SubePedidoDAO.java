package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import java.util.Date;

public class SubePedidoDAO implements DatabaseRecord, java.io.Serializable {
    public String compania = "";
    public int flsubepedido = 0;
    public String usuario = "";
    public Date fecha = new Date(0);
    public String archivo = "";
    public String clase = "";
    public String tipo = "";
    public String status = "";
    public double tamano = 0.0;
    public byte[] datos = null;
    public Date fechaproceso = null;

    public SubePedidoDAO() {
    }

    public SubePedidoDAO(String compania, int flsubepedido) {
        this.compania = compania;
        this.flsubepedido = flsubepedido;
    }

    @Override
    public String getTable() {
        return "SubePedido";
    }

    @Override
    public String getOrder() {
        return "compania, flsubepedido";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flsubepedido = "+flsubepedido;
    }

    @Override
    public String toString() {
        return compania+";"+flsubepedido+";";
    }
}