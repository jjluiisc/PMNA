package mx.com.quezada.web.cfdi.imp;

import java.util.ArrayList;
import java.util.List;
import mx.com.quezada.web.cfdi.entity.CartaPorteFiguraTransporteCFD;
import mx.com.quezada.web.cfdi.entity.CartaPorteTipoFiguraTransporteCFD;

public class CartaPorteFiguraTransporteCFDImp implements CartaPorteFiguraTransporteCFD {
    public ArrayList<CartaPorteTipoFiguraTransporteCFD> tiposFigura;

    @Override
    public List getTiposFigura() {
        return tiposFigura;
    }
}
