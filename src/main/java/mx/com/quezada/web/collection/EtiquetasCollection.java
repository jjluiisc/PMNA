package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;

/**
 *
 * @author joelbecerram
 */

public class EtiquetasCollection implements CollectionRecord {
    public String codigo = "";
    public String descripcion = "";
    public double precio = 0.0;
    public String clavelinea = "";
    public String rfid = "";
    public int idpaquete = 0;
    public double existencia = 0.0;
    
    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }
  						                         
    @Override
    public String getSQL(String where) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.codigo, p.descripcion, p.precio, p.clavelinea,  IF(pa.idpaquete IS NULL , 'N', 'S') AS rfid, IF(pa.idpaquete IS NULL, 0, pa.idpaquete) AS idpaquete, p.existencia  ")
            .append("FROM producto p ")
            .append("LEFT   OUTER JOIN paquete pa ON p.codigo = pa.codigo AND p.compania = pa.compania ")
            .append("WHERE p.status = 'A' AND p.clasificacion = 'V' ").append(where).append(" ")
            .append("ORDER BY p.codigo");
        return sql.toString();
    }

    @Override
    public String getWhere() {
        return "codigo = '"+codigo+"' ";
    }
}
