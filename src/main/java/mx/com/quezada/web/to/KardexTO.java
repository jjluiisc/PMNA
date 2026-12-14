package mx.com.quezada.web.to;

import java.util.Date;

public class KardexTO implements java.io.Serializable {
    public String compania = "";
    public String codigo = "";
    public String descripcion = "";
    public String linea = "";
    public double costopromedio = 0.0d;
    public double existencia = 0.0d;
    public String tipomovimiento = "";
    public Date femovimiento = new Date(0);
    public double existenciainicial = 0.0;
    public double cantidad = 0.0;
    public double existenciafinal = 0.0;
    public String referencia;
    public String usuario;
    public String descripcionlinea = "";
}
