
package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import mx.com.quezada.web.cfdi.entity.DireccionCFD;
import mx.com.quezada.web.cfdi.entity.EntregarEnCFD;

/**
 *
 * @author BURGU
 */
public class DireccionesCollection implements CollectionRecord, DireccionCFD, EntregarEnCFD {
    public String compania = "";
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
        return "SELECT '01' AS compania, d.direccion, d.calle, d.noexterior, d.nointerior, "
            +"d.colonia, c.nombre AS dscolonia, d.poblacion, d.entidadfederativa, d.pais, d.codigopostal, "
            +"pb.nombre AS dspoblacion, e.nombre AS dsentidadfederativa, p.nombre AS dspais "
            +"FROM DireccionFiscal d LEFT JOIN Colonia c ON d.colonia = c.colonia "
            +"LEFT JOIN Poblacion pb ON d.poblacion = pb.poblacion "
            +"LEFT JOIN EntidadFederativa e ON d.entidadfederativa = e.entidadfederativa  "
            +"LEFT JOIN Pais p ON d.pais = p.pais  "
            +"WHERE "+where;
    }

    @Override
    public String getWhere() {
        return "d.compania = '"+compania+"' AND d.dierccion = '"+direccion+"'";
    }

    @Override
    public String getCalle() {
        return calle;
    }

    @Override
    public String getNoExterior() {
        return noexterior;
    }

    @Override
    public String getNoInterior() {
        return nointerior;
    }

    @Override
    public String getColonia() {
        return dscolonia;
    }

    @Override
    public String getMunicipio() {
        return dspoblacion;
    }

    @Override
    public String getEstado() {
        return dsentidadfederativa;
    }

    @Override
    public String getPais() {
        return dspais;
    }

    @Override
    public String getCodigoPostal() {
        return codigopostal;
    }

    @Override
    public String getNombre() {
        return direccion;
    }
}
