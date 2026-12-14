package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;

/**
 *
 * @author joelbecerram
 */
public class ClienteDireccionesCollection implements CollectionRecord {
    public String compania = "";
    public String cliente = "";
    public String direccion = "";
    public String calle = "";
    public String noexterior = "";
    public String nointerior = "";
    public String colonia = "";
    public String dscolonia = "";
    public String poblacion = "";
    public String dspoblacion = "";
    public String entidadfederativa = "";
    public String dsentidadfederativa = "";
    public String pais = "";
    public String dspais = "";
    public String codigopostal = "";

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        return "SELECT cd.compania, cd.cliente, d.direccion, d.calle, d.noexterior, d.nointerior, "
            +"d.colonia, c.nombre AS dscolonia, d.poblacion, d.entidadfederativa, d.pais, d.codigopostal, "
            +"pb.nombre AS dspoblacion, e.nombre AS dsentidadfederativa, p.nombre AS dspais "
            +"FROM ClienteDireccion cd "
            +"INNER JOIN Direccion d ON cd.direccion = d.direccion "
            +"LEFT JOIN Colonia c ON d.colonia = c.colonia "
            +"LEFT JOIN Poblacion pb ON d.poblacion = pb.poblacion "
            +"LEFT JOIN EntidadFederativa e ON d.entidadfederativa = e.entidadfederativa  "
            +"LEFT JOIN Pais p ON d.pais = p.pais  "
            +"WHERE "+where;
    }

    @Override
    public String getWhere() {
        return "d.direccion = '"+direccion+"'";
    }
}
