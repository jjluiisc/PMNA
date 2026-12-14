/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;

/**
 *
 * @author Luis
 */
public class ExistenciasCollection implements CollectionRecord{
    public String compania = "";
    public String codigo = "";
    public String clave = "";
    public String descripcion = "";
    public Double fisica = 0.0;
    public Double reservada = 0.0;
    public Double disponible = 0.0;    

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        return "SELECT P.compania, P.codigo, CA.clave, P.descripcion, IFNULL(P.existencia,0) AS fisica, "
                +"    P.reservada, (IFNULL(P.existencia,0) - P.reservada) AS disponible " 
                +"FROM   Producto P " 
                +"LEFT OUTER JOIN ClaveAlterna CA ON P.codigo = CA.codigo AND P.compania = CA.compania "
                +"WHERE "+where;
    }

    @Override
    public String getWhere() {
        return "P.compania = '"+compania+"' AND P.codigo = '"+codigo+"'";
    }
}
