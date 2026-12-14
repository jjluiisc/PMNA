package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.dao.entity.CuentaPorPagarDAO;
import mx.com.quezada.web.dao.entity.CuentaPorPagarPagoDAO;
import mx.com.quezada.web.dao.entity.ProveedorDAO;
import com.atcloud.util.Fecha;
import com.atcloud.util.Numero;
import com.atcloud.web.WebException;
import java.util.Date;

/**
 *
 * @author joelbecerram
 */
public class CuentaPorPagarBussines {

    public CuentaPorPagarPagoDAO guardaPago(DatabaseServices ds, String compania, String proveedor, String documento,
            String fepago, double pago, String usuario, String metodopago, String referencia) throws Exception {

        ProveedorDAO proveedorDAO = new ProveedorDAO(compania, proveedor);
        if (!ds.exists(proveedorDAO))
            throw new WebException("No existe este Proveedor ["+proveedorDAO+"].");

        CuentaPorPagarDAO cuentaPorPagarDAO = new CuentaPorPagarDAO(compania, proveedor, documento);
        if (!ds.exists(cuentaPorPagarDAO))
            throw new WebException("No existe esta Cuenta por Pagar ["+cuentaPorPagarDAO+"].");

        if (cuentaPorPagarDAO.saldo<=0)
            throw new WebException("Esta Cuenta por Pagar ya se termino de pagar ["+cuentaPorPagarDAO+"] saldo ["+Numero.getMoneda(cuentaPorPagarDAO.saldo)+"].");

        double saldo = Numero.redondea(cuentaPorPagarDAO.saldo - pago);
        if(saldo<0)
            throw new WebException("el pago ["+pago+"] sobrepasa el saldo ["+Numero.getMoneda(cuentaPorPagarDAO.saldo)+"].");
        
        CuentaPorPagarPagoDAO cuentaPorPagarPagoDAO = new CuentaPorPagarPagoDAO();

        Integer idpago = (Integer)ds.aggregate(cuentaPorPagarPagoDAO, "MAX", "idpago", cuentaPorPagarDAO.getWhere());
        if (idpago==null)
            idpago = 0;
        idpago ++;

        cuentaPorPagarPagoDAO.compania = cuentaPorPagarDAO.compania;
        cuentaPorPagarPagoDAO.proveedor = cuentaPorPagarDAO.proveedor;
        cuentaPorPagarPagoDAO.documento = cuentaPorPagarDAO.documento;
        cuentaPorPagarPagoDAO.idpago = idpago;
        cuentaPorPagarPagoDAO.fepago = Fecha.getFecha(fepago);
        cuentaPorPagarPagoDAO.saldoinicial = cuentaPorPagarDAO.saldo;
        cuentaPorPagarPagoDAO.pago = Numero.redondea(pago);
        cuentaPorPagarPagoDAO.saldo = Numero.redondea(cuentaPorPagarDAO.saldo - pago);
        cuentaPorPagarPagoDAO.fecreacion = new Date();
        cuentaPorPagarPagoDAO.usuario = usuario;
        cuentaPorPagarPagoDAO.metodopago = metodopago;
        cuentaPorPagarPagoDAO.referencia = referencia;

        ds.insert(cuentaPorPagarPagoDAO);

        cuentaPorPagarDAO.pagado = Numero.redondea(cuentaPorPagarDAO.pagado + pago);
        cuentaPorPagarDAO.saldo = Numero.redondea(cuentaPorPagarDAO.saldo - pago);

        ds.update(cuentaPorPagarDAO, new String[] {"pagado", "saldo"});

        proveedorDAO.saldo = Numero.redondea(proveedorDAO.saldo - pago);

        ds.update(proveedorDAO, new String[] {"saldo"});

        return cuentaPorPagarPagoDAO;
    }

}
