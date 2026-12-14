package mx.com.quezada.web.cfdi.imp;

import java.util.ArrayList;
import mx.com.quezada.web.cfdi.entity.ComprobantePagosCFD;
import mx.com.quezada.web.cfdi.entity.PagoCFD;

/**
 *
 * @author joelbecerramiranda
 */
public class ComprobantePagosCFDImp implements ComprobantePagosCFD {
    private ArrayList<PagoCFD> pagos;

    public ComprobantePagosCFDImp() {
        pagos = new ArrayList<>();
    }

    public void setPagos(ArrayList<PagoCFD> pagos) {
        this.pagos = pagos;
    }

    @Override
    public ArrayList<PagoCFD> getPagos() {
        return pagos;
    }
}
