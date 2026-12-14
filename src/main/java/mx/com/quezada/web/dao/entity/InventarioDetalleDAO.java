package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;

public class InventarioDetalleDAO implements DatabaseRecord {
    public Integer fldinventario = 0;
    public String compania = "";
    public int flinventario = 0;
    public String codigo = "";
    public String descripcion = "";
    public double costo = 0.0;
    public String unidadmedida = "";
    public double existencia = 0.0;
    public String ubicacion = "";

    public InventarioDetalleDAO() {
    }

    public InventarioDetalleDAO(int fldinventario) {
        this.fldinventario = fldinventario;
    }

    @Override
    public String getTable() {
        return "InventarioDetalle";
    }

    @Override
    public String getOrder() {
        return "fldinventario";
    }

    @Override
    public String getWhere() {
        return "fldinventario = "+fldinventario;
    }

    @Override
    public String toString() {
        return fldinventario+";"+compania+";"+flinventario;
    }
}
