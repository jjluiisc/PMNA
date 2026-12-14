package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import java.util.Date;

public class PedidoBitacoraDAO implements DatabaseRecord, java.io.Serializable {
    public String compania = "";
    public int flpedido = 0;
    public String status = "";
    public Date fechabitacora = new Date(0);
    public String usuario = "";

    public PedidoBitacoraDAO() {
    }

    public PedidoBitacoraDAO(String compania, int flpedido, String status) {
        this.compania = compania;
        this.flpedido = flpedido;
        this.status = status;
    }

    @Override
    public String getTable() {
        return "PedidoBitacora";
    }

    @Override
    public String getOrder() {
        return "compania, flpedido, status";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flpedido = "+flpedido+" AND status = '"+status+"'";
    }

    @Override
    public String toString() {
        return compania+";"+flpedido+";"+status;
    }
}
