package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;

public class OrdenSurtidoDetalleCajaDAO implements DatabaseRecord, java.io.Serializable {
    public String compania = "";
    public int flsurtido = 0;
    public int fldsurtido = 0;
    public int flcaja = 0;
    public String status = "";
    public String codigo = "";
    public String descripcion = "";
    public double surtidas = 0.0;

    public OrdenSurtidoDetalleCajaDAO() {
    }

    public OrdenSurtidoDetalleCajaDAO(String compania, int flsurtido, int fldsurtido, int flcaja) {
        this.compania = compania;
        this.flsurtido = flsurtido;
        this.fldsurtido = fldsurtido;
        this.flcaja = flcaja;
    }

    @Override
    public String getTable() {
        return "OrdenSurtidoDetalleCaja";
    }

    @Override
    public String getOrder() {
        return "compania, flsurtido, fldsurtido, flcaja";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flsurtido = "+flsurtido+" AND fldsurtido = "+fldsurtido+" AND flcaja = "+flcaja;
    }

    @Override
    public String toString() {
        return compania+";"+flsurtido+";"+fldsurtido;
    }
}