package mx.com.quezada.web.collection.surtido;

import com.atcloud.collection.engine.CollectionRecord;

/**
 *
 * @author joelbecerram
 */
public class ContenedorSurtidoContenedorCollection implements CollectionRecord {
    public String compania = "";
    public int flcontenedor = 0;
    public String contenedor = "";
    public Long detalles = 0l;
    public Double surtidas = 0.0;
    public Double total = 0.0;
    public Double verificadas = 0.0;

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT csd.compania, csd.flcontenedor, csd.contenedor, COUNT(csd.codigo) AS detalles, ")
            .append("SUM(csd.surtidas) AS surtidas, SUM(csd.total) AS total, SUM(csd.verificadas) AS verificadas ")
            .append("FROM ContenedorSurtidoDetalle csd ")
            .append("WHERE ").append(where).append(" ")
            .append("AND csd.verificadas > 0 ")
            .append("GROUP BY csd.compania, csd.flcontenedor, csd.contenedor ")
            .append("ORDER BY csd.compania, csd.flcontenedor, csd.contenedor");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "csd.compania = '"+compania+"' AND csd.flcontenedor = "+flcontenedor;
    }
}
