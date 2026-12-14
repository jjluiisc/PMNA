package mx.com.quezada.web.util;

import com.atcloud.dao.engine.DatabaseReflector;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.dao.engine.DatabaseTableColumn;
import com.atcloud.test.TestHttpServletRequest;
import com.atcloud.test.TestHttpServletResponse;
import com.atcloud.test.TestHttpSession;
import com.atcloud.test.TestServletContext;
import com.atcloud.util.CommonServices;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Date;
import mx.com.quezada.web.bussines.CargaInformacionBussines;
import mx.com.quezada.web.bussines.CatalogoBussines;
//import mx.com.quezada.web.bussines.FacturaBussines;
import mx.com.quezada.web.bussines.ImportadorBussines;
import mx.com.quezada.web.bussines.PedidoBussines;
import mx.com.quezada.web.bussines.SubePedidoDetector;
import mx.com.quezada.web.command.ventas.GeneraSubePedidoCommand;
import mx.com.quezada.web.command.ventas.ValidaSubePedidoCommand;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.engine.DatabaseDataSource;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.dao.entity.SubePedidoDAO;
import mx.com.quezada.web.export.ExportadorExcelImp;
import mx.com.quezada.web.reports.ReporteadorImp;
import mx.com.quezada.web.to.CargaInformacionTO;
import org.apache.log4j.Level;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class Test {
    static Logger log = Logger.getLogger(Test.class);

    private boolean test = false;
    private boolean catalogos = false;
    private boolean importacion = false;
    private String tabla_aspel = null;
    private String subepedidos = null;
    private String cargapromociones = null;
    private String excel = null;
    private String reporte = null;
    private String factura = null;

    private void parseArgs(String[] args) {
        for(int i=0; i<args.length; i++) {
            String arg = args[i];
            if (arg.compareTo("--test")==0)
                test = true;
            if (arg.compareTo("--catalogos")==0)
                catalogos = true;
            if (arg.compareTo("--importacion")==0)
                importacion = true;
            if (arg.compareTo("--sube-pedidos")==0)
                subepedidos = args[i+1];
            if (arg.compareTo("--carga-promociones")==0)
                cargapromociones = args[i+1];
            if (arg.compareTo("--excel")==0)
                excel = args[i+1];
            if (arg.compareTo("--reporte")==0)
                reporte = args[i+1];
            if (arg.compareTo("--tabla-aspel")==0)
                tabla_aspel = args[i+1];
            if (arg.compareTo("--factura")==0)
                factura = args[i+1];
        }
    }

    public Test(String[] args) throws Exception {
        String log4jProp = System.getProperty("log4j");
        System.out.println("Initializing log4j with: "+log4jProp);
        PropertyConfigurator.configure(log4jProp);

        LogManager.getLogger("com.atcloud").setLevel(Level.DEBUG);
        LogManager.getLogger("mx.com.unirefacciones").setLevel(Level.DEBUG);

        parseArgs(args);

        if (tabla_aspel!=null) {
            log.debug("Iniciando Database Services ...");
            DatabaseDataSource dds = new DatabaseDataSource("01");

            ArrayList columns = DatabaseReflector.getTableColumns(dds.getConnection(), null, tabla_aspel);
            for(Object object : columns) {
                DatabaseTableColumn dtc = (DatabaseTableColumn)object;
                //log.debug(dtc);

                String type = "";
                switch(dtc.type) {
                    case "VARCHAR":
                        type = "String";
                        break;
                    case "INTEGER":
                    case "SMALLINT":
                        type = "Integer";
                        break;
                    case "TIMESTAMP":
                        type = "Date";
                        break;
                    case "DOUBLE PRECISION":
                        type = "Double";
                        break;
                }
                System.out.println("    public "+type+" "+dtc.name+" = null;");
            }

            dds.close();
        }
        if (test) {
            try {
                DatabaseDataSource databaseDataSource = new DatabaseDataSource("quezada");
                Connection connection = databaseDataSource.getConnection();
                DatabaseServices ds = new DatabaseServices(connection);

                PedidoDAO pedidoDAO = new PedidoDAO("01", Numero.getIntFromString(args[1]));
                ds.exists(pedidoDAO);

                PedidoBussines pedidoBussines = new PedidoBussines();
                pedidoBussines.validarPedido(ds, pedidoDAO, "test");

                log.debug(Reflector.toStringAllFields(pedidoDAO));

                databaseDataSource.close();
            } catch(Exception e) {
                log.error(e.getMessage(), e);
            }
        }
        if (importacion) {
            LogManager.getLogger("com.atcloud").setLevel(Level.INFO);

            try {
                ImportadorBussines importadorBussines = new ImportadorBussines();
                importadorBussines.importa();

            } catch(Exception e) {
                log.error(e.getMessage(), e);
            }
        }
        if (catalogos) {
            try {
                CatalogoBussines catalogoBussines = new CatalogoBussines();
                //catalogoBussines.parseArgs(new String[] {"--todos"});
                //catalogoBussines.parseArgs(new String[] {"--actualizaProductos"});
                catalogoBussines.parseArgs(new String[] {"--actualizaExistencias"});
                //catalogoBussines.parseArgs(new String[] {"--actualizaClientes"});
                catalogoBussines.setDataDir(new File(Configuracion.getInstance().getProperty("data.dir")));

                String[] companias = {
                    "01", "02", "03"
                };
                for(String compania : companias) {
                    String catalogos = Configuracion.getInstance().getProperty(compania+".aspel.catalogos");
                    if (catalogos==null)
                        catalogos = compania;

                    log.debug("Actualizando Catalogos Compañia ["+compania+"] Catalogos ["+catalogos+"] ...");
                    catalogoBussines.actualizaCatalogos(compania, catalogos);
                }

            } catch(Exception e) {
                log.error(e.getMessage(), e);
            }
        }
        if (subepedidos!=null) {
            try {
                CommonServices cs = new CommonServices();
                log.debug("Conectando a Quezada ...");
                Connection connection = cs.getConnection("quezada");
                DatabaseServices ds = new DatabaseServices(connection);

                File file = new File(subepedidos);
                byte[] data = cs.getContentOfFileBytes(file);

                ds.beginTransaction();

                SubePedidoDAO subePedidoDAO = new SubePedidoDAO();
                subePedidoDAO.compania = "01";
                subePedidoDAO.flsubepedido = GenericDAO.obtenerSiguienteFolio(ds, subePedidoDAO.compania, Constantes.FOLIO_SUBEPEDIDO);
                subePedidoDAO.usuario = "SYSTEM";
                subePedidoDAO.archivo = file.getName();
                subePedidoDAO.tipo = "other/file";
                subePedidoDAO.tamano = (int)file.length();
                subePedidoDAO.datos = data;

                SubePedidoDetector subePedidoDetector = new SubePedidoDetector();
                subePedidoDAO.clase = subePedidoDetector.getClasePedido(file.getAbsolutePath(), subePedidoDAO.datos);

                subePedidoDAO.fecha = new Date();
                subePedidoDAO.status = "PE";
                subePedidoDAO.fechaproceso = null;

                ds.insert(subePedidoDAO);

                ds.commit();

                log.debug(Reflector.toStringAllFields(subePedidoDAO));

                TestServletContext servletContext = new TestServletContext();
                servletContext.setContextPath("/opt/apache-tomcat-9.0.36/webapps/quezada");

                ByteArrayOutputStream baos = new ByteArrayOutputStream();

                TestHttpServletResponse response = new TestHttpServletResponse(baos);
                TestHttpServletRequest request = new TestHttpServletRequest();

                TestHttpSession session = new TestHttpSession();
                request.setSession(session);

                request.setParameter("usuario", subePedidoDAO.usuario);
                request.setParameter("compania", subePedidoDAO.compania);
                request.setParameter("flsubepedido", String.valueOf(subePedidoDAO.flsubepedido));

                ValidaSubePedidoCommand validaSubePedidoCommand = new ValidaSubePedidoCommand();
                validaSubePedidoCommand.execute(request, response, ds);

                String result = new String(baos.toByteArray(), "ISO8859_1");
                log.debug(result);

                baos.close();

                JSONObject json = (JSONObject)JSONValue.parse(result);
                JSONArray inconsistencias = (JSONArray)json.get("inconsistencias");
                if (inconsistencias.size()>0) {
                    log.debug("Hay Inconsistencias, no puede Generar los Pedidos.");
                } else {
                    baos = new ByteArrayOutputStream();
                    response = new TestHttpServletResponse(baos);

                    GeneraSubePedidoCommand generaSubePedidoCommand = new GeneraSubePedidoCommand();
                    generaSubePedidoCommand.execute(request, response, ds);

                    result = new String(baos.toByteArray(), "ISO8859_1");
                    log.debug(result);

                    baos.close();
                }

                log.debug("Cierro conexiones ...");
                connection.close();

                log.debug("Fin.");
            } catch(Exception e) {
                log.error(e.getMessage(), e);
            }
        }
        if (cargapromociones!=null) {
            CommonServices cs = new CommonServices();
            log.debug("Conectando a Quezada ...");
            Connection connection = cs.getConnection("quezada");
            DatabaseServices ds = new DatabaseServices(connection);

            byte[] data = cs.getContentOfFileBytes(new File(cargapromociones));

            ds.beginTransaction();

            CargaInformacionBussines cargaInformacionBussines = new CargaInformacionBussines();
            CargaInformacionTO cargaInformacionTO = cargaInformacionBussines.cargaPromociones(ds, "01", "operador", data);

            ds.commit();

            log.debug(Reflector.toStringAllFields(cargaInformacionTO));

            log.debug("Cierro conexiones ...");
            connection.close();

            log.debug("Fin.");
        }
        if (excel!=null) {

            FileOutputStream fos = new FileOutputStream("reporte.xlsx");

            TestServletContext servletContext = new TestServletContext();
            servletContext.setContextPath("/opt/apache-tomcat-9.0.36/webapps/wms");

            TestHttpServletResponse response = new TestHttpServletResponse(fos);
            TestHttpServletRequest request = new TestHttpServletRequest();

            request.setParameter("usuario", "joelbecerram@gmail.com");
            request.setParameter("compania", "01");
            request.setParameter("reporte", "ABCProductos");
            request.setParameter("fechainicial", "2021-01-01");
            request.setParameter("fechafinal", "2021-06-01");

            CommonServices cs = new CommonServices();
            Connection connection = cs.getConnection("quezada");
            DatabaseServices ds = new DatabaseServices(connection);

            ExportadorExcelImp exportadorExcelImp = new ExportadorExcelImp();
            exportadorExcelImp.setConnection(connection);
            exportadorExcelImp.setDatabaseServices(ds);
            exportadorExcelImp.setServletContext(servletContext);

            exportadorExcelImp.exportaABCProductos(request, response);

            connection.close();

            fos.close();
        }
        if (reporte!=null) {
            FileOutputStream fos = new FileOutputStream("reporte.pdf");

            TestServletContext servletContext = new TestServletContext();
            servletContext.setContextPath("/opt/apache-tomcat-9.0.36/webapps/quezada");

            TestHttpServletResponse response = new TestHttpServletResponse(fos);
            TestHttpServletRequest request = new TestHttpServletRequest();

            TestHttpSession session = new TestHttpSession();
            request.setSession(session);

            request.setParameter("usuario", "joelbecerram@gmail.com");
            request.setParameter("compania", "02");
            request.setParameter("flcontenedor", "52");

            CommonServices cs = new CommonServices();
            Connection connection = cs.getConnection("quezada");
            DatabaseServices ds = new DatabaseServices(connection);

            ReporteadorImp reporteadorImp = new ReporteadorImp();
            reporteadorImp.setServletContext(servletContext);
            reporteadorImp.setDatabaseServices(ds);

            reporteadorImp.reporteContenedorSurtidoTicket(request, response);

            connection.close();

            fos.close();
        }
        if (factura!=null) {
            String[] tokens = factura.split("_");

            CommonServices cs = new CommonServices();
            log.debug("Conectando a Quezada ...");
            Connection connection = cs.getConnection("quezada");
            DatabaseServices ds = new DatabaseServices(connection);

            ContenedorSurtidoDAO contenedorSurtidoDAO = new ContenedorSurtidoDAO(tokens[0], Numero.getIntFromString(tokens[1]));
            if (ds.exists(contenedorSurtidoDAO)) {
                log.debug("Conectando a base de datos ["+contenedorSurtidoDAO.compania+"] ... ");

                DatabaseDataSource databaseDataSource = new DatabaseDataSource(contenedorSurtidoDAO.compania);
                Connection connectionA = databaseDataSource.getConnection();
                DatabaseServices dsA = new DatabaseServices(connectionA);

                try {
                    dsA.beginTransaction();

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

                    //FacturaBussines facturaBussines = new FacturaBussines();
                    //facturaBussines.setDatabaseServices(ds, dsA);
                    //facturaBussines.facturaContenedor(clienteDAO, pedidoDAO, contenedorSurtidoDAO, "SYSTEM");

                    dsA.commit();
                } catch(Exception e) {
                    log.error(e.getMessage(), e);
                    dsA.rollback();
                } finally {
                    connectionA.close();
                }
            }

            log.debug("Cierro conexiones ...");
            connection.close();

            log.debug("Fin.");
        }

    }

    public static void main(String[] args) throws Exception {
        new Test(args);
    }
}
