package mx.com.quezada.web.command.surtido;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import java.util.ArrayList;
import java.util.Date;
import mx.com.quezada.web.collection.ListaPrecioCollection;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDetalleDAO;
import mx.com.quezada.web.dao.entity.KardexProductoDAO;
import mx.com.quezada.web.dao.entity.MultialmacenDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDetalleCajaDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDetalleDAO;
import mx.com.quezada.web.dao.entity.PedidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.dao.entity.PedidoDetalleDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.dao.entity.ReferenciasSurtidoDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.to.ProductoPedidoTO;
import mx.com.quezada.web.to.PromocionTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author jbecerra
 */
public class TerminaOrdenSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(TerminaOrdenSurtidoCommand.class.getName());
    private ArrayList contenedores;

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String foliosurtido = request.getParameter("foliosurtido");
            String usuario = request.getParameter("usuario");
            String chofer = request.getParameter("chofer");
            String placas = request.getParameter("placas");
            String unidad = request.getParameter("unidad");
            String detalles = request.getParameter("detalles");
            String detallescajas = request.getParameter("detallescajas");

            log.debug(detalles);
            JSONArray array = (JSONArray)JSONValue.parse(detalles);

            log.debug(detallescajas);
            JSONArray arraycajas = (JSONArray)JSONValue.parse(detallescajas);

            //
            //
            //
            OrdenSurtidoDAO ordenSurtidoDAO = new OrdenSurtidoDAO();
            ordenSurtidoDAO.compania = compania;
            ordenSurtidoDAO.flsurtido = Numero.getIntFromString(foliosurtido);
            if (!ds.exists(ordenSurtidoDAO))
                throw new WebException("No existe esta Orden de Surtido ["+foliosurtido+"].");

            if (ordenSurtidoDAO.compania.compareTo(compania)!=0)
                throw new WebException("Esta Orden de Surtido ["+ordenSurtidoDAO+"] no es de esta Sucursal ["+compania+"].");

            if (ordenSurtidoDAO.status.compareTo(Constantes.ESTADO_SURTIDO)!=0)
                throw new WebException("Esta Orden de Surtido ["+ordenSurtidoDAO+"] no esta En Surtido, su estado es ["+ordenSurtidoDAO.status+"].");

            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.compania = ordenSurtidoDAO.compania;
            pedidoDAO.flpedido = ordenSurtidoDAO.flpedido;
            if (!ds.exists(pedidoDAO))
                throw new WebException("No existe el Pedido ["+pedidoDAO+"]");
            
            ClienteDAO clienteDAO = new ClienteDAO();
            clienteDAO.compania = ordenSurtidoDAO.compania;
            clienteDAO.cliente = pedidoDAO.cliente;
            if (!ds.exists(clienteDAO))
                throw new WebException("No existe el Cliente ["+clienteDAO+"]");            

            try {
                ds.beginTransaction();

                //
                // Detalles
                //
                double totSurtidas = 0.0d;

                for (int i=0; i<array.size(); i++) {
                    JSONObject detalle = (JSONObject)array.get(i);
                    
                    String origen = detalle.get("origen").toString();
                    
                    log.debug("Origen: "+origen.toString());

                    if(origen.equals("a")){
                        // Obtengo datos para crear objeto
                        ProductoDAO productoDAO = new ProductoDAO();
                        productoDAO.compania = compania;
                        productoDAO.codigo = (String)detalle.get("codigo");
                        
                        if (!ds.exists(productoDAO))
                            throw new WebException("No existe este Producto ["+productoDAO+"].");         
                        
                        ListaPrecioCollection listaPrecioCollection = new ListaPrecioCollection();
                        listaPrecioCollection.compania = compania;
                        listaPrecioCollection.listaprecio = clienteDAO.listaprecio;
                        listaPrecioCollection.codigo = productoDAO.codigo;

                        ArrayList listasPrecio = ds.collection(listaPrecioCollection, listaPrecioCollection.getSQL());
                        if (listasPrecio.isEmpty()) {
                            throw new WebException("No existe el Precio de este Producto ["+productoDAO+"] para la Lista de Precios ["+clienteDAO.listaprecio+"].");
                        }

                        listaPrecioCollection = (ListaPrecioCollection)listasPrecio.get(0);
                        
                        double surtidas = Numero.getDoubleFromString(detalle.get("surtidas").toString());
                        totSurtidas += surtidas;   
                        
                        if(productoDAO.existencia < surtidas && productoDAO.tipoproducto.equals("P")){
                            throw new WebException("La cantidad surtida ["+surtidas+"] excede la existencia ["+productoDAO.existencia+"] del Producto ["+productoDAO+"].");
                        }
                        
                        // Mismo calculo al levantar pedido
                        
                        ProductoPedidoTO productoPedidoTO = new ProductoPedidoTO();

                        productoPedidoTO.agregado = System.currentTimeMillis();
                        Reflector.copyAllFields(productoDAO, productoPedidoTO);

                        productoPedidoTO.precioespecial = "0";
                        productoPedidoTO.usuario = null;
                        
                        productoPedidoTO.listaprecio = listaPrecioCollection.listaprecio;
                        productoPedidoTO.precio = listaPrecioCollection.precio;

                        // Los Pedidos de Clientes especiales no relizan la Validacion de Precios
                        //      por eso no importa que vaya el precio en cero
                        if (productoPedidoTO.precio<=0.0)
                            throw new WebException("El Precio de este Producto ["+productoDAO+"] es menor o igual a cero ["+Numero.getMoneda(productoPedidoTO.precio)+"].");

                        if (clienteDAO.prdescuento==null)
                            clienteDAO.prdescuento = 0.0d;
                        
                        //
                        // Busqueda de Promociones
                        //
                        productoPedidoTO.promociones = (ArrayList<PromocionTO>)ds.collection(new PromocionTO(),
                                "SELECT * FROM Promocion WHERE compania = '"+productoPedidoTO.compania
                                +"' AND (cliente IS NULL OR cliente = '"+clienteDAO.cliente+"') AND codigo = '"+productoPedidoTO.codigo
                                +"' AND status = 'PE' AND feiniciovigencia <= now() AND (fefinvigencia IS NULL OR fefinvigencia >= now()) "
                                +"ORDER BY escala DESC");

                        productoPedidoTO.existencia = productoDAO.existencia;
                        productoPedidoTO.prieps = productoDAO.ieps;
                        productoPedidoTO.priva = productoDAO.iva;
                        productoPedidoTO.cantidad = surtidas;
                        productoPedidoTO.prdescuento = clienteDAO.prdescuento;
                        if (productoPedidoTO.prdescuento > 1.0)
                            productoPedidoTO.prdescuento = Numero.redondea2(clienteDAO.prdescuento / 100.0);

                        productoPedidoTO.calculaNota();
                        
                        // Inserta objetos
                        
                        // Pedido Detalle
                        PedidoDetalleDAO pedidoDetalleDAO = new PedidoDetalleDAO();
                        pedidoDetalleDAO.compania = pedidoDAO.compania;
                        pedidoDetalleDAO.flpedido = pedidoDAO.flpedido;
                        pedidoDetalleDAO.codigo = productoDAO.codigo;                        
                        pedidoDetalleDAO.clave = "";
                        pedidoDetalleDAO.descripcion = productoDAO.descripcion;
                        pedidoDetalleDAO.costo = 0;
                        pedidoDetalleDAO.cantidad = surtidas;
                        pedidoDetalleDAO.preciolista = listaPrecioCollection.precio;
                        pedidoDetalleDAO.flpromocion = 0;
                        pedidoDetalleDAO.tipopromocion = "";
                        pedidoDetalleDAO.valorpromocion = 0.0d;
                        pedidoDetalleDAO.precio = listaPrecioCollection.precio;
                        pedidoDetalleDAO.preciocliente = productoPedidoTO.preciocliente;
                        pedidoDetalleDAO.importe = productoPedidoTO.importe;
                        pedidoDetalleDAO.prdescuentocomercial = 0.0d;
                        pedidoDetalleDAO.prdescuento = productoPedidoTO.prdescuento;
                        pedidoDetalleDAO.descuento = productoPedidoTO.descuento;
                        pedidoDetalleDAO.prieps = productoPedidoTO.prieps;
                        pedidoDetalleDAO.ieps = productoPedidoTO.ieps;
                        pedidoDetalleDAO.priva = productoPedidoTO.priva;
                        pedidoDetalleDAO.iva = productoPedidoTO.iva;
                        pedidoDetalleDAO.total = productoPedidoTO.total;
                        pedidoDetalleDAO.femodificacion = new Date();
                        pedidoDetalleDAO.precioespecial = productoPedidoTO.precioespecial;
                        pedidoDetalleDAO.surtidas = surtidas;
                        
                        ds.insert(pedidoDetalleDAO);
                        
                        // Orden surtido detale
                        OrdenSurtidoDetalleDAO ordenSurtidoDetalleDAO = new OrdenSurtidoDetalleDAO();
                        ordenSurtidoDetalleDAO.compania = compania;
                        ordenSurtidoDetalleDAO.flsurtido = Numero.getIntFromString(detalle.get("foliosurtido").toString());
                        ordenSurtidoDetalleDAO.fldsurtido = Numero.getIntFromString(detalle.get("linea").toString());
                        ordenSurtidoDetalleDAO.status = "PE";
                        ordenSurtidoDetalleDAO.codigo = productoDAO.codigo;
                        ordenSurtidoDetalleDAO.descripcion = productoDAO.descripcion;
                        ordenSurtidoDetalleDAO.ubicacion = "";
                        ordenSurtidoDetalleDAO.piezas = surtidas;
                        ordenSurtidoDetalleDAO.precio = pedidoDetalleDAO.precio;
                        ordenSurtidoDetalleDAO.total = surtidas * ordenSurtidoDetalleDAO.precio;
                        ordenSurtidoDetalleDAO.surtidas = surtidas;
                        
                        ds.insert(ordenSurtidoDetalleDAO);
                        
                    }else{
                        OrdenSurtidoDetalleDAO ordenSurtidoDetalleDAO = new OrdenSurtidoDetalleDAO();
                        ordenSurtidoDetalleDAO.compania = compania;
                        ordenSurtidoDetalleDAO.flsurtido = Numero.getIntFromString(detalle.get("foliosurtido").toString());
                        ordenSurtidoDetalleDAO.fldsurtido = Numero.getIntFromString(detalle.get("linea").toString());

                        if (!ds.exists(ordenSurtidoDetalleDAO))
                            throw new WebException("No existe este Detalle de Orden de Surtido ["+ordenSurtidoDetalleDAO+"].");

                        String codigo = (String)detalle.get("codigo");
                        if (ordenSurtidoDetalleDAO.codigo.compareTo(codigo)!=0)
                            throw new WebException("Este Detalle de Orden de Surtido ["+ordenSurtidoDetalleDAO+"] no es de este Codigo ["+codigo+"].");

                        PedidoDetalleDAO pedidoDetalleDAO = new PedidoDetalleDAO();
                        pedidoDetalleDAO.compania = pedidoDAO.compania;
                        pedidoDetalleDAO.flpedido = pedidoDAO.flpedido;
                        pedidoDetalleDAO.codigo = ordenSurtidoDetalleDAO.codigo;

                        if (!ds.exists(pedidoDetalleDAO))
                            throw new WebException("No existe este Detalle de Pedido ["+pedidoDetalleDAO+"].");                    

                        double surtidas = Numero.getDoubleFromString(detalle.get("surtidas").toString());
                        totSurtidas += surtidas;                                       

                        if (surtidas > 0.00) {
                            ordenSurtidoDetalleDAO.surtidas += surtidas;
                            ds.update(ordenSurtidoDetalleDAO, new String[] {"surtidas"});

                            pedidoDetalleDAO.surtidas += surtidas;
                            ds.update(pedidoDetalleDAO, new String[] {"surtidas"});
                        }
                    }
                }

                for (int i=0; i<arraycajas.size(); i++) {
                    JSONObject detallecaja = (JSONObject)arraycajas.get(i);

                    OrdenSurtidoDetalleCajaDAO ordenSurtidoDetalleCajaDAO = new OrdenSurtidoDetalleCajaDAO();
                    ordenSurtidoDetalleCajaDAO.compania = compania;
                    ordenSurtidoDetalleCajaDAO.flsurtido = Numero.getIntFromString(detallecaja.get("foliosurtido").toString());
                    ordenSurtidoDetalleCajaDAO.fldsurtido = Numero.getIntFromString(detallecaja.get("linea").toString());
                    ordenSurtidoDetalleCajaDAO.flcaja = Numero.getIntFromString(detallecaja.get("caja").toString());
                    ordenSurtidoDetalleCajaDAO.status = Constantes.ESTADO_PENDIENTE;
                    ordenSurtidoDetalleCajaDAO.codigo = detallecaja.get("codigo").toString();
                    ordenSurtidoDetalleCajaDAO.descripcion = detallecaja.get("descripcion").toString();
                    ordenSurtidoDetalleCajaDAO.surtidas = Numero.getDoubleFromString(detallecaja.get("surtidas").toString());

                    ds.insert(ordenSurtidoDetalleCajaDAO);
                }

                // Piezas Surtidas
                ordenSurtidoDAO.surtidas += totSurtidas;
                ds.update(ordenSurtidoDAO, new String[] {"surtidas"});


                //
                // Estatus de Orden de Surtido
                //
                ordenSurtidoDAO.status = Constantes.ESTADO_TERMINADO_SURTIR;
                ordenSurtidoDAO.fechastatus = new Date();
                ordenSurtidoDAO.fechatermino = new Date();
                ordenSurtidoDAO.surtidor = usuario;
                ds.update(ordenSurtidoDAO, new String[] {"status", "fechastatus", "fechatermino", "surtidor"});

                //
                // Bitacora
                //
                OrdenSurtidoBitacoraDAO ordenSurtidoBitacoraDAO = new OrdenSurtidoBitacoraDAO();
                Reflector.copyAllFields(ordenSurtidoDAO, ordenSurtidoBitacoraDAO);
                ordenSurtidoBitacoraDAO.id = null;
                ordenSurtidoBitacoraDAO.fechabitacora = new Date();
                ordenSurtidoBitacoraDAO.usuario = usuario;
                ordenSurtidoBitacoraDAO.status = Constantes.ESTADO_TERMINADO_SURTIR;

                ds.insert(ordenSurtidoBitacoraDAO);
                
                ReferenciasSurtidoDAO referenciassurtidoDAO = new ReferenciasSurtidoDAO();
                referenciassurtidoDAO.compania = ordenSurtidoDAO.compania;
                referenciassurtidoDAO.flsurtido = ordenSurtidoDAO.flsurtido;
                referenciassurtidoDAO.chofer = chofer;
                referenciassurtidoDAO.placas = placas;
                referenciassurtidoDAO.unidad = unidad;
                
                ds.insert(referenciassurtidoDAO);

                //
                // Se coloca ESTADO_TERMINADO_SURTIR al Pedido cuando todas las Ordenes de Surtido del Pedido se han Terminado
                //
                int os = ds.count(ordenSurtidoDAO, ordenSurtidoDAO.getWherePedido()+" AND status != '"+Constantes.ESTADO_CANCELADO+"'");
                int ost = ds.count(ordenSurtidoDAO, ordenSurtidoDAO.getWherePedido()+" AND status = '"+Constantes.ESTADO_TERMINADO_SURTIR+"'");
                
                log.debug("OS: "+os);
                log.debug("OST: "+ost);

                if (os==ost) {
                    pedidoDAO.status = Constantes.ESTADO_TERMINADO_SURTIR;
                    pedidoDAO.femodificacion = new Date();
                    ds.update(pedidoDAO, new String[] {"status", "femodificacion"});

                    PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
                    Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
                    pedidoBitacoraDAO.status = Constantes.ESTADO_TERMINADO_SURTIR;
                    pedidoBitacoraDAO.fechabitacora = new Date();
                    pedidoBitacoraDAO.usuario = usuario;

                    ds.insert(pedidoBitacoraDAO);
                }
                //
                //
                //paso los valores del surtido a la verificacion y verifico todo
                contenedores = new ArrayList();
                
                if (pedidoDAO.status.compareTo(Constantes.ESTADO_TERMINADO_SURTIR)==0){
                    ContenedorSurtidoDAO contenedorSurtidoDAO = new ContenedorSurtidoDAO();
                    Reflector.copyAllFields(pedidoDAO, contenedorSurtidoDAO);
                    Reflector.copyAllFields(ordenSurtidoDAO, contenedorSurtidoDAO);
                    contenedorSurtidoDAO.flcontenedor = GenericDAO.obtenerSiguienteFolio(ds, contenedorSurtidoDAO.compania, Constantes.FOLIO_CONTENEDORSURTIDO);
                    contenedorSurtidoDAO.florden = contenedorSurtidoDAO.flcontenedor;
                    contenedorSurtidoDAO.status = Constantes.ESTADO_TERMINADO;
                    contenedorSurtidoDAO.fechastatus = new Date();
                    contenedorSurtidoDAO.usuario = usuario;
                    contenedorSurtidoDAO.fecha = new Date();
                    contenedorSurtidoDAO.tiempo = System.currentTimeMillis();
                    contenedorSurtidoDAO.equipo = pedidoDAO.almacen;
                    contenedorSurtidoDAO.verificador = ordenSurtidoDAO.surtidor;
                    contenedorSurtidoDAO.fechainicio = new Date();
                    contenedorSurtidoDAO.fechatermino = new Date();
                    contenedorSurtidoDAO.surtidas = 0.0;
                    contenedorSurtidoDAO.total = 0.0;
                    contenedorSurtidoDAO.verificadas = 0.0;
                    contenedorSurtidoDAO.observaciones = null;

                    ds.insert(contenedorSurtidoDAO);

                    ContenedorSurtidoBitacoraDAO contenedorSurtidoBitacoraDAO = new ContenedorSurtidoBitacoraDAO();
                    Reflector.copyAllFields(contenedorSurtidoDAO, contenedorSurtidoBitacoraDAO);
                    contenedorSurtidoBitacoraDAO.id = null;
                    contenedorSurtidoBitacoraDAO.fechabitacora = new Date();
                    contenedorSurtidoBitacoraDAO.usuario = usuario;
                    contenedorSurtidoBitacoraDAO.status = Constantes.ESTADO_PENDIENTE;

                    ds.insert(contenedorSurtidoBitacoraDAO);

                    int fldcontenedor = 1;
                    ArrayList<OrdenSurtidoDetalleDAO> detallesos = ds.select(new OrdenSurtidoDetalleDAO(), ordenSurtidoDAO.getWhere());
                    for(OrdenSurtidoDetalleDAO ordenSurtidoDetalleDAO : detallesos) {
                        ContenedorSurtidoDetalleDAO contenedorSurtidoDetalleDAO = new ContenedorSurtidoDetalleDAO();
                        Reflector.copyAllFields(ordenSurtidoDetalleDAO, contenedorSurtidoDetalleDAO);

                        //
                        // Solo Detalles de Surtido con Surtidas
                        //
                        // Cambio: 15 Junio, 2021
                        // Se pasan todas las lineas, no importa si tienen piezas surtidas o no.
                        // Ellos quieren ver todas las lineas del Pedido en el Contenedor, para saber todas las Piezas Solicitadas
                        // 
                        //if (ordenSurtidoDetalleDAO.surtidas==0.0)
                        //    continue;

                        // Verificamos la cantidad surtida
                        contenedorSurtidoDetalleDAO.surtidas = ordenSurtidoDetalleDAO.surtidas;

                        //
                        // Solo Detalles de Surtido con Piezas Positivas
                        //
                        // Cambio: 15 Junio, 2021
                        // Se pasan todas las lineas, no importa si tienen piezas surtidas o no.
                        // Ellos quieren ver todas las lineas del Pedido en el Contenedor, para saber todas las Piezas Solicitadas
                        // 
                        //if (contenedorSurtidoDetalleDAO.surtidas<=0.0)
                        //    continue;

                        contenedorSurtidoDetalleDAO.flcontenedor = contenedorSurtidoDAO.flcontenedor;
                        contenedorSurtidoDetalleDAO.fldcontenedor = fldcontenedor++;
                        contenedorSurtidoDetalleDAO.status = Constantes.ESTADO_TERMINADO;
                        contenedorSurtidoDetalleDAO.verificadas = contenedorSurtidoDetalleDAO.surtidas;
                        contenedorSurtidoDetalleDAO.total = Numero.redondea(contenedorSurtidoDetalleDAO.surtidas * contenedorSurtidoDetalleDAO.precio);

                        ds.insert(contenedorSurtidoDetalleDAO);

                        contenedorSurtidoDAO.surtidas += contenedorSurtidoDetalleDAO.surtidas;
                        contenedorSurtidoDAO.total += contenedorSurtidoDetalleDAO.total;
                        
                        //inicio descuente de inventario
                        log.debug("Inicio descuente de inventario");
                        
                        String tipoproducto = "";
                        String sql ="SELECT tipoproducto FROM producto p " +
                            "WHERE p.compania = '"+contenedorSurtidoDetalleDAO.compania+"' AND p.codigo = '"+contenedorSurtidoDetalleDAO.codigo+"'";
                        
                        ArrayList<DatabaseRecordEntity> tiposproducto = ds.collection(sql);
                        for (DatabaseRecordEntity record : tiposproducto) {
                            tipoproducto = record.getString("tipoproducto");
                        }
                        
                        log.debug("Tipo Producto: "+tipoproducto);
                        
                        if (tipoproducto.equals("P")){
                            double existenciainicial = 0.0;
                            double cantidadamodificar = 0.0;
                            double existenciafinal = 0.0;
                            double existenciasobrante = 0.0;
                            double existenciaalmacen = 0.0;
                            
                            MultialmacenDAO multialmacenprincipalDAO = new MultialmacenDAO();
                            multialmacenprincipalDAO.compania = contenedorSurtidoDetalleDAO.compania;
                            multialmacenprincipalDAO.codigo = contenedorSurtidoDetalleDAO.codigo;
                            multialmacenprincipalDAO.almacen = Integer.parseInt(contenedorSurtidoDAO.equipo);
                            
                            if (!ds.exists(multialmacenprincipalDAO)){
                                multialmacenprincipalDAO.compania = contenedorSurtidoDetalleDAO.compania;
                                multialmacenprincipalDAO.codigo = contenedorSurtidoDetalleDAO.codigo;
                                multialmacenprincipalDAO.almacen = Integer.parseInt(contenedorSurtidoDAO.equipo);
                                multialmacenprincipalDAO.existencia = 0.0;
                                multialmacenprincipalDAO.descripcion = "GENERACION AUTOMATICA";
                                multialmacenprincipalDAO.status = "A";
                                multialmacenprincipalDAO.ubicacion = "GENERACION AUTOMATICA";
                                  
                                ds.insert(multialmacenprincipalDAO);
                                   
                                log.debug("Se inserta el nuevo almacen: "+multialmacenprincipalDAO.toString());
                            }
                            
                            String sqlI ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                                    "WHERE ma.compania = '"+contenedorSurtidoDetalleDAO.compania+"' AND ma.codigo = '"+contenedorSurtidoDetalleDAO.codigo+"' AND almacen = '"+contenedorSurtidoDAO.equipo+"'";
                            ArrayList<DatabaseRecordEntity> multialmacen = ds.collection(sqlI);
                            for (DatabaseRecordEntity record : multialmacen) {
                                existenciaalmacen = record.getDouble("existencia");
                            }
                            
                            log.debug("Piezas verificadas: "+contenedorSurtidoDetalleDAO.verificadas+"| Existencia almacen: "+existenciaalmacen);
                            
                            String sqlII ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                                "WHERE ma.compania = '"+contenedorSurtidoDetalleDAO.compania+"' AND ma.codigo = '"+contenedorSurtidoDetalleDAO.codigo+"'";
                            ArrayList<DatabaseRecordEntity> existenciainicialm = ds.collection(sqlII);
                            for (DatabaseRecordEntity record : existenciainicialm) {
                                existenciainicial = record.getDouble("existencia");
                            }
                                
                            log.debug("Existencia inicial: "+existenciainicial);
                            
                            if (contenedorSurtidoDetalleDAO.verificadas > existenciaalmacen){
                                log.debug("La cantidad surtida es mayor a la existencia en el almacen.");
                                
                                existenciasobrante = contenedorSurtidoDetalleDAO.verificadas - existenciaalmacen;
                                log.debug("Existencia sobrante: "+existenciasobrante);

                                cantidadamodificar = contenedorSurtidoDetalleDAO.verificadas;
                                
                                log.debug("Cantidad disminuida: "+cantidadamodificar);
                                
                                MultialmacenDAO multialmacenDAO = new MultialmacenDAO();
                                multialmacenDAO.compania = contenedorSurtidoDetalleDAO.compania;
                                multialmacenDAO.codigo = contenedorSurtidoDetalleDAO.codigo;
                                multialmacenDAO.almacen = Integer.parseInt(contenedorSurtidoDAO.equipo);
                                
                                if (ds.exists(multialmacenDAO)){
                                    log.debug("Existencia actual: "+multialmacenDAO.existencia);
                                }
                                
                                multialmacenDAO.existencia = 0.0;
                                ds.update(multialmacenDAO, new String[] {"existencia"});
                                
                                log.debug("Existencia Actualizada: "+multialmacenDAO.existencia);
                                
                                MultialmacenDAO multialmacenDAOI = new MultialmacenDAO();
                                multialmacenDAOI.compania = contenedorSurtidoDetalleDAO.compania;
                                multialmacenDAOI.codigo = contenedorSurtidoDetalleDAO.codigo;
                                multialmacenDAOI.almacen = 2;
                                
                                if (!ds.exists(multialmacenDAOI)){
                                    multialmacenDAOI.compania = contenedorSurtidoDetalleDAO.compania;
                                    multialmacenDAOI.codigo = contenedorSurtidoDetalleDAO.codigo;
                                    multialmacenDAOI.almacen = 2;
                                    multialmacenDAOI.existencia = existenciasobrante;
                                    multialmacenDAOI.descripcion = "FALTANTES";
                                    multialmacenDAOI.status = "A";
                                    multialmacenDAOI.ubicacion = "FALTANTES";
                                    
                                    ds.insert(multialmacenDAOI);
                                    
                                    log.debug("Se inserta el nuevo almacen: "+multialmacenDAOI.toString());
                                } else {
                                    multialmacenDAOI.existencia = multialmacenDAOI.existencia + existenciasobrante;
                                    ds.update(multialmacenDAOI, new String[] {"existencia"});
                                    
                                    log.debug("Se actualiza la existencia del Almacen: "+multialmacenDAOI.existencia);
                                }
                                
                                String sqlIII ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                                    "WHERE ma.compania = '"+contenedorSurtidoDetalleDAO.compania+"' AND ma.codigo = '"+contenedorSurtidoDetalleDAO.codigo+"' AND almacen NOT IN ('2')";
                                ArrayList<DatabaseRecordEntity> existenciafinalm = ds.collection(sqlIII);
                                for (DatabaseRecordEntity record : existenciafinalm) {
                                    existenciafinal = record.getDouble("existencia");
                                }
                                
                                log.debug("Existencia Final: "+existenciafinal);
                                
                                KardexProductoDAO kardexProductoDAO = new KardexProductoDAO();
                                kardexProductoDAO.compania = contenedorSurtidoDetalleDAO.compania;
                                kardexProductoDAO.codigo = contenedorSurtidoDetalleDAO.codigo;
                                kardexProductoDAO.id = System.currentTimeMillis();
                                kardexProductoDAO.tipomovimiento = "SUR";
                                kardexProductoDAO.femovimiento = new Date();
                                kardexProductoDAO.existencia = existenciainicial;
                                kardexProductoDAO.cantidad = contenedorSurtidoDetalleDAO.verificadas;
                                kardexProductoDAO.existenciafinal = existenciafinal;
                                kardexProductoDAO.referencia = pedidoDAO.referencia;
                                kardexProductoDAO.usuario = usuario;

                                ds.insert(kardexProductoDAO);

                                ProductoDAO productoDAOI = new ProductoDAO();
                                productoDAOI.compania = contenedorSurtidoDetalleDAO.compania;
                                productoDAOI.codigo = contenedorSurtidoDetalleDAO.codigo;
                                
                                if(ds.exists(productoDAOI)){
                                    log.debug("Existencia antes de actualizar: "+productoDAOI.existencia);
                                }
                                
                                productoDAOI.existencia = existenciafinal;

                                ds.update(productoDAOI, new String[] {"existencia"});
                                
                                log.debug("Existencia Actualizada: "+productoDAOI.existencia);
                                
                            } else {
                                log.debug("La cantidad surtida es menor que la existencia en el almacen.");
                                
                                existenciasobrante = existenciaalmacen - contenedorSurtidoDetalleDAO.verificadas;
                                
                                log.debug("Existencia sobrante en el almacen: "+existenciasobrante);
                                
                                MultialmacenDAO multialmacenDAOII = new MultialmacenDAO();
                                multialmacenDAOII.compania = contenedorSurtidoDetalleDAO.compania;
                                multialmacenDAOII.codigo = contenedorSurtidoDetalleDAO.codigo;
                                multialmacenDAOII.almacen = Integer.parseInt(contenedorSurtidoDAO.equipo);
                                
                                if (!ds.exists(multialmacenDAOII)){
                                    log.debug("Existencia actual en el almacen: "+multialmacenDAOII.existencia);
                                }
                                
                                multialmacenDAOII.existencia = existenciasobrante;
                                ds.update(multialmacenDAOII, new String[] {"existencia"});
                                
                                log.debug("Existencia actualizada: "+multialmacenDAOII.existencia);
                                
                                String sqlIV ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                                    "WHERE ma.compania = '"+contenedorSurtidoDetalleDAO.compania+"' AND ma.codigo = '"+contenedorSurtidoDetalleDAO.codigo+"' AND almacen NOT IN ('2')";
                                ArrayList<DatabaseRecordEntity> existenciafinalm = ds.collection(sqlIV);
                                for (DatabaseRecordEntity record : existenciafinalm) {
                                    existenciafinal = record.getDouble("existencia");
                                }
                                
                                log.debug("Existencia Final: "+existenciafinal);
                                
                                KardexProductoDAO kardexProductoDAO = new KardexProductoDAO();
                                kardexProductoDAO.compania = contenedorSurtidoDetalleDAO.compania;
                                kardexProductoDAO.codigo = contenedorSurtidoDetalleDAO.codigo;
                                kardexProductoDAO.id = System.currentTimeMillis();
                                kardexProductoDAO.tipomovimiento = "SUR";
                                kardexProductoDAO.femovimiento = new Date();
                                kardexProductoDAO.existencia = existenciainicial;
                                kardexProductoDAO.cantidad = contenedorSurtidoDetalleDAO.verificadas;
                                kardexProductoDAO.existenciafinal = existenciafinal;
                                kardexProductoDAO.referencia = pedidoDAO.referencia;
                                kardexProductoDAO.usuario = usuario;

                                ds.insert(kardexProductoDAO);

                                ProductoDAO productoDAOII = new ProductoDAO();
                                productoDAOII.compania = contenedorSurtidoDetalleDAO.compania;
                                productoDAOII.codigo = contenedorSurtidoDetalleDAO.codigo;
                                
                                if(ds.exists(productoDAOII)){
                                    log.debug("Existencia antes de actualizar: "+productoDAOII.existencia);
                                }
                                
                                productoDAOII.existencia = existenciafinal;

                                ds.update(productoDAOII, new String[] {"existencia"});
                                
                                log.debug("Existencia Actualizada: "+productoDAOII.existencia);
                            }
                        }
                    }

                    ds.update(contenedorSurtidoDAO, new String[] {"surtidas", "total"});

                    contenedores.add(contenedorSurtidoDAO);
                    
                    if(contenedores!=null){
                        pedidoDAO.status = Constantes.ESTADO_ENTREGADO;
                        ds.update(pedidoDAO, new String[] {"status"});

                        PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
                        Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
                        pedidoBitacoraDAO.status = Constantes.ESTADO_ENTREGADO;
                        pedidoBitacoraDAO.fechabitacora = new Date();
                        pedidoBitacoraDAO.usuario = usuario;

                        ds.insert(pedidoBitacoraDAO);
                        
                        contenedorSurtidoDAO.verificadas = contenedorSurtidoDAO.surtidas;
                        ds.update(contenedorSurtidoDAO, new String[] {"verificadas"});
                    }
                    
                }
                
                ds.commit();
            } catch(Exception e) {
                ds.rollback();

                throw e;
            }
            //
            //
            //

            MensajeTO mensajeTO = new MensajeTO();
            mensajeTO.msg = "OK";

            PrintWriter out = response.getWriter();
            JSON.writeObject(out, mensajeTO);
            out.close();

        } catch(WebException e) {
            ErrorTO errorTO = new ErrorTO();
            errorTO.fromException(e);

            try {
                PrintWriter out = response.getWriter();
                JSON.writeObject(out, errorTO);
                out.close();

            } catch(Exception ex) {
                throw new WebException(ex.getMessage());
            }

        } catch(Exception e) {
            log.error(e.getMessage(), e);

            ErrorTO errorTO = new ErrorTO();
            errorTO.fromException(e);

            try {
                PrintWriter out = response.getWriter();
                JSON.writeObject(out, errorTO);
                out.close();

            } catch(Exception ex) {
                throw new WebException(ex.getMessage());
            }
        }
    }
    
    public ArrayList getContenedores() {
        return contenedores;
    }
}