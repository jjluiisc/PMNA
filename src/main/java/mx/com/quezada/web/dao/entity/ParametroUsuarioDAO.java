package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;

public class ParametroUsuarioDAO implements DatabaseRecord {
    public String usuario = "";
    public String parametro = "";
    public String valor = "";
    public int activo = 0;

    public ParametroUsuarioDAO() {
    }

    public ParametroUsuarioDAO(String usuario, String parametro) {
        this.usuario = usuario;
        this.parametro = parametro;
    }

    @Override
    public String getTable() {
        return "ParametroUsuario";
    }

    @Override
    public String getWhere() {
        return "usuario = '"+usuario+"' AND parametro = '"+parametro+"'";
    }

    @Override
    public String getOrder() {
        return "usuario, parametro";
    }

    @Override
    public String toString() {
        return usuario+";"+parametro;
    }
}
