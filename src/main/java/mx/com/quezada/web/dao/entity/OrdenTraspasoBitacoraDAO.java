/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import java.util.Date;

/**
 *
 * @author lenovo
 */
public class OrdenTraspasoBitacoraDAO implements DatabaseRecord, java.io.Serializable {
    public Integer id = 0;
    public String compania = "";
    public int flsurtidotraspaso = 0;
    public int fltraspaso = 0;
    public Date fechabitacora = new Date(0);
    public String usuario = "";
    public String status = "";

    public OrdenTraspasoBitacoraDAO() {
    }

    public OrdenTraspasoBitacoraDAO(int id) {
        this.id = id;
    }

    @Override
    public String getTable() {
        return "OrdenTraspasoBitacora";
    }

    @Override
    public String getOrder() {
        return "id";
    }

    @Override
    public String getWhere() {
        return "id = "+id;
    }

    @Override
    public String toString() {
        return id+";"+flsurtidotraspaso+";"+status;
    }
}
