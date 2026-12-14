
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.util.Numero;
import java.util.Date;

/**
 *
 * @author BURGU
 */
public class VentaDevolucionDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int flventadevolucion = 0;
    public String factura = "";
    public Date fecreacion = null;
    public String status = "";
    public Date femodificacion = null;
    public String usuario = "";
    public String cliente = "";
    public String razonsocial = "";
    public String uuid = "";

    public VentaDevolucionDAO() {
    }

    public VentaDevolucionDAO(String compania, int flventadevolucion) {
        this.compania = compania;
        this.flventadevolucion = flventadevolucion;
    }

    @Override
    public String getTable() {
        return "VentaDevolucion";
    }

    @Override
    public String getOrder() {
        return "compania, flventadevolucion";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flventadevolucion = "+flventadevolucion;
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND flventadevolucion > "+flventadevolucion;
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND flventadevolucion < "+flventadevolucion;
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"'";
    }

    @Override
    public String getOrderFirst() {
        return "compania, flventadevolucion";
    }

    @Override
    public String getOrderLast() {
        return "compania, flventadevolucion DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        flventadevolucion = Numero.getIntFromString(values[1]);
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        flventadevolucion = Numero.getIntFromString(values[1]);
    }

    @Override
    public String toString() {
        return compania+";"+flventadevolucion;
    }
}
