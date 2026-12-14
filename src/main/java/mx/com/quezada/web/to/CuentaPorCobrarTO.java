
package mx.com.quezada.web.to;

import java.util.Date;

/**
 *
 * @author lenovo
 */
public class CuentaPorCobrarTO {
    public String compania = "";
    public String cliente = "";
    public String documento = "";
    public Date fecha = new Date(0);
    public Date vencimiento = new Date(0);
    public double total = 0.0d;
    public double pagado = 0.0d;
    public double aplicado = 0.0d;
    public double saldo = 0.0d;
    public String razonsocialcliente = "";
}
