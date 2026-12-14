package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Fecha;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import mx.com.quezada.web.cfdi.imp.ComprobanteCFDImp;
import mx.com.quezada.web.cfdi.imp.ExtraccionImp;
import mx.com.quezada.web.cfdi.RespuestaComprobante;
import mx.com.quezada.web.cfdi.TimbradoSWCFDImp;
import mx.com.quezada.web.cfdi.entity.ComprobanteCFD;
import mx.com.quezada.web.cfdi.entity.TimbradoCFD;
import mx.com.quezada.web.cfdi.imp.DocumentoImp;
import mx.com.quezada.web.cfdi.imp.ReceptorImp;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.entity.ASPELCFDIDAO;
import mx.com.quezada.web.dao.entity.ASPELDetalleFacturaDAO;
import mx.com.quezada.web.dao.entity.ASPELFacturaDAO;
import mx.com.quezada.web.dao.entity.BitacoraFacturacionDAO;
import mx.com.quezada.web.dao.entity.CertificadoSelloDigitalDAO;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDetalleDAO;
import mx.com.quezada.web.dao.entity.DireccionDAO;
import mx.com.quezada.web.dao.entity.DireccionFiscalDAO;
import mx.com.quezada.web.dao.entity.KardexProductoDAO;
import mx.com.quezada.web.dao.entity.MYSQLCFDIDAO;
import mx.com.quezada.web.dao.entity.MultialmacenDAO;
import mx.com.quezada.web.dao.entity.ObservacionesDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.dao.entity.PedidoDetalleDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.dao.entity.VendedorDAO;
import mx.com.quezada.web.to.ASPELDetalleFacturaTO;
import mx.com.quezada.web.to.AgrupadorContenedoresTO;
import mx.com.quezada.web.to.AgrupadorDetallesContenedoresTO;
import mx.com.quezada.web.to.ContenedorSurtidoDetalleAgregadoTO;
import mx.com.quezada.web.util.Configuracion;
import mx.com.quezada.web.util.Constantes;
import mx.gob.sat.timbreFiscalDigital.TimbreFiscalDigitalDocument;
import org.apache.log4j.Logger;

/**
 *
 * @author joelbecerramiranda
 */
public class FacturaBussines {
    static Logger log = Logger.getLogger(FacturaBussines.class.getName());
    private DatabaseServices ds;
    private ArrayList facturadas;
    private StringBuilder errores;

    public void setDatabaseServices(DatabaseServices ds) {
        this.ds = ds;
    }

    public void factura(String registros, String usuario, String compania, String metodoPago, String formaPago, String usoDeCFDI) throws Exception {
        facturadas = new ArrayList();
        errores = new StringBuilder();
        
        log.debug("MetodoPagoFactura ["+metodoPago+"] ... ");
        log.debug("FormaPagoFactura ["+formaPago+"] ... ");
        log.debug("UsoDeCFDIFactura ["+usoDeCFDI+"] ... ");
        
        if(metodoPago == null)
            throw new WebException("No se especifico el metodo de pago null");
        else        
            if(formaPago.trim().length()==0)
                throw new WebException("El metodo de pago esta vacio");
        
        if(formaPago == null)
            throw new WebException("No se especifico la forma de pago null");
        else
            if(formaPago.trim().length()==0)
                throw new WebException("La forma de pago esta vacio");
        
        HashMap<String,AgrupadorContenedoresTO> agrupadorDeContenedores = new HashMap<>();
        
        String[] tokens = registros.split("\\|");
        for (String token : tokens) {
            if (token.isEmpty())
                continue;
            String[] tokensD = token.split(";");
            if (tokensD.length<2)
                continue;

            ContenedorSurtidoDAO contenedorSurtidoDAO = new ContenedorSurtidoDAO();
            contenedorSurtidoDAO.compania = compania;
            contenedorSurtidoDAO.flcontenedor = Numero.getIntFromString(tokensD[1]);
            if (!ds.exists(contenedorSurtidoDAO))
                throw new WebException("No existe este Contenedor Surtido ["+contenedorSurtidoDAO+"]");
            
            if(contenedorSurtidoDAO.status.equals(Constantes.ESTADO_PENDIENTE_TIMBRAR))
                throw new WebException("El Contenedor Surtido ["+contenedorSurtidoDAO.flcontenedor+"] esta pendiente de timbrar");
            
            if(contenedorSurtidoDAO.status.equals(Constantes.ESTADO_TIMBRADO))
                throw new WebException("El Contenedor Surtido ["+contenedorSurtidoDAO.flcontenedor+"] ya esta timbrado");
            
            if(contenedorSurtidoDAO.status.equals(Constantes.ESTADO_FACTURADO))
                throw new WebException("El Contenedor Surtido ["+contenedorSurtidoDAO.flcontenedor+"] ya esta facturado");

            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.compania = contenedorSurtidoDAO.compania;
            pedidoDAO.flpedido = contenedorSurtidoDAO.flpedido;
            if (!ds.exists(pedidoDAO))
                throw new WebException("No existe este Pedido ["+pedidoDAO+"]");

            ClienteDAO clienteDAO = new ClienteDAO();
            clienteDAO.compania = pedidoDAO.compania;
            clienteDAO.cliente = pedidoDAO.cliente;
            if (!ds.exists(clienteDAO))
                throw new WebException("No existe este Cliente ["+clienteDAO+"]");
            
            AgrupadorDetallesContenedoresTO agrupadorDetallesContenedoresTO = new AgrupadorDetallesContenedoresTO();
            agrupadorDetallesContenedoresTO.contenedorSurtidoDAO = contenedorSurtidoDAO;
            agrupadorDetallesContenedoresTO.pedidoDAO = pedidoDAO;

            
            AgrupadorContenedoresTO agrupadorContenedoresTO = agrupadorDeContenedores.get(clienteDAO.cliente);
            if (agrupadorContenedoresTO==null)
                agrupadorContenedoresTO = new AgrupadorContenedoresTO();
            
            agrupadorContenedoresTO.agrupadorDetallesContenedoresTO.add(agrupadorDetallesContenedoresTO);
            agrupadorContenedoresTO.clienteDAO = clienteDAO;
            agrupadorContenedoresTO.compania = contenedorSurtidoDAO.compania;
            agrupadorContenedoresTO.flpedido = pedidoDAO.flpedido;
            agrupadorDeContenedores.put(clienteDAO.cliente, agrupadorContenedoresTO);
            
        }
        
        try {
                ds.beginTransaction();
                
                facturaContenedores(registros, usuario, metodoPago, formaPago, usoDeCFDI, compania);

                ds.commit();
        } catch(Exception e) {
                ds.rollback();

                log.error(e.getMessage(), e);
                errores.append("Error al Generar la Factura del Contenedor [")
                        .append("").append("] {").append(e.getMessage())
                        .append("}").append("<br>");
        }        
    }

    public boolean facturaContenedores(String registros, String usuario, String metodo, String forma, String uso, String compania) throws Exception {
        try {
            //ds.beginTransaction();
            // Genera las Facturas
            String[] tokens = registros.split("\\|");
            for (String token : tokens) {
                if (token.isEmpty())
                    continue;

                log.debug("Son ["+tokens.length+"] registros");

                String[] tokensD = token.split(";");
                if (tokensD.length<2)
                    continue;

                //
                    ContenedorSurtidoDAO contenedorSurtidoDAO = new ContenedorSurtidoDAO();
                    contenedorSurtidoDAO.compania = compania;
                    contenedorSurtidoDAO.flcontenedor = Numero.getIntFromString(tokensD[1]);
                    if (!ds.exists(contenedorSurtidoDAO))
                        throw new WebException("No existe este Contenedor Surtido ["+contenedorSurtidoDAO+"]");

                    PedidoDAO pedidoDAO = new PedidoDAO();
                    pedidoDAO.compania = contenedorSurtidoDAO.compania;
                    pedidoDAO.flpedido = contenedorSurtidoDAO.flpedido;
                    if (!ds.exists(pedidoDAO))
                        throw new WebException("No existe este Pedido ["+pedidoDAO+"]");

                    ClienteDAO clienteDAO = new ClienteDAO();
                    clienteDAO.compania = pedidoDAO.compania;
                    clienteDAO.cliente = pedidoDAO.cliente;
                    if (!ds.exists(clienteDAO))
                        throw new WebException("No existe este Cliente ["+clienteDAO+"]");


                    // Agrupo detalles por Codigo
                    HashMap<String, ContenedorSurtidoDetalleAgregadoTO> codigos = new HashMap<>();

                    ArrayList<ContenedorSurtidoDetalleDAO> detalles = ds.select(new ContenedorSurtidoDetalleDAO(), contenedorSurtidoDAO.getWhere(), "codigo");
                    for (ContenedorSurtidoDetalleDAO contenedorSurtidoDetalleDAO : detalles) {
                        // Solo verificadas mayores a cero
                        if (contenedorSurtidoDetalleDAO.verificadas<=0.0d)
                            continue;

                        ContenedorSurtidoDetalleAgregadoTO contenedorSurtidoDetalleAgregadoTO = codigos.get(contenedorSurtidoDetalleDAO.codigo);
                        if (contenedorSurtidoDetalleAgregadoTO==null)
                            contenedorSurtidoDetalleAgregadoTO = new ContenedorSurtidoDetalleAgregadoTO();

                        contenedorSurtidoDetalleAgregadoTO.compania = contenedorSurtidoDetalleDAO.compania;
                        contenedorSurtidoDetalleAgregadoTO.flcontenedor = contenedorSurtidoDetalleDAO.flcontenedor;
                        contenedorSurtidoDetalleAgregadoTO.codigo = contenedorSurtidoDetalleDAO.codigo;
                        contenedorSurtidoDetalleAgregadoTO.surtidas += contenedorSurtidoDetalleDAO.surtidas;
                        contenedorSurtidoDetalleAgregadoTO.precio = contenedorSurtidoDetalleDAO.precio;
                        contenedorSurtidoDetalleAgregadoTO.total += contenedorSurtidoDetalleDAO.total;
                        contenedorSurtidoDetalleAgregadoTO.verificadas += contenedorSurtidoDetalleDAO.verificadas;

                        codigos.put(contenedorSurtidoDetalleAgregadoTO.codigo, contenedorSurtidoDetalleAgregadoTO);
                    }
                    //

                    int almacen = Integer.parseInt(contenedorSurtidoDAO.equipo);

                    // Checa disponibilidad de inventario de todos los detalles, en el almacen del Cliente
                    checaDisponibilidadInventario(contenedorSurtidoDAO, codigos.values(), almacen);

                    //
                    log.debug("Son ["+codigos.values().size()+"] Detalles de ContenedorSurtidoDetalleAgregadoTO.");

                    ArrayList<ContenedorSurtidoDetalleAgregadoTO> detallesAgregar = new ArrayList<>();
                    detallesAgregar.addAll(codigos.values());
                    
                    ASPELFacturaDAO aspelFacturaDAO = creaFacturaASPEL("FA", clienteDAO, contenedorSurtidoDAO, detallesAgregar, usuario, metodo, forma, uso);
                    aspelFacturaDAO = timbraFactura(contenedorSurtidoDAO.compania, aspelFacturaDAO);
                    afectaInventario(compania, aspelFacturaDAO, ds, usuario);
                    generaCuentaPorCobrar(compania, aspelFacturaDAO, ds, usuario);   

                    contenedorSurtidoDAO.status = Constantes.ESTADO_FACTURADO;
                    ds.update(contenedorSurtidoDAO, new String[] {"status"});   
                }
                //ds.commit();
            }catch(Exception e) {   
                //ds.rollback();
                log.error(e.getMessage());            
                throw new WebException(e.getMessage());
        }
        return true;
    }

    private void checaDisponibilidadInventario(ContenedorSurtidoDAO contenedorSurtidoDAO, Collection<ContenedorSurtidoDetalleAgregadoTO> detalles, int almacen) throws Exception {
    
        StringBuilder errores = new StringBuilder();

        for (ContenedorSurtidoDetalleAgregadoTO contenedorSurtidoDetalleAgregadoTO : detalles) {
            
            ProductoDAO productoDAO = new ProductoDAO(contenedorSurtidoDAO.compania, contenedorSurtidoDetalleAgregadoTO.codigo);
            if (!ds.exists(productoDAO)){
                errores.append("<li>");
                errores.append("No existe este Producto [").append(productoDAO).append("]");
            }

            log.info(Reflector.toStringAllFields(productoDAO));

            //
            // Existencia de Producto
            //
            
            if(productoDAO.tipoproducto.equals("S"))
                continue;
            
            double existenciaInicial = Numero.redondea2(productoDAO.existencia);
            productoDAO.existencia =  (existenciaInicial - contenedorSurtidoDetalleAgregadoTO.verificadas);
            if (productoDAO.existencia<0.0) {
                errores.append("<li>");
                errores.append("No hay Existencia suficiente en el Producto [").append(productoDAO)
                        .append("] para facturar [").append(contenedorSurtidoDetalleAgregadoTO.verificadas).append("] piezas.");
            }

            // Existencia MultiAlmacen
            MultialmacenDAO multialmacenOrigenDAO = new MultialmacenDAO();
            multialmacenOrigenDAO.codigo = productoDAO.codigo;
            multialmacenOrigenDAO.almacen = almacen;
            multialmacenOrigenDAO.compania = productoDAO.compania;
            if (!ds.exists(multialmacenOrigenDAO)){
                errores.append("<li>");
                errores.append("No existe este Producto [").append(productoDAO).append("] en el MultiAlmacen [").append(multialmacenOrigenDAO).append("]");
            }
            
            double multialmacenExistenciaInicial = Numero.redondea2(multialmacenOrigenDAO.existencia);
            multialmacenOrigenDAO.existencia = (multialmacenExistenciaInicial - contenedorSurtidoDetalleAgregadoTO.verificadas);
            if (multialmacenOrigenDAO.existencia<0.0) {
                errores.append("<li>");
                errores.append("No hay Existencia suficiente en el Producto [").append(productoDAO)
                        .append("] en el MultiAlamacen [").append(multialmacenOrigenDAO)
                        .append("] para facturar [").append(contenedorSurtidoDetalleAgregadoTO.verificadas).append("] piezas.");
            }
        }

        if (errores.length()>0) {
            errores.append("<br>");
            throw new WebException(errores.toString());
        }
    }
    
    private void generaCuentaPorCobrar(String compania, ASPELFacturaDAO aspelFacturaDAO, DatabaseServices ds, String usuario) throws Exception {

        ClienteDAO clienteDAO = new ClienteDAO();
        clienteDAO.compania = compania;
        clienteDAO.cliente = aspelFacturaDAO.CVE_CLPV;
        
        if (!ds.exists(clienteDAO))
            throw new WebException("No existe este Cliente ["+clienteDAO+"]");

        log.debug("Saldo actual del cliente: " + clienteDAO.saldo);
        log.debug("Importe de la factura: " + aspelFacturaDAO.IMPORTE);
        // Saldo del Cliente
        clienteDAO.saldo = aspelFacturaDAO.IMPORTE + clienteDAO.saldo;
        ds.update(clienteDAO, new String[] {"saldo"});
        
        log.debug("Saldo Final del cliente: " + clienteDAO.saldo);
        
        if (clienteDAO.credito.equals("S")){
            CuentaPorCobrarBussines cuentaPorCobrarBussines = new CuentaPorCobrarBussines();
            cuentaPorCobrarBussines.gereraCuentaPorCobrar(ds, compania, clienteDAO.cliente,
                    aspelFacturaDAO.CVE_DOC, aspelFacturaDAO.IMPORTE, usuario);
        }  
    }
    
    
    private void afectaInventario(String compania, ASPELFacturaDAO aspelFacturaDAO, DatabaseServices ds, String usuario) throws Exception {

        ASPELDetalleFacturaDAO aspelDetalleFacturaDAO = new ASPELDetalleFacturaDAO();
        aspelDetalleFacturaDAO.setEmpresa(compania);

        ArrayList<ASPELDetalleFacturaDAO> detalles = ds.select(aspelDetalleFacturaDAO, aspelFacturaDAO.getWhere());
        for(ASPELDetalleFacturaDAO adfDAO : detalles) {
            aspelDetalleFacturaDAO = adfDAO;

            ProductoDAO productoDAO = new ProductoDAO(compania, aspelDetalleFacturaDAO.CVE_ART);
            if (!ds.exists(productoDAO))
                throw new WebException("No existe este Producto ["+productoDAO+"]");

            
            if(productoDAO.tipoproducto.equals("S"))
                continue;
            
            //
            // Existencia de Producto
            //
            
            double existenciaInicial = Numero.redondea2(productoDAO.existencia);
            double ajuste = Numero.redondea2(aspelDetalleFacturaDAO.CANT);

            productoDAO.feultmovimiento = new Date();
            productoDAO.existencia = (existenciaInicial - aspelDetalleFacturaDAO.CANT);
            
                        
            ds.update(productoDAO, new String[] {"existencia", "feultmovimiento"});

            // Existencia MultiAlmacen
            MultialmacenDAO multialmacenOrigenDAO = new MultialmacenDAO();
            multialmacenOrigenDAO.codigo = aspelDetalleFacturaDAO.CVE_ART;
            multialmacenOrigenDAO.almacen = aspelDetalleFacturaDAO.NUM_ALM;
            multialmacenOrigenDAO.compania = compania;
            if (!ds.exists(multialmacenOrigenDAO)){
                throw new WebException("No existe este Multialmacen ["+multialmacenOrigenDAO+"]");
            }

            double multialmacenExistenciaInicial = Numero.redondea2(multialmacenOrigenDAO.existencia);
            multialmacenOrigenDAO.existencia = (multialmacenExistenciaInicial - aspelDetalleFacturaDAO.CANT);
            ds.update(multialmacenOrigenDAO, new String[] {"existencia"});
            
            KardexProductoDAO kardexProductoDAO = new KardexProductoDAO();
            kardexProductoDAO.compania = productoDAO.compania;
            kardexProductoDAO.codigo = productoDAO.codigo;
            kardexProductoDAO.id = System.currentTimeMillis();
            kardexProductoDAO.tipomovimiento = "VEN";
            kardexProductoDAO.femovimiento = new Date();
            kardexProductoDAO.existencia = existenciaInicial;
            kardexProductoDAO.cantidad = Math.abs(ajuste);
            kardexProductoDAO.existenciafinal = productoDAO.existencia;
            kardexProductoDAO.referencia = String.valueOf(aspelFacturaDAO.FOLIO);
            kardexProductoDAO.usuario = usuario;

            ds.insert(kardexProductoDAO);
        }
    }
    
    private ASPELFacturaDAO timbraFactura(String compania, ASPELFacturaDAO aspelFacturaDAO) throws Exception {
        //////////////////////////////////////////////////////////////////////////////////////////////
        CompaniaDAO companiaDAO = new CompaniaDAO();
        companiaDAO.compania = compania;
        if (!ds.exists(companiaDAO)){
            throw new WebException("No existe esta Compania ["+companiaDAO+"]");
        }

        DireccionFiscalDAO direccionDAO = new DireccionFiscalDAO();
        direccionDAO.direccion = companiaDAO.direccion;
        if (!ds.exists(direccionDAO)){
            //log.error("No existe esta Direccion ["+direccionDAO+"]");
            throw new WebException("No existe esta Direccion ["+direccionDAO+"]");
        }

        ClienteDAO clienteDAO = new ClienteDAO();
        clienteDAO.compania = compania;
        clienteDAO.cliente = aspelFacturaDAO.CVE_CLPV;
        if (!ds.exists(clienteDAO)){
            //log.error("No existe este Cliente ["+aspelClienteDAO+"]");
            throw new WebException("No existe este Cliente ["+clienteDAO+"]");
        }                


        DireccionFiscalDAO direccionEnvioDAO = new DireccionFiscalDAO();
        direccionEnvioDAO.direccion = clienteDAO.direccion;
        if (!ds.exists(direccionEnvioDAO)){
            throw new WebException("No existe la Direccion Fiscal ["+direccionEnvioDAO+"]");
        }
        //
        //
        //

        ArrayList<ASPELDetalleFacturaTO> detalles = ds.collection(new ASPELDetalleFacturaTO(),

                "SELECT pf.CVE_DOC, pf.NUM_PAR, pf.CVE_ART, pf.CANT, pf.PXS, pf.PREC, pf.COST, "
                +"pf.IMPU1, pf.IMPU2, pf.IMPU3, pf.IMPU4, pf.IMP1APLA, pf.IMP2APLA, pf.IMP3APLA, pf.IMP4APLA, "
                +"pf.TOTIMP1, pf.TOTIMP2, pf.TOTIMP3, pf.TOTIMP4, "
                +"pf.DESC1, pf.DESC2, pf.DESC3, pf.COMI, pf.APAR, pf.ACT_INV, "
                +"pf.NUM_ALM, pf.POLIT_APLI, pf.TIP_CAM, pf.UNI_VENTA, pf.TIPO_PROD, "
                +"pf.CVE_OBS, pf.REG_SERIE, pf.E_LTPD, pf.TIPO_ELEM, pf.NUM_MOV, "
                +"pf.TOT_PARTIDA, pf.IMPRIMIR, pf.MAN_IEPS, pf.APL_MAN_IMP, pf.CUOTA_IEPS, "
                +"pf.APL_MAN_IEPS, pf.MTO_PORC, pf.MTO_CUOTA, pf.CVE_ESQ, pf.DESCR_ART, pf.UUID, "
                +"pf.VERSION_SINC, p.claveproductoservicio AS CVE_PRODSERV, um.nombre AS CVE_UNIDAD, p.descripcion AS DESCR, p.claveunidadsat AS UNI_MED, CONVERT(0,DOUBLE) AS PREPUB "
                +"FROM PAR_FACTF pf LEFT JOIN Producto p ON pf.CVE_ART = p.codigo AND pf.compania = p.compania "
                +"LEFT JOIN claveunidadsat um ON p.claveunidadsat = um.claveunidadsat "        
                +"WHERE pf.compania = '"+aspelFacturaDAO.getEmpresa()+"' AND pf.flfactura = " +aspelFacturaDAO.FOLIO);

        // La clave en el RFC del receptor del CFDI debe ser la misma que la registrada para el emisor.
        ReceptorImp receptorCFD = new ReceptorImp();
        receptorCFD.nombre = clienteDAO.nombre;
        receptorCFD.rfc = clienteDAO.rfc;
        receptorCFD.regimenFiscal = clienteDAO.regimenfiscal;
        receptorCFD.usoCFDI = clienteDAO.usocfdi;
        // Alterar forma y metodo de pago por la que viene en la factura cuando se creo
        receptorCFD.formaDePago = aspelFacturaDAO.FORMADEPAGOSAT;
        receptorCFD.metodoDePago = aspelFacturaDAO.METODODEPAGO;
        //receptorCFD.formaDePago = aspelClienteDAO.FORMADEPAGOSAT;
        //receptorCFD.metodoDePago = aspelClienteDAO.METODODEPAGO;
        //receptorCFD.numCtaPago = null;
        receptorCFD.calle = direccionEnvioDAO.calle;
        receptorCFD.noExterior = direccionEnvioDAO.noexterior;
        receptorCFD.noInterior = direccionEnvioDAO.nointerior;
        receptorCFD.colonia = direccionEnvioDAO.colonia;
        receptorCFD.municipio = direccionEnvioDAO.poblacion;
        receptorCFD.estado = direccionEnvioDAO.entidadfederativa;
        receptorCFD.pais = direccionEnvioDAO.pais;
        receptorCFD.codigoPostal = direccionEnvioDAO.codigopostal;
        //log.debug("Crea receptorCFD ["+receptorCFD+"]");

        DocumentoImp documentoCFD = new DocumentoImp();
        String folioFactura = aspelFacturaDAO.FOLIO+"";
        documentoCFD.serie = aspelFacturaDAO.SERIE;
        //documentoCFD.folio = aspelFacturaDAO.CVE_DOC;
        documentoCFD.folio = folioFactura;
        documentoCFD.fecha = aspelFacturaDAO.FECHAELAB;
        documentoCFD.tipoComprobante = "I";
        documentoCFD.moneda = "MXN";
        documentoCFD.exportacion = "01";
        documentoCFD.cfdiRelacionados = null;
        documentoCFD.informacionGlobal = null;
        //log.debug("Crea documentoCFD ["+documentoCFD+"]");

        if (clienteDAO.rfc.compareTo("XAXX010101000")==0){
            receptorCFD.usoCFDI = "S01";
            receptorCFD.regimenFiscal = "616";
            //receptorCFD.nombre = aspelClienteDAO.NOMBRE;
            receptorCFD.rfc = "XAXX010101000";
            receptorCFD.codigoPostal = direccionDAO.codigopostal;
        }

        //if (companiaDAO.diferenciahoraria!=0)
        //    documentoCFD.fecha = Fecha.addDate(documentoCFD.fecha, Calendar.HOUR, companiaDAO.diferenciahoraria);
        //
        //
        //
        /*receptorCFD.usoCFDI = "G01";
        receptorCFD.metodoDePago = "PPD";
        receptorCFD.formaDePago = "99";
        receptorCFD.rfc = "GNE130422S71";
        receptorCFD.nombre = "GNEW";
        receptorCFD.regimenFiscal = "601";
        receptorCFD.codigoPostal = "06700";*/
        //
        //
        //

        //ComprobanteCFD comprobanteCFDImp = new ComprobanteCFDImp(companiaDAO, direccionDAO, aspelFacturaDAO,
        //        aspelClienteDAO, aspelInformacionEnvioPDAO, detalles);

        ComprobanteCFD comprobanteCFDImp = new ComprobanteCFDImp(companiaDAO, direccionDAO, documentoCFD,
                receptorCFD, receptorCFD, receptorCFD, detalles, null, null);
        //log.debug("Crea ComprobanteCFD ["+comprobanteCFDImp+"]");

        String urlTimbrado = Configuracion.getInstance().getProperty(compania+".timbrado.url");
        String userTimbrado = Configuracion.getInstance().getProperty(compania+".timbrado.usuario");
        String passwordTimbrado = Configuracion.getInstance().getProperty(compania+".timbrado.password");

        //TimbradoCFD timbradoCFDImp = new TimbradoSWCFDImp(urlTimbrado, userTimbrado, passwordTimbrado);
        HashMap<String, String> propiedades = new HashMap<>();
        //propiedades.put("url", "http://services.test.sw.com.mx");
        propiedades.put("url", urlTimbrado);
        //propiedades.put("usuario", "joelbecerram@gmail.com");
        propiedades.put("usuario", userTimbrado);
        //propiedades.put("password", "CRC+SW");
        propiedades.put("password", passwordTimbrado);
        TimbradoCFD timbradoCFDImp = new TimbradoSWCFDImp(propiedades);
        //log.debug("Crea timbradoCFDImp ["+timbradoCFDImp+"]");

        String fecha = Fecha.getFechaHora(documentoCFD.getFecha());
        CertificadoSelloDigitalDAO certificadoSelloDigitalDAO = (CertificadoSelloDigitalDAO)ds.first(new CertificadoSelloDigitalDAO(),
            "compania = '"+companiaDAO.compania+"' AND fechainicial <= '"+fecha+"' AND fechafinal >= '"+fecha+"'");
        if(certificadoSelloDigitalDAO==null)
            throw new Exception("No existe CSD para la compania = '"+companiaDAO.compania+"' fecha = '"+fecha+"'");

        log.debug("Crea certificadoSelloDigitalDAO ["+certificadoSelloDigitalDAO+"]");
        //TimbradoCFD timbradoCFDImp = new TimbradoSWCFDImp(urlTimbrado, userTimbrado, passwordTimbrado);

        //ExtraccionImp extraccionImp = new ExtraccionImp(facturaTO.compania);
        //extraccionImp.setDatabaseServices(ds);
        ExtraccionImp extraccionImp = new ExtraccionImp();
        log.debug("Crea extraccionImp ["+extraccionImp+"]");
        extraccionImp.setCertificadoSelloDigital(certificadoSelloDigitalDAO);
        log.debug("setCertificadoSelloDigital ["+extraccionImp+"]");
        RespuestaComprobante respuesta = extraccionImp.getComprobante(comprobanteCFDImp, timbradoCFDImp);
        log.debug("respuesta ["+respuesta+"]");
        //ComprobanteDocument.Comprobante comprobante = respuesta.getCd().getComprobante();
        TimbreFiscalDigitalDocument.TimbreFiscalDigital timbreFiscalDigital = respuesta.getTfd().getTimbreFiscalDigital();
        String xml = new String(respuesta.getXml(), "UTF-8");
        //RespuestaComprobante respuesta = extraccionImp.getComprobante(comprobanteCFDImp, timbradoCFDImp);

        Date fechaCertificacion = respuesta.getTfd().getTimbreFiscalDigital().getFechaTimbrado().getTime();

        MYSQLCFDIDAO mysqlCFDIDAO = new MYSQLCFDIDAO();
        mysqlCFDIDAO.compania = compania;
        mysqlCFDIDAO.TIPO_DOC = aspelFacturaDAO.TIP_DOC;
        mysqlCFDIDAO.CVE_DOC = aspelFacturaDAO.CVE_DOC;
        mysqlCFDIDAO.UUID = timbreFiscalDigital.getUUID();
        mysqlCFDIDAO.NO_SERIE = certificadoSelloDigitalDAO.nocertificado;
        mysqlCFDIDAO.FECHA_CERT = timbreFiscalDigital.getFechaTimbrado().toString();
        mysqlCFDIDAO.XML_DOC = null;
        mysqlCFDIDAO.XML = formatXmlASPEL("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"+xml);
        mysqlCFDIDAO.qr = respuesta.getQr();
        mysqlCFDIDAO.cadenaoriginal = respuesta.getCadenaoriginal();

        log.debug(Reflector.toStringAllFields(mysqlCFDIDAO));
        ds.save(mysqlCFDIDAO);
            
        //////////////////////////////////////////////////////////////////////////////////////////////
        return aspelFacturaDAO;
    }
    
    private ASPELFacturaDAO creaFacturaASPEL(String serieFactura, ClienteDAO clienteDAO, ContenedorSurtidoDAO contenedorSurtidoDAO,  Collection<ContenedorSurtidoDetalleAgregadoTO> detalles, String usuario, String metodo, String forma, String uso) throws Exception {
        //
        // Pedido
        //
        PedidoDAO pedidoDAO = new PedidoDAO();
        pedidoDAO.compania = contenedorSurtidoDAO.compania;
        pedidoDAO.flpedido = contenedorSurtidoDAO.flpedido;
        if (!ds.exists(pedidoDAO))
            throw new WebException("No existe este Pedido ["+pedidoDAO+"].");

        DireccionDAO direccionDAO = new DireccionDAO();
        direccionDAO.direccion = pedidoDAO.direccion;
        if (!ds.exists(direccionDAO))
            throw new WebException("No existe la Direccion de Envio ["+direccionDAO+"]");        

        VendedorDAO vendedorDAO = new VendedorDAO();
        vendedorDAO.compania = contenedorSurtidoDAO.compania;
        vendedorDAO.vendedor = pedidoDAO.vendedor;
        if (!ds.exists(vendedorDAO))
            throw new WebException("No existe este Vendedor ["+vendedorDAO+"]");

        
        int folio = GenericDAO.obtenerSiguienteFolio(ds, contenedorSurtidoDAO.compania, Constantes.FOLIO_FACTUTA);
        //
        // Factura
        //
        ASPELFacturaDAO aspelFacturaDAO = new ASPELFacturaDAO();
        aspelFacturaDAO.setEmpresa(contenedorSurtidoDAO.compania);
        aspelFacturaDAO.FOLIO = folio;
        aspelFacturaDAO.TIP_DOC = "F";
        aspelFacturaDAO.CVE_DOC = serieFactura+folio;
        aspelFacturaDAO.CVE_CLPV = clienteDAO.cliente;
        aspelFacturaDAO.STATUS = "E";
        aspelFacturaDAO.DAT_MOSTR = 0;
        aspelFacturaDAO.CVE_VEND = vendedorDAO.vendedor;
        aspelFacturaDAO.CVE_PEDI = pedidoDAO.flpedido+"";
        aspelFacturaDAO.FECHA_DOC = Fecha.getDate(Fecha.getFecha()+" 00:00:00");
        aspelFacturaDAO.FECHA_ENT = aspelFacturaDAO.FECHA_DOC;
        aspelFacturaDAO.FECHA_VEN = aspelFacturaDAO.FECHA_DOC;
        aspelFacturaDAO.FECHA_CANCELA = null;
        aspelFacturaDAO.CONDICION = null;
        aspelFacturaDAO.CVE_OBS = 0;
        aspelFacturaDAO.NUM_ALMA = Integer.parseInt(contenedorSurtidoDAO.equipo);
        aspelFacturaDAO.ACT_CXC = "S";
        aspelFacturaDAO.ACT_COI = "N";
        aspelFacturaDAO.ENLAZADO = "O";
        aspelFacturaDAO.TIP_DOC_E = "P";
        aspelFacturaDAO.NUM_MONED = 1;
        aspelFacturaDAO.TIPCAMB = 1.0;
        aspelFacturaDAO.NUM_PAGOS = 1;
        aspelFacturaDAO.FECHAELAB = new Date();
        aspelFacturaDAO.PRIMERPAGO = 0.0;
        aspelFacturaDAO.RFC = clienteDAO.rfc;
        aspelFacturaDAO.CTLPOL = 0;
        aspelFacturaDAO.ESCFD = "T";
        aspelFacturaDAO.AUTORIZA = 0;
        aspelFacturaDAO.SERIE = serieFactura;
        aspelFacturaDAO.FOLIO = folio;
        aspelFacturaDAO.AUTOANIO = "";
        aspelFacturaDAO.CONTADO = "N";
        aspelFacturaDAO.CVE_BITA = 0;
        aspelFacturaDAO.BLOQ = "N";
        aspelFacturaDAO.FORMAENVIO = "A";
        aspelFacturaDAO.METODODEPAGO = metodo;
        aspelFacturaDAO.NUMCTAPAGO = "";
        aspelFacturaDAO.TIP_DOC_ANT = "";
        aspelFacturaDAO.DOC_ANT = "";
        aspelFacturaDAO.TIP_DOC_SIG = null;
        aspelFacturaDAO.DOC_SIG = null;
        aspelFacturaDAO.UUID = "";
        aspelFacturaDAO.VERSION_SINC = new Date();
        aspelFacturaDAO.FORMADEPAGOSAT = forma;
        aspelFacturaDAO.USO_CFDI = uso;

        // Cliente Extranjero

        log.info(Reflector.toStringAllFields(aspelFacturaDAO));
        ds.insert(aspelFacturaDAO);
        

        // Busco las observaciones
        ObservacionesDAO observacionesDAO = new ObservacionesDAO();
        if (pedidoDAO.observaciones!=null) {
            observacionesDAO.compania = pedidoDAO.compania;
            observacionesDAO.flobservaciones = pedidoDAO.observaciones;

            ds.exists(observacionesDAO);
        }

        aspelFacturaDAO.CVE_OBS = Integer.parseInt(observacionesDAO.observaciones);
        ds.update(aspelFacturaDAO, new String[] {"CVE_OBS"});

        aspelFacturaDAO.DAT_ENVIO = Integer.parseInt(direccionDAO.direccion);
        ds.update(aspelFacturaDAO, new String[] {"DAT_ENVIO"});


        //
        // Detalles de Factura
        //

        int iPartida = 0;
        double totImporte = 0.0;
        double totIva = 0.0;
        double totDescuento = 0.0;

        for(ContenedorSurtidoDetalleAgregadoTO contenedorSurtidoDetalleAgregadoTO : detalles) {

            ProductoDAO productoDAO = new ProductoDAO();
            productoDAO.compania = contenedorSurtidoDAO.compania;
            productoDAO.codigo = contenedorSurtidoDetalleAgregadoTO.codigo;

            if (!ds.exists(productoDAO))
                throw new Exception("No existe este Producto ["+productoDAO+"]");

            log.info(Reflector.toStringAllFields(productoDAO));

            //
            // Detalle de Pedido
            //
            PedidoDetalleDAO pedidoDetalleDAO = new PedidoDetalleDAO(pedidoDAO.compania, pedidoDAO.flpedido, contenedorSurtidoDetalleAgregadoTO.codigo,"");
            if (!ds.exists(pedidoDetalleDAO))
                throw new WebException("4.- No existe este Pedido Detalle ["+pedidoDetalleDAO+"]");

            // Pasa el valor del Precio de la Promocion
            if (pedidoDetalleDAO.flpromocion!=0 && pedidoDetalleDAO.tipopromocion.compareTo("P")==0)
                pedidoDetalleDAO.precio = pedidoDetalleDAO.valorpromocion;


            iPartida ++;

            // Detalle de Factura
            ASPELDetalleFacturaDAO aspelDetalleFacturaDAO = new ASPELDetalleFacturaDAO();
            aspelDetalleFacturaDAO.setEmpresa(contenedorSurtidoDAO.compania);
            //aspelDetalleFacturaDAO.flfactura = folio;

            aspelDetalleFacturaDAO.CVE_DOC = aspelFacturaDAO.CVE_DOC;
            aspelDetalleFacturaDAO.NUM_PAR = iPartida;
            aspelDetalleFacturaDAO.CVE_ART = productoDAO.codigo;
            aspelDetalleFacturaDAO.CANT = Numero.redondea(contenedorSurtidoDetalleAgregadoTO.verificadas);
            aspelDetalleFacturaDAO.PXS = aspelDetalleFacturaDAO.CANT;
            aspelDetalleFacturaDAO.PREC = Numero.redondea(pedidoDetalleDAO.precio);
            aspelDetalleFacturaDAO.COST = Numero.redondea(productoDAO.ultimocosto);
            aspelDetalleFacturaDAO.IMPU1 = 0.0;      // PORCENTAJE DE IEPS
            aspelDetalleFacturaDAO.IMPU2 = 0.0;      // PORCENTAJE DE ISR
            aspelDetalleFacturaDAO.IMPU3 = 0.0;      // PORCENTAJE DE RETENCION IVA
            aspelDetalleFacturaDAO.IMPU4 = Numero.redondea(pedidoDetalleDAO.priva * 100.0);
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
            aspelDetalleFacturaDAO.UNI_VENTA = productoDAO.unidadmedida;
            aspelDetalleFacturaDAO.TIPO_PROD = productoDAO.tipoproducto;
            aspelDetalleFacturaDAO.CVE_OBS = 0;
            aspelDetalleFacturaDAO.REG_SERIE = 0;
            aspelDetalleFacturaDAO.E_LTPD = 0;
            aspelDetalleFacturaDAO.TIPO_ELEM = "N";
            aspelDetalleFacturaDAO.NUM_MOV = 0;
            aspelDetalleFacturaDAO.TOT_PARTIDA = Numero.redondea(aspelDetalleFacturaDAO.CANT * aspelDetalleFacturaDAO.PREC);
            totImporte += aspelDetalleFacturaDAO.TOT_PARTIDA;
            aspelDetalleFacturaDAO.IMPRIMIR = "";
            aspelDetalleFacturaDAO.UUID = "";
            aspelDetalleFacturaDAO.VERSION_SINC = null;
            aspelDetalleFacturaDAO.MAN_IEPS = null;
            aspelDetalleFacturaDAO.APL_MAN_IMP = null;
            aspelDetalleFacturaDAO.CUOTA_IEPS = productoDAO.ieps;
            aspelDetalleFacturaDAO.APL_MAN_IEPS = null;
            aspelDetalleFacturaDAO.MTO_PORC = null;
            aspelDetalleFacturaDAO.MTO_CUOTA = null;
            aspelDetalleFacturaDAO.CVE_ESQ = 0;
            aspelDetalleFacturaDAO.DESCR_ART = productoDAO.descripcion;

            // Pasa el valor del % de Descuento de la Promocion
            if (pedidoDetalleDAO.flpromocion!=0 && pedidoDetalleDAO.tipopromocion.compareTo("D")==0)
                pedidoDetalleDAO.prdescuento = Numero.redondea2(pedidoDetalleDAO.valorpromocion / 100.0);

            //
            // Descuento
            //
            if (pedidoDetalleDAO.prdescuento>=0) {
                aspelDetalleFacturaDAO.DESC1 = Numero.redondea(pedidoDetalleDAO.prdescuento * 100.0);
                double partidaDescuento = Numero.redondea(aspelDetalleFacturaDAO.TOT_PARTIDA * (aspelDetalleFacturaDAO.DESC1 / 100.0));
                totDescuento += partidaDescuento;

                totIva -= aspelDetalleFacturaDAO.TOTIMP4;

                aspelDetalleFacturaDAO.TOTIMP4 = Numero.redondea((aspelDetalleFacturaDAO.TOT_PARTIDA - partidaDescuento) * (aspelDetalleFacturaDAO.IMPU4 / 100.0));
                totIva += aspelDetalleFacturaDAO.TOTIMP4;
            }

            log.info(Reflector.toStringAllFields(aspelDetalleFacturaDAO));
            ds.insert(aspelDetalleFacturaDAO);

            //
            // Piezas por Surtir
            //
            double facturadas = Numero.redondea(aspelDetalleFacturaDAO.CANT);
    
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
        ds.update(aspelFacturaDAO, new String[] {"CAN_TOT", "IMP_TOT1", "IMP_TOT2", "IMP_TOT3", "IMP_TOT4",
            "DES_TOT_PORC", "DES_FIN_PORC", "DES_TOT", "DES_FIN", "COM_TOT", "IMPORTE", "COM_TOT_PORC"});

        //
        return aspelFacturaDAO;
    }
    
    /*private ASPELFacturaDAO creaFacturaASPEL(String serieFactura, ClienteDAO clienteDAO, ContenedorSurtidoDAO contenedorSurtidoDAO, Collection<ContenedorSurtidoDetalleAgregadoTO> detalles, String usuario) throws Exception {
        String empresa = contenedorSurtidoDAO.compania;

        String catalogos = Configuracion.getInstance().getProperty(empresa+".aspel.catalogos");
        if (catalogos==null)
            catalogos = empresa;

        //
        // Pedido
        //
        PedidoDAO pedidoDAO = new PedidoDAO();
        pedidoDAO.compania = contenedorSurtidoDAO.compania;
        pedidoDAO.flpedido = contenedorSurtidoDAO.flpedido;
        if (!ds.exists(pedidoDAO))
            throw new WebException("No existe este Pedido ["+pedidoDAO+"].");

        ASPELPedidoDAO aspelPedidoDAO = new ASPELPedidoDAO();
        aspelPedidoDAO.setEmpresa(catalogos);
        aspelPedidoDAO.TIP_DOC = "P";
        aspelPedidoDAO.CVE_DOC = pedidoDAO.documento;
        if (!dsA.exists(aspelPedidoDAO))
            throw new WebException("No existe este Pedido ["+aspelPedidoDAO+"].");

        ASPELInformacionEnvioDAO aspelInformacionEnvioPDAO = new ASPELInformacionEnvioDAO();
        aspelInformacionEnvioPDAO.setEmpresa(catalogos);
        aspelInformacionEnvioPDAO.CVE_INFO = aspelPedidoDAO.DAT_ENVIO;
        if (!dsA.exists(aspelInformacionEnvioPDAO))
            throw new WebException("No existe la Direccion de Envio ["+aspelInformacionEnvioPDAO+"]");

        ASPELClienteDAO aspelClienteDAO = new ASPELClienteDAO();
        aspelClienteDAO.setEmpresa(catalogos);
        aspelClienteDAO.CLAVE = aspelPedidoDAO.CVE_CLPV;
        if (!dsA.exists(aspelClienteDAO))
            throw new WebException("No existe este Cliente ["+aspelClienteDAO+"]");
        
        //
        // Valida el metodo de pago y forma de pago del cliente
        //
        if (aspelClienteDAO.METODODEPAGO == null)
            throw new WebException("No tiene un metodo de pago valido, cliente ["+aspelClienteDAO+"]");
        
        if (aspelClienteDAO.FORMADEPAGOSAT == null)
            throw new WebException("No tiene una forma de pago valida, cliente ["+aspelClienteDAO+"]");

        ASPELVendedorDAO aspelVendedorDAO = new ASPELVendedorDAO();
        aspelVendedorDAO.setEmpresa(catalogos);
        aspelVendedorDAO.CVE_VEND = pedidoDAO.vendedor;
        if (!dsA.exists(aspelVendedorDAO))
            throw new WebException("No existe este Vendedor ["+aspelVendedorDAO+"]");

        ASPELFoliosDAO aspelFoliosDAO = new ASPELFoliosDAO();
        aspelFoliosDAO.setEmpresa(catalogos);

        aspelFoliosDAO = (ASPELFoliosDAO)dsA.first(aspelFoliosDAO, "TIP_DOC = 'F' AND SERIE = '"+serieFactura+"'");
        if (aspelFoliosDAO==null)
            throw new WebException("No existe Foleador para TIP_DOC = 'F' y SERIE = '"+serieFactura+"'");
        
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
            ASPELFacturaDAO aspelFacturaBuscarDAO = new ASPELFacturaDAO();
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
        ASPELFacturaDAO aspelFacturaDAO = new ASPELFacturaDAO();
        aspelFacturaDAO.setEmpresa(catalogos);

        aspelFacturaDAO.TIP_DOC = "F";
        aspelFacturaDAO.CVE_DOC = aspelFoliosDAO.SERIE+aspelFoliosDAO.ULT_DOC;
        aspelFacturaDAO.CVE_CLPV = aspelClienteDAO.CLAVE;
        aspelFacturaDAO.STATUS = "E";
        aspelFacturaDAO.DAT_MOSTR = 0;
        aspelFacturaDAO.CVE_VEND = aspelVendedorDAO.CVE_VEND;
        aspelFacturaDAO.CVE_PEDI = !pedidoDAO.referencia.isBlank() ? pedidoDAO.referencia : aspelPedidoDAO.CVE_DOC;
        aspelFacturaDAO.FECHA_DOC = Fecha.getDate(Fecha.getFecha()+" 00:00:00");
        aspelFacturaDAO.FECHA_ENT = aspelFacturaDAO.FECHA_DOC;
        aspelFacturaDAO.FECHA_VEN = aspelFacturaDAO.FECHA_DOC;
        aspelFacturaDAO.FECHA_CANCELA = null;
        aspelFacturaDAO.CONDICION = null;
        aspelFacturaDAO.CVE_OBS = 0;
        aspelFacturaDAO.NUM_ALMA = clienteDAO.almacen;
        aspelFacturaDAO.ACT_CXC = "S";
        aspelFacturaDAO.ACT_COI = "N";
        aspelFacturaDAO.ENLAZADO = "O";
        aspelFacturaDAO.TIP_DOC_E = "P";
        aspelFacturaDAO.NUM_MONED = 1;
        aspelFacturaDAO.TIPCAMB = 1.0;
        aspelFacturaDAO.NUM_PAGOS = 1;
        aspelFacturaDAO.FECHAELAB = new Date();
        aspelFacturaDAO.PRIMERPAGO = 0.0;
        aspelFacturaDAO.RFC = aspelClienteDAO.RFC;
        aspelFacturaDAO.CTLPOL = 0;
        aspelFacturaDAO.ESCFD = "T";
        aspelFacturaDAO.AUTORIZA = 0;
        aspelFacturaDAO.SERIE = aspelFoliosDAO.SERIE;
        aspelFacturaDAO.FOLIO = aspelFoliosDAO.ULT_DOC;
        aspelFacturaDAO.AUTOANIO = "";
        aspelFacturaDAO.CONTADO = "N";
        aspelFacturaDAO.CVE_BITA = 0;
        aspelFacturaDAO.BLOQ = "N";
        aspelFacturaDAO.FORMAENVIO = "A";
        aspelFacturaDAO.METODODEPAGO = aspelClienteDAO.METODODEPAGO;
        aspelFacturaDAO.NUMCTAPAGO = aspelClienteDAO.NUMCTAPAGO;
        aspelFacturaDAO.TIP_DOC_ANT = aspelPedidoDAO.TIP_DOC;
        aspelFacturaDAO.DOC_ANT = aspelPedidoDAO.CVE_DOC;
        aspelFacturaDAO.TIP_DOC_SIG = null;
        aspelFacturaDAO.DOC_SIG = null;
        aspelFacturaDAO.UUID = "";
        aspelFacturaDAO.VERSION_SINC = new Date();
        aspelFacturaDAO.FORMADEPAGOSAT = aspelClienteDAO.FORMADEPAGOSAT;
        aspelFacturaDAO.USO_CFDI = aspelClienteDAO.USO_CFDI;

        // Cliente Extranjero
        if (pedidoDAO.clavepais!=null&&!pedidoDAO.clavepais.isBlank())
            aspelFacturaDAO.NUM_MONED = 2;

        log.info(Reflector.toStringAllFields(aspelFacturaDAO));
        dsA.insert(aspelFacturaDAO);

        // Enlazo el Pedido
        aspelPedidoDAO.STATUS = "E";
        aspelPedidoDAO.ENLAZADO = "P";
        aspelPedidoDAO.TIP_DOC_E = aspelFacturaDAO.TIP_DOC;
        aspelPedidoDAO.TIP_DOC_SIG = aspelFacturaDAO.TIP_DOC;
        aspelPedidoDAO.DOC_SIG = aspelFacturaDAO.CVE_DOC;
        dsA.update(aspelPedidoDAO, new String[] {"STATUS", "ENLAZADO", "TIP_DOC_E", "TIP_DOC_SIG", "DOC_SIG"});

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

        aspelFacturaDAO.CVE_OBS = aspelObservacionesDocfDAO.CVE_OBS;
        dsA.update(aspelFacturaDAO, new String[] {"CVE_OBS"});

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

        ASPELInformacionEnvioDAO aspelInformacionEnvioDAO = new ASPELInformacionEnvioDAO();
        aspelInformacionEnvioDAO.setEmpresa(catalogos);

        Reflector.copyAllFields(aspelInformacionEnvioPDAO, aspelInformacionEnvioDAO);
        aspelInformacionEnvioDAO.CVE_INFO = aspelControlDAO.ULT_CVE;

        log.info(Reflector.toStringAllFields(aspelInformacionEnvioDAO));
        dsA.insert(aspelInformacionEnvioDAO);

        aspelFacturaDAO.DAT_ENVIO = aspelInformacionEnvioDAO.CVE_INFO;
        dsA.update(aspelFacturaDAO, new String[] {"DAT_ENVIO"});


        //
        // Detalles de Factura
        //

        int iPartida = 0;
        double totImporte = 0.0;
        double totIva = 0.0;
        double totDescuento = 0.0;

        for(ContenedorSurtidoDetalleAgregadoTO contenedorSurtidoDetalleAgregadoTO : detalles) {

            ASPELProductoDAO aspelProductoDAO = new ASPELProductoDAO();
            aspelProductoDAO.setEmpresa(catalogos);
            aspelProductoDAO.CVE_ART = contenedorSurtidoDetalleAgregadoTO.codigo;

            if (!dsA.exists(aspelProductoDAO))
                throw new Exception("No existe este Producto ["+aspelProductoDAO+"]");

            log.info(Reflector.toStringAllFields(aspelProductoDAO));

            //
            // Detalle de Pedido
            //
            PedidoDetalleDAO pedidoDetalleDAO = new PedidoDetalleDAO(pedidoDAO.compania, pedidoDAO.flpedido, contenedorSurtidoDetalleAgregadoTO.codigo);
            if (!ds.exists(pedidoDetalleDAO))
                throw new WebException("4.- No existe este Pedido Detalle ["+pedidoDetalleDAO+"]");

            // Pasa el valor del Precio de la Promocion
            if (pedidoDetalleDAO.flpromocion!=0 && pedidoDetalleDAO.tipopromocion.compareTo("P")==0)
                pedidoDetalleDAO.precio = pedidoDetalleDAO.valorpromocion;

            // Folio de Movimiento
            aspelControlDAO.ID_TABLA = 44;
            if (!dsA.exists(aspelControlDAO))
                dsA.insert(aspelControlDAO);

            aspelControlDAO.ULT_CVE ++;
            dsA.update(aspelControlDAO);

            iPartida ++;

            // Detalle de Factura
            ASPELDetalleFacturaDAO aspelDetalleFacturaDAO = new ASPELDetalleFacturaDAO();
            aspelDetalleFacturaDAO.setEmpresa(catalogos);

            aspelDetalleFacturaDAO.CVE_DOC = aspelFacturaDAO.CVE_DOC;
            aspelDetalleFacturaDAO.NUM_PAR = iPartida;
            aspelDetalleFacturaDAO.CVE_ART = aspelProductoDAO.CVE_ART;
            aspelDetalleFacturaDAO.CANT = Numero.redondea(contenedorSurtidoDetalleAgregadoTO.verificadas);
            aspelDetalleFacturaDAO.PXS = aspelDetalleFacturaDAO.CANT;
            aspelDetalleFacturaDAO.PREC = Numero.redondea(pedidoDetalleDAO.precio);
            aspelDetalleFacturaDAO.COST = Numero.redondea(aspelProductoDAO.ULT_COSTO);
            aspelDetalleFacturaDAO.IMPU1 = 0.0;      // PORCENTAJE DE IEPS
            aspelDetalleFacturaDAO.IMPU2 = 0.0;      // PORCENTAJE DE ISR
            aspelDetalleFacturaDAO.IMPU3 = 0.0;      // PORCENTAJE DE RETENCION IVA
            aspelDetalleFacturaDAO.IMPU4 = Numero.redondea(pedidoDetalleDAO.priva * 100.0);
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
            aspelDetalleFacturaDAO.IMPRIMIR = "";
            aspelDetalleFacturaDAO.UUID = aspelProductoDAO.UUID;
            aspelDetalleFacturaDAO.VERSION_SINC = aspelProductoDAO.VERSION_SINC;
            aspelDetalleFacturaDAO.MAN_IEPS = aspelProductoDAO.MAN_IEPS;
            aspelDetalleFacturaDAO.APL_MAN_IMP = aspelProductoDAO.APL_MAN_IMP;
            aspelDetalleFacturaDAO.CUOTA_IEPS = aspelProductoDAO.CUOTA_IEPS;
            aspelDetalleFacturaDAO.APL_MAN_IEPS = aspelProductoDAO.APL_MAN_IEPS;
            aspelDetalleFacturaDAO.MTO_PORC = null;
            aspelDetalleFacturaDAO.MTO_CUOTA = null;
            aspelDetalleFacturaDAO.CVE_ESQ = aspelProductoDAO.CVE_ESQIMPU;
            aspelDetalleFacturaDAO.DESCR_ART = aspelProductoDAO.DESCR;

            // Pasa el valor del % de Descuento de la Promocion
            if (pedidoDetalleDAO.flpromocion!=0 && pedidoDetalleDAO.tipopromocion.compareTo("D")==0)
                pedidoDetalleDAO.prdescuento = Numero.redondea2(pedidoDetalleDAO.valorpromocion / 100.0);

            //
            // Descuento
            //
            if (pedidoDetalleDAO.prdescuento>=0) {
                aspelDetalleFacturaDAO.DESC1 = Numero.redondea(pedidoDetalleDAO.prdescuento * 100.0);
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

            // Detalle de Pedido
            ASPELDetallePedidoDAO aspelDetallePedidoDAO = new ASPELDetallePedidoDAO();
            aspelDetallePedidoDAO.setEmpresa(catalogos);
            aspelDetallePedidoDAO = (ASPELDetallePedidoDAO)dsA.first(aspelDetallePedidoDAO,
                    "CVE_DOC = '"+aspelPedidoDAO.CVE_DOC+"' AND CVE_ART = '"+aspelDetalleFacturaDAO.CVE_ART+"'");
            if (aspelDetallePedidoDAO==null)
                throw new WebException("No encontre el Detalle de Pedido ASPEL ["+aspelPedidoDAO.CVE_DOC+";"+aspelDetalleFacturaDAO.CVE_ART+"].");

            // La perdio en el first(), la coloco de nuevo
            aspelDetallePedidoDAO.setEmpresa(catalogos);

            aspelDetallePedidoDAO.PXS -= facturadas;
            dsA.update(aspelDetallePedidoDAO, new String[] {"PXS"});

            // Documento Anterior Enlazado
            ASPELDocumentoSiguienteDAO aspelDocumentoAnteriorDAO = new ASPELDocumentoSiguienteDAO();
            aspelDocumentoAnteriorDAO.setEmpresa(catalogos);
            aspelDocumentoAnteriorDAO.TIP_DOC = aspelFacturaDAO.TIP_DOC;
            aspelDocumentoAnteriorDAO.CVE_DOC = aspelFacturaDAO.CVE_DOC;
            aspelDocumentoAnteriorDAO.ANT_SIG = "A";
            aspelDocumentoAnteriorDAO.TIP_DOC_E = "P";
            aspelDocumentoAnteriorDAO.CVE_DOC_E = aspelPedidoDAO.CVE_DOC;
            aspelDocumentoAnteriorDAO.PARTIDA = aspelDetalleFacturaDAO.NUM_PAR;
            aspelDocumentoAnteriorDAO.PART_E = aspelDetallePedidoDAO.NUM_PAR;
            aspelDocumentoAnteriorDAO.CANT_E = facturadas;
            dsA.insert(aspelDocumentoAnteriorDAO);

            // Documento Siguiente Enlazado
            ASPELDocumentoSiguienteDAO aspelDocumentoSiguienteDAO = new ASPELDocumentoSiguienteDAO();
            aspelDocumentoSiguienteDAO.setEmpresa(catalogos);
            aspelDocumentoSiguienteDAO.TIP_DOC = "P";
            aspelDocumentoSiguienteDAO.CVE_DOC = aspelPedidoDAO.CVE_DOC;
            aspelDocumentoSiguienteDAO.ANT_SIG = "S";
            aspelDocumentoSiguienteDAO.TIP_DOC_E = aspelFacturaDAO.TIP_DOC;
            aspelDocumentoSiguienteDAO.CVE_DOC_E = aspelFacturaDAO.CVE_DOC;
            aspelDocumentoSiguienteDAO.PARTIDA = aspelDetallePedidoDAO.NUM_PAR;
            aspelDocumentoSiguienteDAO.PART_E = aspelDetalleFacturaDAO.NUM_PAR;
            aspelDocumentoSiguienteDAO.CANT_E = facturadas;
            dsA.insert(aspelDocumentoSiguienteDAO);
        }

        // Si no hay piezas por surtir, el ENLAZADO debe de cambiar a T
        double PXS = 0;
        ASPELDetallePedidoDAO aspelDetallePedidoDAO = new ASPELDetallePedidoDAO();
        aspelDetallePedidoDAO.setEmpresa(catalogos);

        ArrayList<ASPELDetallePedidoDAO> detallesP = dsA.select(aspelDetallePedidoDAO, aspelPedidoDAO.getWhere());
        for (int indx=0; indx<detallesP.size(); indx++) {
            aspelDetallePedidoDAO = detallesP.get(indx);
            PXS += aspelDetallePedidoDAO.PXS;
        }
        if (PXS==0) {
            aspelPedidoDAO.ENLAZADO = "T";
            dsA.update(aspelPedidoDAO, new String[] {"ENLAZADO"});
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
    }*/

    

    public ArrayList getFacturadas() {
        return facturadas;
    }

    public String getErrores() {
        return errores.toString();
    }
    
    private String formatXmlASPEL(String xml) {
        xml = xml.replace("xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"",
                "xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xs=\"http://www.w3.org/2001/XMLSchema\"");

        int begin = xml.indexOf("<cfdi:Emisor");
        int end = xml.indexOf("/>", begin+1);
        if (begin!=-1)
            xml = xml.substring(0, end)+"></cfdi:Emisor>"+xml.substring(end+2);

        begin = xml.indexOf("<cfdi:Receptor");
        end = xml.indexOf("/>", begin+1);
        if (begin!=-1)
            xml = xml.substring(0, end)+"></cfdi:Receptor>"+xml.substring(end+2);

        begin = 0;
        while (true) {
            begin = xml.indexOf("<cfdi:Traslado ", begin);
            if (begin==-1)
                break;
            end = xml.indexOf("/>", begin+1);
            xml = xml.substring(0, end)+"></cfdi:Traslado>"+xml.substring(end+2);
            begin = end + 2;
        }

        xml = xml.replace("xsi:schemaLocation=\"http://www.sat.gob.mx/TimbreFiscalDigital http://www.sat.gob.mx/sitio_internet/cfd/TimbreFiscalDigital/TimbreFiscalDigitalv11.xsd\"",
                "xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://www.sat.gob.mx/TimbreFiscalDigital http://www.sat.gob.mx/sitio_internet/cfd/TimbreFiscalDigital/TimbreFiscalDigitalv11.xsd\"");

        return xml;
    }
}
