package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import java.util.Date;

public class OrdenSurtidoBitacoraDAO implements DatabaseRecord, java.io.Serializable {
    public Integer id = 0;
    public String compania = "";
    public int flsurtido = 0;
    public int flpedido = 0;
    public Date fechabitacora = new Date(0);
    public String usuario = "";
    public String status = "";

    public OrdenSurtidoBitacoraDAO() {
    }

    public OrdenSurtidoBitacoraDAO(int id) {
        this.id = id;
    }

    @Override
    public String getTable() {
        return "OrdenSurtidoBitacora";
    }

    @Override
    public String getOrder() {
        return "id";
    }

    @Override
    public String getWhere() {
        return "id = "+id;
    }

    @Override
    public String toString() {
        return id+";"+flsurtido+";"+status;
    }
}
