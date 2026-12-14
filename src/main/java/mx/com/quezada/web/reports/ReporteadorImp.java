package mx.com.quezada.web.reports;

import com.atcloud.dao.engine.DatabaseRecordEntity;
import java.io.BufferedOutputStream;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.servlets.ReporteadorClass;
import com.atcloud.util.CommonServices;
import com.atcloud.web.WebException;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Hashtable;
import javax.imageio.ImageIO;
import mx.com.quezada.web.dao.entity.MYSQLCFDIDAO;
import mx.com.quezada.web.to.CuentaPorCobrarComprobanteTO;
import mx.com.quezada.web.to.CuentaPorCobrarRelacionadosTO;
import mx.com.quezada.web.to.DevolucionFacturaDetalleTO;
import mx.com.quezada.web.to.DevolucionNotaVentaDetalleTO;
import mx.com.quezada.web.to.FacturaDetalleTO;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import org.apache.log4j.Logger;

public class ReporteadorImp implements ReporteadorClass {
    static Logger log = Logger.getLogger(ReporteadorImp.class.getName());

    private DatabaseServices databaseServices;
    private ServletContext servletContext;

    public void reporteContenedorSurtidoTicket(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String flcontenedor = request.getParameter("flcontenedor");
        String contenedor = request.getParameter("contenedor");

        ArrayList<DatabaseRecordEntity> contenedores =
                databaseServices.collection("SELECT DISTINCT contenedor "
                        +"FROM ContenedorSurtidoDetalle where compania = '"+compania+"' AND flcontenedor = "+flcontenedor+" AND verificadas > 0");
        String leyendacontenedor = "";
        if (contenedor==null) {
            leyendacontenedor = "Total de Contenedores: "+contenedores.size();
        } else {
            int index = 0;
            for (DatabaseRecordEntity record : contenedores) {
                index ++;
                if (record.getString("contenedor").compareTo(contenedor)==0)
                    break;
            }
            leyendacontenedor = "Contenedor "+index+" / "+contenedores.size();
        }

        String file = ContenedorSurtidoDS.class.getResource("ContenedorSurtidoTicket.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        ContenedorSurtidoDS ds = new ContenedorSurtidoDS();
        ds.getDataTicket(databaseServices, compania, flcontenedor, contenedor);
        String outputResult = "";//ds.getZPL2Ticket(leyendacontenedor);

        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));
        parameters.put("leyendacontenedor", leyendacontenedor);

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }

    public void reporteCuentaPorPagar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String proveedor = request.getParameter("proveedor");

        String file = CuentaPorPagarDS.class.getResource("CuentaPorPagar.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        CuentaPorPagarDS ds = new CuentaPorPagarDS();
        ds.getData(databaseServices, compania, proveedor);

        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }
    
    public void reporteCuentaPorCobrar(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String cliente = request.getParameter("cliente");

        String file = CuentaPorCobrarDS.class.getResource("CuentaPorCobrar.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        CuentaPorCobrarDS ds = new CuentaPorCobrarDS();
        //ds.getData(databaseServices, compania, cliente);

        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }
    
    public void reporteMovimientosInventario(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String fechainicial = request.getParameter("fechainicial");
        String fechafinal = request.getParameter("fechafinal");
        String linea = request.getParameter("linea");
        String familia = request.getParameter("familia");
        String fabricante = request.getParameter("fabricante");
        String marca = request.getParameter("marca");
        String existencia = request.getParameter("existencia");
        String codigo = request.getParameter("codigo");
        String filtro = request.getParameter("filtro");

        String file = MovimientosInventarioDS.class.getResource("MovimientosInventario.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        MovimientosInventarioDS ds = new MovimientosInventarioDS();
        ds.getData(databaseServices, compania, fechainicial, fechafinal, linea, familia, fabricante, marca, existencia, codigo);

        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));
        parameters.put("filtro", filtro);

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }
    
    public void reporteKardex(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String fechainicial = request.getParameter("fechainicial");
        String fechafinal = request.getParameter("fechafinal");
        String linea = request.getParameter("linea");
        String familia = request.getParameter("familia");
        String fabricante = request.getParameter("fabricante");
        String marca = request.getParameter("marca");
        String existencia = request.getParameter("existencia");
        String codigo = request.getParameter("codigo");
        String filtro = request.getParameter("filtro");

        String file = KardexDS.class.getResource("Kardex.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        KardexDS ds = new KardexDS();
        ds.getData(databaseServices, compania, fechainicial, fechafinal, linea, familia, fabricante, marca, existencia, codigo);

        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));
        parameters.put("filtro", filtro);

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }
    
    public void reporteCompra(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String flcompra = request.getParameter("flcompra");
        
        log.debug("Conectando a base de datos ["+compania+"|"+flcompra+"] ... ");

        String file = CompraDS.class.getResource("Compra.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        CompraDS ds = new CompraDS();
        ds.getDataCompra(databaseServices, compania, flcompra);

        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }
    
    public void reporteFactura(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String flfactura = request.getParameter("flfactura");
        
        log.debug("Conectando a base de datos ["+compania+"|"+flfactura+"] ... ");

        String file = FacturaDS.class.getResource("Factura.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        FacturaDS ds = new FacturaDS();
        ds.getDataFactura(databaseServices, compania, flfactura);
        
        FacturaDetalleTO facturaDetalleTO = new FacturaDetalleTO();
        for(Object obj : ds.datos){
            facturaDetalleTO = (FacturaDetalleTO)obj;
            break;
        }
        
        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));
        parameters.put("qrInfoPagos", getQrInfoPagos(compania));
        parameters.put("qr", getQr(compania,facturaDetalleTO.foliofiscal,facturaDetalleTO.rfc_Emisor, facturaDetalleTO.rfc_Cliente, facturaDetalleTO.importe+""));

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }
    
    public void reporteNotaVenta(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String flfactura = request.getParameter("flfactura");
        
        log.debug("Conectando a base de datos ["+compania+"|"+flfactura+"] ... ");

        String file = NotaDS.class.getResource("Nota.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        NotaDS ds = new NotaDS();
        ds.getDataFactura(databaseServices, compania, flfactura);
        
        FacturaDetalleTO facturaDetalleTO = new FacturaDetalleTO();
        for(Object obj : ds.datos){
            facturaDetalleTO = (FacturaDetalleTO)obj;
            break;
        }
        
        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));
        parameters.put("qrInfoPagos", getQrInfoPagos(compania));
        //parameters.put("qr", getQr(compania,facturaDetalleTO.foliofiscal,facturaDetalleTO.rfc_Emisor, facturaDetalleTO.rfc_Cliente, facturaDetalleTO.importe+""));

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }
    
    public void reporteComprobante(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String uuid = request.getParameter("uuid");
        
        log.debug("Conectando a base de datos ["+compania+"|"+uuid+"] ... ");

        String file = CuentaPorCobrarRelacionadosDS.class.getResource("Comprobante.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        CuentaPorCobrarRelacionadosDS ds = new CuentaPorCobrarRelacionadosDS();
        ds.getDataComprobanterelacionados(databaseServices, compania, uuid);
        
        CuentaPorCobrarRelacionadosTO cuentaporcobrarrelacionadosTO = new CuentaPorCobrarRelacionadosTO();
        for(Object obj : ds.datos){
            cuentaporcobrarrelacionadosTO = (CuentaPorCobrarRelacionadosTO)obj;
        }
        
        CuentaPorCobrarDS dsI = new CuentaPorCobrarDS();
        dsI.getDataComprobante(databaseServices, compania, uuid);
        
        CuentaPorCobrarComprobanteTO cuentaporcobrarcomprobanteTO = new CuentaPorCobrarComprobanteTO();
        for(Object obj : dsI.datos){
            cuentaporcobrarcomprobanteTO = (CuentaPorCobrarComprobanteTO)obj;
            break;
        }
        
        Map<String, String> parameters = new HashMap<>();
        parameters.put("razonsocial_emisor", cuentaporcobrarcomprobanteTO.razonsocial_emisor);
        parameters.put("rfc_emisor", cuentaporcobrarcomprobanteTO.rfc_emisor);
        parameters.put("regimenfiscal_emisor", cuentaporcobrarcomprobanteTO.regimenfiscal_emisor);
        parameters.put("direccion_emisor", cuentaporcobrarcomprobanteTO.direccion_emisor);
        parameters.put("emitido_emisor", cuentaporcobrarcomprobanteTO.emitido_emisor);
        parameters.put("razonsocial_cliente", cuentaporcobrarcomprobanteTO.razonsocial_cliente);
        parameters.put("rfc_cliente", cuentaporcobrarcomprobanteTO.rfc_cliente);
        parameters.put("regimenfiscal_cliente", cuentaporcobrarcomprobanteTO.regimenfiscal_cliente);
        parameters.put("direccion_cliente", cuentaporcobrarcomprobanteTO.direccion_cliente);
        parameters.put("folio", cuentaporcobrarcomprobanteTO.folio);
        parameters.put("versioncfdi", cuentaporcobrarcomprobanteTO.versioncfdi);
        parameters.put("formapago", cuentaporcobrarcomprobanteTO.formapago);
        parameters.put("moneda", cuentaporcobrarcomprobanteTO.moneda);
        parameters.put("monto", cuentaporcobrarcomprobanteTO.monto);
        parameters.put("tipocambio", cuentaporcobrarcomprobanteTO.tipocambio);
        parameters.put("foliofiscal", cuentaporcobrarcomprobanteTO.foliofiscal);
        parameters.put("sellodigitalcfdi", cuentaporcobrarcomprobanteTO.sellodigitalcfdi);
        parameters.put("numeroseriecertificadosello", cuentaporcobrarcomprobanteTO.numeroseriecertificadosello);
        parameters.put("cadenaoriginalcomplemento", cuentaporcobrarcomprobanteTO.cadenaoriginalcomplemento);
        parameters.put("sellodigitalsat", cuentaporcobrarcomprobanteTO.sellodigitalsat);
        parameters.put("fechahoracertificacion", cuentaporcobrarcomprobanteTO.fechahoracertificacion);
        parameters.put("numeroseriecertificadosat", cuentaporcobrarcomprobanteTO.numeroseriecertificadosat);
        parameters.put("rfcpac", cuentaporcobrarcomprobanteTO.rfcpac);
        parameters.put("logo", getLogo(compania));
        parameters.put("qrInfoPagos", getQrInfoPagos(compania));
        parameters.put("qr", getQr(compania,cuentaporcobrarcomprobanteTO.foliofiscal,cuentaporcobrarcomprobanteTO.rfc_emisor, cuentaporcobrarcomprobanteTO.rfc_cliente, cuentaporcobrarcomprobanteTO.importe+""));

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }
    
    public void reporteDevolucionFactura(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String uuid = request.getParameter("uuid");
        
        log.debug("Conectando a base de datos ["+compania+"|"+uuid+"] ... ");

        String file = DevolucionFacturaDS.class.getResource("DevolucionFactura.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        DevolucionFacturaDS ds = new DevolucionFacturaDS();
        ds.getDataDevolucionFactura(databaseServices, compania, uuid);
        
        DevolucionFacturaDetalleTO devolucionfacturaDetalleTO = new DevolucionFacturaDetalleTO();
        for(Object obj : ds.datos){
            devolucionfacturaDetalleTO = (DevolucionFacturaDetalleTO)obj;
            break;
        }
        
        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));
        parameters.put("qrInfoPagos", getQrInfoPagos(compania));
        parameters.put("qr", getQr(compania,devolucionfacturaDetalleTO.foliofiscal,devolucionfacturaDetalleTO.rfc_Emisor, devolucionfacturaDetalleTO.rfc_Cliente, devolucionfacturaDetalleTO.importe+""));

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }
    
    public void reporteDevolucionNotaVenta(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String flventadevolucion = request.getParameter("flventadevolucion");
        
        log.debug("Conectando a base de datos ["+compania+"|"+flventadevolucion+"] ... ");

        String file = DevolucionNotaVentaDS.class.getResource("DevolucionNotaVenta.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        DevolucionNotaVentaDS ds = new DevolucionNotaVentaDS();
        ds.getDataDevolucionNotaVenta(databaseServices, compania, flventadevolucion);
        
        DevolucionNotaVentaDetalleTO devolucionnotaventaDetalleTO = new DevolucionNotaVentaDetalleTO();
        for(Object obj : ds.datos){
            devolucionnotaventaDetalleTO = (DevolucionNotaVentaDetalleTO)obj;
            break;
        }
        
        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));
        parameters.put("qrInfoPagos", getQrInfoPagos(compania));
        
        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }

    public void reporteCompraFaltante(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String flcompra = request.getParameter("flcompra");

        String file = CompraDS.class.getResource("CompraFaltante.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        CompraDS ds = new CompraDS();
        ds.getDataCompraFaltante(databaseServices, compania, flcompra);

        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }

    public void reporteRecepcion(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String flrecepcion = request.getParameter("flrecepcion");

        String file = RecepcionDS.class.getResource("Recepcion.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        RecepcionDS ds = new RecepcionDS();
        ds.getDataRecepcion(databaseServices, compania, flrecepcion);

        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }
    
    public void reporteDevolucion(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String fldevolucion = request.getParameter("fldevolucion");

        String file = DevolucionDS.class.getResource("Devolucion.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        DevolucionDS ds = new DevolucionDS();
        ds.getDataDevolucion(databaseServices, compania, fldevolucion);

        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }
    
    public void reporteCfdi(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String uuid = request.getParameter("uuid");
        String tipo = request.getParameter("tipo");

        MYSQLCFDIDAO mysqlCFDIDAO = new MYSQLCFDIDAO();
        mysqlCFDIDAO.compania = compania;
        mysqlCFDIDAO.TIPO_DOC = tipo;
        mysqlCFDIDAO.UUID = uuid;
        if (!databaseServices.exists(mysqlCFDIDAO))
            throw new WebException("No existe este CFID ["+mysqlCFDIDAO+"]");

        String fileLogo = getLogo(compania);

        ComprobantePDF comprobantePDF = new ComprobantePDF();
        byte[] bytesPdf = comprobantePDF.pdf(databaseServices, mysqlCFDIDAO, fileLogo);

        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        output.write(bytesPdf);
        output.close();
    }

    public void reporteCfdi_JR(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String uuid = request.getParameter("uuid");
        String tipo = request.getParameter("tipo");

        MYSQLCFDIDAO mysqlCFDIDAO = new MYSQLCFDIDAO();
        mysqlCFDIDAO.compania = compania;
        mysqlCFDIDAO.TIPO_DOC = tipo;
        mysqlCFDIDAO.UUID = uuid;
        if (!databaseServices.exists(mysqlCFDIDAO))
            throw new WebException("No existe este CFID ["+mysqlCFDIDAO+"]");

        String xmlCfdi = mysqlCFDIDAO.XML;

        CommonServices cs = new CommonServices();
        String version = cs.getStringBetween(xmlCfdi, "Version=\"", "\"");
        log.debug("version = "+version);

        String file = null;
        JRDataSource ds = null;

        if (version.compareTo("4.0")==0) {
            file = Cfdi40DS.class.getResource("Cfdi40.jrxml").getFile();
            file = file.replaceAll("%20", " ");

            ds = new Cfdi40DS();
            ((Cfdi40DS)ds).getDataVentaCfdi(databaseServices, mysqlCFDIDAO, xmlCfdi);
        }
        else if (version.compareTo("3.3")==0) {
            file = Cfdi33DS.class.getResource("Cfdi33.jrxml").getFile();
            file = file.replaceAll("%20", " ");

            ds = new Cfdi33DS();
            ((Cfdi33DS)ds).getDataVentaCfdi(databaseServices, mysqlCFDIDAO, xmlCfdi, cs);
        }

        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }

    public void reporteCfdiTicket(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String uuid = request.getParameter("uuid");
        String tipo = request.getParameter("tipo");

        MYSQLCFDIDAO mysqlCFDIDAO = new MYSQLCFDIDAO();
        mysqlCFDIDAO.compania = compania;
        mysqlCFDIDAO.TIPO_DOC = tipo;
        mysqlCFDIDAO.UUID = uuid;
        if (!databaseServices.exists(mysqlCFDIDAO))
            throw new WebException("No existe este CFID ["+mysqlCFDIDAO+"]");

        String xmlCfdi = mysqlCFDIDAO.XML;

        CommonServices cs = new CommonServices();
        String version = cs.getStringBetween(xmlCfdi, "Version=\"", "\"");
        log.debug("version = "+version);

        String file = null;
        JRDataSource ds = null;

        if (version.compareTo("4.0")==0) {
            file = Cfdi40DS.class.getResource("CfdiTicket40.jrxml").getFile();
            file = file.replaceAll("%20", " ");

            ds = new Cfdi40DS();
            ((Cfdi40DS)ds).getDataVentaCfdi(databaseServices, mysqlCFDIDAO, xmlCfdi);
        }
        else if (version.compareTo("3.3")==0) {
            file = Cfdi40DS.class.getResource("CfdiTicket33.jrxml").getFile();
            file = file.replaceAll("%20", " ");

            ds = new Cfdi33DS();
            ((Cfdi33DS)ds).getDataVentaCfdi(databaseServices, mysqlCFDIDAO, xmlCfdi, cs);
        }

        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }
    
    public void reporteOrdenTrabajo(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String flcontenedor = request.getParameter("flcontenedor");

        String file = OrdenTrabajoDS.class.getResource("OrdenTrabajo.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        OrdenTrabajoDS ds = new OrdenTrabajoDS();
        ds.getDataOrdenTrabajo(databaseServices, compania, flcontenedor);

        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));

        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }
    
    /////////////////
    public void reporteOrdenTrabajoContenedorSurtido(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setHeader("Set-Cookie", "fileDownload=true; path=/");

        String compania = request.getParameter("compania");
        String flcontenedor = request.getParameter("flcontenedor");
        String contenedor = request.getParameter("contenedor");

        ArrayList<DatabaseRecordEntity> contenedores =
                databaseServices.collection("SELECT DISTINCT contenedor "
                        +"FROM ContenedorSurtidoDetalle where compania = '"+compania+"' AND flcontenedor = "+flcontenedor+" AND verificadas > 0");
        String leyendacontenedor = "";
        if (contenedor==null) {
            leyendacontenedor = "Total de Contenedores: "+contenedores.size();
        } else {
            int index = 0;
            for (DatabaseRecordEntity record : contenedores) {
                index ++;
                if (record.getString("contenedor").compareTo(contenedor)==0)
                    break;
            }
            leyendacontenedor = "Contenedor "+index+" / "+contenedores.size();
        }

        String file = OrdenTrabajoContenedorSurtidoDS.class.getResource("OrdenTrabajo.jrxml").getFile();
        file = file.replaceAll("%20", " ");

        OrdenTrabajoContenedorSurtidoDS ds = new OrdenTrabajoContenedorSurtidoDS();
        ds.getDataTicket(databaseServices, compania, flcontenedor, contenedor);
        String outputResult = "";//ds.getZPL2Ticket(leyendacontenedor);

        Map<String, String> parameters = new HashMap<>();
        parameters.put("logo", getLogo(compania));
        
        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, ds);
        BufferedOutputStream output = new BufferedOutputStream(response.getOutputStream());
        JasperExportManager.exportReportToPdfStream(jasperPrint, output);
    }
    /////////////////
    
    private String getLogo(String compania) {
        File fileLogo = new File(servletContext.getRealPath("/")+"/../quezada-static/img/logo"+compania+".png");
        if (fileLogo.exists())
            return fileLogo.getAbsolutePath();
        return servletContext.getRealPath("/")+"/img/logo.png";
    }
    
    private String getQrInfoPagos(String compania) {
        File fileLogo = new File(servletContext.getRealPath("/")+"/../quezada-static/img/logo"+compania+".png");
        if (fileLogo.exists())
            return fileLogo.getAbsolutePath();
        return servletContext.getRealPath("/")+"/img/qr"+compania+".png";
    }
    
    private String getQr(String compania, String id, String re, String rr, String tt) throws WriterException, IOException {
        
        //File fileQr = new File(servletContext.getRealPath("/")+"/../quezada-static/img/qr"+compania+".png");
        File fileQr = new File(new File("/Program Files/Apache Software Foundation/Tomcat 9.0/webapps/frevasa-static"), "qr"+compania+".png");
        
        String qrCodeText = "https://verificacfdi.facturaelectronica.sat.gob.mx/default.aspx?&id="+id+"&re="+re+"&rr="+rr+"&tt="+tt+"&fe=0BcjUg==";
	int size = 350;
	String fileType = "png";
	createQRImage(fileQr, qrCodeText, size, fileType);        
        
        if (fileQr.exists())
            return fileQr.getAbsolutePath();
        return servletContext.getRealPath("/")+"/img/qr01.png";
    }
    
    private void createQRImage(File qrFile, String qrCodeText, int size, String fileType) throws WriterException, IOException {
        // Create the ByteMatrix for the QR-Code that encodes the given String
        Hashtable<EncodeHintType, ErrorCorrectionLevel> hintMap = new Hashtable<>();
        hintMap.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix byteMatrix = qrCodeWriter.encode(qrCodeText, BarcodeFormat.QR_CODE, size, size, hintMap);
        // Make the BufferedImage that are to hold the QRCode
        int matrixWidth = byteMatrix.getWidth();
        BufferedImage image = new BufferedImage(matrixWidth, matrixWidth, BufferedImage.TYPE_INT_RGB);
        image.createGraphics();

        Graphics2D graphics = (Graphics2D) image.getGraphics();
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, matrixWidth, matrixWidth);
        // Paint and save the image using the ByteMatrix
        graphics.setColor(Color.BLACK);

        for (int i = 0; i < matrixWidth; i++) {
                for (int j = 0; j < matrixWidth; j++) {
                        if (byteMatrix.get(i, j)) {
                                graphics.fillRect(i, j, 1, 1);
                        }
                }
        }
        ImageIO.write(image, fileType, qrFile);
    }
    

    @Override
    public void setDatabaseServices(DatabaseServices databaseServices) {
        this.databaseServices = databaseServices;
    }

    @Override
    public void setServletContext(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    @Override
    public void setConnection(Connection connection) {
    }
}
