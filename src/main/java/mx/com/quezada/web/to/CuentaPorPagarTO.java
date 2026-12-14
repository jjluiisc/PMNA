package mx.com.quezada.web.to;

import java.util.Date;

public class CuentaPorPagarTO {
    public String compania = "";
    public String proveedor = "";
    public String documento = "";
    public Date fedocumento = new Date(0);
    public Date fevencimiento = new Date(0);
    public double total = 0.0d;
    public double pagado = 0.0d;
    public double saldo = 0.0d;
    public String razonsocialproveedor = "";
}
