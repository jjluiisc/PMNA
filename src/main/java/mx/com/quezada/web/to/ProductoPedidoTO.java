package mx.com.quezada.web.to;

import com.atcloud.util.Numero;
import com.atcloud.util.Sorteable;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;

/**
 *
 * @author joelbecerramiranda
 */
public class ProductoPedidoTO extends Sorteable implements Serializable {
    public long agregado = 0l;
    public String compania = "";
    public String codigo = "";
    public String descripcion = "";
    public String linea = "";
    public String unidadmedida = "";
    public Double unidadesempaque = 0.0;
    public Double existencia = 0.0;
    public Double costopromedio = 0.0;
    public Double ultimocosto = 0.0;
    public String status = "";
    public Date modificacion = new Date(0);
    public double totalcosto = 0.0d;
    public double cantidad = 0.0;
    public double preciocliente = 0.0;
    public double precio = 0.0;
    public double importe = 0.0;
    public double prdescuento = 0.0;
    public double descuento = 0.0;
    public double prieps = 0.0;
    public double ieps = 0.0;
    public double priva = 0.0;
    public double iva = 0.0;
    public double total = 0.0;
    public double precioneto = 0.0;
    public int listaprecio = 0;
    public String precioespecial = "";
    public String usuario = "";
    public ArrayList<PromocionTO> promociones;

    public void calculaNota() {
        preciocliente = Numero.redondea(precio * (1.0 - prdescuento));
        costopromedio = Numero.redondea(costopromedio);
        totalcosto = Numero.redondea(costopromedio * cantidad);
        cantidad = Numero.redondea2(cantidad);
        precio = Numero.redondea2(precio);
        importe = Numero.redondea(precio * cantidad);
        descuento = Numero.redondea(importe * prdescuento);
        ieps = Numero.redondea((importe - descuento) * prieps);
        iva = Numero.redondea((importe - descuento) * priva);
        total = Numero.redondea(importe - descuento + ieps + iva);
        precioneto = Numero.redondea2(total / cantidad);
    }

    @Override
    public int compareObject(Sorteable object) {
        long diferencia = agregado - ((ProductoPedidoTO)object).agregado;
        if (diferencia==0)
            return descripcion.compareTo(((ProductoPedidoTO)object).descripcion);
        return diferencia > 0l ? 0 : 1;
    }

    @Override
    public String toString() {
        return codigo+";"+descripcion+";"+cantidad+";"+total;
    }
}
