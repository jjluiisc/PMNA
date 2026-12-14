package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.entity.CompraDAO;
import mx.com.quezada.web.dao.entity.CompraDetalleDAO;
//import com.atcloud.erp.dao.entity.ConfiguracionDAO;
import mx.com.quezada.web.dao.entity.CuentaPorPagarDAO;
import mx.com.quezada.web.dao.entity.KardexProductoDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.dao.entity.ProveedorDAO;
import mx.com.quezada.web.dao.entity.RecepcionDAO;
import mx.com.quezada.web.dao.entity.RecepcionDetalleDAO;
import mx.com.quezada.web.dao.entity.RecepcionGastoDAO;
import mx.com.quezada.web.util.Constantes;
import com.atcloud.util.Fecha;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static mx.com.quezada.web.bussines.PedidoBussines.log;
import mx.com.quezada.web.dao.engine.DatabaseDataSource;
import mx.com.quezada.web.dao.entity.ASPELCompraDAO;
import mx.com.quezada.web.dao.entity.ASPELCompraDetalleDAO;
import mx.com.quezada.web.dao.entity.ASPELControlDAO;
import mx.com.quezada.web.dao.entity.ASPELCuentasPorPagarDAO;
import mx.com.quezada.web.dao.entity.ASPELFolioscDAO;
import mx.com.quezada.web.dao.entity.ASPELMovimientoInventarioDAO;
import mx.com.quezada.web.dao.entity.ASPELMultiAlmacenDAO;
import mx.com.quezada.web.dao.entity.ASPELProductoDAO;
import mx.com.quezada.web.dao.entity.ASPELProveedorDAO;
import mx.com.quezada.web.dao.entity.ASPELRecepcionDAO;
import mx.com.quezada.web.dao.entity.ASPELRecepcionDetalleDAO;
import mx.com.quezada.web.dao.entity.AlmacenDAO;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.dao.entity.CompraDetallePaqueteDAO;
import mx.com.quezada.web.dao.entity.MultialmacenDAO;
import mx.com.quezada.web.dao.entity.PaqueteDAO;
import mx.com.quezada.web.to.EnviaRecepcionAlmacenResponse;
import mx.com.quezada.web.to.RecepcionCapturaDetallePaqueteTo;
import mx.com.quezada.web.to.RecepcionCapturaDetalleTo;
import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

public class RecepcionBussines {
    static Logger log = Logger.getLogger(RecepcionBussines.class.getName());
    
    private DatabaseServices ds;
    private DatabaseServices dsA;
    
    public void setDatabaseServices(DatabaseServices ds) {
        this.ds = ds;
    }
    
    public void setDatabaseAspelServices(DatabaseServices dsA) {
        this.dsA = dsA;
    }

    public RecepcionDAO agregaRecepcion(DatabaseServices ds, String proveedor, String compania, String usuario, int flcompra, String pasarcompra, int almacen) throws Exception {
        CompraDAO compraDAO = new CompraDAO();
        compraDAO.compania = compania;
        compraDAO.flcompra = flcompra;

        if (!ds.exists(compraDAO))
            throw new WebException("Esta Compra ["+compraDAO+"] no existe.");
        //if (compraDAO.flrecepcion!=0)
        //    throw new WebException("Esta Compra ["+compraDAO+"] ya tiene asignada la Recepcion ["+compraDAO.flrecepcion+"].");

        int folio = GenericDAO.obtenerSiguienteFolio(ds, compania, Constantes.FOLIO_RECEPCION);

        RecepcionDAO recepcionDAO = new RecepcionDAO();
        recepcionDAO.compania = compania;
        recepcionDAO.flrecepcion = folio;
        recepcionDAO.flcompra = flcompra;
        recepcionDAO.proveedor = proveedor;
        recepcionDAO.fecreacion = new Date();
        recepcionDAO.status = Constantes.ESTADO_PENDIENTE;
        recepcionDAO.femodificacion = new Date();
        recepcionDAO.usuario = usuario;
        recepcionDAO.almacen = almacen;
        ////////////////////////////////////////////////////////////////////////
        int detallesFaltantes = 0;
        ArrayList detallesValidar = ds.select(new CompraDetalleDAO(), compraDAO.getWhere());
        for (Object object : detallesValidar) {
            CompraDetalleDAO compraDetalleDAO = (CompraDetalleDAO)object;
            ////////////////////////////////////////////////////////////////
            String sql ="SELECT IFNULL(SUM(RD.cantidad),0) AS cantidadrecibida FROM RecepcionDetalle RD " +
                    "INNER JOIN recepcion R ON RD.flrecepcion = R.flrecepcion AND RD.compania = R.compania " +
                    "WHERE R.flcompra =  "+recepcionDAO.flcompra+" AND R.compania = '"+recepcionDAO.compania+"' AND RD.codigo = '"+compraDetalleDAO.codigo+"' " +
                    "AND (R.status = 'FI' OR R.status = 'PE')";

            double cantidadrecibida = 0.0d;
            ArrayList<DatabaseRecordEntity> recepciones = ds.collection(sql);
            for (DatabaseRecordEntity record : recepciones) {
                cantidadrecibida = record.getDouble("cantidadrecibida");
            }

            double restante = compraDetalleDAO.cantidad - cantidadrecibida;
            if(restante <= 0)
                continue;

            detallesFaltantes++;
        }
        
        if (detallesFaltantes == 0)
            throw new WebException("Esta Compra ["+compraDAO+"] no tiene detalles pendientes.");
        
        ////////////////////////////////////////////////////////////////////////
        ds.insert(recepcionDAO);

        compraDAO.flrecepcion = recepcionDAO.flrecepcion;

        ds.update(compraDAO, new String[] {"flrecepcion"});

        // Pasa los detalles de la compra
        if (pasarcompra.compareTo("1")==0) {
            ArrayList detalles = ds.select(new CompraDetalleDAO(), compraDAO.getWhere());
            for (Object object : detalles) {
                CompraDetalleDAO compraDetalleDAO = (CompraDetalleDAO)object;

                RecepcionDetalleDAO recepcionDetalleDAO = new RecepcionDetalleDAO();
                Reflector.copyAllFields(compraDetalleDAO, recepcionDetalleDAO);
                
                ////////////////////////////////////////////////////////////////
                String sql ="SELECT IFNULL(SUM(RD.cantidad),0) AS cantidadrecibida FROM RecepcionDetalle RD " +
                        "INNER JOIN recepcion R ON RD.flrecepcion = R.flrecepcion AND RD.compania = R.compania " +
                        "WHERE R.flcompra =  "+recepcionDAO.flcompra+" AND R.compania = '"+recepcionDAO.compania+"' AND RD.codigo = '"+compraDetalleDAO.codigo+"' " +
                        "AND (R.status = 'FI' OR R.status = 'PE')";
            
                double cantidadrecibida = 0.0d;
                ArrayList<DatabaseRecordEntity> recepciones = ds.collection(sql);
                for (DatabaseRecordEntity record : recepciones) {
                    cantidadrecibida = record.getDouble("cantidadrecibida");
                }
                
                double restante = compraDetalleDAO.cantidad - cantidadrecibida;
                if(restante <= 0)
                    continue;
                
                recepcionDetalleDAO.cantidad =  restante;                
                
                recepcionDetalleDAO.importe = Numero.redondea(recepcionDetalleDAO.costo * recepcionDetalleDAO.cantidad);
                recepcionDetalleDAO.descuento = Numero.redondea(recepcionDetalleDAO.importe * recepcionDetalleDAO.prdescuento);
                recepcionDetalleDAO.ieps = Numero.redondea((recepcionDetalleDAO.importe - recepcionDetalleDAO.descuento) * recepcionDetalleDAO.prieps);
                recepcionDetalleDAO.iva = Numero.redondea((recepcionDetalleDAO.importe - recepcionDetalleDAO.descuento) * recepcionDetalleDAO.priva);
                recepcionDetalleDAO.total = Numero.redondea(recepcionDetalleDAO.importe - recepcionDetalleDAO.descuento + recepcionDetalleDAO.ieps + recepcionDetalleDAO.iva);
                ////////////////////////////////////////////////////////////////

                recepcionDetalleDAO.compania = recepcionDAO.compania;
                recepcionDetalleDAO.flrecepcion = recepcionDAO.flrecepcion;

                ds.insert(recepcionDetalleDAO);
            }
        }

        return recepcionDAO;
    }

    public RecepcionDAO guardaRecepcion(DatabaseServices ds, RecepcionDAO recepcionDAO) throws Exception {
        recepcionDAO.femodificacion = new Date();

        ds.save(recepcionDAO);

        return recepcionDAO;
    }

    public void borraRecepcion(DatabaseServices ds, RecepcionDAO recepcionDAO) throws Exception {
        recepcionDAO.status = Constantes.ESTADO_BORRADO;
        recepcionDAO.femodificacion = new Date();

        ds.update(recepcionDAO, new String[] {"status", "femodificacion", "usuario"});
    }

    public void finalizaRecepcion(DatabaseServices ds, RecepcionDAO recepcionDAO, String usuario) throws Exception {
        /*ConfiguracionDAO configuracionDAO = new ConfiguracionDAO(recepcionDAO.compania);
        if (!ds.exists(configuracionDAO))
            throw new WebException("No existe la Configuracion ["+configuracionDAO+"]");

        boolean escalasprecio = configuracionDAO.configuracion.contains("\"politicaprecios\":\"E\"");
        boolean revalorizarescalasprecio = configuracionDAO.configuracion.contains("\"revalorizarescalasprecio\":\"1\"");
        boolean listasprecio = configuracionDAO.configuracion.contains("\"politicaprecios\":\"LP\"");
        boolean revalorizarlistasprecio = configuracionDAO.configuracion.contains("\"revalorizarlistasprecio\":\"1\"");
        */        
        double total = 0.0;
        double totalIva = 0.0;
        double totalSinIva = 0.0;
        
        if (!ds.exists(recepcionDAO))
            throw new WebException("No existe esta recepcion ["+recepcionDAO+"]");
        
        DatabaseDataSource databaseDataSourceAspel = new DatabaseDataSource(recepcionDAO.compania);
        Connection connectionAspel = databaseDataSourceAspel.getConnection();
        DatabaseServices dsAspel = new DatabaseServices(connectionAspel);
        setDatabaseAspelServices(dsAspel);
        
        CompraDAO compraDAO = new CompraDAO();
        compraDAO.flcompra = recepcionDAO.flcompra;
        compraDAO.compania = recepcionDAO.compania;
        if (!ds.exists(compraDAO))
            throw new WebException("No existe esta compra ["+compraDAO+"]");
        
        ASPELCompraDAO aspelCompraDAO = new ASPELCompraDAO();
        aspelCompraDAO.setEmpresa(recepcionDAO.compania);
        aspelCompraDAO.CVE_DOC = compraDAO.documento;
        if (!dsA.exists(aspelCompraDAO))
            throw new WebException("No existe esta compra ASPEL  ["+aspelCompraDAO+"]");
        
        //databaseDataSourceAspel.close();        
        
        AlmacenDAO almacenDAO =  new AlmacenDAO();
        almacenDAO.compania =  recepcionDAO.compania;
        almacenDAO.almacen =  recepcionDAO.almacen;
        if (!ds.exists(almacenDAO))
            throw new WebException("No existe este almacen ["+almacenDAO+"]");
        //ListaPrecioBussines listaPrecioBussines = new ListaPrecioBussines();
        //EscalaPrecioBussines escalaPrecioBussines = new EscalaPrecioBussines();
        
        ASPELFolioscDAO aspelFolioscDAO = new ASPELFolioscDAO();
        aspelFolioscDAO.setEmpresa(recepcionDAO.compania);

        aspelFolioscDAO = (ASPELFolioscDAO)dsA.first(aspelFolioscDAO, "TIP_DOC = 'r'");
        if (aspelFolioscDAO==null)
            throw new WebException("No existe Foleador para TIP_DOC = 'r'");
        
        aspelFolioscDAO.setEmpresa(recepcionDAO.compania);
        aspelFolioscDAO.ULT_DOC ++;
        aspelFolioscDAO.FECH_ULT_DOC = new Date();        
        log.info(Reflector.toStringAllFields(aspelFolioscDAO));
        dsA.update(aspelFolioscDAO, new String[] {"ULT_DOC", "FECH_ULT_DOC"});
        
        ASPELRecepcionDAO aspelRecepcionDAO = new ASPELRecepcionDAO();
        aspelRecepcionDAO.setEmpresa(recepcionDAO.compania);
        Reflector.copyAllFields(aspelCompraDAO,aspelRecepcionDAO);
        aspelRecepcionDAO.CVE_DOC = completaDatos(String.valueOf(aspelFolioscDAO.ULT_DOC)," ",20);
        aspelRecepcionDAO.FOLIO = aspelFolioscDAO.ULT_DOC;
        aspelRecepcionDAO.TIP_DOC_ANT = "o";
        aspelRecepcionDAO.DOC_ANT = aspelCompraDAO.CVE_DOC;
        aspelRecepcionDAO.STATUS = "O";
        aspelRecepcionDAO.TIP_DOC = "r";
        aspelRecepcionDAO.TIP_DOC_SIG = "";
        aspelRecepcionDAO.DOC_SIG = "";
        
        aspelCompraDAO.ENLAZADO = "T";
        aspelCompraDAO.TIP_DOC_E = "r";
        aspelCompraDAO.TIP_DOC_SIG = "r";
        aspelCompraDAO.DOC_SIG = aspelRecepcionDAO.CVE_DOC;
        
        dsA.insert(aspelRecepcionDAO);
        
        dsA.update(aspelCompraDAO, new String[] {"ENLAZADO", "TIP_DOC_E", "TIP_DOC_SIG", "DOC_SIG"});
        
        double totImporte = 0.0;
        double totIva = 0.0;
        double totDescuento = 0.0;        

        ArrayList detalles = ds.select(new RecepcionDetalleDAO(), recepcionDAO.getWhere());
        for(Object detalle : detalles) {
            RecepcionDetalleDAO recepcionDetalleDAO = (RecepcionDetalleDAO)detalle;
            
            CompraDetalleDAO compraDetalleDAO = new CompraDetalleDAO();
            compraDetalleDAO.compania = recepcionDetalleDAO.compania;
            compraDetalleDAO.flcompra = recepcionDAO.flcompra;
            compraDetalleDAO.codigo = recepcionDetalleDAO.codigo;
            
            if (!ds.exists(compraDetalleDAO))
                throw new WebException("No existe esta detalle de compra ["+compraDetalleDAO+"]");
            
            String sql ="SELECT IFNULL(SUM(RD.cantidad),0) AS cantidadrecibida FROM RecepcionDetalle RD " +
                        "INNER JOIN recepcion R ON RD.flrecepcion = R.flrecepcion AND RD.compania = R.compania " +
                        "WHERE R.flcompra =  "+recepcionDAO.flcompra+" AND R.compania = '"+recepcionDetalleDAO.compania+"' AND RD.codigo = '"+recepcionDetalleDAO.codigo+"' " +
                        "AND R.status = 'FI'";
            
            double cantidadrecibida = 0.0d;
            ArrayList<DatabaseRecordEntity> recepciones = ds.collection(sql);
            for (DatabaseRecordEntity record : recepciones) {
                cantidadrecibida = record.getDouble("cantidadrecibida");
            }
            
            if((cantidadrecibida + recepcionDetalleDAO.cantidad) > compraDetalleDAO.cantidad){
                throw new WebException("Detalle ["+compraDetalleDAO+"], la cantidad por recibir ["+(cantidadrecibida + recepcionDetalleDAO.cantidad)+"] exede la cantidad solicitada ["+compraDetalleDAO.cantidad+"]");
            }

            ProductoDAO productoDAO = new ProductoDAO(recepcionDetalleDAO.compania, recepcionDetalleDAO.codigo);
            if (!ds.exists(productoDAO))
                throw new WebException("No existe este Producto ["+productoDAO+"]");
            
            if(productoDAO.rfid.equals("N")){
                // Afecta paquetes cambia estado a AL
                ArrayList<CompraDetallePaqueteDAO> arrayPaquetesAgregados = ds.select(new CompraDetallePaqueteDAO(),
                        "compania = '"+compraDetalleDAO.compania+"' AND status = '"+Constantes.ESTADO_PENDIENTE+"' AND flcompra = "+compraDetalleDAO.flcompra +
                        " AND codigo='"+compraDetalleDAO.codigo+"' ");    

                for(CompraDetallePaqueteDAO compraDetallePaqueteDAO : arrayPaquetesAgregados) {
                    compraDetallePaqueteDAO.status = Constantes.ESTADO_FINALIZADO;
                    ds.update(compraDetallePaqueteDAO, new String[] {"status"});

                    PaqueteDAO paqueteDAO = new PaqueteDAO();
                    paqueteDAO.idpaquete = compraDetallePaqueteDAO.idpaquete;
                    paqueteDAO.compania = compraDetallePaqueteDAO.compania;
                    if (!ds.exists(paqueteDAO))
                        throw new WebException("No existe este Paquete ["+paqueteDAO+"]");

                    if (paqueteDAO.status.equals(Constantes.MOVIMIENTO_COMPRA)){
                        paqueteDAO.status = Constantes.STATUS_PAQUETE_ALTA;
                        ds.update(paqueteDAO, new String[] {"status"});
                    }else
                        throw new WebException("El estatdo del Paquete ["+paqueteDAO+"] no es CO");


                }
            }
            
            ASPELProductoDAO aspelProductoDAO = new ASPELProductoDAO(); 
            aspelProductoDAO.setEmpresa(recepcionDAO.compania);
            aspelProductoDAO.CVE_ART = recepcionDetalleDAO.codigo;
            if (!dsA.exists(aspelProductoDAO))
                    throw new WebException("No existe este Producto ASPEL ["+aspelProductoDAO+"]");
            
            aspelProductoDAO.EXIST = aspelProductoDAO.EXIST+recepcionDetalleDAO.cantidad;
            dsA.update(aspelProductoDAO, new String[] {"EXIST"});
            
            
            ASPELCompraDetalleDAO aspelCompraDetalleDAO = new ASPELCompraDetalleDAO();
            aspelCompraDetalleDAO.setEmpresa(compraDetalleDAO.compania);
            aspelCompraDetalleDAO.CVE_DOC = compraDAO.documento;
            aspelCompraDetalleDAO.NUM_PAR = recepcionDetalleDAO.partida;
            if (!dsA.exists(aspelCompraDetalleDAO))
                    throw new WebException("No existe este Detalle de compra ASPEL ["+aspelCompraDetalleDAO+"]");
            
            // Folio de Movimiento NUM_MOV RecepcionDetalle
            ASPELControlDAO aspelControlDAO = new ASPELControlDAO();
            aspelControlDAO.setEmpresa(recepcionDAO.compania);
            aspelControlDAO.ID_TABLA = 44;
            if (!dsA.exists(aspelControlDAO))
                dsA.insert(aspelControlDAO);

            aspelControlDAO.ULT_CVE ++;
            dsA.update(aspelControlDAO);
            
            ASPELRecepcionDetalleDAO aspelRecepcionDetalleDAO = new ASPELRecepcionDetalleDAO();
            aspelRecepcionDetalleDAO.setEmpresa(compraDetalleDAO.compania);
            Reflector.copyAllFields(aspelCompraDetalleDAO,aspelRecepcionDetalleDAO);
            aspelRecepcionDetalleDAO.CVE_DOC =  aspelRecepcionDAO.CVE_DOC;
            aspelRecepcionDetalleDAO.NUM_PAR =  recepcionDetalleDAO.partida;
            aspelRecepcionDetalleDAO.CANT =  recepcionDetalleDAO.cantidad;
            aspelRecepcionDetalleDAO.NUM_MOV =  aspelControlDAO.ULT_CVE;
            
            aspelRecepcionDetalleDAO.TOT_PARTIDA = Numero.redondea(aspelRecepcionDetalleDAO.CANT * aspelRecepcionDetalleDAO.PREC);
            totImporte += aspelRecepcionDetalleDAO.TOT_PARTIDA;            
            aspelRecepcionDetalleDAO.TOTIMP4 = Numero.redondea(aspelRecepcionDetalleDAO.CANT * aspelRecepcionDetalleDAO.PREC * (aspelRecepcionDetalleDAO.IMPU4 / 100.0));
            totIva += aspelRecepcionDetalleDAO.TOTIMP4;
            
            log.info(Reflector.toStringAllFields(aspelRecepcionDetalleDAO));
            dsA.insert(aspelRecepcionDetalleDAO);            
            
            // Folio de Movimiento CVE_FOLIO Movimiento inventario
            aspelControlDAO.ID_TABLA = 32;
            if (!dsA.exists(aspelControlDAO))
                dsA.insert(aspelControlDAO);

            aspelControlDAO.ULT_CVE ++;
            dsA.update(aspelControlDAO);
            
            
            ASPELMovimientoInventarioDAO aspelMovimientoInventarioDAO = new ASPELMovimientoInventarioDAO();
            aspelMovimientoInventarioDAO.setEmpresa(recepcionDetalleDAO.compania);

            aspelMovimientoInventarioDAO.CVE_ART = aspelCompraDetalleDAO.CVE_ART;
            aspelMovimientoInventarioDAO.ALMACEN = aspelCompraDetalleDAO.NUM_ALM;
            aspelMovimientoInventarioDAO.NUM_MOV = aspelRecepcionDetalleDAO.NUM_MOV;
            aspelMovimientoInventarioDAO.CVE_CPTO = 1;
            aspelMovimientoInventarioDAO.FECHA_DOCU = aspelCompraDAO.FECHA_DOC;
            aspelMovimientoInventarioDAO.TIPO_DOC = "r";
            aspelMovimientoInventarioDAO.REFER = aspelRecepcionDAO.CVE_DOC;
            aspelMovimientoInventarioDAO.CLAVE_CLPV = aspelCompraDAO.CVE_CLPV;
            aspelMovimientoInventarioDAO.VEND = "";
            aspelMovimientoInventarioDAO.CANT = recepcionDetalleDAO.cantidad;
            aspelMovimientoInventarioDAO.CANT_COST = 0.0;
            aspelMovimientoInventarioDAO.PRECIO =  0.0;
            aspelMovimientoInventarioDAO.COSTO = aspelCompraDetalleDAO.COST;
            aspelMovimientoInventarioDAO.AFEC_COI = null;
            aspelMovimientoInventarioDAO.CVE_OBS = null;
            aspelMovimientoInventarioDAO.REG_SERIE = aspelCompraDetalleDAO.REG_SERIE;
            aspelMovimientoInventarioDAO.UNI_VENTA = aspelProductoDAO.UNI_MED;
            aspelMovimientoInventarioDAO.E_LTPD = aspelCompraDetalleDAO.E_LTPD;
            aspelMovimientoInventarioDAO.EXIST_G = aspelProductoDAO.EXIST;
            aspelMovimientoInventarioDAO.EXISTENCIA = aspelProductoDAO.EXIST;
            
            aspelMovimientoInventarioDAO.TIPO_PROD = null;
            aspelMovimientoInventarioDAO.FACTOR_CON = aspelProductoDAO.FAC_CONV;
            aspelMovimientoInventarioDAO.FECHAELAB = aspelCompraDAO.FECHAELAB;
            aspelMovimientoInventarioDAO.CTLPOL = null;
            aspelMovimientoInventarioDAO.CVE_FOLIO = String.valueOf(aspelControlDAO.ULT_CVE);
            aspelMovimientoInventarioDAO.SIGNO = 1;
            aspelMovimientoInventarioDAO.COSTEADO = "S";
            aspelMovimientoInventarioDAO.COSTO_PROM_INI = Numero.redondea(aspelProductoDAO.ULT_COSTO);
            aspelMovimientoInventarioDAO.COSTO_PROM_FIN = aspelMovimientoInventarioDAO.COSTO_PROM_INI;
            aspelMovimientoInventarioDAO.COSTO_PROM_GRAL = aspelMovimientoInventarioDAO.COSTO_PROM_INI;
            aspelMovimientoInventarioDAO.DESDE_INVE = "N";
            aspelMovimientoInventarioDAO.MOV_ENLAZADO = 0;


            log.info(Reflector.toStringAllFields(aspelMovimientoInventarioDAO));
            dsA.insert(aspelMovimientoInventarioDAO);
            
            /*ASPELMultiAlmacenDAO  aspelMultiAlmacenDAO = new ASPELMultiAlmacenDAO();
            aspelMultiAlmacenDAO.setEmpresa(recepcionDAO.compania);
            aspelMultiAlmacenDAO.CVE_ALM = aspelCompraDetalleDAO.NUM_ALM;
            aspelMultiAlmacenDAO.CVE_ART = aspelCompraDetalleDAO.CVE_ART;
            if (dsA.exists(aspelCompraDetalleDAO)){
                aspelMultiAlmacenDAO.EXIST = aspelMultiAlmacenDAO.EXIST+recepcionDetalleDAO.cantidad;
                dsA.update(aspelMultiAlmacenDAO, new String[] {"EXIST"});
            }*/
            
            // Afecta existencia  almacen origen 
            /*MultialmacenDAO multialmacenOrigenDAO = new MultialmacenDAO();
            multialmacenOrigenDAO.codigo = recepcionDetalleDAO.codigo;
            multialmacenOrigenDAO.almacen = almacenDAO.almacen;
            multialmacenOrigenDAO.compania = recepcionDetalleDAO.compania;
            if (!ds.exists(multialmacenOrigenDAO)){
                multialmacenOrigenDAO.existencia =  recepcionDetalleDAO.cantidad;
                multialmacenOrigenDAO.status = "A";
                multialmacenOrigenDAO.descripcion = "Multialmacen automatico";
                multialmacenOrigenDAO.ubicacion = "Recepcion " + almacenDAO.descripcion;
                ds.insert(multialmacenOrigenDAO);
            }else{
                multialmacenOrigenDAO.existencia = multialmacenOrigenDAO.existencia + recepcionDetalleDAO.cantidad;
                ds.update(multialmacenOrigenDAO, new String[] {"existencia"});
            }

            double ultimocostoInicial = productoDAO.ultimocosto;
            double existenciaInicial = Numero.redondea2(productoDAO.existencia);
            //productoDAO.existencia = Numero.redondea2(productoDAO.existencia + recepcionDetalleDAO.cantidad);
            //double ajuste = Numero.redondea2(productoDAO.existencia - existenciaInicial);

            String sqlI ="SELECT IFNULL(SUM(ma.existencia),0) AS existencia FROM multialmacen ma " +
                    "WHERE ma.compania = '"+productoDAO.compania+"' AND ma.codigo = '"+productoDAO.codigo+"'";

            double existenciatotal = 0.0d;
            ArrayList<DatabaseRecordEntity> multialmacenes = ds.collection(sqlI);
            for (DatabaseRecordEntity record : multialmacenes) {
                existenciatotal = record.getDouble("existencia");
            }
            
            productoDAO.existencia = existenciatotal;
            
            double ajuste = Numero.redondea2(productoDAO.existencia - existenciaInicial);

            productoDAO.ultimocosto = recepcionDetalleDAO.costo;
            productoDAO.feultmovimiento = new Date();

            ds.update(productoDAO, new String[] {"existencia", "ultimocosto", "feultmovimiento"});

            if (existenciaInicial >= 0.0d) {
                double valorActual = Numero.redondea(productoDAO.costopromedio * existenciaInicial);
                double valorRecepcion = Numero.redondea(recepcionDetalleDAO.importe);
                if (productoDAO.existencia > 0.0d) {
                    double costoPromedio = Numero.redondea((valorActual + valorRecepcion) / productoDAO.existencia);
                    productoDAO.costopromedio = costoPromedio;

                    ds.update(productoDAO, new String[] {"costopromedio"});
                }
            }*/

            //
            // No se cuidan costos menores, Lalo pidio el cambio el 10 de agosto
            //
            //if (revalorizar && productoDAO.ultimocosto > ultimocostoInicial) {
            //
            /*if (escalasprecio && revalorizarescalasprecio) {
                escalaPrecioBussines.revalorizaPreciosEscala(ds, recepcionDetalleDAO.compania, recepcionDetalleDAO.codigo,
                        productoDAO.ultimocosto, "revalorizaREM", usuario);
            }
            if (listasprecio && revalorizarlistasprecio) {
                listaPrecioBussines.revalorizaPreciosListas(ds, recepcionDetalleDAO.compania, recepcionDetalleDAO.codigo,
                        productoDAO.ultimocosto, "revalorizaREM", usuario);
            }*/

            /*KardexProductoDAO kardexProductoDAO = new KardexProductoDAO();
            kardexProductoDAO.compania = productoDAO.compania;
            kardexProductoDAO.codigo = productoDAO.codigo;
            kardexProductoDAO.id = System.currentTimeMillis();
            kardexProductoDAO.tipomovimiento = "REM";
            kardexProductoDAO.femovimiento = new Date();
            kardexProductoDAO.existencia = existenciaInicial;
            kardexProductoDAO.cantidad = ajuste;
            kardexProductoDAO.existenciafinal = productoDAO.existencia;
            kardexProductoDAO.referencia = String.valueOf(recepcionDAO.flrecepcion);
            kardexProductoDAO.usuario = usuario;

            ds.insert(kardexProductoDAO);*/

            totalIva += recepcionDetalleDAO.iva;
            totalSinIva += recepcionDetalleDAO.total - recepcionDetalleDAO.iva;
            total += recepcionDetalleDAO.total;
        }

        totalIva = Numero.redondea(totalIva);
        totalSinIva = Numero.redondea(totalSinIva);
        total = Numero.redondea(total);
        
        //
        // Totales de Recepcion
        //

        aspelRecepcionDAO.DES_TOT_PORC = 0.0;
        aspelRecepcionDAO.DES_FIN_PORC = 0.0;
        aspelRecepcionDAO.DES_TOT = totDescuento;  // DESCUENTO EN MONTO APLICADO POR VOLUMEN
        aspelRecepcionDAO.DES_FIN = 0.0;           // DESCUENTO EN PESOS APLICADO POR  PAGO DE CONTADO

        aspelRecepcionDAO.CAN_TOT = totImporte;    // MONTO DEL PEDIDO SIN IVA Y SIN DESCUENTOS
        aspelRecepcionDAO.IMP_TOT1 = 0.0;          // TOTAL DE IEPS
        aspelRecepcionDAO.IMP_TOT2 = 0.0;          // TOTAL DE RETENCION IVA
        aspelRecepcionDAO.IMP_TOT3 = 0.0;          // TOTAL  DE RETENCION ISR
        aspelRecepcionDAO.IMP_TOT4 = totIva;       // TOTAL DE IVA
        aspelRecepcionDAO.IMPORTE = totImporte - totDescuento + totIva;
                                                // MONTO TOTAL MENOS DESCUENTO
                                                
        log.info(Reflector.toStringAllFields(aspelRecepcionDAO));
        dsA.update(aspelRecepcionDAO, new String[] {"CAN_TOT", "IMP_TOT1", "IMP_TOT2", "IMP_TOT3", "IMP_TOT4",
            "DES_TOT_PORC", "DES_FIN_PORC", "DES_TOT", "DES_FIN", "IMPORTE"});

        if (total > 0.0) {
            
            ProveedorDAO proveedorDAO = new ProveedorDAO(recepcionDAO.compania, recepcionDAO.proveedor);
            if (!ds.exists(proveedorDAO))
                throw new WebException("Este Proveedor ["+proveedorDAO+"] no existe.");

            proveedorDAO.saldo = Numero.redondea(proveedorDAO.saldo + total);
            //if (proveedorDAO.saldo > proveedorDAO.limitecredito)
            //    throw new WebException("El saldo ["+Numero.getMoneda(proveedorDAO.saldo)+"] de este Proveedor ["
            //        +proveedorDAO+"] ya sobrepaso su limite de credito ["
            //        +Numero.getMoneda(proveedorDAO.limitecredito)+"].");

            ds.update(proveedorDAO, new String[] {"saldo"});
            
            ASPELProveedorDAO aspelProveedorDAO = new ASPELProveedorDAO();
            aspelProveedorDAO.setEmpresa(compraDAO.compania);
            aspelProveedorDAO.CLAVE = aspelCompraDAO.CVE_CLPV;
            if(!dsA.exists(aspelProveedorDAO))
                throw new WebException("Este Proveedor ["+aspelProveedorDAO+"] no existe.");
            
            aspelProveedorDAO.SALDO = Numero.redondea(aspelProveedorDAO.SALDO + total);
            //if (aspelProveedorDAO.SALDO > aspelProveedorDAO.LIMCRED)
            //    throw new WebException("El saldo ["+Numero.getMoneda(aspelProveedorDAO.SALDO)+"] de este Proveedor ["
            //        +aspelProveedorDAO+"] ya sobrepaso su limite de credito ["
            //        +Numero.getMoneda(aspelProveedorDAO.LIMCRED)+"].");

            dsA.update(aspelProveedorDAO, new String[] {"SALDO"});

            //
            // Gastos
            //
            Double totalGastos = (Double)ds.aggregate(new RecepcionGastoDAO(), "SUM", "importe", recepcionDAO.getWhere());
            if (totalGastos==null)
                totalGastos = 0.0d;

            double totalCXP = total + totalGastos;

            CuentaPorPagarDAO cuentaPorPagarDAO = new CuentaPorPagarDAO(proveedorDAO.compania, proveedorDAO.proveedor,
                "REM-"+recepcionDAO.flrecepcion);
            cuentaPorPagarDAO.fedocumento = Fecha.getFecha(Fecha.getFecha());
            cuentaPorPagarDAO.fevencimiento = Fecha.addDate(cuentaPorPagarDAO.fedocumento, Calendar.DATE, proveedorDAO.diasplazo);
            cuentaPorPagarDAO.total = totalCXP;
            cuentaPorPagarDAO.pagado = 0.0d;
            cuentaPorPagarDAO.saldo = totalCXP;
            cuentaPorPagarDAO.fecreacion = new Date();
            cuentaPorPagarDAO.usuario = usuario;

            ds.insert(cuentaPorPagarDAO);
            
            
            ASPELCuentasPorPagarDAO aspelCuentasPorPagarDAO = new ASPELCuentasPorPagarDAO();
            aspelCuentasPorPagarDAO.setEmpresa(compraDAO.compania);
            aspelCuentasPorPagarDAO.CVE_PROV = aspelCompraDAO.CVE_CLPV;
            aspelCuentasPorPagarDAO.REFER = aspelRecepcionDAO.CVE_DOC;
            aspelCuentasPorPagarDAO.NUM_CARGO = 1;
            aspelCuentasPorPagarDAO.NUM_CPTO = 1;
            aspelCuentasPorPagarDAO.CVE_FOLIO = null;
            aspelCuentasPorPagarDAO.CVE_OBS = 0;
            aspelCuentasPorPagarDAO.NO_FACTURA = aspelCompraDAO.SU_REFER;
            aspelCuentasPorPagarDAO.DOCTO = aspelCompraDAO.CVE_DOC;
            aspelCuentasPorPagarDAO.IMPORTE = totalCXP;
            aspelCuentasPorPagarDAO.FECHA_APLI = aspelCompraDAO.FECHA_DOC;
            aspelCuentasPorPagarDAO.FECHA_VENC =  aspelCompraDAO.FECHA_REC;
            aspelCuentasPorPagarDAO.AFEC_COI = "A";
            aspelCuentasPorPagarDAO.NUM_MONED = aspelCompraDAO.NUM_MONED;
            aspelCuentasPorPagarDAO.TCAMBIO = aspelCompraDAO.TIPCAMB;
            aspelCuentasPorPagarDAO.IMPMON_EXT = totalCXP * aspelCompraDAO.TIPCAMB;
            aspelCuentasPorPagarDAO.FECHAELAB = aspelCompraDAO.FECHAELAB;
            aspelCuentasPorPagarDAO.CTLPOL = null;
            aspelCuentasPorPagarDAO.TIPO_MOV = "C";
            aspelCuentasPorPagarDAO.CVE_BITA = null;
            aspelCuentasPorPagarDAO.SIGNO = 1;
            aspelCuentasPorPagarDAO.CVE_AUT = null;
            aspelCuentasPorPagarDAO.ENTREGADA = null;
            aspelCuentasPorPagarDAO.FECHA_ENTREGA = null; 
            aspelCuentasPorPagarDAO.REF_SIST = null;
            aspelCuentasPorPagarDAO.STATUS = "A";
            
            dsA.insert(aspelCuentasPorPagarDAO);
            
        }

        //
        //
        //
        
        //se actualiza el status de la recepcion de mercancia
        String sqlII ="SELECT IFNULL(SUM(ma.cantidad),0) AS recibidas FROM recepciondetalle ma LEFT OUTER JOIN recepcion r ON ma.compania = r.compania AND ma.flrecepcion = r.flrecepcion " +
                "WHERE ma.compania = '"+recepcionDAO.compania+"' AND r.flcompra = '"+recepcionDAO.flcompra+"'";

        double cantrec = 0.0;
        ArrayList<DatabaseRecordEntity> cantidadrecibidas = ds.collection(sqlII);
        for (DatabaseRecordEntity record : cantidadrecibidas) {
            cantrec = record.getDouble("recibidas");
        }
            
        log.debug("Cantidad Recibida ["+cantrec+"] de la Compra ["+recepcionDAO.flcompra+"]");
            
        String sqlIII ="SELECT IFNULL(SUM(ma.cantidad),0) AS compradas FROM compradetalle ma " +
                "WHERE ma.compania = '"+recepcionDAO.compania+"' AND ma.flcompra = '"+recepcionDAO.flcompra+"'";

        double cantcomp = 0.0;
        ArrayList<DatabaseRecordEntity> cantidadcomprada = ds.collection(sqlIII);
        for (DatabaseRecordEntity record : cantidadcomprada) {
            cantcomp = record.getDouble("compradas");
        }
            
        log.debug("Cantidad Comprada ["+cantcomp+"] de la compra ["+recepcionDAO.flcompra+"]");
        
        //CompraDAO compraDAO = new CompraDAO();
        //compraDAO.compania = recepcionDAO.compania;
        //compraDAO.flcompra = recepcionDAO.flcompra;
        
        if (cantrec > 0){
            if (cantcomp > cantrec){
                compraDAO.status = Constantes.ESTADO_PARCIALMENTE_RECIBIDO;
                compraDAO.femodificacion = new Date();
                compraDAO.recibidas = cantrec;
                ds.update(compraDAO, new String[] {"status", "femodificacion", "recibidas"});
            } else if (cantcomp == cantrec){
                compraDAO.status = Constantes.ESTADO_RECIBIDO;
                compraDAO.femodificacion = new Date();
                compraDAO.recibidas = cantrec;
                ds.update(compraDAO, new String[] {"status", "femodificacion", "recibidas"});
            }
        }

        recepcionDAO.status = Constantes.ESTADO_FINALIZADO;
        recepcionDAO.femodificacion = new Date();

        ds.update(recepcionDAO, new String[] {"status", "femodificacion"});
    }
        
    public EnviaRecepcionAlmacenResponse enviaRecepcionAlmacen(String usuario, String compania, String sdocumento, JSONObject jsonObject) throws Exception {
        /*
        {
            "almacen":{
                "almacen":"NEXTIPAC","compania":"1000","descripcion":"ALMACEN NEXTIPAC"
            },
            "inventario":{
                "almacen":"NEXTIPAC","compania":"1000","descripcion":"CAPTURA DE INVENTARIO",
                    "fase":"CI","fefase":"2023-11-01 10:29:10","feinicio":"2023-11-01 10:28:50",
                    "flinventario":2,"status":"PE"
            },
            "ubicaciones":[
                {"almacen":"NEXTIPAC","alto":1,"ancho":1,"clasematerial":"0001","compania":"1000","disponible":"1",
                    "idubicacion":6,"largo":1,"pesomaximo":1,"tipoubicacion":"02","ubicacion":"A4-B4-C4","volumenmaximo":1},
                {"almacen":"NEXTIPAC","alto":1,"ancho":1,"clasematerial":"0001","compania":"1000","disponible":"1",
                    "idubicacion":7,"largo":1,"pesomaximo":1,"tipoubicacion":"01","ubicacion":"RN1","volumenmaximo":1},
                {"almacen":"NEXTIPAC","alto":1,"ancho":1,"clasematerial":"0001","compania":"1000","disponible":"1",
                    "idubicacion":9,"largo":1,"pesomaximo":1,"tipoubicacion":"02","ubicacion":"A6-B6-C6","volumenmaximo":1},
                {"almacen":"NEXTIPAC","alto":1,"ancho":1,"clasematerial":"0001","compania":"1000","disponible":"1",
                    "idubicacion":10,"largo":1,"pesomaximo":1,"tipoubicacion":"02","ubicacion":"A7-B7-C7","volumenmaximo":1}
            ],
            "ubicacion":{
                "almacen":"NEXTIPAC","alto":1,"ancho":1,"clasematerial":"0001","compania":"1000","disponible":"1",
                    "idubicacion":6,"largo":1,"pesomaximo":1,"tipoubicacion":"02","ubicacion":"A4-B4-C4","volumenmaximo":1
            },
            "paquetes":[
                {"documento":"OC0000012025","fechaRecibo":"2023-11-13 00:00:00","lote":"LOT1212121","timestamp":1700186237836,
                    "ubicacion":"A4-B4-C4","yaCapuroUbicacion":true,"almacen":"NEXTIPAC","codigo":"MDF00225","compania":"1000",
                    "descripcion":"MDF LIGERO 12 PROTEAK","existencia":50,"femodificacion":"1969-12-31 18:00:00",
                    "idpaquete":31,"idubicacion":6,"status":"","usuario":""},
                {"documento":"OC0000012025","fechaRecibo":"2023-11-13 00:00:00","lote":"LOT32112121","timestamp":1700186221080,
                    "ubicacion":"A4-B4-C4","yaCapuroUbicacion":true,"almacen":"NEXTIPAC","codigo":"MDF00119","compania":"1000",
                    "descripcion":"MDF RANURADO BLANCO 18 1C","existencia":30,"femodificacion":"1969-12-31 18:00:00",
                    "idpaquete":32,"idubicacion":6,"status":"","usuario":""},
                {"documento":"POPOPOPO","fechaRecibo":"2023-11-06 00:00:00","lote":"LOTE3323232","timestamp":1700186193837,
                    "ubicacion":"A4-B4-C4","yaCapuroUbicacion":true,"almacen":"NEXTIPAC","codigo":"TRI00008","compania":"1000",
                    "descripcion":"CIMBRA CDX RS 15","existencia":20,"femodificacion":"1969-12-31 18:00:00",
                    "idpaquete":14,"idubicacion":6,"status":"","usuario":""},
                {"documento":"DOC","fechaRecibo":"2023-11-06 00:00:00","lote":"","timestamp":1700186078442,
                    "ubicacion":"A4-B4-C4","yaCapuroUbicacion":true,"almacen":"NEXTIPAC","codigo":"MAD00056","compania":"1000",
                    "descripcion":"MADERA CUMALA FAS 4\/4","existencia":100,"femodificacion":"1969-12-31 18:00:00",
                    "idpaquete":13,"idubicacion":6,"status":"","usuario":""},
                {"documento":"REERE","fechaRecibo":"2023-11-06 00:00:00","lote":"090910909","timestamp":1700186052788,
                    "ubicacion":"A4-B4-C4","yaCapuroUbicacion":true,"almacen":"NEXTIPAC","codigo":"DIV00049","compania":"1000",
                    "descripcion":"CUBRECANTO BALTICO PVC 0.6 X 18","existencia":80,"femodificacion":"1969-12-31 18:00:00",
                    "idpaquete":12,"idubicacion":6,"status":"","usuario":""},
                {"documento":"","lote":"UIUIU90900","timestamp":1700186029459,
                    "ubicacion":"A4-B4-C4","yaCapuroUbicacion":true,"almacen":"NEXTIPAC","codigo":"MDF00091","compania":"1000",
                    "descripcion":"MDF LIGERO 12 TRUPAN","existencia":10,"femodificacion":"1969-12-31 18:00:00",
                    "idpaquete":7,"idubicacion":6,"status":"","usuario":""}
            ]
        }
        */
        
        log.debug(jsonObject.toString());
        
        int documento = Numero.getIntFromString(sdocumento);

        CompraDAO compraDAO = new CompraDAO();
        compraDAO.flcompra = documento;
        compraDAO.compania = compania;
        if(!ds.exists(compraDAO))
            throw new WebException("No existe Compra  ["+compraDAO+"].");
        
        EnviaRecepcionAlmacenResponse response = new EnviaRecepcionAlmacenResponse();
        
        
        JSONArray jsonPaquetes = (JSONArray)jsonObject.get("paquetes");
        
        HashMap<String,JSONArray> capturasPaquetes =  new HashMap<String,JSONArray>();
        
        ArrayList<CompraDetalleDAO> array = ds.select(new CompraDetalleDAO(),
                "compania = '"+compania+"' AND flcompra = "+compraDAO.flcompra);
        
        HashMap<String,CompraDetalleDAO> detalles =  new HashMap<String,CompraDetalleDAO>();
        for(CompraDetalleDAO compraDetalleDAO : array) {                    
            ArrayList<CompraDetallePaqueteDAO> arrayPaquetesAgregados = ds.select(new CompraDetallePaqueteDAO(),
                    "compania = '"+compania+"' AND flcompra = "+compraDAO.flcompra +
                    " AND codigo='"+compraDetalleDAO.codigo+"' ");    

            double faltante =  compraDetalleDAO.cantidad - ((double)arrayPaquetesAgregados.size());
            if(faltante < 0)
                faltante = 0;
            
            log.debug("faltant ["+compraDetalleDAO+"]: " + faltante);
                
            if(faltante > 0)
                detalles.put(compraDetalleDAO.codigo, compraDetalleDAO);
        }
        
        for (int indx=0; indx<jsonPaquetes.size(); indx++) {
            JSONObject jsonPaquete = (JSONObject)jsonPaquetes.get(indx);
            String codigo = (String)jsonPaquete.get("codigo");
            CompraDetalleDAO compraDetalleDAO = detalles.get(codigo);
            if(compraDetalleDAO != null){
                JSONArray jSonArrayBuscar = capturasPaquetes.get(codigo);
                if(jSonArrayBuscar == null){
                    JSONArray jSONArray = new JSONArray();
                    jSONArray.add(jsonPaquete);
                    capturasPaquetes.put(codigo, jSONArray);
                }else{
                    jSonArrayBuscar.add(jsonPaquete);
                }
            }            
        }
        
        List<RecepcionCapturaDetalleTo> captura = new ArrayList<RecepcionCapturaDetalleTo>();
        for (Map.Entry<String,JSONArray> entrada : capturasPaquetes.entrySet()) {
            JSONArray jsonPaquetesAgrupados = entrada.getValue();
            double existencia = 0.0;
            RecepcionCapturaDetalleTo recepcionCapturaDetalleTo = new RecepcionCapturaDetalleTo();
            recepcionCapturaDetalleTo.flcompra = compraDAO.flcompra;
            recepcionCapturaDetalleTo.compania = compraDAO.compania;
            recepcionCapturaDetalleTo.status = Constantes.ESTADO_PENDIENTE;
            for (int indx=0; indx<jsonPaquetesAgrupados.size(); indx++) {
                JSONObject jsonPaquete2 = (JSONObject)jsonPaquetesAgrupados.get(indx);

                int idpaquete = Numero.getIntFromString(jsonPaquete2.get("idpaquete").toString());
                String codigo = (String)jsonPaquete2.get("codigo");
                String descripcion = (String)jsonPaquete2.get("descripcion");
                String ubicacion = (String)jsonPaquete2.get("ubicacion");
                
                recepcionCapturaDetalleTo.codigo = codigo;
                recepcionCapturaDetalleTo.descripcion = descripcion;
                recepcionCapturaDetalleTo.ubicacion = ubicacion;                

                ArrayList<CompraDetallePaqueteDAO> arrayPaquetes = ds.select(new CompraDetallePaqueteDAO(),
                        "compania = '"+compania+"' AND flcompra = "+compraDAO.flcompra +
                        " AND codigo='"+codigo+"' AND idpaquete = "+idpaquete);

                HashMap<Integer,CompraDetallePaqueteDAO> detallesPaquetes =  new HashMap<Integer,CompraDetallePaqueteDAO>();
                for(CompraDetallePaqueteDAO inventarioCapturaDetallePaqueteDAO : arrayPaquetes) {
                    detallesPaquetes.put(inventarioCapturaDetallePaqueteDAO.idpaquete, inventarioCapturaDetallePaqueteDAO);
                }

                CompraDetallePaqueteDAO compraDetallePaqueteBuscarDAO = detallesPaquetes.get(idpaquete);
                if(compraDetallePaqueteBuscarDAO==null){

                    PaqueteDAO paqueteDAO = new PaqueteDAO(idpaquete);
                    if (!ds.exists(paqueteDAO))
                        throw new WebException("No existe este Paquete ["+paqueteDAO+"]");

                    if (paqueteDAO.codigo.compareTo(codigo)!=0)
                        throw new WebException("Codigo de Paquete ["+paqueteDAO.codigo+"] distinto al Codigo ["+codigo+"]");
                    
                    RecepcionCapturaDetallePaqueteTo recepcionCapturaDetallePaqueteTo = new RecepcionCapturaDetallePaqueteTo();
                    recepcionCapturaDetallePaqueteTo.flcompradetallepaquete = null;
                    recepcionCapturaDetallePaqueteTo.flcompra = compraDAO.flcompra;
                    recepcionCapturaDetallePaqueteTo.compania = compraDAO.compania;
                    recepcionCapturaDetallePaqueteTo.status = Constantes.ESTADO_PENDIENTE;
                    recepcionCapturaDetallePaqueteTo.codigo = codigo;
                    recepcionCapturaDetallePaqueteTo.descripcion = descripcion;
                    recepcionCapturaDetallePaqueteTo.ubicacion = ubicacion;
                    recepcionCapturaDetallePaqueteTo.cantidad = 1;
                    recepcionCapturaDetallePaqueteTo.idpaquete = idpaquete;
                    recepcionCapturaDetalleTo.paquetes.add(recepcionCapturaDetallePaqueteTo);
                    existencia = existencia+1;
                }
            }
            recepcionCapturaDetalleTo.cantidad = existencia;
            if(recepcionCapturaDetalleTo.paquetes.size()>0)
                captura.add(recepcionCapturaDetalleTo);
        }
        
        log.debug("Son "+captura.size());
        if(captura.size()>0){
            
            int folio = GenericDAO.obtenerSiguienteFolio(ds, compania, Constantes.FOLIO_RECEPCION);
            
            RecepcionDAO recepcionDAO = new RecepcionDAO();
            recepcionDAO.compania = compraDAO.compania;
            recepcionDAO.flrecepcion = folio;
            recepcionDAO.flcompra = compraDAO.flcompra;
            recepcionDAO.proveedor = compraDAO.proveedor;
            recepcionDAO.fecreacion = new Date();
            recepcionDAO.status = Constantes.ESTADO_PENDIENTE;
            recepcionDAO.femodificacion = new Date() ;
            recepcionDAO.usuario = usuario;
            recepcionDAO.referencia = compraDAO.flcompra+"";
            recepcionDAO.almacen = 1;
            
            ds.insert(recepcionDAO);
            
            for(RecepcionCapturaDetalleTo recepcionCapturaDetalleTo: captura){
                CompraDetalleDAO compraDetalleDAO = detalles.get(recepcionCapturaDetalleTo.codigo);
                
                ArrayList<CompraDetallePaqueteDAO> arrayPaquetesAgregados = ds.select(new CompraDetallePaqueteDAO(),
                    "compania = '"+compania+"' AND flcompra = "+compraDAO.flcompra +
                    " AND codigo='"+compraDetalleDAO.codigo+"' ");    

                double faltante =  compraDetalleDAO.cantidad - ((double)arrayPaquetesAgregados.size());
                if(faltante < 0)
                    faltante = 0;
                
                double cantidad = 0 ;
                
                if(faltante > 0)
                {
                    RecepcionDetalleDAO recepcionDetalleDAO = new RecepcionDetalleDAO();
                    recepcionDetalleDAO.compania = compraDAO.compania;
                    recepcionDetalleDAO.flrecepcion = recepcionDAO.flrecepcion;
                    recepcionDetalleDAO.codigo = compraDetalleDAO.codigo;
                    recepcionDetalleDAO.descripcion = compraDetalleDAO.descripcion;

                    if(recepcionCapturaDetalleTo.paquetes.size()>0){
                        if(faltante > 0){
                            for(RecepcionCapturaDetallePaqueteTo recepcionCapturaDetallePaqueteTo: recepcionCapturaDetalleTo.paquetes){
                                CompraDetallePaqueteDAO compraDetallePaqueteDAO = new CompraDetallePaqueteDAO();
                                compraDetallePaqueteDAO.flcompradetallepaquete = null;
                                compraDetallePaqueteDAO.flcompra = compraDAO.flcompra;
                                compraDetallePaqueteDAO.compania = compraDAO.compania;
                                compraDetallePaqueteDAO.idpaquete = recepcionCapturaDetallePaqueteTo.idpaquete;
                                compraDetallePaqueteDAO.status = recepcionCapturaDetallePaqueteTo.status;
                                compraDetallePaqueteDAO.codigo = recepcionCapturaDetallePaqueteTo.codigo;
                                compraDetallePaqueteDAO.descripcion = recepcionCapturaDetallePaqueteTo.descripcion;
                                compraDetallePaqueteDAO.ubicacion = recepcionCapturaDetallePaqueteTo.ubicacion;
                                compraDetallePaqueteDAO.cantidad = 1;
                                cantidad++;
                                faltante--;
                                
                                ds.insert(compraDetallePaqueteDAO);
                            }
                        }
                    }
                    recepcionDetalleDAO.cantidad = cantidad;
                    recepcionDetalleDAO.costo = compraDetalleDAO.costo;
                    recepcionDetalleDAO.prdescuento = compraDetalleDAO.prdescuento;
                    recepcionDetalleDAO.prieps = compraDetalleDAO.prieps;
                    recepcionDetalleDAO.priva = compraDetalleDAO.priva;
                    recepcionDetalleDAO.femodificacion = null;
                    recepcionDetalleDAO.partida = compraDetalleDAO.partida;
                    if (recepcionDetalleDAO.prdescuento > 1.0)
                        recepcionDetalleDAO.prdescuento = Numero.redondea2(recepcionDetalleDAO.prdescuento / 100.0);
                    recepcionDetalleDAO.calculaNota();
                    
                    ds.insert(recepcionDetalleDAO);
                }
            }            
        }
        
        response.msg = "OK";
        response.fecha = new Date();

        return response;
    }
    
    public String completaDatos(String cadena, String caracter, int tamanio){
        String salida = "";
        int ncadena = cadena.length();
        int restante = tamanio - ncadena;
        for(int x = 0; x<restante ;x++ ){
            salida=salida+caracter;
        }
        return salida+cadena;
    }
}
