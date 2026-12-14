package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;

public class OrdenSurtidoDetalleDAO implements DatabaseRecord, java.io.Serializable {
    public String compania = "";
    public int flsurtido = 0;
    public int fldsurtido = 0;
    public String status = "";
    public String codigo = "";
    public String descripcion = "";
    public String ubicacion = "";
    public double piezas = 0.0;
    public double precio = 0.0;
    public double total = 0.0;
    public double surtidas = 0.0;

    public OrdenSurtidoDetalleDAO() {
    }

    public OrdenSurtidoDetalleDAO(String compania, int flsurtido, int fldsurtido) {
        this.compania = compania;
        this.flsurtido = flsurtido;
        this.fldsurtido = fldsurtido;
    }

    @Override
    public String getTable() {
        return "OrdenSurtidoDetalle";
    }

    @Override
    public String getOrder() {
        return "compania, flsurtido, fldsurtido";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flsurtido = "+flsurtido+" AND fldsurtido = "+fldsurtido;
    }

    @Override
    public String toString() {
        return compania+";"+flsurtido+";"+fldsurtido;
    }
}