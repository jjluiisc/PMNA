package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;

public class ParametroDAO implements DatabaseRecord {
    public String parametro = "";
    public String valor = "";
    public int activo = 0;

    public ParametroDAO() {
    }

    public ParametroDAO(String parametro) {
        this.parametro = parametro;
    }

    @Override
    public String getTable() {
        return "Parametro";
    }

    @Override
    public String getWhere() {
        return "parametro = '"+parametro+"'";
    }

    @Override
    public String getOrder() {
        return "parametro";
    }

    @Override
    public String toString() {
        return parametro;
    }
}
