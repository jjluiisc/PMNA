package mx.com.quezada.web.collection.surtido;

import com.atcloud.collection.engine.CollectionRecord;

/**
 *
 * @author joelbecerram
 */
public class EquiposVerificacionCollection implements CollectionRecord {
    public String compania = "";
    public String equipo = "";
    public long cuantos = 0;

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT v.compania, v.equipo, COUNT(*) AS cuantos ")
            .append("FROM Verificador v ")
            .append("WHERE ").append(where).append(" ")
            .append("GROUP BY v.compania, v.equipo ")
            .append("ORDER BY v.compania, v.equipo");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "v.compania = '"+compania;
    }
}
