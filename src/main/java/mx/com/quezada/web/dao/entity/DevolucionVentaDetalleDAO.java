
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.web.WebException;
import java.util.ArrayList;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author Usuario
 */
public class DevolucionVentaDetalleDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int flventadevolucion = 0;
    public String documento = "";
    public String codigo = "";
    public String descripcion = "";
    public double cantidad = 0.0d;
    public double precio = 0.0d;
    public double importe = 0.0d;
    public double prdescuento = 0.0d;
    public double descuento = 0.0d;
    public double prieps = 0.0d;
    public double ieps = 0.0d;
    public double priva = 0.0d;
    public double iva = 0.0d;
    public double total = 0.0d;
    public double precioneto = 0.0d;
    public Date femodificacion = null;
    public String clave = "";

    public DevolucionVentaDetalleDAO() {
    }

    public DevolucionVentaDetalleDAO(String compania, int flventadevolucion, String codigo) {
        this.compania = compania;
        this.flventadevolucion = flventadevolucion;
        this.codigo = codigo;
    }

    @Override
    public String getTable() {
        return "DevolucionVentaDetalle";
    }

    @Override
    public String getOrder() {
        return "compania, flventadevolucion, codigo";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flventadevolucion = "+flventadevolucion+" AND codigo = '"+codigo+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND flventadevolucion = "+flventadevolucion;
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND flventadevolucion = "+flventadevolucion+" AND codigo > '"+codigo+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND flventadevolucion = "+flventadevolucion+" AND codigo < '"+codigo+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND flventadevolucion = "+flventadevolucion;
    }

    @Override
    public String getOrderFirst() {
        return "compania, flventadevolucion, codigo";
    }

    @Override
    public String getOrderLast() {
        return "compania, flventadevolucion, codigo DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        flventadevolucion = Integer.parseInt(values[1]);
        codigo = values[2];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        flventadevolucion = Integer.parseInt(values[1]);
        codigo = values[2];
    }

    @Override
    public String toString() {
        return compania+";"+flventadevolucion+";"+codigo;
    }

    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flventadevolucion = Integer.parseInt(json.get("flventadevolucion").toString());
        this.codigo = (String)json.get("codigo");

        boolean existe = ds.exists(this);

        this.descripcion = (String)json.get("descripcion");
        this.clave = (String)json.get("clave");
        this.cantidad = Double.parseDouble(json.get("cantidad").toString());
        
        DevolucionVentaDAO devolucionventaDAOI = new DevolucionVentaDAO();
        devolucionventaDAOI.compania = this.compania;
        devolucionventaDAOI.flventadevolucion = this.flventadevolucion;
        
        if (!ds.exists(devolucionventaDAOI))
            throw new WebException("No existe esta Devolucion Venta ["+devolucionventaDAOI+"].");
        
        Double cantidadvendida = 0.0;
        String sql1 ="SELECT IFNULL(SUM(ma.cantidad),0) AS existencia, ma.precio FROM PedidoDetalle ma INNER JOIN Pedido p ON ma.flpedido = p.flpedido " +
                        "WHERE ma.compania = '"+this.compania+"' AND ma.codigo = '"+this.codigo+"' AND p.documento = '"+devolucionventaDAOI.documento+"'";
        ArrayList<DatabaseRecordEntity> detalles = ds.collection(sql1);
        for (DatabaseRecordEntity record : detalles) {
            this.precio = record.getDouble("precio");
            cantidadvendida = record.getDouble("existencia");
        }
        
        this.documento = devolucionventaDAOI.documento;
        
        if (this.cantidad > cantidadvendida)
            throw new WebException("La cantidad a devolver ["+this.cantidad+"] es mayor a la cantidad vendida ["+cantidadvendida+"] en el documento seleccionado ["+devolucionventaDAOI.documento+"].");
        
        //busco la cantidad que se ha devuelto hasta el momento 
        String sql ="SELECT IFNULL(SUM(ma.cantidad),0) AS existencia FROM devolucionventadetalle ma " +
                        "WHERE ma.compania = '"+this.compania+"' AND ma.codigo = '"+this.codigo+"' AND documento = '"+devolucionventaDAOI.documento+"'";
        double cantidaddevuelta = 0.0d;
        ArrayList<DatabaseRecordEntity> devueltas = ds.collection(sql);
        for (DatabaseRecordEntity record : devueltas) {
            cantidaddevuelta = record.getDouble("existencia");
        }

        double restantes = 0.0d;
        
        //busco la cantidad que se vendio en el documento
        //String sqlI ="SELECT IFNULL(SUM(ma.CANT),0) AS CANT FROM par_factf ma " +
        //                "WHERE ma.compania = '"+this.compania+"' AND ma.CVE_ART = '"+this.codigo+"' AND CVE_DOC = '"+devolucionventaDAOI.documento+"'";
        
        double vendidas = 0.0d;
        ArrayList<DatabaseRecordEntity> cantvendidas = ds.collection(sql1);
        for (DatabaseRecordEntity record : cantvendidas) {
            vendidas = record.getDouble("existencia");
        }
        restantes = vendidas - cantidaddevuelta;
        
        //comparo cantidades
        if (this.cantidad > restantes)
            throw new WebException("La cantidad que se intenta devolver ["+this.cantidad+"] es mayor a la cantidad restante por devolver ["+restantes+"] del documento ["+devolucionventaDAOI.documento+"].");
        
        ProductoDAO productoDAO = new ProductoDAO();
        productoDAO.compania = this.compania;
        productoDAO.codigo = this.codigo;

        if (!ds.exists(productoDAO))
            throw new WebException("No existe este Producto ["+productoDAO+"].");

        //this.costo = productoDAO.costopromedio;
        this.prdescuento = 0.0;
        this.prieps = productoDAO.ieps;
        this.priva = productoDAO.iva;
        this.femodificacion = new Date();

        this.calculaNota();

        if (existe) {
            ds.update(this);
        } else {
            ds.insert(this);
        }
    }

    public void borra(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flventadevolucion = Integer.parseInt(json.get("flventadevolucion").toString());
        this.codigo = (String)json.get("codigo");
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Devolucion Detalle ["+this+"] no existe.");

        ds.delete(this);
    }

    public void calculaNota() {
        cantidad = Numero.redondea2(cantidad);
        precio = Numero.redondea(precio);
        importe = Numero.redondea(precio * cantidad);
        descuento = Numero.redondea(importe * prdescuento);
        ieps = Numero.redondea((importe - descuento) * prieps);
        iva = Numero.redondea((importe - descuento) * priva);
        total = Numero.redondea(importe - descuento + ieps + iva);
        precioneto = cantidad==0 ? 0 : Numero.redondea2(total / cantidad);
    }
}
