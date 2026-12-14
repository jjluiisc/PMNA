
package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import java.util.Date;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author BURGU
 */
public class VentaDevolucionDetalleDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int flventadevolucion = 0;
    public String codigo = "";
    public String descripcion = "";
    public String descripcioncorta = "";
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
    public double vendidas = 0.0d;

    public VentaDevolucionDetalleDAO() {
    }

    public VentaDevolucionDetalleDAO(String compania, int flventadevolucion, String codigo) {
        this.compania = compania;
        this.flventadevolucion = flventadevolucion;
        this.codigo = codigo;
    }

    @Override
    public String getTable() {
        return "VentaDevolucionDetalle";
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

    public void calculaNota() {
        cantidad = Numero.redondea2(cantidad);
        precio = Numero.redondea2(precio);
        importe = Numero.redondea(precio * cantidad);
        descuento = Numero.redondea(importe * prdescuento);
        ieps = Numero.redondea((importe - descuento) * prieps);
        iva = Numero.redondea((importe - descuento) * priva);
        total = Numero.redondea(importe - descuento + ieps + iva);
        // Puede llegar a ser cero por las devoluciones
        precioneto = cantidad==0 ? 0 : Numero.redondea2(total / cantidad);
    }

    public void calcula(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        String factura = (String)json.get("factura");
        this.codigo = (String)json.get("codigo");

        ASPELDetalleFacturaDAO aspelDetalleFacturaDAO = new ASPELDetalleFacturaDAO();
        aspelDetalleFacturaDAO.setEmpresa(this.compania);
        aspelDetalleFacturaDAO.CVE_DOC = factura;
        aspelDetalleFacturaDAO.CVE_ART = this.codigo;
        if (!ds.exists(aspelDetalleFacturaDAO))
            throw new WebException("No existe este Detalle en la factura ["+aspelDetalleFacturaDAO+"].");

        Reflector.copyAllFields(aspelDetalleFacturaDAO, this);

        this.cantidad = Double.parseDouble(json.get("cantidad").toString());
        this.vendidas = aspelDetalleFacturaDAO.CANT;
        this.femodificacion = new Date();

        if (this.cantidad > this.vendidas)
            throw new WebException("El numero de piezas a devolver ["+this.cantidad+"] es mayor a la cantidad facturada ["+this.vendidas+"].");

        this.calculaNota();
    }
}
