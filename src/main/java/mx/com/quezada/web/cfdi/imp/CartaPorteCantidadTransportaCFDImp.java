package mx.com.quezada.web.cfdi.imp;

import mx.com.quezada.web.cfdi.entity.CartaPorteCantidadTransportaCFD;

/**
 *
 * @author joelbecerramiranda
 */
public class CartaPorteCantidadTransportaCFDImp implements CartaPorteCantidadTransportaCFD {
    public String idOrigen;
    public String idDestino;
    public double cantidad;

    @Override
    public String getIDOrigen() {
        return idOrigen;
    }

    @Override
    public String getIDDestino() {
        return idDestino;
    }

    @Override
    public double getCantidad() {
        return cantidad;
    }
}
