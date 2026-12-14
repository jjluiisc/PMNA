package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;

public class InventarioConteoUbicacionDAO implements DatabaseRecord {
    public int flduinventario = 0;
    public String compania = "";
    public int flinventario = 0;
    public int fldinventario = 0;
    public String codigo = "";
    public String descripcion = "";
    public double costo = 0.0;
    public double existencia = 0.0;    
    public double existencia1 = 0.0;    
    public double existencia2 = 0.0;    
    public double existencia3 = 0.0;    
    public double existenciac = 0.0;    
    public String ubicacion = "";

    public InventarioConteoUbicacionDAO() {
    }

    public InventarioConteoUbicacionDAO(int flduinventario) {
        this.flduinventario = flduinventario;
    }

    @Override
    public String getTable() {
        return "InventarioConteoUbicacion";
    }

    @Override
    public String getOrder() {
        return "flduinventario";
    }

    @Override
    public String getWhere() {
        return "flduinventario = "+flduinventario;
    }    
}
