package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Fecha;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mx.com.quezada.web.collection.ListaPrecioCollection;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.engine.DatabaseDataSource;
import mx.com.quezada.web.dao.entity.ASPELBitacoraDAO;
import mx.com.quezada.web.dao.entity.ASPELClienteDAO;
import mx.com.quezada.web.dao.entity.ASPELControlDAO;
import mx.com.quezada.web.dao.entity.ASPELCuentaPorCobrarDAO;
import mx.com.quezada.web.dao.entity.ASPELDetalleVentaDAO;
import mx.com.quezada.web.dao.entity.ASPELFoliosDAO;
import mx.com.quezada.web.dao.entity.ASPELMovimientoInventarioDAO;
import mx.com.quezada.web.dao.entity.ASPELObservacionesDocfDAO;
import mx.com.quezada.web.dao.entity.ASPELProductoDAO;
import mx.com.quezada.web.dao.entity.ASPELVentaDAO;
import mx.com.quezada.web.dao.entity.BitacoraFacturacionDAO;
/*import mx.com.quezada.web.dao.entity.ASPELBitacoraDAO;
import mx.com.quezada.web.dao.entity.ASPELClienteDAO;
import mx.com.quezada.web.dao.entity.ASPELControlDAO;
import mx.com.quezada.web.dao.entity.ASPELDetallePedidoDAO;
import mx.com.quezada.web.dao.entity.ASPELFoliosDAO;
import mx.com.quezada.web.dao.entity.ASPELInformacionEnvioDAO;
import mx.com.quezada.web.dao.entity.ASPELObservacionesDocfDAO;
import mx.com.quezada.web.dao.entity.ASPELPedidoDAO;
import mx.com.quezada.web.dao.entity.ASPELProductoDAO;
import mx.com.quezada.web.dao.entity.ASPELVendedorDAO;*/
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.CuentaPorCobrarDAO;
import mx.com.quezada.web.dao.entity.ObservacionesDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDetalleDAO;
import mx.com.quezada.web.dao.entity.PaqueteDAO;
import mx.com.quezada.web.dao.entity.PaqueteKardexDAO;
import mx.com.quezada.web.dao.entity.PedidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.dao.entity.PedidoDetalleDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.to.PromocionTO;
import mx.com.quezada.web.util.Configuracion;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author joelbecerramiranda
 */
public class PedidoBussines {
    static Logger log = Logger.getLogger(PedidoBussines.class);
    private DatabaseServices ds;
    private DatabaseServices dsA;
    private ArrayList surtidos;
    
    public void setDatabaseServices(DatabaseServices ds) {
        this.ds = ds;
    }
    
    public void setDatabaseAspelServices(DatabaseServices dsA) {
        this.dsA = dsA;
    }
    
    public PedidoDAO agregaPedido(DatabaseServices ds, String compania, String vendedor, String cliente, String usuario, double prcomision) throws Exception {
        int folio = GenericDAO.obtenerSiguienteFolio(ds, compania, Constantes.FOLIO_PEDIDO);

        ClienteDAO clienteDAO = new ClienteDAO();
        clienteDAO.compania = compania;
        clienteDAO.cliente = cliente;
        if (!ds.exists(clienteDAO))
            throw new WebException("No existe este Cliente ["+clienteDAO+"]");

        PedidoDAO pedidoDAO = new PedidoDAO();
        pedidoDAO.compania = compania;
        pedidoDAO.flpedido = folio;
        pedidoDAO.flsubepedido = null;
        pedidoDAO.vendedor = vendedor;
        pedidoDAO.cliente = clienteDAO.cliente;
        pedidoDAO.nombrecliente = clienteDAO.nombre;
        pedidoDAO.clavepais = clienteDAO.clavepais;
        pedidoDAO.fecreacion = new Date();
        pedidoDAO.status = Constantes.ESTADO_PENDIENTE;
        pedidoDAO.femodificacion = new Date();
        pedidoDAO.usuario = usuario;
        pedidoDAO.referencia = "";
        pedidoDAO.documento = "";
        pedidoDAO.validacion = Constantes.ESTADO_VALIDACION_PENDIENTE;
        pedidoDAO.observaciones = null;
        pedidoDAO.observacionesprecios = null;
        pedidoDAO.observacionescredito = null;
        pedidoDAO.prcomision = prcomision;
        pedidoDAO.direccion = "";
        pedidoDAO.enlazado = "0";
        pedidoDAO.flbackorder = 0;
        pedidoDAO.almacen = "";
        pedidoDAO.surtidor = "";

        if (pedidoDAO.nombrecliente==null)
            pedidoDAO.nombrecliente = "";

        ds.insert(pedidoDAO);

        PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
        Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
        pedidoBitacoraDAO.status = Constantes.ESTADO_PENDIENTE;
        pedidoBitacoraDAO.fechabitacora = new Date();
        pedidoBitacoraDAO.usuario = usuario;

        ds.insert(pedidoBitacoraDAO);

        return pedidoDAO;
    }

    public PedidoDAO guardaPedido(DatabaseServices ds, PedidoDAO pedidoDAO) throws Exception {
        pedidoDAO.femodificacion = new Date();
        if (pedidoDAO.direccion.isEmpty())
            throw new WebException("Favor de seleccionar una direccion");    
        ds.save(pedidoDAO);

        return pedidoDAO;
    }

    public void reservaExistencias(DatabaseServices ds, PedidoDAO pedidoDAO, double signo) throws Exception {
        ArrayList<PedidoDetalleDAO> detalles = ds.select(new PedidoDetalleDAO(), pedidoDAO.getWhere());
        for(PedidoDetalleDAO pedidoDetalleDAO : detalles) {
            ProductoDAO productoDAO = new ProductoDAO(pedidoDetalleDAO.compania, pedidoDetalleDAO.codigo);
            if (ds.exists(productoDAO)) {
                double reservada = pedidoDetalleDAO.cantidad * signo;
                productoDAO.reservada += reservada;
                productoDAO.modificacion = new Date();

                ds.update(productoDAO, new String[] {"reservada", "modificacion"});
            }
        }
    }

    public void borraPedido(DatabaseServices ds, PedidoDAO pedidoDAO, String usuario) throws Exception {
        pedidoDAO.status = Constantes.ESTADO_BORRADO;
        pedidoDAO.femodificacion = new Date();

        ds.update(pedidoDAO, new String[] {"status", "femodificacion", "usuario"});

        PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
        Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
        pedidoBitacoraDAO.status = Constantes.ESTADO_BORRADO;
        pedidoBitacoraDAO.fechabitacora = new Date();
        pedidoBitacoraDAO.usuario = usuario;

        ds.insert(pedidoBitacoraDAO);
    }

    public void finalizaPedido(DatabaseServices ds, PedidoDAO pedidoDAO, String usuario) throws Exception {
        
        ClienteDAO clienteDAO = new ClienteDAO();
        clienteDAO.compania = pedidoDAO.compania;
        clienteDAO.cliente = pedidoDAO.cliente;
        
        if (!ds.exists(clienteDAO))
            throw new WebException("No existe este Cliente ["+clienteDAO+"]");    
        
        ArrayList detalles = ds.select(new PedidoDetalleDAO(), pedidoDAO.getWhere());
        double total = 0.0d;
        for(Object detalle : detalles) {
            PedidoDetalleDAO pedidoDetalleDAO = (PedidoDetalleDAO)detalle;
            total += pedidoDetalleDAO.total;
        }
        
        //if(total > clienteDAO.limitecredito){
        //    throw new WebException("Excede el limite de credito ["+clienteDAO.limitecredito+"]");    
        //}else{
        
        /////////////
        
        this.ds = ds;
        
        DatabaseDataSource databaseDataSourceAspel = new DatabaseDataSource(pedidoDAO.compania);
        Connection connectionAspel = databaseDataSourceAspel.getConnection();
        DatabaseServices dsAspel = new DatabaseServices(connectionAspel);
        setDatabaseAspelServices(dsAspel);
        
        try {

            dsA.beginTransaction();
            
            facturaPedido(clienteDAO, pedidoDAO, usuario);

            dsA.commit();

        } catch(Exception e) {
            dsA.rollback();
            log.error(e.getMessage(), e);
            throw new WebException("Error al Generar la Factura del Pedido ["+pedidoDAO+"] "+e.getMessage());    
        }
        
        /////////////
            
        
            pedidoDAO.status = Constantes.ESTADO_FINALIZADO;
            pedidoDAO.femodificacion = new Date();

            ds.update(pedidoDAO, new String[] {"status", "femodificacion"});
            
            for(Object detalle : detalles) {
                PedidoDetalleDAO pedidoDetalleDAO = (PedidoDetalleDAO)detalle;
                
                ProductoDAO productoDAO = new ProductoDAO(pedidoDetalleDAO.compania, pedidoDetalleDAO.codigo);
                if (!ds.exists(productoDAO))
                    throw new WebException("No existe este Producto ["+productoDAO+"]");
                
                if(productoDAO.rfid.equals("N")){
                    PaqueteDAO paqueteDAO = new PaqueteDAO();
                    paqueteDAO.idpaquete = Integer.parseInt(pedidoDetalleDAO.clave);

                    if (!ds.exists(paqueteDAO))
                        throw new WebException("No existe este Paquete ["+paqueteDAO+"]");   

                    paqueteDAO.status = Constantes.MOVIMIENTO_VENTA;
                    paqueteDAO.femodificacion = new Date();

                    ds.update(paqueteDAO, new String[] {"status","femodificacion"});

                    // Crea paquete karde
                    PaqueteKardexDAO paqueteKardexDAO = new PaqueteKardexDAO();
                    paqueteKardexDAO.compania = paqueteDAO.compania;
                    paqueteKardexDAO.idpaquete = paqueteDAO.idpaquete;
                    paqueteKardexDAO.codigo = paqueteDAO.codigo;
                    paqueteKardexDAO.clavelinea = paqueteDAO.clavelinea;
                    paqueteKardexDAO.movimiento = Constantes.MOVIMIENTO_VENTA; 
                    paqueteKardexDAO.femovimiento = new Date();
                    paqueteKardexDAO.importe = paqueteDAO.precio;
                    paqueteKardexDAO.referencia = pedidoDAO.flpedido+"";
                    paqueteKardexDAO.usuario = pedidoDAO.usuario;
                    paqueteKardexDAO.activo = "1";

                    ds.insert(paqueteKardexDAO);
                }
            }
            
            /*
            PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
            Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
            pedidoBitacoraDAO.status = Constantes.ESTADO_FINALIZADO;
            pedidoBitacoraDAO.fechabitacora = new Date();
            pedidoBitacoraDAO.usuario = usuario;

            ds.insert(pedidoBitacoraDAO);
            */
        //}
    }

    public ArrayList<MensajeTO> validarPedido(DatabaseServices ds, PedidoDAO pedidoDAO, String usuario) throws Exception {
        ArrayList<MensajeTO> mensajes = new ArrayList<>();
        if (pedidoDAO.status.compareTo(Constantes.ESTADO_FINALIZADO)!=0)
            throw new WebException("Este Pedido ["+pedidoDAO+"] no tiene el estado FI.");
        
        String compania = pedidoDAO.compania;
        
        DatabaseDataSource databaseDataSource = new DatabaseDataSource(compania);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices dsA = new DatabaseServices(connection);
        
        surtidos = new ArrayList();

        //if (pedidoDAO.validacion.compareTo(Constantes.ESTADO_VALIDACION_PENDIENTE)==0
        //        ||pedidoDAO.validacion.compareTo(Constantes.ESTADO_VALIDACION_DETENIDO_PRECIOS)==0) {
        //    if (!validaPedidoPrecios(ds, pedidoDAO, mensajes)) {
        //        pedidoDAO.validacion = Constantes.ESTADO_VALIDACION_DETENIDO_PRECIOS;
        //        ds.update(pedidoDAO, new String[] {"validacion"});
        //        return mensajes;
        //    }
        //    if (!validaPedidoCredito(ds, pedidoDAO, mensajes)) {
        //        pedidoDAO.validacion = Constantes.ESTADO_VALIDACION_DETENIDO_CREDITO;
        //        ds.update(pedidoDAO, new String[] {"validacion"});
        //        return mensajes;
        //    }
        //}
        //if (pedidoDAO.validacion.compareTo(Constantes.ESTADO_VALIDACION_DETENIDO_CREDITO)==0) {
        //    if (!validaPedidoCredito(ds, pedidoDAO, mensajes)) {
        //        pedidoDAO.validacion = Constantes.ESTADO_VALIDACION_DETENIDO_CREDITO;
        //        ds.update(pedidoDAO, new String[] {"validacion"});
        //        return mensajes;
        //    }
        //}

        pedidoDAO.validacion = Constantes.ESTADO_VALIDACION_VALIDADO;
        ds.update(pedidoDAO, new String[] {"validacion"});

        PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
        Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
        pedidoBitacoraDAO.status = Constantes.ESTADO_VALIDACION_VALIDADO;
        pedidoBitacoraDAO.fechabitacora = new Date();
        pedidoBitacoraDAO.usuario = usuario;

        ds.insert(pedidoBitacoraDAO);

        if (pedidoDAO.validacion.compareTo(Constantes.ESTADO_VALIDACION_VALIDADO)==0){
            
            //creaPedidoASPEL(ds, pedidoDAO, usuario);

            String catalogos = Configuracion.getInstance().getProperty(compania+".aspel.catalogos");
            if (catalogos==null)
                catalogos = compania;

            //
            // Obtengo las Ubicaciones de ASPEL de ese Pedido
            //
            HashMap<String, String> ubicacionesA = new HashMap<>();
            ArrayList<DatabaseRecordEntity> arrayU = dsA.collection(
                    "SELECT i.CVE_ART, i.CTRL_ALM FROM PAR_FACTP"+catalogos+" dp "
                    +"INNER JOIN INVE"+catalogos+" i ON dp.CVE_ART = i.CVE_ART "
                    +"WHERE dp.CVE_DOC = '"+pedidoDAO.documento+"'");
            for(DatabaseRecordEntity record : arrayU) {
                String ean = record.getString("CVE_ART");
                String ubicacion = record.getString("CTRL_ALM");
                if (ubicacion==null)
                    ubicacion = "";
                ubicacionesA.put(ean, ubicacion);
            }

            OrdenSurtidoDAO ordenSurtidoDAO = new OrdenSurtidoDAO();
            Reflector.copyAllFields(pedidoDAO, ordenSurtidoDAO);
            ordenSurtidoDAO.flsurtido = GenericDAO.obtenerSiguienteFolio(ds, ordenSurtidoDAO.compania, Constantes.FOLIO_ORDENSURTIDO);
            ordenSurtidoDAO.florden = ordenSurtidoDAO.flsurtido;
            ordenSurtidoDAO.status = Constantes.ESTADO_PENDIENTE;
            ordenSurtidoDAO.fechastatus = new Date();
            ordenSurtidoDAO.usuario = usuario;
            ordenSurtidoDAO.fecha = new Date();
            ordenSurtidoDAO.tiempo = System.currentTimeMillis();
            ordenSurtidoDAO.equipo = pedidoDAO.almacen;
            ordenSurtidoDAO.surtidor = "";
            ordenSurtidoDAO.fechainicio = null;
            ordenSurtidoDAO.fechatermino = null;
            ordenSurtidoDAO.piezas = 0.0;
            ordenSurtidoDAO.total = 0.0;
            ordenSurtidoDAO.surtidas = 0.0;

            ds.insert(ordenSurtidoDAO);

            OrdenSurtidoBitacoraDAO ordenSurtidoBitacoraDAO = new OrdenSurtidoBitacoraDAO();
            Reflector.copyAllFields(ordenSurtidoDAO, ordenSurtidoBitacoraDAO);
            ordenSurtidoBitacoraDAO.id = null;
            ordenSurtidoBitacoraDAO.fechabitacora = new Date();
            ordenSurtidoBitacoraDAO.usuario = usuario;
            ordenSurtidoBitacoraDAO.status = Constantes.ESTADO_PENDIENTE;

            ds.insert(ordenSurtidoBitacoraDAO);

            int fldsurtido = 1;
            ArrayList<PedidoDetalleDAO> detalles = ds.select(new PedidoDetalleDAO(), pedidoDAO.getWhere());
            for(PedidoDetalleDAO pedidoDetalleDAO : detalles) {
                OrdenSurtidoDetalleDAO ordenSurtidoDetalleDAO = new OrdenSurtidoDetalleDAO();
                Reflector.copyAllFields(pedidoDetalleDAO, ordenSurtidoDetalleDAO);

                //
                // Solo Detalles de Surtido con Piezas
                //
                if (pedidoDetalleDAO.cantidad==0.0)
                    continue;

                // Surtimos la cantidad solicitada
                ordenSurtidoDetalleDAO.piezas = pedidoDetalleDAO.cantidad;
                //// Quitamos las piezas facturadas (por los back-orders)
                ////ordenSurtidoDetalleDAO.piezas -= pedidoDetalleDAO.facturadas;

                //
                // Solo Detalles de Surtido con Piezas Positivas
                //
                if (ordenSurtidoDetalleDAO.piezas<=0.0)
                    continue;

                ordenSurtidoDetalleDAO.flsurtido = ordenSurtidoDAO.flsurtido;
                ordenSurtidoDetalleDAO.fldsurtido = fldsurtido++;
                ordenSurtidoDetalleDAO.status = "PE";
                ordenSurtidoDetalleDAO.surtidas = 0.0;
                ordenSurtidoDetalleDAO.total = Numero.redondea(ordenSurtidoDetalleDAO.piezas * ordenSurtidoDetalleDAO.precio);

                String ubicacion = ubicacionesA.get(ordenSurtidoDetalleDAO.codigo);
                if (ubicacion==null)
                    ubicacion = "";

                ordenSurtidoDetalleDAO.ubicacion = ubicacion;

                ds.insert(ordenSurtidoDetalleDAO);

                ordenSurtidoDAO.piezas += ordenSurtidoDetalleDAO.piezas;
                ordenSurtidoDAO.total += ordenSurtidoDetalleDAO.total;
            }

            ds.update(ordenSurtidoDAO, new String[] {"piezas", "total"});

            surtidos.add(ordenSurtidoDAO);
        }
        
        if(surtidos!=null){
            pedidoDAO.status = Constantes.ESTADO_ASIGNADO;
            ds.update(pedidoDAO, new String[] {"status"});

            PedidoBitacoraDAO pedidoBitacoraDAO1 = new PedidoBitacoraDAO();
            Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO1);
            pedidoBitacoraDAO1.status = Constantes.ESTADO_ASIGNADO;
            pedidoBitacoraDAO1.fechabitacora = new Date();
            pedidoBitacoraDAO1.usuario = usuario;
            
            if(!ds.exists(pedidoBitacoraDAO1))
                ds.insert(pedidoBitacoraDAO1);
            else
                ds.update(pedidoBitacoraDAO1, new String[] {"fechabitacora","usuario"});
        }
        
        return mensajes;
    }

    private boolean validaPedidoPrecios(DatabaseServices ds, PedidoDAO pedidoDAO, ArrayList<MensajeTO> mensajes) throws Exception {
        log.debug("Validando Precios del Pedido ["+pedidoDAO+"] ...");

        // Los Pedidos de Clientes especiales no relizan la Validacion de Precios
        //if (pedidoDAO.validarprecios!=null&&pedidoDAO.validarprecios.compareTo("N")==0)
        //    return true;

        ClienteDAO clienteDAO = new ClienteDAO(pedidoDAO.compania, pedidoDAO.cliente);
        if (!ds.exists(clienteDAO))
            throw new WebException("No existe este Cliente ["+clienteDAO+"].");
        if (clienteDAO.listaprecio==null)
            throw new WebException("El Cliente ["+clienteDAO+"] no tiene Lista de Precios.");

        if (clienteDAO.prdescuento==null)
            clienteDAO.prdescuento = 0.0d;
        if (clienteDAO.prdescuento > 1.0)
            clienteDAO.prdescuento = Numero.redondea2(clienteDAO.prdescuento / 100.0);

        boolean ret = true;

        ArrayList<PedidoDetalleDAO> detalles = ds.select(new PedidoDetalleDAO(), pedidoDAO.getWhere());
        for(PedidoDetalleDAO pedidoDetalleDAO : detalles) {
            ProductoDAO productoDAO = new ProductoDAO(pedidoDetalleDAO.compania, pedidoDetalleDAO.codigo);
            if (!ds.exists(productoDAO))
                throw new WebException("No existe este Producto ["+productoDAO+"].");

            //pedidoDetalleDAO.costo = Numero.redondea(productoDAO.ultimocostocalculado);

            pedidoDetalleDAO.precioespecial = "0";
            pedidoDetalleDAO.prdescuentocomercial = clienteDAO.prdescuento;

            // Sin Promocion
            if (pedidoDetalleDAO.flpromocion==0) {

                if (Numero.redondea(pedidoDetalleDAO.prdescuento) > Numero.redondea(clienteDAO.prdescuento)) {
                    String mensaje = "% Descuento ["+Numero.getPorcentaje(pedidoDetalleDAO.prdescuento)
                            +"] mayor en Pedido al % Descuento ["+Numero.getPorcentaje(clienteDAO.prdescuento)+"] del Cliente.";

                    log.debug(mensaje);
                    mensajes.add(new MensajeTO(mensaje, "W"));

                    pedidoDetalleDAO.precioespecial = "1";
                    ret = false;
                }

                ListaPrecioCollection listaPrecioCollection = new ListaPrecioCollection();
                listaPrecioCollection.compania = pedidoDAO.compania;
                listaPrecioCollection.listaprecio = clienteDAO.listaprecio;
                listaPrecioCollection.codigo = pedidoDetalleDAO.codigo;

                ArrayList listasPrecio = ds.collection(listaPrecioCollection, listaPrecioCollection.getSQL());
                if (listasPrecio.isEmpty())
                    throw new WebException("No existe el Precio de este Producto ["+pedidoDetalleDAO.codigo+"] para la Lista de Precios ["+clienteDAO.listaprecio+"].");

                listaPrecioCollection = (ListaPrecioCollection)listasPrecio.get(0);

                pedidoDetalleDAO.preciolista = listaPrecioCollection.precio;

                // El precio del pedido es menor a precio de lista
                if (Numero.redondea(pedidoDetalleDAO.precio) < Numero.redondea(listaPrecioCollection.precio)) {
                    String mensaje = "Precio ["+Numero.getMoneda(pedidoDetalleDAO.precio)
                            +"] menor en Pedido al Precio ["+Numero.getMoneda(listaPrecioCollection.precio)
                            +"] de la Lista de Precio del Cliente.";

                    log.debug(mensaje);
                    mensajes.add(new MensajeTO(mensaje, "W"));

                    pedidoDetalleDAO.precioespecial = "1";
                    ret = false;
                }
                
                // El precio del pedido es mayor al 100 del precio de lista
                if (Numero.redondea(pedidoDetalleDAO.precio) > Numero.redondea(listaPrecioCollection.precio*2)) {
                    String mensaje = "Precio ["+Numero.getMoneda(pedidoDetalleDAO.precio)
                            +"] mayor en Pedido al 100% del Precio ["+Numero.getMoneda(listaPrecioCollection.precio)
                            +"] de la Lista de Precio del Cliente.";

                    log.debug(mensaje);
                    mensajes.add(new MensajeTO(mensaje, "W"));

                    pedidoDetalleDAO.precioespecial = "1";
                    ret = false;
                }

                ds.update(pedidoDetalleDAO, new String[] {"costo", "preciolista", "prdescuentocomercial", "precioespecial"});

            // Con Promocion
            } else {

                ArrayList<PromocionTO> promociones = (ArrayList<PromocionTO>)ds.collection(new PromocionTO(),
                        "SELECT * FROM Promocion WHERE compania = '"+pedidoDetalleDAO.compania
                        +"' AND (cliente IS NULL OR cliente = '"+pedidoDAO.cliente+"') AND codigo = '"+pedidoDetalleDAO.codigo
                        +"' AND status = 'PE' AND feiniciovigencia <= now() AND (fefinvigencia IS NULL OR fefinvigencia >= now()) "
                        +" AND flpromocion = "+pedidoDetalleDAO.flpromocion
                        +" ORDER BY escala DESC");

                if (promociones.isEmpty()) {
                    String mensaje = "La Promocion ["+Numero.getIntNumero(pedidoDetalleDAO.flpromocion)
                            +"] del Tipo ["+pedidoDetalleDAO.tipopromocion+"] con el Valor ["+Numero.redondea(pedidoDetalleDAO.valorpromocion)
                            +"] no existe o ya no esta Vigente.";

                    log.debug(mensaje);
                    mensajes.add(new MensajeTO(mensaje, "W"));

                    pedidoDetalleDAO.precioespecial = "1";
                    ret = false;

                }
                else {

                    PromocionTO promocionTO = promociones.get(0);
                    if (pedidoDetalleDAO.tipopromocion.compareTo(promocionTO.tipo)!=0) {
                        String mensaje = "El Tipo de Promocion del Pedido ["+pedidoDetalleDAO.tipopromocion
                                +"] no es igual al de la Promocion ["+promocionTO.tipo+"].";

                        log.debug(mensaje);
                        mensajes.add(new MensajeTO(mensaje, "W"));

                        pedidoDetalleDAO.precioespecial = "1";
                        ret = false;
                    }
                    else {
                        if (pedidoDetalleDAO.tipopromocion.compareTo("P")==0
                                && Numero.redondea(pedidoDetalleDAO.valorpromocion)!=Numero.redondea(promocionTO.precio)) {
                            String mensaje = "Precio de Promocion del Pedido ["+Numero.getMoneda(pedidoDetalleDAO.valorpromocion)
                                    +"] diferente al Precio ["+Numero.getMoneda(promocionTO.precio)
                                    +"] de la Promocion.";

                            log.debug(mensaje);
                            mensajes.add(new MensajeTO(mensaje, "W"));

                            pedidoDetalleDAO.precioespecial = "1";
                            ret = false;
                        }
                        else if (pedidoDetalleDAO.tipopromocion.compareTo("d")==0
                                && Numero.redondea2(pedidoDetalleDAO.valorpromocion / 100.0d)!=Numero.redondea2(promocionTO.prdescuento)) {
                            String mensaje = "% de Descuento de Promocion del Pedido ["+Numero.getPorcentaje(Numero.redondea2(pedidoDetalleDAO.valorpromocion / 100.0d))
                                    +"] diferente al % de Descuento ["+Numero.getPorcentaje(promocionTO.prdescuento)
                                    +"] de la Promocion.";

                            log.debug(mensaje);
                            mensajes.add(new MensajeTO(mensaje, "W"));

                            pedidoDetalleDAO.precioespecial = "1";
                            ret = false;
                        }
                    }
                }
                // para marcar las partidas que no cumplan con la promicion
                ds.update(pedidoDetalleDAO, new String[] {"precioespecial"});
            }
        }

        return ret;
    }

    private boolean validaPedidoCredito(DatabaseServices ds, PedidoDAO pedidoDAO, ArrayList<MensajeTO> mensajes) throws Exception {
        log.debug("Validando Credito del Pedido ["+pedidoDAO+"] ...");

        ClienteDAO clienteDAO = new ClienteDAO(pedidoDAO.compania, pedidoDAO.cliente);
        if (!ds.exists(clienteDAO))
            throw new WebException("No existe este Cliente ["+clienteDAO+"].");

        // Clientes TOP pasan
        //if (clienteDAO.clasificacion!=null&&clienteDAO.clasificacion.compareTo("T")==0)
        //    return true;

        Double total = (Double)ds.aggregate(new PedidoDetalleDAO(), "SUM", "total", pedidoDAO.getWhere());
        if (total==null) {
            String mensaje = "El total del Pedido ["+pedidoDAO+"] es cero.";

            log.debug(mensaje);
            mensajes.add(new MensajeTO(mensaje, ""));

            return false;
        }

        // Si no tiene saldo sufuciente
        if (total > (clienteDAO.limitecredito - Math.abs(clienteDAO.saldo))) {
            String mensaje = "El Total del Pedido ["+Numero.getMoneda(total)
                    +"] es mayor al Credito Disponible del Cliente ["+Numero.getMoneda(clienteDAO.limitecredito)
                    +" - "+Numero.getMoneda(clienteDAO.saldo)+"].";

            log.debug(mensaje);
            mensajes.add(new MensajeTO(mensaje, "W"));

            return false;
        }

        //
        // Busca documentos vencidos en todas las Companias para este Cliente
        //
        String hoy = Fecha.getFecha();
        ArrayList<ClienteDAO> clientes = ds.select(new ClienteDAO(), "rfc = '"+clienteDAO.rfc+"'");
        for (ClienteDAO clienteDAO1 : clientes) {

            ArrayList<CuentaPorCobrarDAO> documentos = ds.select(new CuentaPorCobrarDAO(), clienteDAO.getWhere()+" AND saldo != 0 AND vencimiento < '"+hoy+"'");
            if (documentos.size()>0) {
                String mensaje = "El Cliente ["+clienteDAO1.toString()+" "+clienteDAO1.nombre
                        +"] tiene ["+documentos.size()+"] documentos con Saldo que estan Vencidos.";

                log.debug(mensaje);
                mensajes.add(new MensajeTO(mensaje, "W"));

                return false;
            }
        }

        return true;
    }

    public void creaPedidoASPEL(DatabaseServices ds, PedidoDAO pedidoDAO, String usuario) throws Exception {
        String empresa = pedidoDAO.compania;
        log.debug("Conectando a base de datos ["+empresa+"] ... ");

        DatabaseDataSource databaseDataSource = new DatabaseDataSource(empresa);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices dsA = new DatabaseServices(connection);

        String catalogos = Configuracion.getInstance().getProperty(empresa+".aspel.catalogos");
        if (catalogos==null)
            catalogos = empresa;
        
    }

    public void regresar(DatabaseServices ds, String compania, String usuario, String registros) throws Exception {
        String[] tokens = registros.split("\\|");
        for (String token : tokens) {
            if (token.isEmpty())
                continue;
            String[] tokensD = token.split(";");
            if (tokensD.length<2)
                continue;

            if (compania.compareTo(tokensD[0])!=0)
                throw new WebException("El numero de Compania de la llave ["+tokens[0]+"] es diferente a la Compania ["+compania+"]");

            String flpedido = tokensD[1];

            PedidoDAO pedidoDAO = new PedidoDAO(compania, Numero.getIntFromString(flpedido));
            if (!ds.exists(pedidoDAO))
                throw new WebException("Este Pedido no existe ["+pedidoDAO+"]");

            if (pedidoDAO.status.compareTo("FI")!=0)
                throw new WebException("Este Pedido ["+pedidoDAO+"] no esta con estado FI.");

            pedidoDAO.status = Constantes.ESTADO_PENDIENTE;
            pedidoDAO.femodificacion = new Date();
            pedidoDAO.validacion = Constantes.ESTADO_VALIDACION_PENDIENTE;
            ds.update(pedidoDAO, new String[] {"status", "femodificacion", "validacion"});

            PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
            Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
            pedidoBitacoraDAO.status = Constantes.ESTADO_PENDIENTE;
            pedidoBitacoraDAO.fechabitacora = new Date();
            pedidoBitacoraDAO.usuario = usuario;

            ds.update(pedidoBitacoraDAO);

            // Borro la bitacora del siguiente estado, para que el regreso al estado ESTADO_PENDIENTE sea coherente
            pedidoBitacoraDAO.status = Constantes.ESTADO_VALIDACION_VALIDADO;
            ds.delete(pedidoBitacoraDAO);
            pedidoBitacoraDAO.status = Constantes.ESTADO_FINALIZADO;
            ds.delete(pedidoBitacoraDAO);

            // Regresa las Existencias Reservadas
            reservaExistencias(ds, pedidoDAO, -1.0);

            // Si ya genero pedido en ASPEL, faltaria cancelar el pedido en ASPEL
            if (pedidoDAO.documento!=null&&!pedidoDAO.documento.isEmpty()) {
                cancelarPedidoASPEL(ds, pedidoDAO);
            }
        }
    }

    public void cancelar(DatabaseServices ds, String compania, String usuario, String registros) throws Exception {
        String[] tokens = registros.split("\\|");
        for (String token : tokens) {
            if (token.isEmpty())
                continue;
            String[] tokensD = token.split(";");
            if (tokensD.length<2)
                continue;

            if (compania.compareTo(tokensD[0])!=0)
                throw new WebException("El numero de Compania de la llave ["+tokens[0]+"] es diferente a la Compania ["+compania+"]");

            String flpedido = tokensD[1];

            PedidoDAO pedidoDAO = new PedidoDAO(compania, Numero.getIntFromString(flpedido));
            if (!ds.exists(pedidoDAO))
                throw new WebException("Este Pedido no existe ["+pedidoDAO+"]");

            if (pedidoDAO.status.compareTo("FI")!=0)
                throw new WebException("Este Pedido ["+pedidoDAO+"] no esta con estado FI.");

            pedidoDAO.status = Constantes.ESTADO_CANCELADO;
            pedidoDAO.femodificacion = new Date();
            ds.update(pedidoDAO, new String[] {"status", "femodificacion"});

            PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
            Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
            pedidoBitacoraDAO.status = Constantes.ESTADO_CANCELADO;
            pedidoBitacoraDAO.fechabitacora = new Date();
            pedidoBitacoraDAO.usuario = usuario;

            ds.insert(pedidoBitacoraDAO);

            // Regresa las Existencias Reservadas
            reservaExistencias(ds, pedidoDAO, -1.0);

            // Si ya genero pedido en ASPEL, faltaria cancelar el pedido en ASPEL
            if (pedidoDAO.documento!=null&&!pedidoDAO.documento.isEmpty()) {
                cancelarPedidoASPEL(ds, pedidoDAO);
            }
        }
    }

    public ArrayList<MensajeTO> autorizarPrecios(DatabaseServices ds, String compania, String usuario, String registros) throws Exception {
        ArrayList<MensajeTO> mensajes = new ArrayList<>();

        String[] tokens = registros.split("\\|");
        for (String token : tokens) {
            if (token.isEmpty())
                continue;
            String[] tokensD = token.split(";");
            if (tokensD.length<2)
                continue;

            if (compania.compareTo(tokensD[0])!=0)
                throw new WebException("El numero de Compania de la llave ["+tokens[0]+"] es diferente a la Compania ["+compania+"]");

            String flpedido = tokensD[1];

            PedidoDAO pedidoDAO = new PedidoDAO(compania, Numero.getIntFromString(flpedido));
            if (!ds.exists(pedidoDAO))
                throw new WebException("Este Pedido no existe ["+pedidoDAO+"]");

            if (pedidoDAO.status.compareTo("FI")!=0)
                throw new WebException("Este Pedido ["+pedidoDAO+"] no esta con estado FI.");

            // Avanza al siguiente estado de Validacion
            pedidoDAO.validacion = Constantes.ESTADO_VALIDACION_DETENIDO_CREDITO;
            ds.update(pedidoDAO, new String[] {"validacion"});

            ArrayList<MensajeTO> mensajesPedido = validarPedido(ds, pedidoDAO, usuario);
            mensajes.addAll(mensajesPedido);
        }

        return mensajes;
    }

    public ArrayList<MensajeTO> autorizarCredito(DatabaseServices ds, String compania, String usuario, String registros) throws Exception {
        ArrayList<MensajeTO> mensajes = new ArrayList<>();

        String[] tokens = registros.split("\\|");
        for (String token : tokens) {
            if (token.isEmpty())
                continue;
            String[] tokensD = token.split(";");
            if (tokensD.length<2)
                continue;

            if (compania.compareTo(tokensD[0])!=0)
                throw new WebException("El numero de Compania de la llave ["+tokens[0]+"] es diferente a la Compania ["+compania+"]");

            String flpedido = tokensD[1];

            PedidoDAO pedidoDAO = new PedidoDAO(compania, Numero.getIntFromString(flpedido));
            if (!ds.exists(pedidoDAO))
                throw new WebException("Este Pedido no existe ["+pedidoDAO+"]");

            if (pedidoDAO.status.compareTo("FI")!=0)
                throw new WebException("Este Pedido ["+pedidoDAO+"] no esta con estado FI.");

            // Avanza al siguiente estado de Validacion
            pedidoDAO.validacion = Constantes.ESTADO_VALIDACION_VALIDADO;
            ds.update(pedidoDAO, new String[] {"validacion"});

            ArrayList<MensajeTO> mensajesPedido = validarPedido(ds, pedidoDAO, usuario);
            mensajes.addAll(mensajesPedido);
        }

        return mensajes;
    }

    public int guardarObservaciones(DatabaseServices ds, PedidoDAO pedidoDAO, String usuario, String campo, String observaciones) throws Exception {
        Field field = pedidoDAO.getClass().getField(campo);
        Integer flobservaciones = (Integer)field.get(pedidoDAO);

        if (flobservaciones==null||flobservaciones==0) {
            flobservaciones = GenericDAO.obtenerSiguienteFolio(ds, pedidoDAO.compania, Constantes.FOLIO_OBSERVACIONES);
            field.set(pedidoDAO, flobservaciones);

            ds.update(pedidoDAO, new String[] {campo});
        }

        ObservacionesDAO observacionesDAO = new ObservacionesDAO(pedidoDAO.compania, flobservaciones);
        observacionesDAO.observaciones = (observaciones.length() > 249 ? observaciones.substring(0, 248) : observaciones);
        observacionesDAO.usuario = usuario;

        ds.save(observacionesDAO);

        return flobservaciones;
    }

    private void cancelarPedidoASPEL(DatabaseServices ds, PedidoDAO pedidoDAO) throws Exception {
        pedidoDAO.documento = "";
        ds.update(pedidoDAO, new String[] {"documento"});

        //
        // No solo es cancelar el Pedido ....
        // Si el Pedido ya se habia Facturado entonces hay Documentos Enlazados en ASPEL.
        //
    }
    
    public ArrayList getSurtidos() {
        return surtidos;
    }
    
    public boolean facturaPedido(ClienteDAO clienteDAO, PedidoDAO pedidoDAO, String usuario) throws Exception {
        log.info("Facturando Pedido ["+pedidoDAO+"] ...");

        // Agrupo detalles por Codigo
        HashMap<String, List<PedidoDetalleDAO>> codigos = new HashMap<>();
        
        ArrayList detalles = ds.select(new PedidoDetalleDAO(), pedidoDAO.getWhere());
        for(Object detalle : detalles) {
            PedidoDetalleDAO pedidoDetalleDAO = (PedidoDetalleDAO)detalle;
            List<PedidoDetalleDAO> codigoBuscar = codigos.get(pedidoDetalleDAO.codigo);
            if(codigoBuscar==null){
                codigoBuscar = new ArrayList<PedidoDetalleDAO>();
                codigoBuscar.add(pedidoDetalleDAO);
                codigos.put(pedidoDetalleDAO.codigo, codigoBuscar);
            }else{
                codigoBuscar.add(pedidoDetalleDAO);
            }
        }
        
        ASPELClienteDAO aspelClienteDAO = new ASPELClienteDAO();
        aspelClienteDAO.setEmpresa(pedidoDAO.compania);
        aspelClienteDAO.CLAVE = pedidoDAO.cliente;
        if (!dsA.exists(aspelClienteDAO))
            throw new WebException("No existe esta cliente ASPEL  ["+aspelClienteDAO+"]");

        //
        // Almacen
        //
        int almacen = 1;

        // Checa disponibilidad de inventario de todos los detalles, en el almacen del Cliente
        checaDisponibilidadInventario(codigos, almacen, pedidoDAO.compania);

        //
        log.debug("Son ["+codigos.values().size()+"] Detalles.");

        // Variables para la bitacora
        Date fechaCreacion = null;
        
        // Genera la Factura
        
        fechaCreacion = new Date();
        ASPELVentaDAO aspelFacturaDAO = creaVentaASPEL(pedidoDAO.serie, clienteDAO, pedidoDAO, codigos, usuario);
        //aspelFacturaDAO = timbraFactura(contenedorSurtidoDAO.compania, aspelFacturaDAO);
        afectaInventario(pedidoDAO.compania, aspelFacturaDAO);
        generaCuentaPorCobrar(pedidoDAO.compania, aspelFacturaDAO);

        // Guarda Bitacora Factura
        BitacoraFacturacionDAO bitacoraFacturacionDAO = new BitacoraFacturacionDAO();
        bitacoraFacturacionDAO.fecharegistro = new Date();
        bitacoraFacturacionDAO.compania = pedidoDAO.compania;
        bitacoraFacturacionDAO.usuario = usuario;
        bitacoraFacturacionDAO.flcontenedor = 0;
        bitacoraFacturacionDAO.documentopedidosae = (pedidoDAO.documento == null? "" : pedidoDAO.documento);
        bitacoraFacturacionDAO.flpedido = pedidoDAO.flpedido;
        bitacoraFacturacionDAO.cliente = pedidoDAO.cliente;
        bitacoraFacturacionDAO.tipoProcesoFactura = Constantes.FACTURA_ASPEL;
        bitacoraFacturacionDAO.tipoDetalleFactura = aspelFacturaDAO.TIP_DOC;
        bitacoraFacturacionDAO.fechaFactura = fechaCreacion;
        bitacoraFacturacionDAO.serieFactura = aspelFacturaDAO.SERIE;
        bitacoraFacturacionDAO.folioFactura = aspelFacturaDAO.FOLIO;
        bitacoraFacturacionDAO.uuid = "";
        bitacoraFacturacionDAO.fechaCertificado = null;
        bitacoraFacturacionDAO.status = Constantes.ESTADO_PENDIENTE_TIMBRAR;

        ds.insert(bitacoraFacturacionDAO);
        
        
        return true;
    }
    
    private void checaDisponibilidadInventario(HashMap<String, List<PedidoDetalleDAO>> codigos, int almacen, String compania) throws Exception {

        StringBuilder errores = new StringBuilder();

        for (Map.Entry<String,List<PedidoDetalleDAO>> detalles : codigos.entrySet()) {
            List<PedidoDetalleDAO> detalle = detalles.getValue();
            double cantidad = 0.0;
            
            for(PedidoDetalleDAO pedidoDetalleDAO : detalle ){
                cantidad = cantidad + pedidoDetalleDAO.cantidad;
            }            
            
            if(cantidad > 0){
                ASPELProductoDAO aspelProductoDAO = new ASPELProductoDAO();
                aspelProductoDAO.setEmpresa(compania);
                aspelProductoDAO.CVE_ART = detalles.getKey();

                if (!dsA.exists(aspelProductoDAO)) {
                    errores.append("<li>");
                    errores.append("No existe este Producto [").append(aspelProductoDAO).append("]");
                }

                log.info(Reflector.toStringAllFields(aspelProductoDAO));

                //
                // Existencia de Producto
                //
                aspelProductoDAO.EXIST -= cantidad;
                if (aspelProductoDAO.EXIST<0.0) {
                    errores.append("<li>");
                    errores.append("No hay Existencia suficiente en el Producto [").append(aspelProductoDAO)
                            .append("] para facturar [").append(cantidad).append("] piezas.");
                }

                // Existencia MultiAlmacen
                /*ASPELMultiAlmacenDAO aspelProductoAlmacenDAO = new ASPELMultiAlmacenDAO();
                aspelProductoAlmacenDAO.setEmpresa(compania);

                aspelProductoAlmacenDAO.CVE_ART = aspelProductoDAO.CVE_ART;
                aspelProductoAlmacenDAO.CVE_ALM = almacen;
                if (!dsA.exists(aspelProductoAlmacenDAO)) {
                    errores.append("<li>");
                    errores.append("No existe este Producto [").append(aspelProductoDAO).append("] en el MultiAlmacen [").append(aspelProductoAlmacenDAO).append("]");
                }

                aspelProductoAlmacenDAO.EXIST -= cantidad;
                if (aspelProductoAlmacenDAO.EXIST<0.0) {
                    errores.append("<li>");
                    errores.append("No hay Existencia suficiente en el Producto [").append(aspelProductoDAO)
                            .append("] en el MultiAlamacen [").append(aspelProductoAlmacenDAO)
                            .append("] para facturar [").append(cantidad).append("] piezas.");
                }*/
            }
        }

        if (errores.length()>0) {
            errores.append("<br>");
            throw new WebException(errores.toString());
        }
    }
    
    private ASPELVentaDAO creaVentaASPEL(String serieFactura, ClienteDAO clienteDAO, PedidoDAO pedidoDAO, HashMap<String, List<PedidoDetalleDAO>> codigos, String usuario) throws Exception {

        String catalogos = pedidoDAO.compania;

        ASPELClienteDAO aspelClienteDAO = new ASPELClienteDAO();
        aspelClienteDAO.setEmpresa(catalogos);
        aspelClienteDAO.CLAVE = pedidoDAO.cliente;
        if (!dsA.exists(aspelClienteDAO))
            throw new WebException("No existe este Cliente ["+aspelClienteDAO+"]");        
        //
        // Valida el metodo de pago y forma de pago del cliente
        //
        if (aspelClienteDAO.METODODEPAGO == null){
            aspelClienteDAO.METODODEPAGO = "PUE";
            //throw new WebException("No tiene un metodo de pago valido, cliente ["+aspelClienteDAO+"]");
        }
        
        if (aspelClienteDAO.FORMADEPAGOSAT == null)
            throw new WebException("No tiene una forma de pago valida, cliente ["+aspelClienteDAO+"]");

        ASPELFoliosDAO aspelFoliosDAO = new ASPELFoliosDAO();
        aspelFoliosDAO.setEmpresa(catalogos);

        aspelFoliosDAO = (ASPELFoliosDAO)dsA.first(aspelFoliosDAO, "TIP_DOC = 'V' AND SERIE = '"+serieFactura+"'");
        if (aspelFoliosDAO==null)
            throw new WebException("No existe Foleador para TIP_DOC = 'V' y SERIE = '"+serieFactura+"'");
        
        boolean existefolio = true;
        int incremento = 1;
        do{
            aspelFoliosDAO.setEmpresa(catalogos);
            aspelFoliosDAO.ULT_DOC ++;
            aspelFoliosDAO.FECH_ULT_DOC = new Date();
            
            log.info("Incremento folio: [" + incremento +"] para la serie ["+serieFactura+"]");
            log.info(Reflector.toStringAllFields(aspelFoliosDAO));
            dsA.update(aspelFoliosDAO, new String[] {"ULT_DOC", "FECH_ULT_DOC"});

            // Valida  si el documento existe
            ASPELVentaDAO aspelFacturaBuscarDAO = new ASPELVentaDAO();
            aspelFacturaBuscarDAO.setEmpresa(catalogos);
            aspelFacturaBuscarDAO.CVE_DOC = aspelFoliosDAO.SERIE+aspelFoliosDAO.ULT_DOC;
            if (dsA.exists(aspelFacturaBuscarDAO)){
                existefolio = true;
                incremento++;
            }
            else{
                existefolio = false;
            }
        }while(existefolio == true);            
        //
        // Factura
        //
        ASPELVentaDAO aspelFacturaDAO = new ASPELVentaDAO();
        aspelFacturaDAO.setEmpresa(catalogos);

        aspelFacturaDAO.TIP_DOC = "V";
        aspelFacturaDAO.CVE_DOC = aspelFoliosDAO.SERIE+aspelFoliosDAO.ULT_DOC;
        aspelFacturaDAO.CVE_CLPV = aspelClienteDAO.CLAVE;
        aspelFacturaDAO.STATUS = "E";
        aspelFacturaDAO.DAT_MOSTR = 0;
        aspelFacturaDAO.CVE_VEND = "";
        aspelFacturaDAO.CVE_PEDI = "";
        aspelFacturaDAO.FECHA_DOC = Fecha.getDate(Fecha.getFecha()+" 00:00:00");
        aspelFacturaDAO.FECHA_ENT = aspelFacturaDAO.FECHA_DOC;
        aspelFacturaDAO.FECHA_VEN = aspelFacturaDAO.FECHA_DOC;
        aspelFacturaDAO.FECHA_CANCELA = null;
        aspelFacturaDAO.CONDICION = null;
        aspelFacturaDAO.CVE_OBS = 0;
        aspelFacturaDAO.NUM_ALMA = 1;
        aspelFacturaDAO.ACT_CXC = "S";
        aspelFacturaDAO.ACT_COI = "N";
        aspelFacturaDAO.ENLAZADO = "T";
        aspelFacturaDAO.TIP_DOC_E = "F";
        aspelFacturaDAO.NUM_MONED = 1;
        aspelFacturaDAO.TIPCAMB = 1.0;
        aspelFacturaDAO.NUM_PAGOS = 1;
        aspelFacturaDAO.FECHAELAB = new Date();
        aspelFacturaDAO.PRIMERPAGO = 0.0;
        aspelFacturaDAO.RFC = aspelClienteDAO.RFC;
        aspelFacturaDAO.CTLPOL = 0;
        aspelFacturaDAO.ESCFD = "N";
        aspelFacturaDAO.AUTORIZA = 0;
        aspelFacturaDAO.SERIE = aspelFoliosDAO.SERIE;
        aspelFacturaDAO.FOLIO = aspelFoliosDAO.ULT_DOC;
        aspelFacturaDAO.AUTOANIO = "";
        aspelFacturaDAO.CONTADO = "S";
        aspelFacturaDAO.CVE_BITA = 0;
        aspelFacturaDAO.BLOQ = "N";
        aspelFacturaDAO.FORMAENVIO = "I";
        aspelFacturaDAO.METODODEPAGO = aspelClienteDAO.METODODEPAGO;
        aspelFacturaDAO.NUMCTAPAGO = aspelClienteDAO.NUMCTAPAGO;
        aspelFacturaDAO.TIP_DOC_ANT = "";
        aspelFacturaDAO.DOC_ANT = ""; // Preuntar que poner aqui
        aspelFacturaDAO.TIP_DOC_SIG = null;
        aspelFacturaDAO.DOC_SIG = null;
        aspelFacturaDAO.UUID = "";
        aspelFacturaDAO.VERSION_SINC = new Date();
        aspelFacturaDAO.FORMADEPAGOSAT = aspelClienteDAO.FORMADEPAGOSAT;
        aspelFacturaDAO.USO_CFDI = aspelClienteDAO.USO_CFDI;

        // Cliente Extranjero
        if (pedidoDAO.clavepais!=null&&!pedidoDAO.clavepais.isBlank()&&!pedidoDAO.clavepais.equals("MEX"))
            aspelFacturaDAO.NUM_MONED = 2;

        log.info(Reflector.toStringAllFields(aspelFacturaDAO));
        dsA.insert(aspelFacturaDAO);        
        
        pedidoDAO.documento = aspelFacturaDAO.CVE_DOC;
        ds.update(pedidoDAO, new String[] {"documento"});

        //
        // Observaciones
        //
        ASPELControlDAO aspelControlDAO = new ASPELControlDAO();
        aspelControlDAO.setEmpresa(catalogos);

        // Folio de Observaciones
        aspelControlDAO.ID_TABLA = 56;
        if (!dsA.exists(aspelControlDAO))
            dsA.insert(aspelControlDAO);

        aspelControlDAO.ULT_CVE ++;
        dsA.update(aspelControlDAO);
        

        // Busco las observaciones
        ObservacionesDAO observacionesDAO = new ObservacionesDAO();
        if (pedidoDAO.observaciones!=null) {
            observacionesDAO.compania = pedidoDAO.compania;
            observacionesDAO.flobservaciones = pedidoDAO.observaciones;

            ds.exists(observacionesDAO);
        }

        ASPELObservacionesDocfDAO aspelObservacionesDocfDAO = new ASPELObservacionesDocfDAO();
        aspelObservacionesDocfDAO.setEmpresa(catalogos);

        aspelObservacionesDocfDAO.CVE_OBS = aspelControlDAO.ULT_CVE;
        aspelObservacionesDocfDAO.STR_OBS = observacionesDAO.observaciones;

        log.info(Reflector.toStringAllFields(aspelObservacionesDocfDAO));
        dsA.insert(aspelObservacionesDocfDAO);

        //aspelFacturaDAO.CVE_OBS = aspelObservacionesDocfDAO.CVE_OBS;
        //dsA.update(aspelFacturaDAO, new String[] {"CVE_OBS"});

        //
        // Bitacora
        //
        aspelControlDAO = new ASPELControlDAO();
        aspelControlDAO.setEmpresa(catalogos);

        // Folio de Bitacora
        aspelControlDAO.ID_TABLA = 62;
        if (!dsA.exists(aspelControlDAO))
            dsA.insert(aspelControlDAO);

        aspelControlDAO.ULT_CVE ++;
        dsA.update(aspelControlDAO);

        ASPELBitacoraDAO aspelBitacoraDAO = new ASPELBitacoraDAO();
        aspelBitacoraDAO.setEmpresa(catalogos);

        aspelBitacoraDAO.CVE_BITA = aspelControlDAO.ULT_CVE;
        aspelBitacoraDAO.CVE_CLIE = aspelClienteDAO.CLAVE;
        aspelBitacoraDAO.CVE_CAMPANIA = "_SAE_";
        aspelBitacoraDAO.CVE_ACTIVIDAD = "    2";
        aspelBitacoraDAO.FECHAHORA = new Date();
        aspelBitacoraDAO.CVE_USUARIO = 0;
        aspelBitacoraDAO.OBSERVACIONES = "No. [ "+aspelFacturaDAO.CVE_DOC+" ] ";
        aspelBitacoraDAO.STATUS = "F";
        aspelBitacoraDAO.NOM_USUARIO = "SYSTEM";

        log.info(Reflector.toStringAllFields(aspelBitacoraDAO));
        dsA.insert(aspelBitacoraDAO);

        aspelFacturaDAO.CVE_BITA = aspelBitacoraDAO.CVE_BITA;
        dsA.update(aspelFacturaDAO, new String[] {"CVE_BITA"});

        //
        // Info de Envio de Pedido
        //
        aspelControlDAO = new ASPELControlDAO();
        aspelControlDAO.setEmpresa(catalogos);

        // Folio de Informacion de Envio
        aspelControlDAO.ID_TABLA = 70;
        if (!dsA.exists(aspelControlDAO))
            dsA.insert(aspelControlDAO);

        aspelControlDAO.ULT_CVE ++;
        dsA.update(aspelControlDAO);

        /*
        ASPELInformacionEnvioDAO aspelInformacionEnvioDAO = new ASPELInformacionEnvioDAO();
        aspelInformacionEnvioDAO.setEmpresa(catalogos);

        Reflector.copyAllFields(aspelInformacionEnvioPDAO, aspelInformacionEnvioDAO);
        aspelInformacionEnvioDAO.CVE_INFO = aspelControlDAO.ULT_CVE;

        log.info(Reflector.toStringAllFields(aspelInformacionEnvioDAO));
        dsA.insert(aspelInformacionEnvioDAO);

        aspelFacturaDAO.DAT_ENVIO = aspelInformacionEnvioDAO.CVE_INFO;
        dsA.update(aspelFacturaDAO, new String[] {"DAT_ENVIO"});
        */


        //
        // Detalles de Factura
        //

        int iPartida = 0;
        double totImporte = 0.0;
        double totIva = 0.0;
        double totDescuento = 0.0;

        for(Map.Entry<String,List<PedidoDetalleDAO>> detalles : codigos.entrySet()) {
            List<PedidoDetalleDAO> detalle = detalles.getValue();
            double cantidad = 0.0;
            double precio = 0.0;
            double priva = 0.0;
            double prdescuento = 0.0;
            
            for(PedidoDetalleDAO pedidoDetalleDAO : detalle ){
                cantidad = cantidad + pedidoDetalleDAO.cantidad;
                precio = pedidoDetalleDAO.precio;
                priva = pedidoDetalleDAO.priva;
                prdescuento = pedidoDetalleDAO.prdescuento;
            }
            

            ASPELProductoDAO aspelProductoDAO = new ASPELProductoDAO();
            aspelProductoDAO.setEmpresa(catalogos);
            aspelProductoDAO.CVE_ART = detalles.getKey();

            if (!dsA.exists(aspelProductoDAO))
                throw new Exception("No existe este Producto ["+aspelProductoDAO+"]");

            log.info(Reflector.toStringAllFields(aspelProductoDAO));


            // Folio de Movimiento
            aspelControlDAO.ID_TABLA = 44;
            if (!dsA.exists(aspelControlDAO))
                dsA.insert(aspelControlDAO);

            aspelControlDAO.ULT_CVE ++;
            dsA.update(aspelControlDAO);

            iPartida ++;

            // Detalle de Factura
            ASPELDetalleVentaDAO aspelDetalleFacturaDAO = new ASPELDetalleVentaDAO();
            aspelDetalleFacturaDAO.setEmpresa(catalogos);

            aspelDetalleFacturaDAO.CVE_DOC = aspelFacturaDAO.CVE_DOC;
            aspelDetalleFacturaDAO.NUM_PAR = iPartida;
            aspelDetalleFacturaDAO.CVE_ART = aspelProductoDAO.CVE_ART;
            aspelDetalleFacturaDAO.CANT = Numero.redondea(cantidad);
            aspelDetalleFacturaDAO.PXS = aspelDetalleFacturaDAO.CANT;
            aspelDetalleFacturaDAO.PREC = Numero.redondea(precio);
            aspelDetalleFacturaDAO.COST = Numero.redondea(aspelProductoDAO.ULT_COSTO);
            aspelDetalleFacturaDAO.IMPU1 = 0.0;      // PORCENTAJE DE IEPS
            aspelDetalleFacturaDAO.IMPU2 = 0.0;      // PORCENTAJE DE ISR
            aspelDetalleFacturaDAO.IMPU3 = 0.0;      // PORCENTAJE DE RETENCION IVA
            aspelDetalleFacturaDAO.IMPU4 = Numero.redondea(priva * 100.0);
                                                    // PORCENTAJE DE IVA, DEFAULT 16
            aspelDetalleFacturaDAO.IMP1APLA = 0;
            aspelDetalleFacturaDAO.IMP2APLA = 0;
            aspelDetalleFacturaDAO.IMP3APLA = 0;
            aspelDetalleFacturaDAO.IMP4APLA = 0;
            aspelDetalleFacturaDAO.TOTIMP1 = 0.0;    // TOTAL EN MONTO DE IEPS
            aspelDetalleFacturaDAO.TOTIMP2 = 0.0;    // TOTAL EN MONTO DE RET. ISR
            aspelDetalleFacturaDAO.TOTIMP3 = 0.0;    // TOTAL EN MONTO DE RET. IVA
            aspelDetalleFacturaDAO.TOTIMP4 = Numero.redondea(aspelDetalleFacturaDAO.CANT * aspelDetalleFacturaDAO.PREC * (aspelDetalleFacturaDAO.IMPU4 / 100.0));
            totIva += aspelDetalleFacturaDAO.TOTIMP4;
                                                    // TOTAL EN MONTO DE IVA DE LA PARTIDA
            aspelDetalleFacturaDAO.DESC1 = 0.0;      // PORCENTAJE DE DESCUENTO 1 POR PARTIDA
            aspelDetalleFacturaDAO.DESC2 = 0.0;      // PORCENTAJE DE DESCUENTO 2 POR PARTIDA
            aspelDetalleFacturaDAO.DESC3 = 0.0;      // PORCENTAJE DE DESCUENTO 3 POR PARTIDA
            aspelDetalleFacturaDAO.COMI = Numero.redondea2(pedidoDAO.prcomision * 100.0);
                                                    // PORCENTAJE DE COMISION
            aspelDetalleFacturaDAO.APAR = aspelDetalleFacturaDAO.CANT;
            aspelDetalleFacturaDAO.ACT_INV = "S";
            aspelDetalleFacturaDAO.NUM_ALM = aspelFacturaDAO.NUM_ALMA;
            aspelDetalleFacturaDAO.POLIT_APLI = "";
            aspelDetalleFacturaDAO.TIP_CAM = 1.0;
            aspelDetalleFacturaDAO.UNI_VENTA = aspelProductoDAO.UNI_MED;
            aspelDetalleFacturaDAO.TIPO_PROD = aspelProductoDAO.TIPO_ELE;
            aspelDetalleFacturaDAO.CVE_OBS = 0;
            aspelDetalleFacturaDAO.REG_SERIE = 0;
            aspelDetalleFacturaDAO.E_LTPD = 0;
            aspelDetalleFacturaDAO.TIPO_ELEM = "N";
            aspelDetalleFacturaDAO.NUM_MOV = aspelControlDAO.ULT_CVE;
            aspelDetalleFacturaDAO.TOT_PARTIDA = Numero.redondea(aspelDetalleFacturaDAO.CANT * aspelDetalleFacturaDAO.PREC);
            totImporte += aspelDetalleFacturaDAO.TOT_PARTIDA;
            aspelDetalleFacturaDAO.IMPRIMIR = "S";
            aspelDetalleFacturaDAO.UUID = aspelProductoDAO.UUID;
            aspelDetalleFacturaDAO.VERSION_SINC = aspelProductoDAO.VERSION_SINC;
            aspelDetalleFacturaDAO.MAN_IEPS = aspelProductoDAO.MAN_IEPS;
            aspelDetalleFacturaDAO.APL_MAN_IMP = aspelProductoDAO.APL_MAN_IMP;
            aspelDetalleFacturaDAO.CUOTA_IEPS = aspelProductoDAO.CUOTA_IEPS;
            aspelDetalleFacturaDAO.APL_MAN_IEPS = aspelProductoDAO.APL_MAN_IEPS;
            aspelDetalleFacturaDAO.MTO_PORC = (double)0;
            aspelDetalleFacturaDAO.MTO_CUOTA = (double)0;
            aspelDetalleFacturaDAO.CVE_ESQ = aspelProductoDAO.CVE_ESQIMPU;
            aspelDetalleFacturaDAO.DESCR_ART = aspelProductoDAO.DESCR;
            aspelDetalleFacturaDAO.CVE_PRODSERV = aspelProductoDAO.CVE_PRODSERV;
            aspelDetalleFacturaDAO.CVE_UNIDAD = aspelProductoDAO.CVE_UNIDAD;

            
            //
            // Descuento
            //
            if (prdescuento>=0) {
                aspelDetalleFacturaDAO.DESC1 = Numero.redondea(prdescuento * 100.0);
                double partidaDescuento = Numero.redondea(aspelDetalleFacturaDAO.TOT_PARTIDA * (aspelDetalleFacturaDAO.DESC1 / 100.0));
                totDescuento += partidaDescuento;

                totIva -= aspelDetalleFacturaDAO.TOTIMP4;

                aspelDetalleFacturaDAO.TOTIMP4 = Numero.redondea((aspelDetalleFacturaDAO.TOT_PARTIDA - partidaDescuento) * (aspelDetalleFacturaDAO.IMPU4 / 100.0));
                totIva += aspelDetalleFacturaDAO.TOTIMP4;
            }

            log.info(Reflector.toStringAllFields(aspelDetalleFacturaDAO));
            dsA.insert(aspelDetalleFacturaDAO);

            //
            // Piezas por Surtir
            //
            double facturadas = Numero.redondea(aspelDetalleFacturaDAO.CANT);

            aspelProductoDAO.PEND_SURT -= facturadas;
            dsA.update(aspelProductoDAO, new String[] {"PEND_SURT"});

            /*
            // Documento Anterior Enlazado
            ASPELDocumentoSiguienteDAO aspelDocumentoAnteriorDAO = new ASPELDocumentoSiguienteDAO();
            aspelDocumentoAnteriorDAO.setEmpresa(catalogos);
            aspelDocumentoAnteriorDAO.TIP_DOC = aspelFacturaDAO.TIP_DOC;
            aspelDocumentoAnteriorDAO.CVE_DOC = aspelFacturaDAO.CVE_DOC;
            aspelDocumentoAnteriorDAO.ANT_SIG = "A";
            aspelDocumentoAnteriorDAO.TIP_DOC_E = "P";
            aspelDocumentoAnteriorDAO.CVE_DOC_E = aspelFacturaDAO.CVE_DOC;
            aspelDocumentoAnteriorDAO.PARTIDA = aspelDetalleFacturaDAO.NUM_PAR;
            aspelDocumentoAnteriorDAO.PART_E = aspelDetalleFacturaDAO.NUM_PAR;
            aspelDocumentoAnteriorDAO.CANT_E = facturadas;
            dsA.insert(aspelDocumentoAnteriorDAO);

            // Documento Siguiente Enlazado
            ASPELDocumentoSiguienteDAO aspelDocumentoSiguienteDAO = new ASPELDocumentoSiguienteDAO();
            aspelDocumentoSiguienteDAO.setEmpresa(catalogos);
            aspelDocumentoSiguienteDAO.TIP_DOC = "P";
            aspelDocumentoSiguienteDAO.CVE_DOC = aspelFacturaDAO.CVE_DOC;
            aspelDocumentoSiguienteDAO.ANT_SIG = "S";
            aspelDocumentoSiguienteDAO.TIP_DOC_E = aspelFacturaDAO.TIP_DOC;
            aspelDocumentoSiguienteDAO.CVE_DOC_E = aspelFacturaDAO.CVE_DOC;
            aspelDocumentoSiguienteDAO.PARTIDA = aspelDetalleFacturaDAO.NUM_PAR;
            aspelDocumentoSiguienteDAO.PART_E = aspelDetalleFacturaDAO.NUM_PAR;
            aspelDocumentoSiguienteDAO.CANT_E = facturadas;
            dsA.insert(aspelDocumentoSiguienteDAO);
            */
        }

        //
        // Totales de Pedido
        //

        aspelFacturaDAO.DES_TOT_PORC = 0.0;
        aspelFacturaDAO.DES_FIN_PORC = 0.0;
        aspelFacturaDAO.DES_TOT = totDescuento;  // DESCUENTO EN MONTO APLICADO POR VOLUMEN
        aspelFacturaDAO.DES_FIN = 0.0;           // DESCUENTO EN PESOS APLICADO POR  PAGO DE CONTADO

        aspelFacturaDAO.CAN_TOT = totImporte;    // MONTO DEL PEDIDO SIN IVA Y SIN DESCUENTOS
        aspelFacturaDAO.IMP_TOT1 = 0.0;          // TOTAL DE IEPS
        aspelFacturaDAO.IMP_TOT2 = 0.0;          // TOTAL DE RETENCION IVA
        aspelFacturaDAO.IMP_TOT3 = 0.0;          // TOTAL  DE RETENCION ISR
        aspelFacturaDAO.IMP_TOT4 = totIva;       // TOTAL DE IVA
        aspelFacturaDAO.COM_TOT = 0.0;           // COMISION GENERADA
        aspelFacturaDAO.IMPORTE = totImporte - totDescuento + totIva;
                                                // MONTO TOTAL MENOS DESCUENTO
        aspelFacturaDAO.COM_TOT_PORC = Numero.redondea2(pedidoDAO.prcomision * 100.0);
                                                // PORCENTAJE DE LA COMISIÓN

        log.info(Reflector.toStringAllFields(aspelFacturaDAO));
        dsA.update(aspelFacturaDAO, new String[] {"CAN_TOT", "IMP_TOT1", "IMP_TOT2", "IMP_TOT3", "IMP_TOT4",
            "DES_TOT_PORC", "DES_FIN_PORC", "DES_TOT", "DES_FIN", "COM_TOT", "IMPORTE", "COM_TOT_PORC"});

        //
        return aspelFacturaDAO;
    }
    
    private void afectaInventario(String compania, ASPELVentaDAO aspelFacturaDAO) throws Exception {
        String empresa = compania;

        String catalogos = compania;//Configuracion.getInstance().getProperty(empresa+".aspel.catalogos");
        //if (catalogos==null)
        //    catalogos = empresa;

        ASPELControlDAO aspelControlDAO = new ASPELControlDAO();
        aspelControlDAO.setEmpresa(catalogos);

        ASPELDetalleVentaDAO aspelDetalleFacturaDAO = new ASPELDetalleVentaDAO();
        aspelDetalleFacturaDAO.setEmpresa(catalogos);

        ArrayList<ASPELDetalleVentaDAO> detalles = dsA.select(aspelDetalleFacturaDAO, aspelFacturaDAO.getWhere());
        for(ASPELDetalleVentaDAO adfDAO : detalles) {
            aspelDetalleFacturaDAO = adfDAO;

            ASPELProductoDAO aspelProductoDAO = new ASPELProductoDAO();
            aspelProductoDAO.setEmpresa(catalogos);
            aspelProductoDAO.CVE_ART = aspelDetalleFacturaDAO.CVE_ART;

            if (!dsA.exists(aspelProductoDAO))
                throw new Exception("No existe este Producto ["+aspelProductoDAO+"]");

            log.info(Reflector.toStringAllFields(aspelProductoDAO));

            //
            // Existencia de Producto
            //
            aspelProductoDAO.EXIST -= aspelDetalleFacturaDAO.CANT;
            dsA.update(aspelProductoDAO, new String[] {"EXIST"});

            // Existencia MultiAlmacen
            /*ASPELMultiAlmacenDAO aspelProductoAlmacenDAO = new ASPELMultiAlmacenDAO();
            aspelProductoAlmacenDAO.setEmpresa(catalogos);

            aspelProductoAlmacenDAO.CVE_ART = aspelDetalleFacturaDAO.CVE_ART;
            aspelProductoAlmacenDAO.CVE_ALM = aspelDetalleFacturaDAO.NUM_ALM;
            if (!dsA.exists(aspelProductoAlmacenDAO))
                throw new Exception("No existe este Producto ["+aspelProductoDAO+"] en el MultiAlmacen ["+aspelProductoAlmacenDAO+"]");

            aspelProductoAlmacenDAO.EXIST -= aspelDetalleFacturaDAO.CANT;
            dsA.update(aspelProductoAlmacenDAO, new String[] {"EXIST"});*/

            // Folio de Movimiento
            aspelControlDAO.ID_TABLA = 32;
            if (!dsA.exists(aspelControlDAO))
                dsA.insert(aspelControlDAO);

            aspelControlDAO.ULT_CVE ++;
            dsA.update(aspelControlDAO);

            //
            // Movimiento de Inventario
            //
            ASPELMovimientoInventarioDAO aspelMovimientoInventarioDAO = new ASPELMovimientoInventarioDAO();
            aspelMovimientoInventarioDAO.setEmpresa(catalogos);

            aspelMovimientoInventarioDAO.CVE_ART = aspelDetalleFacturaDAO.CVE_ART;
            aspelMovimientoInventarioDAO.ALMACEN = aspelDetalleFacturaDAO.NUM_ALM;
            aspelMovimientoInventarioDAO.NUM_MOV = aspelDetalleFacturaDAO.NUM_MOV;
            aspelMovimientoInventarioDAO.CVE_CPTO = 51;
            aspelMovimientoInventarioDAO.FECHA_DOCU = aspelFacturaDAO.FECHA_DOC;
            aspelMovimientoInventarioDAO.TIPO_DOC = "V";
            aspelMovimientoInventarioDAO.REFER = aspelFacturaDAO.CVE_DOC;
            aspelMovimientoInventarioDAO.CLAVE_CLPV = aspelFacturaDAO.CVE_CLPV;
            aspelMovimientoInventarioDAO.VEND = aspelFacturaDAO.CVE_VEND;
            aspelMovimientoInventarioDAO.CANT = aspelDetalleFacturaDAO.CANT;
            aspelMovimientoInventarioDAO.CANT_COST = 0.0;
            aspelMovimientoInventarioDAO.PRECIO = aspelDetalleFacturaDAO.PREC;
            aspelMovimientoInventarioDAO.COSTO = aspelDetalleFacturaDAO.COST;
            aspelMovimientoInventarioDAO.AFEC_COI = null;
            aspelMovimientoInventarioDAO.CVE_OBS = null;
            aspelMovimientoInventarioDAO.REG_SERIE = aspelDetalleFacturaDAO.REG_SERIE;
            aspelMovimientoInventarioDAO.UNI_VENTA = aspelProductoDAO.UNI_MED;
            aspelMovimientoInventarioDAO.E_LTPD = aspelDetalleFacturaDAO.E_LTPD;
            aspelMovimientoInventarioDAO.EXIST_G = aspelProductoDAO.EXIST;
            aspelMovimientoInventarioDAO.EXISTENCIA = aspelProductoDAO.EXIST;
            aspelMovimientoInventarioDAO.TIPO_PROD = null;
            aspelMovimientoInventarioDAO.FACTOR_CON = aspelProductoDAO.FAC_CONV;
            aspelMovimientoInventarioDAO.FECHAELAB = aspelFacturaDAO.FECHAELAB;
            aspelMovimientoInventarioDAO.CTLPOL = null;
            aspelMovimientoInventarioDAO.CVE_FOLIO = String.valueOf(aspelControlDAO.ULT_CVE);
            aspelMovimientoInventarioDAO.SIGNO = -1;
            aspelMovimientoInventarioDAO.COSTEADO = "S";
            aspelMovimientoInventarioDAO.COSTO_PROM_INI = Numero.redondea(aspelProductoDAO.ULT_COSTO);
            aspelMovimientoInventarioDAO.COSTO_PROM_FIN = aspelMovimientoInventarioDAO.COSTO_PROM_INI;
            aspelMovimientoInventarioDAO.COSTO_PROM_GRAL = aspelMovimientoInventarioDAO.COSTO_PROM_INI;
            aspelMovimientoInventarioDAO.DESDE_INVE = "N";
            aspelMovimientoInventarioDAO.MOV_ENLAZADO = 0;

            log.info(Reflector.toStringAllFields(aspelMovimientoInventarioDAO));
            dsA.insert(aspelMovimientoInventarioDAO);
        }
    }
    
    private void generaCuentaPorCobrar(String compania, ASPELVentaDAO aspelFacturaDAO) throws Exception {
        String empresa = compania;

        String catalogos = compania;//Configuracion.getInstance().getProperty(empresa+".aspel.catalogos");
        //if (catalogos==null)
        //    catalogos = empresa;

        ASPELClienteDAO aspelClienteDAO = new ASPELClienteDAO();
        aspelClienteDAO.setEmpresa(catalogos);
        aspelClienteDAO.CLAVE = aspelFacturaDAO.CVE_CLPV;
        if (!dsA.exists(aspelClienteDAO))
            throw new WebException("No existe este Cliente ["+aspelClienteDAO+"]");

        // Saldo del Cliente
        aspelClienteDAO.SALDO += aspelFacturaDAO.IMPORTE;
        dsA.update(aspelClienteDAO, new String[] {"SALDO"});

        //
        // Cuenta por Cobrar
        //
        ASPELCuentaPorCobrarDAO aspelCuentaPorCobrarDAO = new ASPELCuentaPorCobrarDAO();
        aspelCuentaPorCobrarDAO.setEmpresa(catalogos);

        aspelCuentaPorCobrarDAO.CVE_CLIE = aspelFacturaDAO.CVE_CLPV;
        aspelCuentaPorCobrarDAO.REFER = aspelFacturaDAO.CVE_DOC;
        aspelCuentaPorCobrarDAO.NUM_CPTO = 1;
        aspelCuentaPorCobrarDAO.NUM_CARGO = 1;
        aspelCuentaPorCobrarDAO.CVE_OBS = null;
        aspelCuentaPorCobrarDAO.NO_FACTURA = aspelFacturaDAO.CVE_DOC;
        aspelCuentaPorCobrarDAO.DOCTO = aspelFacturaDAO.CVE_DOC;
        aspelCuentaPorCobrarDAO.IMPORTE = aspelFacturaDAO.IMPORTE;
        aspelCuentaPorCobrarDAO.FECHA_APLI = aspelFacturaDAO.FECHA_DOC;
        aspelCuentaPorCobrarDAO.FECHA_VENC = aspelFacturaDAO.FECHA_VEN;
        aspelCuentaPorCobrarDAO.AFEC_COI = "A";
        aspelCuentaPorCobrarDAO.STRCVEVEND = aspelFacturaDAO.CVE_VEND;
        aspelCuentaPorCobrarDAO.NUM_MONED = aspelFacturaDAO.NUM_MONED;
        aspelCuentaPorCobrarDAO.TCAMBIO = aspelFacturaDAO.TIPCAMB;
        aspelCuentaPorCobrarDAO.IMPMON_EXT = Numero.redondea(aspelFacturaDAO.IMPORTE * aspelFacturaDAO.TIPCAMB);
        aspelCuentaPorCobrarDAO.FECHAELAB = aspelFacturaDAO.FECHAELAB;
        aspelCuentaPorCobrarDAO.CTLPOL = null;
        aspelCuentaPorCobrarDAO.CVE_FOLIO = null;
        aspelCuentaPorCobrarDAO.TIPO_MOV = "C";
        aspelCuentaPorCobrarDAO.CVE_BITA = null;
        aspelCuentaPorCobrarDAO.SIGNO = 1;
        aspelCuentaPorCobrarDAO.CVE_AUT = null;
        aspelCuentaPorCobrarDAO.USUARIO = 0;
        aspelCuentaPorCobrarDAO.ENTREGADA = "S";
        aspelCuentaPorCobrarDAO.FECHA_ENTREGA = aspelFacturaDAO.FECHA_DOC;
        aspelCuentaPorCobrarDAO.STATUS = "A";
        aspelCuentaPorCobrarDAO.REF_SIST = null;
        aspelCuentaPorCobrarDAO.UUID = aspelFacturaDAO.UUID;
        aspelCuentaPorCobrarDAO.VERSION_SINC = aspelFacturaDAO.VERSION_SINC;

        log.info(Reflector.toStringAllFields(aspelCuentaPorCobrarDAO));
        dsA.insert(aspelCuentaPorCobrarDAO);

        //
        // Bitacora
        //
        ASPELControlDAO aspelControlDAO = new ASPELControlDAO();
        aspelControlDAO.setEmpresa(catalogos);

        // Folio de Bitacora
        aspelControlDAO.ID_TABLA = 62;
        if (!dsA.exists(aspelControlDAO))
            dsA.insert(aspelControlDAO);

        aspelControlDAO.ULT_CVE ++;
        dsA.update(aspelControlDAO);

        ASPELBitacoraDAO aspelBitacoraDAO = new ASPELBitacoraDAO();
        aspelBitacoraDAO.setEmpresa(catalogos);

        aspelBitacoraDAO.CVE_BITA = aspelControlDAO.ULT_CVE;
        aspelBitacoraDAO.CVE_CLIE = aspelCuentaPorCobrarDAO.CVE_CLIE;
        aspelBitacoraDAO.CVE_CAMPANIA = "_SAE_";
        aspelBitacoraDAO.CVE_ACTIVIDAD = "    2";
        aspelBitacoraDAO.FECHAHORA = new Date();
        aspelBitacoraDAO.CVE_USUARIO = 0;
        aspelBitacoraDAO.OBSERVACIONES = "No. [ "+aspelFacturaDAO.CVE_DOC+" "+Numero.getMoneda(aspelCuentaPorCobrarDAO.IMPMON_EXT)+" ] ";
        aspelBitacoraDAO.STATUS = "F";
        aspelBitacoraDAO.NOM_USUARIO = "SYSTEM";

        log.info(Reflector.toStringAllFields(aspelBitacoraDAO));
        dsA.insert(aspelBitacoraDAO);

        aspelCuentaPorCobrarDAO.CVE_BITA = aspelBitacoraDAO.CVE_BITA;
        dsA.update(aspelCuentaPorCobrarDAO, new String[] {"CVE_BITA"});
    }
}
