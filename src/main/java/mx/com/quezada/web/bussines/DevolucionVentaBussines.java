
package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.web.WebException;
import java.util.ArrayList;
import java.util.Date;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.entity.ASPELDetalleFacturaDAO;
import mx.com.quezada.web.dao.entity.ASPELFacturaDAO;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.CuentaPorCobrarDAO;
import mx.com.quezada.web.dao.entity.CuentaPorPagarDAO;
import mx.com.quezada.web.dao.entity.CuentaPorPagarPagoDAO;
import mx.com.quezada.web.dao.entity.DevolucionDAO;
import mx.com.quezada.web.dao.entity.DevolucionDetalleDAO;
import mx.com.quezada.web.dao.entity.DevolucionVentaDAO;
import mx.com.quezada.web.dao.entity.DevolucionVentaDetalleDAO;
import mx.com.quezada.web.dao.entity.KardexProductoDAO;
import mx.com.quezada.web.dao.entity.MultialmacenDAO;
import mx.com.quezada.web.dao.entity.PaqueteDAO;
import mx.com.quezada.web.dao.entity.PaqueteKardexDAO;
import mx.com.quezada.web.dao.entity.PedidoDetalleDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.dao.entity.ProveedorDAO;
import mx.com.quezada.web.dao.entity.RecepcionDAO;
import mx.com.quezada.web.dao.entity.RecepcionDetalleDAO;
import mx.com.quezada.web.dao.entity.SaldoDocumentoDAO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author Usuario
 */
public class DevolucionVentaBussines {
    static Logger log = Logger.getLogger(DevolucionVentaBussines.class.getName());

    public DevolucionVentaDAO agregaDevolucionVenta(DatabaseServices ds, String cliente, String compania, String usuario, String referencia, String seriedocumento, String documento, String pasardocumento, int almacen, String uuid) throws Exception {
        try {
            int folio = GenericDAO.obtenerSiguienteFolio(ds, compania, Constantes.FOLIO_DEVOLUCION_VENTA);

            String TIP_DOC = "";
            String CVE_DOC = "";
            Integer flfactura = 0;

            ArrayList<DatabaseRecordEntity> factura = ds.collection("SELECT flpedido, documento "
                                +"FROM Pedido where compania = '"+compania+"' AND flpedido = "+seriedocumento+" AND documento = '"+documento+"'");

            for (DatabaseRecordEntity record : factura) {
                //TIP_DOC = record.getString("TIP_DOC");
                CVE_DOC = record.getString("documento");
                flfactura = record.getInt("flpedido");
                break;
            }

            log.debug("Factura encontrada: " + flfactura);

            if (factura.size()==0)
                throw new WebException("No existe esta Factura ["+CVE_DOC+"].");

            DevolucionVentaDAO devolucionventaDAO = new DevolucionVentaDAO();
            devolucionventaDAO.compania = compania;
            devolucionventaDAO.flventadevolucion = folio;
            devolucionventaDAO.cliente = cliente;
            devolucionventaDAO.fecreacion = new Date();
            devolucionventaDAO.status = Constantes.ESTADO_PENDIENTE;
            devolucionventaDAO.femodificacion = new Date();
            devolucionventaDAO.seriedocumento = seriedocumento;
            devolucionventaDAO.documento = documento;
            devolucionventaDAO.usuario = usuario;
            devolucionventaDAO.referencia = "";
            devolucionventaDAO.almacen = 1;
            devolucionventaDAO.uuid = null;

            ds.insert(devolucionventaDAO);

            ArrayList detalles = ds.select(new PedidoDetalleDAO(), "compania = '"+compania+"' AND flpedido = "+flfactura);
        
            int codigos = 0;
            if (pasardocumento.compareTo("1")==0) {
                for (Object object : detalles) {     
                    PedidoDetalleDAO aspeldetallefacturaDAO = (PedidoDetalleDAO)object;
                    DevolucionVentaDetalleDAO devolucionventadetalleDAO = new DevolucionVentaDetalleDAO();                       

                    String sql ="SELECT IFNULL(SUM(ma.cantidad),0) AS existencia FROM devolucionventadetalle ma " +
                        "WHERE ma.compania = '"+compania+"' AND ma.codigo = '"+aspeldetallefacturaDAO.codigo+"' AND documento = '"+documento+"'";

                    double cantidaddevuelta = 0.0d;
                    ArrayList<DatabaseRecordEntity> devueltas = ds.collection(sql);
                    for (DatabaseRecordEntity record : devueltas) {
                        cantidaddevuelta = record.getDouble("existencia");
                    }
                    
                    log.debug("Cantidad Devuelta: "+cantidaddevuelta);

                    double restantes = 0.0d;
                    restantes = aspeldetallefacturaDAO.cantidad - cantidaddevuelta;
                    
                    log.debug("Cantidad Restante: "+restantes);

                    if (restantes > 0.0){
                        devolucionventadetalleDAO.compania = compania;
                        devolucionventadetalleDAO.flventadevolucion = devolucionventaDAO.flventadevolucion;
                        devolucionventadetalleDAO.documento = documento;
                        devolucionventadetalleDAO.codigo = aspeldetallefacturaDAO.codigo;
                        devolucionventadetalleDAO.descripcion = aspeldetallefacturaDAO.descripcion;
                        devolucionventadetalleDAO.cantidad = restantes;
                        devolucionventadetalleDAO.precio = aspeldetallefacturaDAO.precio;
                        devolucionventadetalleDAO.importe = aspeldetallefacturaDAO.precio * aspeldetallefacturaDAO.cantidad;
                        devolucionventadetalleDAO.prdescuento = aspeldetallefacturaDAO.descuento / 100;
                        devolucionventadetalleDAO.descuento = devolucionventadetalleDAO.importe * devolucionventadetalleDAO.prdescuento;
                        devolucionventadetalleDAO.prieps = aspeldetallefacturaDAO.prieps / 100;
                        devolucionventadetalleDAO.ieps = (devolucionventadetalleDAO.importe - devolucionventadetalleDAO.descuento) * devolucionventadetalleDAO.prieps;
                        devolucionventadetalleDAO.priva = aspeldetallefacturaDAO.priva / 100;
                        devolucionventadetalleDAO.iva = (devolucionventadetalleDAO.importe - devolucionventadetalleDAO.descuento) * devolucionventadetalleDAO.priva;
                        devolucionventadetalleDAO.total = (devolucionventadetalleDAO.importe - devolucionventadetalleDAO.descuento) + devolucionventadetalleDAO.iva + devolucionventadetalleDAO.ieps;
                        devolucionventadetalleDAO.femodificacion = new Date();
                        devolucionventadetalleDAO.clave = aspeldetallefacturaDAO.clave;

                        ds.insert(devolucionventadetalleDAO);
                        
                        codigos++;
                    }
                }
                log.debug("Numero de codigos con cantidad por devolver "+codigos);
                
                if (codigos == 0){
                    throw new WebException("No quedan codigos por devolver en este Documento ["+CVE_DOC+"].");
                } 
            }
            
            return devolucionventaDAO;
            
        } catch(Exception e) {
            log.error(e.getMessage());            
            ds.rollback();
            throw new WebException(e.getMessage());
        }
    }

    public DevolucionVentaDAO guardaDevolucionVenta(DatabaseServices ds, DevolucionVentaDAO devolucionventaDAO) throws Exception {
        devolucionventaDAO.femodificacion = new Date();

        ds.save(devolucionventaDAO);
        
        devolucionventaDAO.uuid = null;
        
        ds.update(devolucionventaDAO, new String[] {"uuid"});

        return devolucionventaDAO;
    }

    public void borraDevolucionVenta(DatabaseServices ds, DevolucionVentaDAO devolucionventaDAO) throws Exception {
        devolucionventaDAO.status = Constantes.ESTADO_BORRADO;
        devolucionventaDAO.femodificacion = new Date();

        ds.update(devolucionventaDAO, new String[] {"status", "femodificacion", "usuario"});
    }

    public void finalizaDevolucionVenta(DatabaseServices ds, DevolucionVentaDAO devolucionventaDAO, String usuario) throws Exception {
        try {
            ds.beginTransaction();
            log.debug("Inicia tranzaccion " );
//////////////////////////////////
//////////////////////////////////
            ArrayList detalles = ds.select(new DevolucionVentaDetalleDAO(), devolucionventaDAO.getWhere());
            String compania = devolucionventaDAO.compania;
            int x = 0;
            for(Object detalle : detalles) {
                log.debug("fldevolucionventa_" +x+ " : " + devolucionventaDAO.flventadevolucion);
                DevolucionVentaDetalleDAO devolucionventadetalleDAO = (DevolucionVentaDetalleDAO)detalle;
                
                log.debug("clave" + " : " + devolucionventadetalleDAO.clave);
                
                PaqueteDAO paqueteDAO = new PaqueteDAO();
                paqueteDAO.idpaquete = Integer.parseInt(devolucionventadetalleDAO.clave);

                    if (!ds.exists(paqueteDAO))
                        throw new WebException("No existe este Paquete ["+paqueteDAO+"]");   

                    paqueteDAO.status = Constantes.STATUS_PAQUETE_ALTA;
                    paqueteDAO.femodificacion = new Date();

                    ds.update(paqueteDAO, new String[] {"status","femodificacion"});

                    // Crea paquete karde
                    PaqueteKardexDAO paqueteKardexDAO = new PaqueteKardexDAO();
                    paqueteKardexDAO.compania = paqueteDAO.compania;
                    paqueteKardexDAO.idpaquete = paqueteDAO.idpaquete;
                    paqueteKardexDAO.codigo = paqueteDAO.codigo;
                    paqueteKardexDAO.clavelinea = paqueteDAO.clavelinea;
                    paqueteKardexDAO.movimiento = Constantes.MOVIMIENTO_DEVOLUCION_VENTA; 
                    paqueteKardexDAO.femovimiento = new Date();
                    paqueteKardexDAO.importe = paqueteDAO.precio;
                    paqueteKardexDAO.referencia = devolucionventaDAO.flventadevolucion+"";
                    paqueteKardexDAO.usuario = devolucionventaDAO.usuario;
                    paqueteKardexDAO.activo = "1";

                    ds.insert(paqueteKardexDAO);
            }
            
            //actualizo el status de la devolucion
            devolucionventaDAO.status = Constantes.ESTADO_FINALIZADO;
            devolucionventaDAO.femodificacion = new Date();

            ds.update(devolucionventaDAO, new String[] {"status", "femodificacion"});
            /*
            double total = 0.0;
            double totalIva = 0.0;
            double totalSinIva = 0.0;

            ArrayList detalles = ds.select(new DevolucionVentaDetalleDAO(), devolucionventaDAO.getWhere());
            String compania = devolucionventaDAO.compania;
            int x = 0;
            for(Object detalle : detalles) {
                log.debug("fldevolucionventa_" +x+ " : " + devolucionventaDAO.flventadevolucion);
                DevolucionVentaDetalleDAO devolucionventadetalleDAO = (DevolucionVentaDetalleDAO)detalle;
                compania = devolucionventadetalleDAO.compania;

                //valido la existencia del producto
                ProductoDAO productoDAO = new ProductoDAO(devolucionventadetalleDAO.compania, devolucionventadetalleDAO.codigo);
                if (!ds.exists(productoDAO))
                    throw new WebException("No existe este Producto ["+productoDAO+"]");
                
                log.debug("Tipo de Producto: "+productoDAO.tipoproducto);
                String tipoproducto = productoDAO.tipoproducto;
                
                if (tipoproducto.compareTo("P")==0){
                    //consulto existencias iniciales
                    //total del producto
                    String sql ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                        "WHERE ma.compania = '"+compania+"' AND ma.codigo = '"+productoDAO.codigo+"'";

                    double existenciatotalinicial = 0.0d;
                    ArrayList<DatabaseRecordEntity> multialmacenes = ds.collection(sql);
                    for (DatabaseRecordEntity record : multialmacenes) {
                        existenciatotalinicial = record.getDouble("existencia");
                    }

                    //total del almacen
                    String sql2 ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                        "WHERE ma.compania = '"+compania+"' AND ma.codigo = '"+productoDAO.codigo+"' AND almacen = "+ devolucionventaDAO.almacen +"";

                    double existenciaalmaceninicial = 0.0d;
                    ArrayList<DatabaseRecordEntity> extalm = ds.collection(sql2);
                    for (DatabaseRecordEntity record : extalm) {
                        existenciaalmaceninicial = record.getDouble("existencia");
                    }

                    //consulto existencia del producto en el almacen
                    MultialmacenDAO multialmacenDAO = new MultialmacenDAO();
                    multialmacenDAO.codigo = productoDAO.codigo;
                    multialmacenDAO.almacen = devolucionventaDAO.almacen;
                    multialmacenDAO.compania = devolucionventaDAO.compania;
                    if (!ds.exists(multialmacenDAO)){
                        MultialmacenDAO multialmacenDAO1 = new MultialmacenDAO();
                        multialmacenDAO1.compania = compania;
                        multialmacenDAO1.codigo = productoDAO.codigo;
                        multialmacenDAO1.almacen = devolucionventaDAO.almacen;
                        multialmacenDAO1.existencia = devolucionventadetalleDAO.cantidad;
                        multialmacenDAO1.ubicacion = "Devolucion Cliente";
                        multialmacenDAO1.status = "A";

                        ds.insert(multialmacenDAO1); 
                    } else {
                        multialmacenDAO.existencia = multialmacenDAO.existencia + devolucionventadetalleDAO.cantidad;

                        ds.update(multialmacenDAO, new String[] {"existencia"});
                    }

                    //consulto existencias finales
                    //total del producto
                    String sql3 ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                        "WHERE ma.compania = '"+compania+"' AND ma.codigo = '"+productoDAO.codigo+"'";

                    double existenciatotalfinal = 0.0d;
                    ArrayList<DatabaseRecordEntity> multialmacenes2 = ds.collection(sql3);
                    for (DatabaseRecordEntity record : multialmacenes2) {
                        existenciatotalfinal = record.getDouble("existencia");
                    }

                    //total del almacen
                    String sql4 ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                        "WHERE ma.compania = '"+compania+"' AND ma.codigo = '"+productoDAO.codigo+"' AND almacen = "+ devolucionventaDAO.almacen +"";

                    double existenciaalmacenfinal = 0.0d;
                    ArrayList<DatabaseRecordEntity> extalm2 = ds.collection(sql4);
                    for (DatabaseRecordEntity record : extalm2) {
                        existenciaalmacenfinal = record.getDouble("existencia");
                    }

                    //actualizo la existencia del producto

                    productoDAO.existencia = existenciatotalfinal;
                    productoDAO.modificacion = new Date();

                    ds.update(productoDAO, new String[] {"existencia","modificacion"});

                    //inserto el movimiento en el Kardex
                    KardexProductoDAO kardexProductoDAO = new KardexProductoDAO();
                    kardexProductoDAO.compania = productoDAO.compania;
                    kardexProductoDAO.codigo = productoDAO.codigo;
                    kardexProductoDAO.id = System.currentTimeMillis();
                    kardexProductoDAO.tipomovimiento = "DVC";
                    kardexProductoDAO.femovimiento = new Date();
                    kardexProductoDAO.existencia = existenciatotalinicial;
                    kardexProductoDAO.cantidad = devolucionventadetalleDAO.cantidad;
                    kardexProductoDAO.existenciafinal = existenciatotalfinal;
                    kardexProductoDAO.referencia = devolucionventaDAO.referencia;
                    kardexProductoDAO.usuario = usuario;

                    log.debug("2.- " + devolucionventadetalleDAO.codigo + " existenciaInicial ["+existenciatotalinicial+"] ajuste ["+devolucionventadetalleDAO.cantidad+"] existencia ["+existenciatotalfinal+"] ");
                    ds.insert(kardexProductoDAO);
                }
                
                totalIva += devolucionventadetalleDAO.iva;
                totalSinIva += devolucionventadetalleDAO.total - devolucionventadetalleDAO.iva;
                total += devolucionventadetalleDAO.total;

                x++;
            }

            totalIva = Numero.redondea(totalIva);
            totalSinIva = Numero.redondea(totalSinIva);
            total = Numero.redondea(total);

            ////////////////////////////////////////////////////////////////////////
            //busco el cliente
            ClienteDAO clienteDAO = new ClienteDAO(compania, devolucionventaDAO.cliente);
            if (!ds.exists(clienteDAO))
                throw new WebException("No existe este Cliente ["+clienteDAO+"].");
            
            //busco la cuenta por cobrar asociada a la devolucion
            CuentaPorCobrarDAO cuentaporcobrarDAO = new CuentaPorCobrarDAO(compania, devolucionventaDAO.cliente, devolucionventaDAO.documento);
            if (!ds.exists(cuentaporcobrarDAO))
                throw new WebException("No existe esta Cuenta por Cobrar ["+cuentaporcobrarDAO+"].");

            //verifico el saldo de la cuenta por cobrar
            if (cuentaporcobrarDAO.saldo < total)
                throw new WebException("el saldo a devolver es mayor al saldo restante del documento ["+cuentaporcobrarDAO+"] saldo ["+Numero.getMoneda(cuentaporcobrarDAO.saldo)+"] monto a devolver ["+total+"].");

            //actualizo el saldo de la cuenta por cobrar
            double saldoinicial = 0.0;
            double aplicado = 0.0;
            double saldofinal = 0.0;
            
            saldoinicial = cuentaporcobrarDAO.saldo;
            aplicado = total;
            saldofinal = cuentaporcobrarDAO.saldo - total;
            
            cuentaporcobrarDAO.saldo = cuentaporcobrarDAO.saldo - total;
            
            ds.update(cuentaporcobrarDAO, new String[] {"saldo"});
            
            //actualizo el saldo del cliente
            String sql5 ="SELECT IFNULL(SUM(cl.saldo),0) AS saldo FROM cuentaporcobrar cl " +
                "WHERE cl.compania = '"+compania+"' AND cl.cliente = '"+devolucionventaDAO.cliente+"'";
                
            double saldocliente = 0.0d;
            ArrayList<DatabaseRecordEntity> saldo = ds.collection(sql5);
            for (DatabaseRecordEntity record : saldo) {
                saldocliente = record.getDouble("saldo");
            }
            
            clienteDAO.saldo = saldocliente;
            
            ds.update(clienteDAO, new String[] {"saldo"});

            ////////////////////////////////////////////////////////////////////////

            //actualizo el status de la devolucion
            devolucionventaDAO.status = Constantes.ESTADO_FINALIZADO;
            devolucionventaDAO.femodificacion = new Date();

            ds.update(devolucionventaDAO, new String[] {"status", "femodificacion"});
            
            SaldoDocumentoDAO saldodocumentoDAO = new SaldoDocumentoDAO();
            saldodocumentoDAO.compania = compania;
            saldodocumentoDAO.cliente = devolucionventaDAO.cliente;
            saldodocumentoDAO.documento = devolucionventaDAO.documento;
            saldodocumentoDAO.saldoinicial = saldoinicial;
            saldodocumentoDAO.aplicado = aplicado;
            saldodocumentoDAO.saldofinal = saldofinal;
            saldodocumentoDAO.saldocliente = clienteDAO.saldo;
            saldodocumentoDAO.motivo = "DEVOLUCION";
            saldodocumentoDAO.usuario = usuario;
            saldodocumentoDAO.fecha = new Date();
            
            ds.insert(saldodocumentoDAO);
            
            //actualizo el status de la factura
            //obtengo el folio de la factura 
            String sql6 ="SELECT flfactura FROM FACTF ma " +
                    "WHERE ma.compania = '"+compania+"' AND ma.CVE_DOC = '"+devolucionventaDAO.documento+"'";

            int flfactura = 0;
            ArrayList<DatabaseRecordEntity> foliofactura = ds.collection(sql6);
            for (DatabaseRecordEntity record : foliofactura) {
                flfactura = record.getInt("flfactura");
            }
            
            //busco la factura
            ASPELFacturaDAO aspelfacturaDAO = new ASPELFacturaDAO();
            aspelfacturaDAO.setEmpresa(compania);
            aspelfacturaDAO.FOLIO = flfactura;
            
            if (!ds.exists(aspelfacturaDAO))
                throw new WebException("No existe esta Factura ["+aspelfacturaDAO+"].");
            
            //sumo todas las cantidades devueltas
            
            String sql7 ="SELECT IFNULL(SUM(ma.cantidad),0) AS devueltas FROM DevolucionVentaDetalle ma " +
                    "WHERE ma.compania = '"+compania+"' AND ma.documento = '"+devolucionventaDAO.documento+"'";

            double cantdev = 0.0;
            ArrayList<DatabaseRecordEntity> cantidaddevueltas = ds.collection(sql7);
            for (DatabaseRecordEntity record : cantidaddevueltas) {
                cantdev = record.getDouble("devueltas");
            }
            
            log.debug("Cantidad Devuelta ["+cantdev+"] del Documento ["+devolucionventaDAO.documento+"]");
            
            String sql8 ="SELECT IFNULL(SUM(ma.CANT),0) AS vendidas FROM PAR_FACTF ma " +
                    "WHERE ma.compania = '"+compania+"' AND ma.CVE_DOC = '"+devolucionventaDAO.documento+"'";

            double cantvent = 0.0;
            ArrayList<DatabaseRecordEntity> cantidadvendida = ds.collection(sql8);
            for (DatabaseRecordEntity record : cantidadvendida) {
                cantvent = record.getDouble("vendidas");
            }
            
            log.debug("Cantidad Vendida ["+cantvent+"] del Documento ["+devolucionventaDAO.documento+"]");
            
            if (cantvent == cantdev){
                aspelfacturaDAO.STATUS = "D";
                ds.update(aspelfacturaDAO, new String[] {"STATUS"});
            }
            */
	
//////////////////////////////////
//////////////////////////////////
            log.debug("Confirna transaccion " );
            ds.commit();
        } catch(Exception e) {
            log.error(e.getMessage());            
            ds.rollback();
            throw new WebException(e.getMessage());
        }
    }
}
