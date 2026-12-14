package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import java.util.Date;

public class PaqueteKardexDAO implements DatabaseRecord, java.io.Serializable {
    public Integer idkardex = 0;
    public String compania = "";
    public Integer idpaquete = 0;
    public String codigo = "";
    public String clavelinea = "";
    public String movimiento = "";
    public Date femovimiento = new Date(0);
    public double importe = 0.0d;
    public String usuario = "";
    public String referencia = "";
    public String activo = "";

    public PaqueteKardexDAO() {
    }

    public PaqueteKardexDAO(int idkardex) {
        this.idkardex = idkardex;
    }

    @Override
    public String getTable() {
        return "PaqueteKardex";
    }

    @Override
    public String getOrder() {
        return "idkardex";
    }

    @Override
    public String getWhere() {
        return "idkardex = "+idkardex;
    }

    @Override
    public String toString() {
        return idkardex+";"+idpaquete+";"+compania+";"+idpaquete+";";
    }
}
