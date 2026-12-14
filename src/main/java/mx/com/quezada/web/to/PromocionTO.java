package mx.com.quezada.web.to;

import java.io.Serializable;
import java.util.Date;

public class PromocionTO implements Serializable {
    public String compania = "";
    public int flpromocion = 0;
    public Date fecreacion = null;
    public String status = "";
    public Date femodificacion = null;
    public String codigo = "";
    public String descripcion = "";
    public String usuario = "";
    public Date feiniciovigencia = null;
    public Date fefinvigencia = null;
    public String cliente = "";
    public String nombre = "";
    public String tipo = "";
    public double escala = 0.0d;
    public double precio = 0.0d;
    public double prdescuento = 0.0d;
}
