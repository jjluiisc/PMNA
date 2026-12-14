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
public class PaquetesComprasCollection implements CollectionRecord {
    public String compania = "";
    public String codigo = "";
    public String descripcion = "";
    public int idpaquete = 0;
    public String status = "";
    //public int referencia = 0;

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        return "SELECT '01' AS compania, p.idpaquete, p.codigo, p.descripcion, p.status "
            +"FROM paquetekardex pk "
            +"INNER JOIN paquete p ON pk.idpaquete = p.idpaquete "
            +"WHERE "+where;
    }
    
    @Override
    public String getWhere() {
        return "1 = 1 ";
    }

}
