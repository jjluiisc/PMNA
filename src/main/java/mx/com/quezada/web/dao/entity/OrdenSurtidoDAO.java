package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import java.util.Date;

public class OrdenSurtidoDAO implements DatabaseRecord, java.io.Serializable {
    public String compania = "";
    public int flsurtido = 0;
    public int flpedido = 0;
    public int florden = 0;
    public String referencia = "";
    public String status = "";
    public Date fechastatus = new Date(0);
    public String documento = "";
    public String usuario = "";
    public Date fecha = new Date(0);
    public long tiempo = 0l;
    public String equipo = "";
    public String surtidor = "";
    public Date fechainicio = null;
    public Date fechatermino = null;
    public double piezas = 0.0;
    public double total = 0.0;
    public double surtidas = 0.0;

    public OrdenSurtidoDAO() {
    }

    public OrdenSurtidoDAO(String compania, int flsurtido) {
        this.compania = compania;
        this.flsurtido = flsurtido;
    }

    @Override
    public String getTable() {
        return "OrdenSurtido";
    }

    @Override
    public String getOrder() {
        return "compania, flsurtido";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flsurtido = "+flsurtido;
    }

    public String getWherePedido() {
        return "compania = '"+compania+"' AND flpedido = "+flpedido;
    }

    @Override
    public String toString() {
        return compania+";"+flsurtido;
    }
}