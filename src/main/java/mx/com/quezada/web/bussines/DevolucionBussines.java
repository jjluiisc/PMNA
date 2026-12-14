package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Fecha;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.entity.DevolucionDetalleDAO;
import mx.com.quezada.web.dao.entity.DevolucionDAO;
import mx.com.quezada.web.dao.entity.KardexProductoDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.util.Constantes;
import com.atcloud.util.Numero;
import com.atcloud.web.WebException;
import java.util.ArrayList;
import java.util.Date;
import mx.com.quezada.web.dao.entity.CompraDetalleDAO;
import mx.com.quezada.web.dao.entity.CuentaPorPagarDAO;
import mx.com.quezada.web.dao.entity.CuentaPorPagarPagoDAO;
import mx.com.quezada.web.dao.entity.MultialmacenDAO;
import mx.com.quezada.web.dao.entity.ProveedorDAO;
import mx.com.quezada.web.dao.entity.RecepcionDAO;
import mx.com.quezada.web.dao.entity.RecepcionDetalleDAO;
import org.apache.log4j.Logger;

public class DevolucionBussines {
    static Logger log = Logger.getLogger(DevolucionBussines.class.getName());

    public DevolucionDAO agregaDevolucion(DatabaseServices ds, String proveedor, String compania, String usuario, String referencia, int flrecepcion, String pasarrecepcion, int almacen) throws Exception {
        int folio = GenericDAO.obtenerSiguienteFolio(ds, compania, Constantes.FOLIO_DEVOLUCION);

        RecepcionDAO recepcionDAO = new RecepcionDAO();
        recepcionDAO.compania = compania;
        recepcionDAO.flrecepcion = flrecepcion;
        if (!ds.exists(recepcionDAO))
            throw new WebException("Esta Recepcion ["+recepcionDAO+"] no existe.");
        
        DevolucionDAO devolucionDAO = new DevolucionDAO();
        devolucionDAO.compania = compania;
        devolucionDAO.fldevolucion = folio;
        devolucionDAO.proveedor = proveedor;
        devolucionDAO.fecreacion = new Date();
        devolucionDAO.status = Constantes.ESTADO_PENDIENTE;
        devolucionDAO.femodificacion = new Date();
        devolucionDAO.usuario = usuario;
        devolucionDAO.referencia = recepcionDAO.referencia;
        devolucionDAO.almacen = recepcionDAO.almacen;

        ds.insert(devolucionDAO);
        
        ArrayList detalles = ds.select(new RecepcionDetalleDAO(), recepcionDAO.getWhere());
        
        if (pasarrecepcion.compareTo("1")==0) {
            for (Object object : detalles) {                
                RecepcionDetalleDAO recepcionDetalleDAO = (RecepcionDetalleDAO)object;
                DevolucionDetalleDAO devolucionDetalleDAO = new DevolucionDetalleDAO();                       
                devolucionDetalleDAO.compania = recepcionDetalleDAO.compania;
                devolucionDetalleDAO.fldevolucion = devolucionDAO.fldevolucion;
                devolucionDetalleDAO.codigo = recepcionDetalleDAO.codigo;
                devolucionDetalleDAO.descripcion = recepcionDetalleDAO.descripcion;
                devolucionDetalleDAO.cantidad = recepcionDetalleDAO.cantidad;
                devolucionDetalleDAO.costo = recepcionDetalleDAO.costo;
                devolucionDetalleDAO.importe = recepcionDetalleDAO.importe;
                devolucionDetalleDAO.prdescuento = recepcionDetalleDAO.prdescuento;
                devolucionDetalleDAO.descuento = recepcionDetalleDAO.descuento;
                devolucionDetalleDAO.prieps = recepcionDetalleDAO.prieps;
                devolucionDetalleDAO.ieps = recepcionDetalleDAO.ieps;
                devolucionDetalleDAO.priva = recepcionDetalleDAO.priva;
                devolucionDetalleDAO.iva = recepcionDetalleDAO.iva;
                devolucionDetalleDAO.total = recepcionDetalleDAO.total;
                
                ds.insert(devolucionDetalleDAO);
            }            
        }
        return devolucionDAO;
    }

    public DevolucionDAO guardaDevolucion(DatabaseServices ds, DevolucionDAO devolucionDAO) throws Exception {
        devolucionDAO.femodificacion = new Date();

        ds.save(devolucionDAO);

        return devolucionDAO;
    }

    public void borraDevolucion(DatabaseServices ds, DevolucionDAO devolucionDAO) throws Exception {
        devolucionDAO.status = Constantes.ESTADO_BORRADO;
        devolucionDAO.femodificacion = new Date();

        ds.update(devolucionDAO, new String[] {"status", "femodificacion", "usuario"});
    }

    public void finalizaDevolucion(DatabaseServices ds, DevolucionDAO devolucionDAO, String usuario) throws Exception {
        try {
            ds.beginTransaction();
            log.debug("Inicia tranzaccion " );
//////////////////////////////////
//////////////////////////////////
            double total = 0.0;
            double totalIva = 0.0;
            double totalSinIva = 0.0;

            ArrayList detalles = ds.select(new DevolucionDetalleDAO(), devolucionDAO.getWhere());
            String compania = devolucionDAO.compania;
            int x = 0;
            for(Object detalle : detalles) {
                log.debug("fldevolucion_" +x+ " : " + devolucionDAO.fldevolucion);
                DevolucionDetalleDAO devolucionDetalleDAO = (DevolucionDetalleDAO)detalle;
                compania = devolucionDetalleDAO.compania;

                ProductoDAO productoDAO = new ProductoDAO(devolucionDetalleDAO.compania, devolucionDetalleDAO.codigo);
                if (!ds.exists(productoDAO))
                    throw new WebException("No existe este Producto ["+productoDAO+"]");

                //Busca almacen de donde sacar la existencia
                MultialmacenDAO multialmacenDAO = new MultialmacenDAO();
                multialmacenDAO.codigo = productoDAO.codigo;
                multialmacenDAO.almacen = devolucionDAO.almacen;
                multialmacenDAO.compania = devolucionDAO.compania;
                if (!ds.exists(multialmacenDAO))
                    throw new WebException("No existe este Almacen ["+multialmacenDAO+"]");            

                if(multialmacenDAO.existencia < devolucionDetalleDAO.cantidad)
                    throw new WebException("La existencia ["+multialmacenDAO.existencia+"] es menor que la cantidad a devolver ["+devolucionDetalleDAO.cantidad+"]");

                String s_existenciaInicial = productoDAO.existencia+"";
                double existenciaInicial = Double.parseDouble(s_existenciaInicial);
                String s_ajuste = devolucionDetalleDAO.cantidad+"";
                double ajuste = Double.parseDouble(s_ajuste);
                double existencia = existenciaInicial - ajuste;

                productoDAO.existencia = existencia;
                productoDAO.feultmovimiento = new Date();

                
                multialmacenDAO.existencia = multialmacenDAO.existencia - devolucionDetalleDAO.cantidad;
                ds.update(multialmacenDAO, new String[] {"existencia"});

                KardexProductoDAO kardexProductoDAO = new KardexProductoDAO();
                kardexProductoDAO.compania = productoDAO.compania;
                kardexProductoDAO.codigo = productoDAO.codigo;
                kardexProductoDAO.id = System.currentTimeMillis();
                kardexProductoDAO.tipomovimiento = "DEV";
                kardexProductoDAO.femovimiento = new Date();
                kardexProductoDAO.existencia = existenciaInicial;
                kardexProductoDAO.cantidad = Math.abs(ajuste);
                kardexProductoDAO.existenciafinal = productoDAO.existencia;
                kardexProductoDAO.referencia = String.valueOf(devolucionDAO.fldevolucion);
                kardexProductoDAO.usuario = usuario;

                log.debug("2.- " + devolucionDetalleDAO.codigo + " existenciaInicial ["+existenciaInicial+"] ajuste ["+ajuste+"] existencia ["+existencia+"] ");
                ds.insert(kardexProductoDAO);
                ds.update(productoDAO, new String[] {"existencia", "feultmovimiento"});

                totalIva += devolucionDetalleDAO.iva;
                totalSinIva += devolucionDetalleDAO.total - devolucionDetalleDAO.iva;
                total += devolucionDetalleDAO.total;

                x++;
            }

            totalIva = Numero.redondea(totalIva);
            totalSinIva = Numero.redondea(totalSinIva);
            total = Numero.redondea(total);

            //
            //
            //
            ////////////////////////////////////////////////////////////////////////
            ProveedorDAO proveedorDAO = new ProveedorDAO(compania, devolucionDAO.proveedor);
            if (!ds.exists(proveedorDAO))
                throw new WebException("No existe este Proveedor ["+proveedorDAO+"].");

            CuentaPorPagarDAO cuentaPorPagarDAO = new CuentaPorPagarDAO(compania, devolucionDAO.proveedor, devolucionDAO.referencia);
            if (!ds.exists(cuentaPorPagarDAO))
                throw new WebException("No existe esta Cuenta por Pagar ["+cuentaPorPagarDAO+"].");

            if (cuentaPorPagarDAO.saldo<=0)
                throw new WebException("Esta Cuenta por Pagar ya se termino de pagar ["+cuentaPorPagarDAO+"] saldo ["+Numero.getMoneda(cuentaPorPagarDAO.saldo)+"].");

            CuentaPorPagarPagoDAO cuentaPorPagarPagoDAO = new CuentaPorPagarPagoDAO();

            Integer idpago = (Integer)ds.aggregate(cuentaPorPagarPagoDAO, "MAX", "idpago", cuentaPorPagarDAO.getWhere());
            if (idpago==null)
                idpago = 0;
            idpago ++;

            cuentaPorPagarPagoDAO.compania = cuentaPorPagarDAO.compania;
            cuentaPorPagarPagoDAO.proveedor = cuentaPorPagarDAO.proveedor;
            cuentaPorPagarPagoDAO.documento = cuentaPorPagarDAO.documento;
            cuentaPorPagarPagoDAO.idpago = idpago;
            cuentaPorPagarPagoDAO.fepago = new Date();
            cuentaPorPagarPagoDAO.saldoinicial = cuentaPorPagarDAO.saldo;
            cuentaPorPagarPagoDAO.pago = Numero.redondea(total);
            cuentaPorPagarPagoDAO.saldo = Numero.redondea(cuentaPorPagarDAO.saldo - total);
            cuentaPorPagarPagoDAO.fecreacion = new Date();
            cuentaPorPagarPagoDAO.usuario = usuario;

            ds.insert(cuentaPorPagarPagoDAO);

            cuentaPorPagarDAO.pagado = Numero.redondea(cuentaPorPagarDAO.pagado + total);
            cuentaPorPagarDAO.saldo = Numero.redondea(cuentaPorPagarDAO.saldo - total);

            ds.update(cuentaPorPagarDAO, new String[] {"pagado", "saldo"});

            proveedorDAO.saldo = Numero.redondea(proveedorDAO.saldo - total);

            ds.update(proveedorDAO, new String[] {"saldo"});
            ////////////////////////////////////////////////////////////////////////

            devolucionDAO.status = Constantes.ESTADO_FINALIZADO;
            devolucionDAO.femodificacion = new Date();

            ds.update(devolucionDAO, new String[] {"status", "femodificacion", "usuario"});
	
//////////////////////////////////
//////////////////////////////////
            log.debug("Confirna tranzaccion " );
            ds.commit();
        } catch(Exception e) {
            log.error(e.getMessage());            
            ds.rollback();
            throw new WebException(e.getMessage());
        }
    }
}
