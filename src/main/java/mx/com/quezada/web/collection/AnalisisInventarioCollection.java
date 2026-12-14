package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;

/**
 *
 * @author joelbecerram
 */
public class AnalisisInventarioCollection implements CollectionRecord {
    public int fldinventario = 0;
    public int flinventario = 0;
    public String codigo = "";
    public String descripcion = "";
    public double costo = 0.0;
    public double existencia = 0.0;
    public double existencia1 = 0.0;
    public double existencia2 = 0.0;
    public double existencia3 = 0.0;
    public double existenciac = 0.0;
    public double diferencia = 0.0;
    public double valor = 0.0;
    public String status = "";
    public String terminal = "";
    public String ubicacion = "";

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT fldinventario, flinventario, codigo, descripcion, costo, existencia, ")
            .append("existencia1, existencia2, existencia3, existenciac, diferencia, valor, status, terminal, ubicacion ")
            .append("FROM (")
            .append("SELECT c.fldinventario, c.flinventario, c.codigo, c.descripcion, c.costo, c.existencia, ")
            .append("c.existencia1, c.existencia2, c.existencia3, c.existenciac, ")
            .append("ROUND((c.existenciac - c.existencia), 2) AS diferencia, ")
            .append("ROUND(((c.existenciac - c.existencia) * c.costo), 4) AS valor, ")
            .append("c.status, c.terminal, c.compania, ")
            .append("IFNULL(NULLIF((SELECT GROUP_CONCAT(DISTINCT u.ubicacion ORDER BY u.ubicacion SEPARATOR ' ') ")
            .append("FROM InventarioConteoUbicacion u ")
            .append("WHERE u.compania = c.compania AND u.flinventario = c.flinventario AND u.codigo = c.codigo), ''), ")
            .append("IFNULL(d.ubicacion, '')) AS ubicacion ")
            .append("FROM InventarioConteo c ")
            .append("LEFT JOIN InventarioDetalle d ON d.compania = c.compania ")
            .append("AND d.flinventario = c.flinventario AND d.codigo = c.codigo")
            .append(") analisis ")
            .append("WHERE ").append(where).append(" ")
            .append("ORDER BY codigo");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "flinventario = "+flinventario;
    }
}
