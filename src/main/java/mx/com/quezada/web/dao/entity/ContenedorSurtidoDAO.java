package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import java.util.Date;

public class ContenedorSurtidoDAO implements DatabaseRecord, java.io.Serializable {
    public String compania = "";
    public int flcontenedor = 0;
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
    public String verificador = "";
    public Date fechainicio = null;
    public Date fechatermino = null;
    public double surtidas = 0.0;
    public double total = 0.0;
    public double verificadas = 0.0;
    public Integer observaciones = 0;

    public ContenedorSurtidoDAO() {
    }

    public ContenedorSurtidoDAO(String compania, int flcontenedor) {
        this.compania = compania;
        this.flcontenedor = flcontenedor;
    }

    @Override
    public String getTable() {
        return "ContenedorSurtido";
    }

    @Override
    public String getOrder() {
        return "compania, flcontenedor";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flcontenedor = "+flcontenedor;
    }

    public String getWherePedido() {
        return "compania = '"+compania+"' AND flpedido = "+flpedido;
    }

    @Override
    public String toString() {
        return compania+";"+flcontenedor;
    }
}