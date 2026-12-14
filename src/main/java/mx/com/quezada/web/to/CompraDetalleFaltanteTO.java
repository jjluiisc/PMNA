package mx.com.quezada.web.to;

import java.util.Date;

public class CompraDetalleFaltanteTO implements java.io.Serializable {
    public String compania = "";
    public int flcompra = 0;
    public String proveedor = "";
    public String status = "";
    public Date femodificacion = new Date(0);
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
    public String razonsocialproveedor = "";
    public String linea = "";
    public String descripcionlinea = "";
    public double cantidadrecepcion = 0.0;
    public double cantidadfaltante = 0.0;
    public double importerecepcion = 0.0;
    public double nivelservicio = 0.0;
    public double nivelservicioimporte = 0.0;
}
