
package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Fecha;
import com.atcloud.util.Numero;
import com.atcloud.web.WebException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.CuentaPorCobrarDAO;
import mx.com.quezada.web.dao.entity.CuentaPorCobrarPagoDAO;
import mx.com.quezada.web.dao.entity.CuentaPorCobrarPagosDAO;
import mx.com.quezada.web.dao.entity.SaldoDocumentoDAO;
import mx.com.quezada.web.util.Constantes;


public class CuentaPorCobrarBussines {
    public CuentaPorCobrarPagosDAO guardaPagos(DatabaseServices ds, String compania, String cliente, String formapago, String sfepago, double pago,
            String numoperacion, String rfcemisor, String nombanco, String ctaordenante, String spagod, String usuario) throws Exception {

        ClienteDAO clienteDAO = new ClienteDAO(compania, cliente);
        if (!ds.exists(clienteDAO))
            throw new WebException("No existe este Cliente ["+clienteDAO+"].");

        CuentaPorCobrarPagosDAO cuentaPorCobrarPagosDAO = new CuentaPorCobrarPagosDAO();

        Integer idpagos = (Integer)ds.aggregate(cuentaPorCobrarPagosDAO, "MAX", "idpagos", clienteDAO.getWhere());
        if (idpagos==null)
            idpagos = 0;
        idpagos ++;

        cuentaPorCobrarPagosDAO.compania = compania;
        cuentaPorCobrarPagosDAO.cliente = cliente;
        cuentaPorCobrarPagosDAO.idpagos = idpagos;
        cuentaPorCobrarPagosDAO.fecreacion = new Date();
        cuentaPorCobrarPagosDAO.usuario = usuario;
        cuentaPorCobrarPagosDAO.formapago = formapago;
        cuentaPorCobrarPagosDAO.fepago = Fecha.getFecha(sfepago);
        cuentaPorCobrarPagosDAO.pago = Numero.redondea(pago);
        cuentaPorCobrarPagosDAO.numoperacion = numoperacion;
        cuentaPorCobrarPagosDAO.rfcemisor = rfcemisor;
        cuentaPorCobrarPagosDAO.nombanco = nombanco;
        cuentaPorCobrarPagosDAO.ctaordenante = ctaordenante;
        cuentaPorCobrarPagosDAO.uuid = null;

        ds.insert(cuentaPorCobrarPagosDAO);

        String[] tokens = spagod.split(";");
        for (String token : tokens) {
            String[] tokensd = token.split(",");
            if (tokensd.length<2)
                continue;

            String documento = tokensd[0];
            double pagod = Numero.getDoubleFromString(tokensd[1]);

            CuentaPorCobrarPagoDAO cuentaPorCobrarPagoDAO = guardaPago(ds, cuentaPorCobrarPagosDAO.compania, cuentaPorCobrarPagosDAO.cliente, documento,
                    sfepago, pagod, cuentaPorCobrarPagosDAO.idpagos, usuario);
        }

        return cuentaPorCobrarPagosDAO;
    }

    public ArrayList<CuentaPorCobrarDAO> traspasaCuentaPorCobrar(DatabaseServices ds, String compania, String usuario, String companiadestino) throws Exception {
        ArrayList<CuentaPorCobrarDAO> cuentasPorCobrar = new ArrayList<>();

        ArrayList<CuentaPorCobrarDAO> array = ds.select(new CuentaPorCobrarDAO(), "compania = '"+compania+"'");
        for(CuentaPorCobrarDAO cuentaPorCobrarDAO : array) {
            if (cuentaPorCobrarDAO.saldo > 0) {
                double porPagar = Numero.redondea(cuentaPorCobrarDAO.saldo);

                //
                // Primero saldo la Cuenta por Cobrar en la Compania
                //
                CuentaPorCobrarPagoDAO cuentaPorCobrarPagoDAO = guardaPago(ds, compania, cuentaPorCobrarDAO.cliente, cuentaPorCobrarDAO.documento,
                        Fecha.getFecha(), porPagar, 0, usuario);

                //
                // Luego genero la Cuenta Por Cobrar en la Compania Destino,
                //  con un documento diferente, para indentificar la compania origen
                //
                CuentaPorCobrarDAO nuevaCuentaPorCobrarDAO = gereraCuentaPorCobrar(ds, companiadestino, cuentaPorCobrarDAO.cliente, cuentaPorCobrarDAO.compania+"-"+cuentaPorCobrarDAO.documento, porPagar, usuario);
                cuentasPorCobrar.add(nuevaCuentaPorCobrarDAO);
            }
        }

        return cuentasPorCobrar;
    }

    public CuentaPorCobrarDAO gereraCuentaPorCobrar(DatabaseServices ds, String compania, String cliente,
            String documento, double credito, String usuario) throws Exception {

        // Cliente MOSTRADOR no genera Cuenta por Cobrar
        //if (cliente.compareTo(Constantes.CLIENTE_MOSTRADOR)==0)
        //    throw new WebException("El Cliente MOSTRADOR no puede generar Cuenta por Cobrar.");

        ClienteDAO clienteDAO = new ClienteDAO(compania, cliente);
        if (!ds.exists(clienteDAO))
            throw new WebException("Este Cliente ["+clienteDAO+"] no existe.");
        
        if (clienteDAO.credito.equals("N"))
            throw new WebException("Este Cliente ["+clienteDAO+"] no puede generar Cuenta por Cobrar.");

        clienteDAO.saldo = Numero.redondea(clienteDAO.saldo + credito);
        if (clienteDAO.saldo > clienteDAO.limitecredito) {
            throw new WebException("El Saldo ["+Numero.getMoneda(clienteDAO.saldo)+"] de este Cliente ["
                +clienteDAO+"] ya sobrepaso su L&iacute;mite de Cr&eacute;dito ["
                +Numero.getMoneda(clienteDAO.limitecredito)+"].");
        }

        //ds.update(clienteDAO, new String[] {"saldo"});

        CuentaPorCobrarDAO cuentaPorCobrarDAO = new CuentaPorCobrarDAO(clienteDAO.compania, clienteDAO.cliente, documento);
        cuentaPorCobrarDAO.fecha = Fecha.getFecha(Fecha.getFecha());
        cuentaPorCobrarDAO.vencimiento = Fecha.addDate(cuentaPorCobrarDAO.fecha, Calendar.DATE, clienteDAO.plazo);
        cuentaPorCobrarDAO.total = credito;
        cuentaPorCobrarDAO.pagado = 0.0d;
        cuentaPorCobrarDAO.aplicado = 0.0d;
        cuentaPorCobrarDAO.saldo = credito;
        cuentaPorCobrarDAO.fecreacion = new Date();
        cuentaPorCobrarDAO.usuario = usuario;

        ds.insert(cuentaPorCobrarDAO);

        return cuentaPorCobrarDAO;
    }

    public CuentaPorCobrarPagoDAO guardaPago(DatabaseServices ds, String compania, String cliente, String documento,
            String fepago, double pago, int idpagos, String usuario) throws Exception {

        ClienteDAO clienteDAO = new ClienteDAO(compania, cliente);
        if (!ds.exists(clienteDAO))
            throw new WebException("No existe este Cliente ["+clienteDAO+"].");

        CuentaPorCobrarDAO cuentaPorCobrarDAO = new CuentaPorCobrarDAO(compania, cliente, documento);
        if (!ds.exists(cuentaPorCobrarDAO))
            throw new WebException("No existe esta Cuenta por Cobrar ["+cuentaPorCobrarDAO+"].");

        if (cuentaPorCobrarDAO.saldo<=0)
            throw new WebException("Esta Cuenta por Cobrar ya se termino de pagar ["+cuentaPorCobrarDAO+"] saldo ["+Numero.getMoneda(cuentaPorCobrarDAO.saldo)+"].");

        CuentaPorCobrarPagoDAO cuentaPorCobrarPagoDAO = new CuentaPorCobrarPagoDAO();

        Integer idpago = (Integer)ds.aggregate(cuentaPorCobrarPagoDAO, "MAX", "idpago", cuentaPorCobrarDAO.getWhere());
        if (idpago==null)
            idpago = 0;
        idpago ++;

        //
        // Determina el excedente del pago
        //
        double aplicado = Numero.redondea(pago);
        if (pago > cuentaPorCobrarDAO.saldo) {
            aplicado = Numero.redondea(pago - cuentaPorCobrarDAO.saldo);
        }

        cuentaPorCobrarPagoDAO.compania = cuentaPorCobrarDAO.compania;
        cuentaPorCobrarPagoDAO.cliente = cuentaPorCobrarDAO.cliente;
        cuentaPorCobrarPagoDAO.documento = cuentaPorCobrarDAO.documento;
        cuentaPorCobrarPagoDAO.idpago = idpago;
        cuentaPorCobrarPagoDAO.fepago = Fecha.getFecha(fepago);
        cuentaPorCobrarPagoDAO.saldoinicial = cuentaPorCobrarDAO.saldo;
        cuentaPorCobrarPagoDAO.pago = Numero.redondea(pago);
        cuentaPorCobrarPagoDAO.aplicado = Numero.redondea(aplicado);
        cuentaPorCobrarPagoDAO.saldo = Numero.redondea(cuentaPorCobrarDAO.saldo - aplicado);
        cuentaPorCobrarPagoDAO.fecreacion = new Date();
        cuentaPorCobrarPagoDAO.usuario = usuario;
        cuentaPorCobrarPagoDAO.idpagos = idpagos;
        cuentaPorCobrarPagoDAO.uuid = null;

        ds.insert(cuentaPorCobrarPagoDAO);

        cuentaPorCobrarDAO.pagado = Numero.redondea(cuentaPorCobrarDAO.pagado + pago);
        cuentaPorCobrarDAO.aplicado = Numero.redondea(cuentaPorCobrarDAO.aplicado + aplicado);
        cuentaPorCobrarDAO.saldo = Numero.redondea(cuentaPorCobrarDAO.saldo - aplicado);

        ds.update(cuentaPorCobrarDAO, new String[] {"pagado", "aplicado", "saldo"});

        clienteDAO.saldo = Numero.redondea(clienteDAO.saldo - aplicado);

        ds.update(clienteDAO, new String[] {"saldo"});
        
        SaldoDocumentoDAO saldodocumentoDAO = new SaldoDocumentoDAO();
        saldodocumentoDAO.compania = compania;
        saldodocumentoDAO.cliente = cuentaPorCobrarPagoDAO.cliente;
        saldodocumentoDAO.documento = cuentaPorCobrarPagoDAO.documento;
        saldodocumentoDAO.saldoinicial = cuentaPorCobrarPagoDAO.saldoinicial;
        saldodocumentoDAO.aplicado = cuentaPorCobrarPagoDAO.aplicado;
        saldodocumentoDAO.saldofinal = cuentaPorCobrarPagoDAO.saldo;
        saldodocumentoDAO.saldocliente = clienteDAO.saldo;
        saldodocumentoDAO.motivo = "PAGO";
        saldodocumentoDAO.usuario = usuario;
        saldodocumentoDAO.fecha = new Date();
        
        ds.insert(saldodocumentoDAO);

        return cuentaPorCobrarPagoDAO;
    }
}
