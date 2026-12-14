package mx.com.quezada.web.to;

import java.util.Date;

public class DevolucionDetalleTO implements java.io.Serializable {
    public String compania = "";
    public int fldevolucion = 0;
    public String proveedor = "";
    public String status = "";
    public Date fecreacion = new Date(0);
    public Date femodificacion = new Date(0);
    public String usuario = "";
    public String referencia = "";
    public String codigo = "";
    public double cantidad = 0.0;
    public String descripcion = "";
    public double costo = 0.0;
    public double importe = 0.0;
    public double prdescuento = 0.0;
    public double descuento = 0.0;
    public double priva = 0.0;
    public double iva = 0.0;
    public double total = 0.0;
    public String rfcproveedor = "";
    public String razonsocialproveedor = "";
    public String linea = "";
    public String descripcionlinea = "";
}
