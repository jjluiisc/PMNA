/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.collection;

import com.atcloud.collection.engine.CollectionRecord;
import java.util.Date;

/**
 *
 * @author Luis
 */
public class InventariosCollection implements CollectionRecord{
    public String compania = "";
    public int flinventario = 0;
    public String descripcion = "";
    public Date feinicio = null;
    public Date fetermino = null;
    public String status = "";
    public String fase = "";
    public Date fefase = null;
    public Date feprimerconteo = null;
    public Date fesegundoconteo = null;
    public Date fetercerconteo = null;

    @Override
    public String getSQL() {
        return getSQL(getWhere());
    }

    @Override
    public String getSQL(String where) {
        return "SELECT compania,flinventario,descripcion,feinicio,fetermino,"
            +"status,fase,fefase,feprimerconteo,fesegundoconteo,fetercerconteo "
            +"FROM Inventario "
            +"WHERE "+where;
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flinventario = "+flinventario;
    }
}
