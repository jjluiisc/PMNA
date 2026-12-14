
package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Fecha;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import java.util.ArrayList;
//import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import static mx.com.quezada.web.bussines.FacturaBussines.log;
import mx.com.quezada.web.cfdi.RespuestaCancelacionPAC;
import mx.com.quezada.web.cfdi.RespuestaComprobante;
import mx.com.quezada.web.cfdi.TimbradoSWCFDImp;
import mx.com.quezada.web.cfdi.entity.ComprobanteCFD;
import mx.com.quezada.web.cfdi.entity.PagoCFD;
import mx.com.quezada.web.cfdi.entity.PagoDRImpuestoCFD;
import mx.com.quezada.web.cfdi.entity.TimbradoCFD;
import mx.com.quezada.web.cfdi.imp.ComprobanteCFDImp;
import mx.com.quezada.web.cfdi.imp.ComprobantePagosCFDImp;
import mx.com.quezada.web.cfdi.imp.ConceptoImp;
import mx.com.quezada.web.cfdi.imp.ExtraccionImp;
import mx.com.quezada.web.cfdi.imp.ImpuestoAcumulado;
import mx.com.quezada.web.cfdi.imp.PagoCFDImp;
import mx.com.quezada.web.cfdi.imp.PagoDRImpuestoCFDImp;
import mx.com.quezada.web.cfdi.imp.PagoDocumentoRelacionadoCFDImp;
import mx.com.quezada.web.cfdi.imp.ReceptorImp;
import mx.com.quezada.web.collection.DetallesCfdiCollection;
import mx.com.quezada.web.collection.DireccionesCollection;
import mx.com.quezada.web.collection.VentaDetallesCfdiCollection;
import mx.com.quezada.web.collection.VentaDevolucionDetallesCfdiCollection;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.entity.ASPELDetalleFacturaDAO;
import mx.com.quezada.web.dao.entity.ASPELFacturaDAO;
import mx.com.quezada.web.dao.entity.BitacoraFacturacionDAO;
import mx.com.quezada.web.dao.entity.CertificadoSelloDigitalDAO;
import mx.com.quezada.web.dao.entity.CfdiCanceladoDAO;
import mx.com.quezada.web.dao.entity.CfdiDAO;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDAO;
import mx.com.quezada.web.dao.entity.CuentaPorCobrarDAO;
import mx.com.quezada.web.dao.entity.CuentaPorCobrarDetalleDAO;
import mx.com.quezada.web.dao.entity.CuentaPorCobrarPagoDAO;
import mx.com.quezada.web.dao.entity.CuentaPorCobrarPagosDAO;
import mx.com.quezada.web.dao.entity.CuentaPorCobrarRelacionadosDAO;
import mx.com.quezada.web.dao.entity.DevolucionVentaDAO;
import mx.com.quezada.web.dao.entity.MYSQLCFDIDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.dao.entity.VentaDevolucionDAO;
import mx.com.quezada.web.to.ComprobanteTO;
import mx.com.quezada.web.util.Configuracion;
import mx.com.quezada.web.util.Constantes;
import mx.gob.sat.cfd.x4.ComprobanteDocument;
import mx.gob.sat.sitioInternet.cfd.catalogos.CImpuesto;
import mx.gob.sat.sitioInternet.cfd.catalogos.CTipoFactor;
import mx.gob.sat.timbreFiscalDigital.TimbreFiscalDigitalDocument;
import org.apache.log4j.Logger;
import org.apache.commons.codec.binary.Base64;

public class GeneraCFDI {
    static Logger log = Logger.getLogger(GeneraCFDI.class.getName());
    private ArrayList facturadas;
    private StringBuilder errores;

    public void generaPagosCFDI(DatabaseServices ds, String compania, String cliente, int idpagos, String usuario, CfdiDAO cfdiDAO) throws Exception {
        CompaniaDAO companiaDAO = new CompaniaDAO(compania);
        if (!ds.exists(companiaDAO))
            throw new WebException("No existe esta Compania ["+companiaDAO+"].");

        ClienteDAO clienteDAO = new ClienteDAO(compania, cliente);
        if (!ds.exists(clienteDAO))
            throw new WebException("No existe este Cliente ["+clienteDAO+"].");

        CuentaPorCobrarPagosDAO cuentaPorCobrarPagosDAO = new CuentaPorCobrarPagosDAO(compania, cliente, idpagos);
        if (!ds.exists(cuentaPorCobrarPagosDAO))
            throw new WebException("No existe esta Cuenta por Cobrar Pagos ["+cuentaPorCobrarPagosDAO+"].");
        if (cuentaPorCobrarPagosDAO.uuid!=null&&!cuentaPorCobrarPagosDAO.uuid.isEmpty())
            throw new WebException("Este Pago de la Cuenta por Cobrar Pagos ["+cuentaPorCobrarPagosDAO+"] ya esta timbrado ["+cuentaPorCobrarPagosDAO.uuid+"]");

        //
        clienteDAO.usocfdi = "CP01";
        clienteDAO.metododepago = null;

        ComprobanteTO comprobanteTO = new ComprobanteTO();
        int folio = GenericDAO.obtenerSiguienteFolio(ds, companiaDAO.compania, Constantes.FOLIO_FACTURA_PAGO);

        comprobanteTO.serie = "P";
        comprobanteTO.folio = String.valueOf(folio);
        comprobanteTO.tipo = "P";
        comprobanteTO.moneda = "XXX";
        comprobanteTO.tipocambio = null;
        comprobanteTO.exportacion = "01";
        comprobanteTO.informacionglobal = null;
        comprobanteTO.relacionados = null;
        comprobanteTO.fecha = new Date();

        //String fecha = Fecha.getFechaHora(comprobanteTO.fecha);
        //CertificadoSelloDigitalDAO sello = (CertificadoSelloDigitalDAO)ds.first(new CertificadoSelloDigitalDAO(),
        //    "compania = '"+companiaDAO.compania+"' AND fechainicial <= '"+fecha+"' AND fechafinal >= '"+fecha+"' ",
        //    "fechainicial");
        //if (sello==null)
        //    throw new WebException("No existe Certificado de Sello Digital para la Fecha ["+fecha+"]");

        //
        // Detalles
        //
        ArrayList<ConceptoImp> detalles = new ArrayList<>();
        ConceptoImp conceptoImp = new ConceptoImp();
        conceptoImp.claveUnidad = "ACT";
        conceptoImp.claveProductoServicio = "84111506"; // Servicios de facturación
        conceptoImp.unidadMedida = "ACT"; // ACT
        conceptoImp.sku = null; // NO debe existir el campo Concepto.NoIdentificacion
        conceptoImp.descripcion = "Pago";
        conceptoImp.cantidad = 1.0;
        conceptoImp.precio = 0.0;
        conceptoImp.prIesps = 0.0;
        conceptoImp.totIesps = 0.0;
        conceptoImp.importe = 0.0;
        conceptoImp.prDescuento = 0.0;
        conceptoImp.descuento = 0.0;
        conceptoImp.prIva = 0.0;
        conceptoImp.totIva = 0.0;
        detalles.add(conceptoImp);
        
        CuentaPorCobrarDetalleDAO cuentaporcobrardetalleDAO = new CuentaPorCobrarDetalleDAO();
        cuentaporcobrardetalleDAO.compania = compania;
        cuentaporcobrardetalleDAO.documento = "P" + String.valueOf(folio);
        cuentaporcobrardetalleDAO.clave = "ACT";
        cuentaporcobrardetalleDAO.descripcion = "Pago";
        cuentaporcobrardetalleDAO.unidadmedida = "ACT";
        cuentaporcobrardetalleDAO.claveproductoservicio = "84111506";
        cuentaporcobrardetalleDAO.cantidad = 1.0;
        cuentaporcobrardetalleDAO.precio = 0.0;
        cuentaporcobrardetalleDAO.prIesps = 0.0;
        cuentaporcobrardetalleDAO.totIesps = 0.0;
        cuentaporcobrardetalleDAO.importe = 0.0;
        cuentaporcobrardetalleDAO.prDescuento = 0.0;
        cuentaporcobrardetalleDAO.descuento = 0.0;
        cuentaporcobrardetalleDAO.prIva = 0.0;
        cuentaporcobrardetalleDAO.totIva = 0.0;
        
        ds.insert(cuentaporcobrardetalleDAO);

        ArrayList<PagoCFD> pagos = new ArrayList<>();
        PagoCFDImp pagoCFDImp = new PagoCFDImp();
        pagoCFDImp.fechaAplicacion = Fecha.getCalendar(cuentaPorCobrarPagosDAO.fepago);
        pagoCFDImp.formaDePagoP =
                cuentaPorCobrarPagosDAO.formapago.compareTo("EF")==0 ? "01" :
                cuentaPorCobrarPagosDAO.formapago.compareTo("TB")==0 ? "03" :
                "01";
        pagoCFDImp.moneda = "MXN";
        pagoCFDImp.tipoDeCambio = null;
        pagoCFDImp.monto = String.valueOf(cuentaPorCobrarPagosDAO.pago);
        pagoCFDImp.numOperacion = cuentaPorCobrarPagosDAO.numoperacion==null||cuentaPorCobrarPagosDAO.numoperacion.isEmpty() ? null : cuentaPorCobrarPagosDAO.numoperacion;
        pagoCFDImp.rfcEmisorCtaBen = cuentaPorCobrarPagosDAO.rfcemisor==null||cuentaPorCobrarPagosDAO.rfcemisor.isEmpty() ? null : cuentaPorCobrarPagosDAO.rfcemisor;
        pagoCFDImp.ctaBeneficiario = cuentaPorCobrarPagosDAO.ctaordenante==null||cuentaPorCobrarPagosDAO.ctaordenante.isEmpty() ? null : cuentaPorCobrarPagosDAO.ctaordenante;

        ArrayList<PagoDocumentoRelacionadoCFDImp> documentosRelacionados = new ArrayList<>();

        //
        double totalPago = 0.0;
        ArrayList<CuentaPorCobrarPagoDAO> detallesPago = ds.select(new CuentaPorCobrarPagoDAO(), cuentaPorCobrarPagosDAO.getWhere());
        for (CuentaPorCobrarPagoDAO cuentaPorCobrarPagoDAO : detallesPago) {
            if (cuentaPorCobrarPagoDAO.uuid!=null&&!cuentaPorCobrarPagoDAO.uuid.isEmpty())
                throw new WebException("Este Pago de la Cuenta por Cobrar ["+cuentaPorCobrarPagoDAO+"] ya esta timbrado ["+cuentaPorCobrarPagoDAO.uuid+"]");

            log.debug("Buscando cuenta por cobrar.....");
            CuentaPorCobrarDAO cuentaPorCobrarDAO = new CuentaPorCobrarDAO();
            cuentaPorCobrarDAO.compania = cuentaPorCobrarPagoDAO.compania;
            cuentaPorCobrarDAO.cliente = cuentaPorCobrarPagoDAO.cliente;
            cuentaPorCobrarDAO.documento = cuentaPorCobrarPagoDAO.documento;
            if (!ds.exists(cuentaPorCobrarDAO))
                throw new WebException("No existe esta Cuenta por Cobrar ["+cuentaPorCobrarDAO+"].");
            log.debug("Cuenta por cobrar encontrada: ["+cuentaPorCobrarDAO+"].");
            
            //log.debug("Buscando Factura.....");
            //ASPELFacturaDAO aspelFacturaDAO = new ASPELFacturaDAO();
            //aspelFacturaDAO.compania = cuentaPorCobrarDAO.compania;
            //aspelFacturaDAO.CVE_DOC = cuentaPorCobrarDAO.documento;
            //if (!ds.exists(aspelFacturaDAO))
            //    throw new WebException("No existe esta Factura ["+aspelFacturaDAO+"].");
            //log.debug("Factura Encontraada ["+aspelFacturaDAO+"].");

            log.debug("Buscando timbre factura.....");
            MYSQLCFDIDAO mysqlCFDIDAO = new MYSQLCFDIDAO();
            mysqlCFDIDAO.compania = compania;
            mysqlCFDIDAO.TIPO_DOC = "F";
            mysqlCFDIDAO.CVE_DOC = cuentaPorCobrarPagoDAO.documento;
            if (!ds.exists(mysqlCFDIDAO))
                throw new WebException("No existe el timbre ["+mysqlCFDIDAO+"].");
            
            if (mysqlCFDIDAO.UUID==null||mysqlCFDIDAO.UUID.isEmpty())
                throw new WebException("Esta Factura ["+mysqlCFDIDAO+"] no se a Timbrado.");

            double totalVenta = 0.0;
            HashMap<String, ImpuestoAcumulado> impuestosTrasladados = new HashMap<>();
            VentaDetallesCfdiCollection ventaDetallesCfdiCollection = new VentaDetallesCfdiCollection();
            ArrayList detallesVenta = ds.collection(ventaDetallesCfdiCollection,
                    ventaDetallesCfdiCollection.getSQL("fd.compania = '"+compania+"' AND fd.CVE_DOC = '"+cuentaPorCobrarPagoDAO.documento+"'"));
            for(Object object : detallesVenta) {
                VentaDetallesCfdiCollection detalle = (VentaDetallesCfdiCollection)object;

                ImpuestoAcumulado impuesto = new ImpuestoAcumulado();
                if (detalle.getPrIesps()>0.0) {
                    impuesto.impuesto = CImpuesto.X_003;
                    impuesto.tipofactor = CTipoFactor.TASA;
                    impuesto.base = Numero.redondea(detalle.getImporte() - detalle.getDescuento());
                    impuesto.importe = Numero.redondea(detalle.getIesps());
                    impuesto.tasa = Numero.redondea2(detalle.getPrIesps());
                }
                if (detalle.getPrIva()>0.0) {
                    impuesto.impuesto = CImpuesto.X_002;
                    impuesto.tipofactor = CTipoFactor.TASA;
                    impuesto.base = Numero.redondea(detalle.getImporte() - detalle.getIesps() - detalle.getDescuento());
                    impuesto.importe = Numero.redondea(detalle.getIva());
                    impuesto.tasa = Numero.redondea2(detalle.getPrIva());
                }

                // Impuestos del Pago
                ImpuestoAcumulado impuestoAcumulado = impuestosTrasladados.get(impuesto.getKey());
                if (impuestoAcumulado==null) {
                    impuestoAcumulado = impuesto;
                } else {
                    impuestoAcumulado.acumula(impuesto);
                }
                impuestosTrasladados.put(impuestoAcumulado.getKey(), impuestoAcumulado);

                totalVenta += Numero.redondea(detalle.getTotal());
            }

            totalVenta = Numero.redondea(totalVenta);

            //
            PagoDocumentoRelacionadoCFDImp pagoDocumentoRelacionadoCFDImp = new PagoDocumentoRelacionadoCFDImp();
            pagoDocumentoRelacionadoCFDImp.idDocumento = mysqlCFDIDAO.UUID;
            pagoDocumentoRelacionadoCFDImp.serie = null; //"RV";
            pagoDocumentoRelacionadoCFDImp.folio = null; //"6000630460";
            pagoDocumentoRelacionadoCFDImp.moneda = "MXN";
            pagoDocumentoRelacionadoCFDImp.equivalencia = null;
            pagoDocumentoRelacionadoCFDImp.metodoDePago = "PPD";
            pagoDocumentoRelacionadoCFDImp.numParcialidad = String.valueOf(cuentaPorCobrarPagoDAO.idpago);
            pagoDocumentoRelacionadoCFDImp.impSaldoAnt = String.valueOf(cuentaPorCobrarPagoDAO.saldoinicial);
            pagoDocumentoRelacionadoCFDImp.impPagado = String.valueOf(cuentaPorCobrarPagoDAO.pago);
            pagoDocumentoRelacionadoCFDImp.impSaldoInsoluto = String.valueOf(cuentaPorCobrarPagoDAO.saldo);
            pagoDocumentoRelacionadoCFDImp.objetoImp = impuestosTrasladados.values().isEmpty() ? "01" : "02";
            
            CuentaPorCobrarRelacionadosDAO cuentaporcobrarrelacionadosDAO = new CuentaPorCobrarRelacionadosDAO();
            cuentaporcobrarrelacionadosDAO.compania = compania;
            cuentaporcobrarrelacionadosDAO.documento = cuentaporcobrardetalleDAO.documento;
            cuentaporcobrarrelacionadosDAO.uuidrelacionado = pagoDocumentoRelacionadoCFDImp.idDocumento;
            cuentaporcobrarrelacionadosDAO.moneda = "MXN";
            cuentaporcobrarrelacionadosDAO.numParcialidad = String.valueOf(cuentaPorCobrarPagoDAO.idpago);
            cuentaporcobrarrelacionadosDAO.impSaldoAnt = String.valueOf(cuentaPorCobrarPagoDAO.saldoinicial);
            cuentaporcobrarrelacionadosDAO.impPagado = String.valueOf(cuentaPorCobrarPagoDAO.pago);
            cuentaporcobrarrelacionadosDAO.impSaldoInsoluto = String.valueOf(cuentaPorCobrarPagoDAO.saldo);
            cuentaporcobrarrelacionadosDAO.objetoImp = pagoDocumentoRelacionadoCFDImp.objetoImp;
            
            ds.insert(cuentaporcobrarrelacionadosDAO);

            totalPago = Numero.redondea(totalPago + cuentaPorCobrarPagoDAO.pago);

            // Se usan 6 digitos decimales para aumentar la precisión del calculo
            double factorImpuestos = Numero.getBigDecimal2((Numero.getDoubleFromString(pagoDocumentoRelacionadoCFDImp.impPagado) / totalVenta), 6).doubleValue();
            if (factorImpuestos > 1.0)
                throw new WebException("El monto pagado ["+pagoDocumentoRelacionadoCFDImp.impPagado+"] es mayor al total de la venta ["+totalVenta+"]");
            log.debug("Monto pagado ["+pagoDocumentoRelacionadoCFDImp.impPagado+"] Total Venta ["+totalVenta+"], factor de impuestos ["+factorImpuestos+"]");

            ArrayList<PagoDRImpuestoCFD> aImpuestosTrasladados = new ArrayList<>();
            for(ImpuestoAcumulado impuestoAcumulado : impuestosTrasladados.values()) {

                PagoDRImpuestoCFDImp pagoDRImpuestoCFDImp = new PagoDRImpuestoCFDImp();
                pagoDRImpuestoCFDImp.base = Numero.redondea(impuestoAcumulado.base * factorImpuestos);
                pagoDRImpuestoCFDImp.tasa = Numero.getBigDecimal(Numero.redondea2(impuestoAcumulado.tasa), 6);
                pagoDRImpuestoCFDImp.importe = Numero.redondea(pagoDRImpuestoCFDImp.base * pagoDRImpuestoCFDImp.tasa.doubleValue());
                pagoDRImpuestoCFDImp.impuesto = impuestoAcumulado.impuesto.toString();
                pagoDRImpuestoCFDImp.tipofactor = impuestoAcumulado.tipofactor.toString();

                aImpuestosTrasladados.add(pagoDRImpuestoCFDImp);
            }

            pagoDocumentoRelacionadoCFDImp.setImpuestosTrasladados(aImpuestosTrasladados);

            documentosRelacionados.add(pagoDocumentoRelacionadoCFDImp);
        }

        pagoCFDImp.setDocumentosRelacionados(documentosRelacionados);

        pagoCFDImp.monto = String.valueOf(totalPago);

        pagos.add(pagoCFDImp);

        ComprobantePagosCFDImp comprobantePagosImp = new ComprobantePagosCFDImp();
        comprobantePagosImp.setPagos(pagos);

        //
        // Direcciones
        //

        DireccionesCollection direccionesCollection = new DireccionesCollection();

        ArrayList direcciones = ds.collection(direccionesCollection,
                direccionesCollection.getSQL("d.direccion IN ('"+companiaDAO.direccion+"','"+clienteDAO.direccion+"')"));

        DireccionesCollection direccionesCollectionCompania = null;
        DireccionesCollection direccionesCollectionCliente = null;

        for(Object object : direcciones) {
            DireccionesCollection direccion = (DireccionesCollection)object;
            if (direccion.direccion.compareTo(companiaDAO.direccion)==0)
                direccionesCollectionCompania = direccion;
            if (direccion.direccion.compareTo(clienteDAO.direccion)==0)
                direccionesCollectionCliente = direccion;
        }
        
        if (clienteDAO.rfc.equals("XAXX010101000"))
            direccionesCollectionCliente.codigopostal = direccionesCollectionCompania.codigopostal;
        
        ReceptorImp receptorCFD = new ReceptorImp();
        receptorCFD.nombre = clienteDAO.nombre;
        receptorCFD.rfc = clienteDAO.rfc;
        receptorCFD.regimenFiscal = clienteDAO.regimenfiscal;
        receptorCFD.usoCFDI = clienteDAO.usocfdi;

        ComprobanteCFD comprobanteCFDImp = new ComprobanteCFDImp(companiaDAO, direccionesCollectionCompania, comprobanteTO,
                receptorCFD, direccionesCollectionCliente, direccionesCollectionCliente, detalles, null, comprobantePagosImp);

        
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
        log.debug("Crea timbradoCFDImp ["+timbradoCFDImp+"]");
        
        String fecha = Fecha.getFechaHora(comprobanteTO.fecha);
        CertificadoSelloDigitalDAO certificadoSelloDigitalDAO = (CertificadoSelloDigitalDAO)ds.first(new CertificadoSelloDigitalDAO(),
            "compania = '"+companiaDAO.compania+"' AND fechainicial <= '"+fecha+"' AND fechafinal >= '"+fecha+"'");
        if(certificadoSelloDigitalDAO==null)
            throw new Exception("No existe CSD para la compania = '"+companiaDAO.compania+"' fecha = '"+fecha+"'");
        
        ExtraccionImp extraccionImp = new ExtraccionImp();
        log.debug("Crea extraccionImp ["+extraccionImp+"]");
        extraccionImp.setCertificadoSelloDigital(certificadoSelloDigitalDAO);
        log.debug("setCertificadoSelloDigital ["+extraccionImp+"]");
        RespuestaComprobante respuesta = extraccionImp.getComprobante(comprobanteCFDImp, timbradoCFDImp);
        log.debug("respuesta ["+respuesta+"]");
        
        TimbreFiscalDigitalDocument.TimbreFiscalDigital timbreFiscalDigital = respuesta.getTfd().getTimbreFiscalDigital();
        String xml = new String(respuesta.getXml(), "UTF-8");
        
        Date fechaCertificacion = respuesta.getTfd().getTimbreFiscalDigital().getFechaTimbrado().getTime();

        MYSQLCFDIDAO mysqlCFDIDAO = new MYSQLCFDIDAO();
        mysqlCFDIDAO.compania = compania;
        mysqlCFDIDAO.TIPO_DOC = "P";
        mysqlCFDIDAO.CVE_DOC = "P" + String.valueOf(folio);
        mysqlCFDIDAO.UUID = timbreFiscalDigital.getUUID();
        mysqlCFDIDAO.NO_SERIE = certificadoSelloDigitalDAO.nocertificado;
        mysqlCFDIDAO.FECHA_CERT = timbreFiscalDigital.getFechaTimbrado().toString();
        mysqlCFDIDAO.XML_DOC = null;
        mysqlCFDIDAO.XML = formatXmlASPEL("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"+xml);
        mysqlCFDIDAO.qr = respuesta.getQr();
        mysqlCFDIDAO.cadenaoriginal = respuesta.getCadenaoriginal();

        log.debug(Reflector.toStringAllFields(mysqlCFDIDAO));
        ds.save(mysqlCFDIDAO);
        
        String uuid = timbreFiscalDigital.getUUID();
        
        cfdiDAO.compania = companiaDAO.compania;
        cfdiDAO.uuid = uuid;
        cfdiDAO.status = "A";
        cfdiDAO.rfc = clienteDAO.rfc;
        cfdiDAO.xml = respuesta.getXml();
        cfdiDAO.fecertificacion = fechaCertificacion;
        cfdiDAO.qr = respuesta.getQr();
        cfdiDAO.cadenaoriginal = respuesta.getCadenaoriginal();

        ds.insert(cfdiDAO);

        cuentaPorCobrarPagosDAO.uuid = timbreFiscalDigital.getUUID();
        ds.update(cuentaPorCobrarPagosDAO, new String[] {"uuid"});

        for (CuentaPorCobrarPagoDAO cuentaPorCobrarPagoDAO : detallesPago) {
            cuentaPorCobrarPagoDAO.uuid = timbreFiscalDigital.getUUID();
            ds.update(cuentaPorCobrarPagoDAO, new String[] {"uuid"});
        }

        /*
        String referencia = "";
        if (ventas.length==1)
            referencia = String.valueOf(ventas[0].clcaja+"-"+ventas[0].flventa);

        PolizaContable polizaContable = new PolizaContable();
        PolizaDAO polizaDAO = polizaContable.creaPoliza(ds, companiaDAO.compania, PolizaContable.POLIZA_INGRESO,
            "VTA:"+referencia, uuid);
        polizaContable.detallePoliza(ds, polizaDAO, "110-002-001", mntotal, 0.0d);
        polizaContable.detallePoliza(ds, polizaDAO, "261-001-001", 0.0d, mntotalIva);
        polizaContable.detallePoliza(ds, polizaDAO, "410-001-001", 0.0d, mntotalSinIva);
        polizaContable.detallePoliza(ds, polizaDAO, "500-001-001", mncosto, 0.0d);
        polizaContable.detallePoliza(ds, polizaDAO, "161-001-001", 0.0d, mncosto);*/
    }

    public void generaDevolucionCFDI(DatabaseServices ds, String compania, String cliente, String devoluciones, CfdiDAO cfdiDAO) throws Exception {
        CompaniaDAO companiaDAO = new CompaniaDAO(compania);
        if (!ds.exists(companiaDAO))
            throw new WebException("No existe esta Compania ["+companiaDAO+"].");

        ClienteDAO clienteDAO = new ClienteDAO(compania, cliente);
        if (!ds.exists(clienteDAO))
            throw new WebException("No existe este Cliente ["+clienteDAO+"].");

        ArrayList<DevolucionVentaDAO> adevoluciones = new ArrayList<>();

        String[] tokens = devoluciones.split(",");
        for(String token : tokens) {
            if (token.isEmpty())
                continue;

            DevolucionVentaDAO devolucionventaDAO = new DevolucionVentaDAO(compania, Numero.getIntFromString(token));
            if (!ds.exists(devolucionventaDAO))
                throw new WebException("No existe esta Devolucion ["+devolucionventaDAO.toString()+"].");

            if (devolucionventaDAO.uuid!=null)
                throw new WebException("Esta Devolucion ["+devolucionventaDAO.toString()+"] ya esta timbrada.");
            
            if(devolucionventaDAO.seriedocumento.equals("NV"))
                throw new WebException("Esta Nota de Venta ["+devolucionventaDAO.toString()+"] no puede ser timbrada.");

            adevoluciones.add(devolucionventaDAO);
        }

        DevolucionVentaDAO[] lasdevoluciones = new DevolucionVentaDAO[adevoluciones.size()];
        adevoluciones.toArray(lasdevoluciones);

        generaDevolucionCFDI(ds, companiaDAO, clienteDAO, cfdiDAO, lasdevoluciones);
    }

    public void generaDevolucionCFDI(DatabaseServices ds, CompaniaDAO companiaDAO, ClienteDAO clienteDAO, CfdiDAO cfdiDAO, DevolucionVentaDAO[] ventasdevolucion) throws Exception {
        ComprobanteTO comprobanteTO = new ComprobanteTO();
        int folio = GenericDAO.obtenerSiguienteFolio(ds, companiaDAO.compania, Constantes.FOLIO_FACTURA_DEVOLUCION);

        comprobanteTO.serie = "VD";
        comprobanteTO.folio = String.valueOf(folio);
        comprobanteTO.tipo = "E";
        comprobanteTO.moneda = "MXN";
        comprobanteTO.tipocambio = null;
        comprobanteTO.exportacion = "01";
        comprobanteTO.informacionglobal = null;
        comprobanteTO.relacionados = null;
        comprobanteTO.fecha = new Date();

        //String fecha = Fecha.getFechaHora(comprobanteTO.fecha);
        //CertificadoSelloDigitalDAO sello = (CertificadoSelloDigitalDAO)ds.first(new CertificadoSelloDigitalDAO(),
        //    "compania = '"+companiaDAO.compania+"' AND fechainicial <= '"+fecha+"' AND fechafinal >= '"+fecha+"' ",
        //    "fechainicial");
        //if (sello==null)
        //    throw new WebException("No existe Certificado de Sello Digital para la Fecha ["+fecha+"]");

        //
        // CFDI relacionados
        //
        StringBuilder relacionados = new StringBuilder();
        for (DevolucionVentaDAO devolucionventaDAO : ventasdevolucion) {
            MYSQLCFDIDAO mysqlCFDIDAO = new MYSQLCFDIDAO();
            mysqlCFDIDAO.compania = devolucionventaDAO.compania;
            mysqlCFDIDAO.TIPO_DOC = "F";
            mysqlCFDIDAO.CVE_DOC = devolucionventaDAO.documento;
            if (ds.exists(mysqlCFDIDAO)) {
                if (mysqlCFDIDAO.UUID!=null) {
                    relacionados.append("01,").append(mysqlCFDIDAO.UUID).append("|");
                }
            }
        }
        if (relacionados.length()>0)
            comprobanteTO.relacionados = relacionados.toString();

        //
        // Detalles
        //

        double mntotal = 0.0;
        double mntotalIva = 0.0;
        double mntotalSinIva = 0.0;
        double mncosto = 0.0;

        VentaDevolucionDetallesCfdiCollection ventaDevolucionDetallesCfdiCollection = new VentaDevolucionDetallesCfdiCollection();

        ArrayList detalles = new ArrayList();
        for(DevolucionVentaDAO devolucionventaDAO : ventasdevolucion) {
            ArrayList detallesVenta = ds.collection(ventaDevolucionDetallesCfdiCollection,
                    ventaDevolucionDetallesCfdiCollection.getSQL("vd.compania = '"+devolucionventaDAO.compania+"' AND vd.flventadevolucion = "+devolucionventaDAO.flventadevolucion));

            for (Object object : detallesVenta) {
                VentaDevolucionDetallesCfdiCollection detalle = (VentaDevolucionDetallesCfdiCollection)object;
                if (detalle.cantidad > 0.0d)
                    detalles.add(detalle);

                mntotalIva += detalle.iva;
                mntotalSinIva += detalle.total - detalle.iva;
                mntotal += detalle.total;
                mncosto += detalle.precioneto;
            }

            mntotalIva = Numero.redondea(mntotalIva);
            mntotalSinIva = Numero.redondea(mntotalSinIva);
            mntotal = Numero.redondea(mntotal);
            mncosto = Numero.redondea(mncosto);
        }

        if (detalles.isEmpty())
            throw new WebException("No hay Detalles para Facturar.");

        //
        // Direcciones
        //

        DireccionesCollection direccionesCollection = new DireccionesCollection();

        ArrayList direcciones = ds.collection(direccionesCollection,
                direccionesCollection.getSQL("d.direccion IN ('"+companiaDAO.direccion+"','"+clienteDAO.direccion+"')"));

        DireccionesCollection direccionesCollectionCompania = null;
        DireccionesCollection direccionesCollectionCliente = null;

        for(Object object : direcciones) {
            DireccionesCollection direccion = (DireccionesCollection)object;
            if (direccion.direccion.compareTo(companiaDAO.direccion)==0)
                direccionesCollectionCompania = direccion;
            if (direccion.direccion.compareTo(clienteDAO.direccion)==0)
                direccionesCollectionCliente = direccion;
        }
        
        if (clienteDAO.rfc.equals("XAXX010101000"))
            direccionesCollectionCliente.codigopostal = direccionesCollectionCompania.codigopostal;
        
        ReceptorImp receptorCFD = new ReceptorImp();
        receptorCFD.nombre = clienteDAO.nombre;
        receptorCFD.rfc = clienteDAO.rfc;
        receptorCFD.regimenFiscal = clienteDAO.regimenfiscal;
        receptorCFD.usoCFDI = clienteDAO.usocfdi;
        receptorCFD.formaDePago = "03";
        receptorCFD.metodoDePago = "PUE";
        
        log.debug("Uso de CFDI: "+clienteDAO.usocfdi);

        ComprobanteCFD comprobanteCFDImp = new ComprobanteCFDImp(companiaDAO, direccionesCollectionCompania, comprobanteTO,
                receptorCFD, direccionesCollectionCliente, direccionesCollectionCliente, detalles, null, null);

        String urlTimbrado = Configuracion.getInstance().getProperty(companiaDAO.compania+".timbrado.url");
        String userTimbrado = Configuracion.getInstance().getProperty(companiaDAO.compania+".timbrado.usuario");
        String passwordTimbrado = Configuracion.getInstance().getProperty(companiaDAO.compania+".timbrado.password");

        //TimbradoCFD timbradoCFDImp = new TimbradoSWCFDImp(urlTimbrado, userTimbrado, passwordTimbrado);
        HashMap<String, String> propiedades = new HashMap<>();
        //propiedades.put("url", "http://services.test.sw.com.mx");
        propiedades.put("url", urlTimbrado);
        //propiedades.put("usuario", "joelbecerram@gmail.com");
        propiedades.put("usuario", userTimbrado);
        //propiedades.put("password", "CRC+SW");
        propiedades.put("password", passwordTimbrado);
        TimbradoCFD timbradoCFDImp = new TimbradoSWCFDImp(propiedades);
        log.debug("Crea timbradoCFDImp ["+timbradoCFDImp+"]");
        
        String fecha = Fecha.getFechaHora(comprobanteTO.fecha);
        CertificadoSelloDigitalDAO certificadoSelloDigitalDAO = (CertificadoSelloDigitalDAO)ds.first(new CertificadoSelloDigitalDAO(),
            "compania = '"+companiaDAO.compania+"' AND fechainicial <= '"+fecha+"' AND fechafinal >= '"+fecha+"'");
        if(certificadoSelloDigitalDAO==null)
            throw new Exception("No existe CSD para la compania = '"+companiaDAO.compania+"' fecha = '"+fecha+"'");
        
        ExtraccionImp extraccionImp = new ExtraccionImp();
        log.debug("Crea extraccionImp ["+extraccionImp+"]");
        extraccionImp.setCertificadoSelloDigital(certificadoSelloDigitalDAO);
        log.debug("setCertificadoSelloDigital ["+extraccionImp+"]");
        RespuestaComprobante respuesta = extraccionImp.getComprobante(comprobanteCFDImp, timbradoCFDImp);
        log.debug("respuesta ["+respuesta+"]");
        
        TimbreFiscalDigitalDocument.TimbreFiscalDigital timbreFiscalDigital = respuesta.getTfd().getTimbreFiscalDigital();
        String xml = new String(respuesta.getXml(), "UTF-8");
        
        Date fechaCertificacion = respuesta.getTfd().getTimbreFiscalDigital().getFechaTimbrado().getTime();

        //TimbreFiscalDigitalDocument.TimbreFiscalDigital timbreFiscal = respuesta.getTfd().getTimbreFiscalDigital();
        //Date fecertificacion = timbreFiscal.getFechaTimbrado().getTime();
        //log.debug("fechatimbrado: "+fecertificacion);
        
        MYSQLCFDIDAO mysqlCFDIDAO = new MYSQLCFDIDAO();
        mysqlCFDIDAO.compania = companiaDAO.compania;
        mysqlCFDIDAO.TIPO_DOC = "D";
        mysqlCFDIDAO.CVE_DOC = "VD" + String.valueOf(folio);
        mysqlCFDIDAO.UUID = timbreFiscalDigital.getUUID();
        mysqlCFDIDAO.NO_SERIE = certificadoSelloDigitalDAO.nocertificado;
        mysqlCFDIDAO.FECHA_CERT = timbreFiscalDigital.getFechaTimbrado().toString();
        mysqlCFDIDAO.XML_DOC = null;
        mysqlCFDIDAO.XML = formatXmlASPEL("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"+xml);
        mysqlCFDIDAO.qr = respuesta.getQr();
        mysqlCFDIDAO.cadenaoriginal = respuesta.getCadenaoriginal();

        log.debug(Reflector.toStringAllFields(mysqlCFDIDAO));
        ds.save(mysqlCFDIDAO);
        
        String uuid = timbreFiscalDigital.getUUID();
        log.debug("uuid: "+uuid);

        cfdiDAO.compania = companiaDAO.compania;
        cfdiDAO.uuid = uuid;
        cfdiDAO.status = "A";
        cfdiDAO.rfc = clienteDAO.rfc;
        cfdiDAO.xml = respuesta.getXml();
        cfdiDAO.fecertificacion = fechaCertificacion;
        cfdiDAO.qr = respuesta.getQr();
        cfdiDAO.cadenaoriginal = respuesta.getCadenaoriginal();

        ds.insert(cfdiDAO);

        for(DevolucionVentaDAO devolucionventaDAO : ventasdevolucion) {
            devolucionventaDAO.uuid = uuid;
            ds.update(devolucionventaDAO, new String[] {"uuid"});
        }

        /*
        String referencia = "";
        if (ventas.length==1)
            referencia = String.valueOf(ventas[0].clcaja+"-"+ventas[0].flventa);

        PolizaContable polizaContable = new PolizaContable();
        PolizaDAO polizaDAO = polizaContable.creaPoliza(ds, companiaDAO.compania, PolizaContable.POLIZA_INGRESO,
            "VTA:"+referencia, uuid);
        polizaContable.detallePoliza(ds, polizaDAO, "110-002-001", mntotal, 0.0d);
        polizaContable.detallePoliza(ds, polizaDAO, "261-001-001", 0.0d, mntotalIva);
        polizaContable.detallePoliza(ds, polizaDAO, "410-001-001", 0.0d, mntotalSinIva);
        polizaContable.detallePoliza(ds, polizaDAO, "500-001-001", mncosto, 0.0d);
        polizaContable.detallePoliza(ds, polizaDAO, "161-001-001", 0.0d, mncosto);*/
    }

    //public void generaCFDI(DatabaseServices ds, String compania, String cliente, String ventas, CfdiDAO cfdiDAO) throws Exception {
    //    CompaniaDAO companiaDAO = new CompaniaDAO(compania);
    //    if (!ds.exists(companiaDAO))
    //        throw new WebException("No existe esta Compania ["+companiaDAO+"].");

    //    ClienteDAO clienteDAO = new ClienteDAO(compania, cliente);
    //    if (!ds.exists(clienteDAO))
    //        throw new WebException("No existe este Cliente ["+clienteDAO+"].");

    //    ArrayList<VentaDAO> aventas = new ArrayList<>();

    //    String[] tokens = ventas.split(",");
    //    for(String token : tokens) {
    //        if (token.isEmpty())
    //            continue;

    //        VentaDAO ventaDAO = new VentaDAO(compania, Numero.getIntFromString(token));
    //        if (!ds.exists(ventaDAO))
    //            throw new WebException("No existe esta Venta ["+ventaDAO.toString()+"].");

    //        if (ventaDAO.uuid!=null)
    //            throw new WebException("Esta Venta ["+ventaDAO.toString()+"] ya esta facturada.");

    //        aventas.add(ventaDAO);
    //    }

    //    VentaDAO[] lasventas = new VentaDAO[aventas.size()];
    //    aventas.toArray(lasventas);

    //    generaCFDI(ds, companiaDAO, clienteDAO, cfdiDAO, lasventas);
    //}

    //public void generaCFDI(DatabaseServices ds, CompaniaDAO companiaDAO, ClienteDAO clienteDAO, CfdiDAO cfdiDAO, VentaDAO[] ventas) throws Exception {
    //    ComprobanteTO comprobanteTO = new ComprobanteTO();
    //    if (ventas.length==1) {
    //        comprobanteTO.serie = "V";
    //        comprobanteTO.folio = String.valueOf(ventas[0].flventa);
    //        comprobanteTO.informacionglobal = null;
    //    } else {
    //        int folio = GenericDAO.obtenerSiguienteFolio(ds, companiaDAO.compania, Constantes.FOLIO_FACTURA);

    //        comprobanteTO.serie = "A";
    //        comprobanteTO.folio = String.valueOf(folio);
    //        comprobanteTO.informacionglobal = "01,"+Fecha.getFechaHoraFmt("MM,yyyy");
    //    }
    //    comprobanteTO.tipo = "I";
    //    comprobanteTO.moneda = "MXN";
    //    comprobanteTO.tipocambio = null;
    //    comprobanteTO.exportacion = "01";
    //    comprobanteTO.relacionados = null;
    //    comprobanteTO.fecha = new Date();

    //    String fecha = Fecha.getFechaHora(comprobanteTO.fecha);
    //    CertificadoSelloDigitalDAO sello = (CertificadoSelloDigitalDAO)ds.first(new CertificadoSelloDigitalDAO(),
    //        "compania = '"+companiaDAO.compania+"' AND fechainicial <= '"+fecha+"' AND fechafinal >= '"+fecha+"' ",
    //        "fechainicial");
    //    if (sello==null)
    //        throw new WebException("No existe Certificado de Sello Digital para la Fecha ["+fecha+"]");

        //
        // Detalles
        //

    //    double mntotal = 0.0;
    //    double mntotalIva = 0.0;
    //    double mntotalSinIva = 0.0;
    //    double mncosto = 0.0;

    //    VentaDetallesCfdiCollection ventaDetallesCfdiCollection = new VentaDetallesCfdiCollection();

    //    ArrayList detalles = new ArrayList();
    //    for(VentaDAO ventaDAO : ventas) {
    //        ArrayList detallesVenta = ds.collection(ventaDetallesCfdiCollection,
    //                ventaDetallesCfdiCollection.getSQL("vd.compania = '"+ventaDAO.compania+"' AND vd.flventa = "+ventaDAO.flventa));

    //        for (Object object : detallesVenta) {
    //            VentaDetallesCfdiCollection detalle = (VentaDetallesCfdiCollection)object;
    //            if (detalle.cantidad > 0.0d)
    //                detalles.add(detalle);

    //            mntotalIva += detalle.iva;
    //            mntotalSinIva += detalle.total - detalle.iva;
    //            mntotal += detalle.total;
    //            mncosto += detalle.totalcosto;
    //        }

    //        mntotalIva = Numero.redondea(mntotalIva);
    //        mntotalSinIva = Numero.redondea(mntotalSinIva);
    //        mntotal = Numero.redondea(mntotal);
    //        mncosto = Numero.redondea(mncosto);
    //    }

    //    if (detalles.isEmpty())
    //        throw new WebException("No hay Detalles para Facturar.");

        //
        // Direcciones
        //

    //   DireccionesCollection direccionesCollection = new DireccionesCollection();

    //    ArrayList direcciones = ds.collection(direccionesCollection,
    //            direccionesCollection.getSQL("d.compania = '"+companiaDAO.compania+"' AND d.direccion IN ('"+companiaDAO.direccion+"','"+clienteDAO.direccion+"')"));

    //    DireccionesCollection direccionesCollectionCompania = null;
    //    DireccionesCollection direccionesCollectionCliente = null;

    //    for(Object object : direcciones) {
    //        DireccionesCollection direccion = (DireccionesCollection)object;
    //        if (direccion.direccion.compareTo(companiaDAO.direccion)==0)
    //            direccionesCollectionCompania = direccion;
    //        if (direccion.direccion.compareTo(clienteDAO.direccion)==0)
    //            direccionesCollectionCliente = direccion;
    //    }

    //    ComprobanteCFD comprobanteCFDImp = new ComprobanteCFDImp(companiaDAO, direccionesCollectionCompania, comprobanteTO,
    //            clienteDAO, direccionesCollectionCliente, direccionesCollectionCliente, detalles, null, null);

    //    TimbradoCFD timbradoCFDImp = TimbradoFactory.getInstance().makeTimbradoCFD(ds, companiaDAO.compania);

    //    ExtraccionImp extraccionImp = new ExtraccionImp();
    //    extraccionImp.setCertificadoSelloDigital(sello);
    //    RespuestaComprobante respuesta = extraccionImp.getComprobante(comprobanteCFDImp, timbradoCFDImp);

    //    TimbreFiscalDigitalDocument.TimbreFiscalDigital timbreFiscal = respuesta.getTfd().getTimbreFiscalDigital();
    //    Date fecertificacion = timbreFiscal.getFechaTimbrado().getTime();
    //    log.debug("fechatimbrado: "+fecertificacion);
    //    String uuid = timbreFiscal.getUUID();
    //    log.debug("uuid: "+uuid);

    //    cfdiDAO.compania = companiaDAO.compania;
    //    cfdiDAO.uuid = uuid;
    //    cfdiDAO.status = "A";
    //    cfdiDAO.rfc = clienteDAO.rfc;
    //    cfdiDAO.xml = respuesta.getXml();
    //    cfdiDAO.fecertificacion = fecertificacion;
    //    cfdiDAO.qr = respuesta.getQr();
    //    cfdiDAO.cadenaoriginal = respuesta.getCadenaoriginal();

    //    ds.insert(cfdiDAO);

    //    for(VentaDAO ventaDAO : ventas) {
    //        ventaDAO.uuid = uuid;
    //        ds.update(ventaDAO, new String[] {"uuid"});
    //    }

        /*
        String referencia = "";
        if (ventas.length==1)
            referencia = String.valueOf(ventas[0].clcaja+"-"+ventas[0].flventa);

        PolizaContable polizaContable = new PolizaContable();
        PolizaDAO polizaDAO = polizaContable.creaPoliza(ds, companiaDAO.compania, PolizaContable.POLIZA_INGRESO,
            "VTA:"+referencia, uuid);
        polizaContable.detallePoliza(ds, polizaDAO, "110-002-001", mntotal, 0.0d);
        polizaContable.detallePoliza(ds, polizaDAO, "261-001-001", 0.0d, mntotalIva);
        polizaContable.detallePoliza(ds, polizaDAO, "410-001-001", 0.0d, mntotalSinIva);
        polizaContable.detallePoliza(ds, polizaDAO, "500-001-001", mncosto, 0.0d);
        polizaContable.detallePoliza(ds, polizaDAO, "161-001-001", 0.0d, mncosto);*/
    //}
    
    public void generaCFDI(DatabaseServices ds, String compania, String usuario, String cliente, String ventas, String metodo, String forma, String uso, CfdiDAO cfdiDAO) throws Exception {
        facturadas = new ArrayList();
        errores = new StringBuilder();
        
        CompaniaDAO companiaDAO = new CompaniaDAO(compania);
        if (!ds.exists(companiaDAO))
            throw new WebException("No existe esta Compania ["+companiaDAO+"].");

        ClienteDAO clienteDAO = new ClienteDAO(compania, cliente);
        if (!ds.exists(clienteDAO))
            throw new WebException("No existe este Cliente ["+clienteDAO+"].");

        ArrayList<ContenedorSurtidoDAO> aventas = new ArrayList<>();

        String[] tokens = ventas.split(",");
        for(String token : tokens) {
            if (token.isEmpty())
                continue;

            ContenedorSurtidoDAO contenedorsurtidoDAO = new ContenedorSurtidoDAO(compania, Numero.getIntFromString(token));
            if (!ds.exists(contenedorsurtidoDAO))
                throw new WebException("No existe esta Venta ["+contenedorsurtidoDAO.toString()+"].");

            //if (ventaDAO.uuid!=null)
            //    throw new WebException("Esta Venta ["+ventaDAO.toString()+"] ya esta facturada.");

            aventas.add(contenedorsurtidoDAO);
        }

        ContenedorSurtidoDAO[] lasventas = new ContenedorSurtidoDAO[aventas.size()];
        aventas.toArray(lasventas);

        generaCFDI(ds, companiaDAO, clienteDAO, cfdiDAO, lasventas, usuario, metodo, forma, uso);
    }

    public void generaCFDI(DatabaseServices ds, CompaniaDAO companiaDAO, ClienteDAO clienteDAO, CfdiDAO cfdiDAO, ContenedorSurtidoDAO[] ventas, String usuario, String metodoPago, String formaPago, String usoDeCFDI) throws Exception {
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
        
        ComprobanteTO comprobanteTO = new ComprobanteTO();
        int folio = GenericDAO.obtenerSiguienteFolio(ds, companiaDAO.compania, Constantes.FOLIO_FACTUTA);

        comprobanteTO.serie = "FA";
        comprobanteTO.folio = String.valueOf(folio);
        comprobanteTO.informacionglobal = "01,"+Fecha.getFechaHoraFmt("MM,yyyy");
        comprobanteTO.tipo = "I";
        comprobanteTO.moneda = "MXN";
        comprobanteTO.tipocambio = null;
        comprobanteTO.exportacion = "01";
        comprobanteTO.relacionados = null;
        comprobanteTO.fecha = new Date();
        
        ASPELFacturaDAO aspelFacturaDAO = new ASPELFacturaDAO();
        aspelFacturaDAO.setEmpresa(companiaDAO.compania);
        aspelFacturaDAO.FOLIO = folio;
        aspelFacturaDAO.TIP_DOC = "F";
        aspelFacturaDAO.CVE_DOC = comprobanteTO.serie+""+folio;
        aspelFacturaDAO.CVE_CLPV = clienteDAO.cliente;
        aspelFacturaDAO.STATUS = "E";
        aspelFacturaDAO.DAT_MOSTR = 0;
        aspelFacturaDAO.CVE_VEND = clienteDAO.vendedor;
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
        aspelFacturaDAO.SERIE = comprobanteTO.serie;
        aspelFacturaDAO.FOLIO = folio;
        aspelFacturaDAO.AUTOANIO = "";
        aspelFacturaDAO.CONTADO = "N";
        aspelFacturaDAO.CVE_BITA = 0;
        aspelFacturaDAO.BLOQ = "N";
        aspelFacturaDAO.FORMAENVIO = "A";
        aspelFacturaDAO.METODODEPAGO = metodoPago;
        aspelFacturaDAO.NUMCTAPAGO = "";
        aspelFacturaDAO.TIP_DOC_ANT = "";
        aspelFacturaDAO.DOC_ANT = "";
        aspelFacturaDAO.TIP_DOC_SIG = null;
        aspelFacturaDAO.DOC_SIG = null;
        aspelFacturaDAO.UUID = "";
        aspelFacturaDAO.VERSION_SINC = new Date();
        aspelFacturaDAO.FORMADEPAGOSAT = formaPago;
        aspelFacturaDAO.USO_CFDI = usoDeCFDI;
        
        log.info(Reflector.toStringAllFields(aspelFacturaDAO));
        ds.insert(aspelFacturaDAO);
        
        ReceptorImp receptorCFD = new ReceptorImp();
        receptorCFD.nombre = clienteDAO.nombre;
        receptorCFD.rfc = clienteDAO.rfc;
        receptorCFD.regimenFiscal = clienteDAO.regimenfiscal;
        receptorCFD.usoCFDI = usoDeCFDI;
        receptorCFD.formaDePago = aspelFacturaDAO.FORMADEPAGOSAT;
        receptorCFD.metodoDePago = aspelFacturaDAO.METODODEPAGO;

        //String fecha = Fecha.getFechaHora(comprobanteTO.fecha);
        //CertificadoSelloDigitalDAO sello = (CertificadoSelloDigitalDAO)ds.first(new CertificadoSelloDigitalDAO(),
        //    "compania = '"+companiaDAO.compania+"' AND fechainicial <= '"+fecha+"' AND fechafinal >= '"+fecha+"' ",
        //    "fechainicial");
        //if (sello==null)
        //    throw new WebException("No existe Certificado de Sello Digital para la Fecha ["+fecha+"]");

        //
        // Detalles
        //

        double mntotal = 0.0;
        double mntotalIva = 0.0;
        double mntotalSinIva = 0.0;
        double mncosto = 0.0;

        DetallesCfdiCollection detallesCfdiCollection = new DetallesCfdiCollection();

        int iPartida = 0;
        double totImporte = 0.0;
        double totIva = 0.0;
        double totDescuento = 0.0;
        
        ArrayList detalles = new ArrayList();
        for(ContenedorSurtidoDAO contenedorsurtidoDAO : ventas) {
            ArrayList detallesVenta = ds.collection(detallesCfdiCollection,
                    detallesCfdiCollection.getSQL("csd.compania = '"+contenedorsurtidoDAO.compania+"' AND csd.flcontenedor = "+contenedorsurtidoDAO.flcontenedor));

            for (Object object : detallesVenta) {
                DetallesCfdiCollection detalle = (DetallesCfdiCollection)object;
                if (detalle.cantidad > 0.0d)
                    detalles.add(detalle);
                
                ProductoDAO productoDAO = new ProductoDAO();
                productoDAO.compania = contenedorsurtidoDAO.compania;
                productoDAO.codigo = detalle.codigo;

                mntotalIva += detalle.iva;
                mntotalSinIva += detalle.total - detalle.iva;
                mntotal += detalle.total;
                mncosto += detalle.totalcosto;
                
                iPartida ++;
                
                ASPELDetalleFacturaDAO aspelDetalleFacturaDAO = new ASPELDetalleFacturaDAO();
                aspelDetalleFacturaDAO.setEmpresa(contenedorsurtidoDAO.compania);
                //aspelDetalleFacturaDAO.flfactura = folio;
                aspelDetalleFacturaDAO.CVE_DOC = aspelFacturaDAO.CVE_DOC;
                aspelDetalleFacturaDAO.NUM_PAR = iPartida;
                aspelDetalleFacturaDAO.CVE_ART = detalle.codigo;
                aspelDetalleFacturaDAO.CANT = Numero.redondea(detalle.cantidad);
                aspelDetalleFacturaDAO.PXS = aspelDetalleFacturaDAO.CANT;
                aspelDetalleFacturaDAO.PREC = Numero.redondea(detalle.precio);
                aspelDetalleFacturaDAO.COST = Numero.redondea(detalle.costopromedio);
                aspelDetalleFacturaDAO.IMPU1 = 0.0;      // PORCENTAJE DE IEPS
                aspelDetalleFacturaDAO.IMPU2 = 0.0;      // PORCENTAJE DE ISR
                aspelDetalleFacturaDAO.IMPU3 = 0.0;      // PORCENTAJE DE RETENCION IVA
                aspelDetalleFacturaDAO.IMPU4 = Numero.redondea(detalle.priva * 100.0);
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
                aspelDetalleFacturaDAO.COMI = Numero.redondea2(0 * 100.0);
                                                        // PORCENTAJE DE COMISION
                aspelDetalleFacturaDAO.APAR = aspelDetalleFacturaDAO.CANT;
                aspelDetalleFacturaDAO.ACT_INV = "S";
                aspelDetalleFacturaDAO.NUM_ALM = aspelFacturaDAO.NUM_ALMA;
                aspelDetalleFacturaDAO.POLIT_APLI = "";
                aspelDetalleFacturaDAO.TIP_CAM = 1.0;
                aspelDetalleFacturaDAO.UNI_VENTA = detalle.unidadmedida;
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
                aspelDetalleFacturaDAO.CUOTA_IEPS = detalle.ieps;
                aspelDetalleFacturaDAO.APL_MAN_IEPS = null;
                aspelDetalleFacturaDAO.MTO_PORC = null;
                aspelDetalleFacturaDAO.MTO_CUOTA = null;
                aspelDetalleFacturaDAO.CVE_ESQ = 0;
                aspelDetalleFacturaDAO.DESCR_ART = detalle.descripcion;
                
                log.info(Reflector.toStringAllFields(aspelDetalleFacturaDAO));
                ds.insert(aspelDetalleFacturaDAO);
            }

            mntotalIva = Numero.redondea(mntotalIva);
            mntotalSinIva = Numero.redondea(mntotalSinIva);
            mntotal = Numero.redondea(mntotal);
            mncosto = Numero.redondea(mncosto);
        }

        if (detalles.isEmpty())
            throw new WebException("No hay Detalles para Facturar.");

        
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

        log.info(Reflector.toStringAllFields(aspelFacturaDAO));
        ds.update(aspelFacturaDAO, new String[] {"CAN_TOT", "IMP_TOT1", "IMP_TOT2", "IMP_TOT3", "IMP_TOT4",
            "DES_TOT_PORC", "DES_FIN_PORC", "DES_TOT", "DES_FIN", "COM_TOT", "IMPORTE"});
        
        //
        // Direcciones
        //

        DireccionesCollection direccionesCollection = new DireccionesCollection();

        ArrayList direcciones = ds.collection(direccionesCollection,
                direccionesCollection.getSQL("d.direccion IN ('"+companiaDAO.direccion+"','"+clienteDAO.direccion+"')"));

        DireccionesCollection direccionesCollectionCompania = null;
        DireccionesCollection direccionesCollectionCliente = null;

        for(Object object : direcciones) {
            DireccionesCollection direccion = (DireccionesCollection)object;
            if (direccion.direccion.compareTo(companiaDAO.direccion)==0)
                direccionesCollectionCompania = direccion;
            if (direccion.direccion.compareTo(clienteDAO.direccion)==0)
                direccionesCollectionCliente = direccion;
        }
        
        if (clienteDAO.rfc.equals("XAXX010101000"))
            direccionesCollectionCliente.codigopostal = direccionesCollectionCompania.codigopostal;
        
        aspelFacturaDAO.DAT_ENVIO = Integer.parseInt(direccionesCollectionCliente.direccion);
        
        log.info(Reflector.toStringAllFields(aspelFacturaDAO));
        ds.update(aspelFacturaDAO, new String[] {"DAT_ENVIO"});

        ComprobanteCFD comprobanteCFDImp = new ComprobanteCFDImp(companiaDAO, direccionesCollectionCompania, comprobanteTO,
                receptorCFD, direccionesCollectionCliente, direccionesCollectionCliente, detalles, null, null);

        String urlTimbrado = Configuracion.getInstance().getProperty(companiaDAO.compania+".timbrado.url");
        String userTimbrado = Configuracion.getInstance().getProperty(companiaDAO.compania+".timbrado.usuario");
        String passwordTimbrado = Configuracion.getInstance().getProperty(companiaDAO.compania+".timbrado.password");

        //TimbradoCFD timbradoCFDImp = new TimbradoSWCFDImp(urlTimbrado, userTimbrado, passwordTimbrado);
        HashMap<String, String> propiedades = new HashMap<>();
        //propiedades.put("url", "http://services.test.sw.com.mx");
        propiedades.put("url", urlTimbrado);
        //propiedades.put("usuario", "joelbecerram@gmail.com");
        propiedades.put("usuario", userTimbrado);
        //propiedades.put("password", "CRC+SW");
        propiedades.put("password", passwordTimbrado);
        TimbradoCFD timbradoCFDImp = new TimbradoSWCFDImp(propiedades);
        log.debug("Crea timbradoCFDImp ["+timbradoCFDImp+"]");
        
        String fecha = Fecha.getFechaHora(comprobanteTO.fecha);
        CertificadoSelloDigitalDAO certificadoSelloDigitalDAO = (CertificadoSelloDigitalDAO)ds.first(new CertificadoSelloDigitalDAO(),
            "compania = '"+companiaDAO.compania+"' AND fechainicial <= '"+fecha+"' AND fechafinal >= '"+fecha+"'");
        if(certificadoSelloDigitalDAO==null)
            throw new Exception("No existe CSD para la compania = '"+companiaDAO.compania+"' fecha = '"+fecha+"'");
        
        ExtraccionImp extraccionImp = new ExtraccionImp();
        log.debug("Crea extraccionImp ["+extraccionImp+"]");
        extraccionImp.setCertificadoSelloDigital(certificadoSelloDigitalDAO);
        log.debug("setCertificadoSelloDigital ["+extraccionImp+"]");
        RespuestaComprobante respuesta = extraccionImp.getComprobante(comprobanteCFDImp, timbradoCFDImp);
        log.debug("respuesta ["+respuesta+"]");
        
        TimbreFiscalDigitalDocument.TimbreFiscalDigital timbreFiscalDigital = respuesta.getTfd().getTimbreFiscalDigital();
        String xml = new String(respuesta.getXml(), "UTF-8");
        
        Date fechaCertificacion = respuesta.getTfd().getTimbreFiscalDigital().getFechaTimbrado().getTime();
        
        String uuid = timbreFiscalDigital.getUUID();
        log.debug("uuid: "+uuid);

        cfdiDAO.compania = companiaDAO.compania;
        cfdiDAO.uuid = uuid;
        cfdiDAO.status = "A";
        cfdiDAO.rfc = clienteDAO.rfc;
        cfdiDAO.xml = respuesta.getXml();
        cfdiDAO.fecertificacion = fechaCertificacion;
        cfdiDAO.qr = respuesta.getQr();
        cfdiDAO.cadenaoriginal = respuesta.getCadenaoriginal();

        ds.insert(cfdiDAO);
        
        MYSQLCFDIDAO mysqlCFDIDAO = new MYSQLCFDIDAO();
        mysqlCFDIDAO.compania = companiaDAO.compania;
        mysqlCFDIDAO.TIPO_DOC = "F";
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

        for(ContenedorSurtidoDAO contenedorsurtidoDAO : ventas) {
            contenedorsurtidoDAO.status = Constantes.ESTADO_FACTURADO;
            ds.update(contenedorsurtidoDAO, new String[] {"status"});
            
            BitacoraFacturacionDAO bitacorafacturacionDAO = new BitacoraFacturacionDAO();
            bitacorafacturacionDAO.compania = companiaDAO.compania;
            bitacorafacturacionDAO.fecharegistro = new Date();
            bitacorafacturacionDAO.usuario = usuario;
            bitacorafacturacionDAO.flcontenedor = contenedorsurtidoDAO.flcontenedor;
            bitacorafacturacionDAO.documentopedidosae = contenedorsurtidoDAO.documento;
            bitacorafacturacionDAO.flpedido = contenedorsurtidoDAO.flpedido;
            bitacorafacturacionDAO.cliente = clienteDAO.cliente;
            bitacorafacturacionDAO.tipoProcesoFactura = "FA";
            bitacorafacturacionDAO.tipoDetalleFactura = "F";
            bitacorafacturacionDAO.fechaFactura = new Date();
            bitacorafacturacionDAO.serieFactura = aspelFacturaDAO.SERIE;
            bitacorafacturacionDAO.folioFactura = aspelFacturaDAO.FOLIO;
            bitacorafacturacionDAO.uuid = mysqlCFDIDAO.UUID;
            bitacorafacturacionDAO.fechaCertificado = new Date();
            bitacorafacturacionDAO.status = "FA";
            bitacorafacturacionDAO.veces = 0;
            bitacorafacturacionDAO.error = "";
            bitacorafacturacionDAO.afectoInventario = 1;
            
            ds.insert(bitacorafacturacionDAO);
        }
        
        log.debug("Saldo actual del cliente: " + clienteDAO.saldo);
        log.debug("Importe de la factura: " + aspelFacturaDAO.IMPORTE);
        // Saldo del Cliente
        clienteDAO.saldo = aspelFacturaDAO.IMPORTE + clienteDAO.saldo;
        ds.update(clienteDAO, new String[] {"saldo"});
        
        log.debug("Saldo Final del cliente: " + clienteDAO.saldo);
        
        if (clienteDAO.credito.equals("S")){
            CuentaPorCobrarBussines cuentaPorCobrarBussines = new CuentaPorCobrarBussines();
            cuentaPorCobrarBussines.gereraCuentaPorCobrar(ds, aspelFacturaDAO.getEmpresa(), clienteDAO.cliente,
                    aspelFacturaDAO.CVE_DOC, aspelFacturaDAO.IMPORTE, usuario);
        } 
    }
    
    public void generaNotaVenta(DatabaseServices ds, String compania, String usuario, String cliente, String ventas, String metodo, String forma, String uso, CfdiDAO cfdiDAO) throws Exception {
        facturadas = new ArrayList();
        errores = new StringBuilder();
        
        CompaniaDAO companiaDAO = new CompaniaDAO(compania);
        if (!ds.exists(companiaDAO))
            throw new WebException("No existe esta Compania ["+companiaDAO+"].");

        ClienteDAO clienteDAO = new ClienteDAO(compania, cliente);
        if (!ds.exists(clienteDAO))
            throw new WebException("No existe este Cliente ["+clienteDAO+"].");

        ArrayList<ContenedorSurtidoDAO> aventas = new ArrayList<>();

        String[] tokens = ventas.split(",");
        for(String token : tokens) {
            if (token.isEmpty())
                continue;

            ContenedorSurtidoDAO contenedorsurtidoDAO = new ContenedorSurtidoDAO(compania, Numero.getIntFromString(token));
            if (!ds.exists(contenedorsurtidoDAO))
                throw new WebException("No existe esta Venta ["+contenedorsurtidoDAO.toString()+"].");

            //if (ventaDAO.uuid!=null)
            //    throw new WebException("Esta Venta ["+ventaDAO.toString()+"] ya esta facturada.");

            aventas.add(contenedorsurtidoDAO);
        }

        ContenedorSurtidoDAO[] lasventas = new ContenedorSurtidoDAO[aventas.size()];
        aventas.toArray(lasventas);

        generaNotaVenta(ds, companiaDAO, clienteDAO, cfdiDAO, lasventas, usuario, metodo, forma, uso);
    }

    public void generaNotaVenta(DatabaseServices ds, CompaniaDAO companiaDAO, ClienteDAO clienteDAO, CfdiDAO cfdiDAO, ContenedorSurtidoDAO[] ventas, String usuario, String metodoPago, String formaPago, String usoDeCFDI) throws Exception {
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
        
        ComprobanteTO comprobanteTO = new ComprobanteTO();
        int folio = GenericDAO.obtenerSiguienteFolio(ds, companiaDAO.compania, Constantes.FOLIO_FACTUTA);

        comprobanteTO.serie = "NV";
        comprobanteTO.folio = String.valueOf(folio);
        comprobanteTO.informacionglobal = "01,"+Fecha.getFechaHoraFmt("MM,yyyy");
        comprobanteTO.tipo = "I";
        comprobanteTO.moneda = "MXN";
        comprobanteTO.tipocambio = null;
        comprobanteTO.exportacion = "01";
        comprobanteTO.relacionados = null;
        comprobanteTO.fecha = new Date();
        
        ASPELFacturaDAO aspelFacturaDAO = new ASPELFacturaDAO();
        aspelFacturaDAO.setEmpresa(companiaDAO.compania);
        aspelFacturaDAO.FOLIO = folio;
        aspelFacturaDAO.TIP_DOC = "NV";
        aspelFacturaDAO.CVE_DOC = comprobanteTO.serie+""+folio;
        aspelFacturaDAO.CVE_CLPV = clienteDAO.cliente;
        aspelFacturaDAO.STATUS = "E";
        aspelFacturaDAO.DAT_MOSTR = 0;
        aspelFacturaDAO.CVE_VEND = clienteDAO.vendedor;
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
        aspelFacturaDAO.SERIE = comprobanteTO.serie;
        aspelFacturaDAO.FOLIO = folio;
        aspelFacturaDAO.AUTOANIO = "";
        aspelFacturaDAO.CONTADO = "N";
        aspelFacturaDAO.CVE_BITA = 0;
        aspelFacturaDAO.BLOQ = "N";
        aspelFacturaDAO.FORMAENVIO = "A";
        aspelFacturaDAO.METODODEPAGO = metodoPago;
        aspelFacturaDAO.NUMCTAPAGO = "";
        aspelFacturaDAO.TIP_DOC_ANT = "";
        aspelFacturaDAO.DOC_ANT = "";
        aspelFacturaDAO.TIP_DOC_SIG = null;
        aspelFacturaDAO.DOC_SIG = null;
        aspelFacturaDAO.UUID = "";
        aspelFacturaDAO.VERSION_SINC = new Date();
        aspelFacturaDAO.FORMADEPAGOSAT = formaPago;
        aspelFacturaDAO.USO_CFDI = usoDeCFDI;
        
        log.info(Reflector.toStringAllFields(aspelFacturaDAO));
        ds.insert(aspelFacturaDAO);
        
        ReceptorImp receptorCFD = new ReceptorImp();
        receptorCFD.nombre = clienteDAO.nombre;
        receptorCFD.rfc = clienteDAO.rfc;
        receptorCFD.regimenFiscal = clienteDAO.regimenfiscal;
        receptorCFD.usoCFDI = usoDeCFDI;
        receptorCFD.formaDePago = aspelFacturaDAO.FORMADEPAGOSAT;
        receptorCFD.metodoDePago = aspelFacturaDAO.METODODEPAGO;

        //String fecha = Fecha.getFechaHora(comprobanteTO.fecha);
        //CertificadoSelloDigitalDAO sello = (CertificadoSelloDigitalDAO)ds.first(new CertificadoSelloDigitalDAO(),
        //    "compania = '"+companiaDAO.compania+"' AND fechainicial <= '"+fecha+"' AND fechafinal >= '"+fecha+"' ",
        //    "fechainicial");
        //if (sello==null)
        //    throw new WebException("No existe Certificado de Sello Digital para la Fecha ["+fecha+"]");

        //
        // Detalles
        //

        double mntotal = 0.0;
        double mntotalIva = 0.0;
        double mntotalSinIva = 0.0;
        double mncosto = 0.0;

        DetallesCfdiCollection detallesCfdiCollection = new DetallesCfdiCollection();

        int iPartida = 0;
        double totImporte = 0.0;
        double totIva = 0.0;
        double totDescuento = 0.0;
        
        ArrayList detalles = new ArrayList();
        for(ContenedorSurtidoDAO contenedorsurtidoDAO : ventas) {
            ArrayList detallesVenta = ds.collection(detallesCfdiCollection,
                    detallesCfdiCollection.getSQL("csd.compania = '"+contenedorsurtidoDAO.compania+"' AND csd.flcontenedor = "+contenedorsurtidoDAO.flcontenedor));

            for (Object object : detallesVenta) {
                DetallesCfdiCollection detalle = (DetallesCfdiCollection)object;
                if (detalle.cantidad > 0.0d)
                    detalles.add(detalle);
                
                ProductoDAO productoDAO = new ProductoDAO();
                productoDAO.compania = contenedorsurtidoDAO.compania;
                productoDAO.codigo = detalle.codigo;

                mntotalIva += detalle.iva;
                mntotalSinIva += detalle.total - detalle.iva;
                mntotal += detalle.total;
                mncosto += detalle.totalcosto;
                
                iPartida ++;
                
                ASPELDetalleFacturaDAO aspelDetalleFacturaDAO = new ASPELDetalleFacturaDAO();
                aspelDetalleFacturaDAO.setEmpresa(contenedorsurtidoDAO.compania);
                //aspelDetalleFacturaDAO.flfactura = folio;
                aspelDetalleFacturaDAO.CVE_DOC = aspelFacturaDAO.CVE_DOC;
                aspelDetalleFacturaDAO.NUM_PAR = iPartida;
                aspelDetalleFacturaDAO.CVE_ART = detalle.codigo;
                aspelDetalleFacturaDAO.CANT = Numero.redondea(detalle.cantidad);
                aspelDetalleFacturaDAO.PXS = aspelDetalleFacturaDAO.CANT;
                aspelDetalleFacturaDAO.PREC = Numero.redondea(detalle.precio);
                aspelDetalleFacturaDAO.COST = Numero.redondea(detalle.costopromedio);
                aspelDetalleFacturaDAO.IMPU1 = 0.0;      // PORCENTAJE DE IEPS
                aspelDetalleFacturaDAO.IMPU2 = 0.0;      // PORCENTAJE DE ISR
                aspelDetalleFacturaDAO.IMPU3 = 0.0;      // PORCENTAJE DE RETENCION IVA
                aspelDetalleFacturaDAO.IMPU4 = Numero.redondea(detalle.priva * 100.0);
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
                aspelDetalleFacturaDAO.COMI = Numero.redondea2(0 * 100.0);
                                                        // PORCENTAJE DE COMISION
                aspelDetalleFacturaDAO.APAR = aspelDetalleFacturaDAO.CANT;
                aspelDetalleFacturaDAO.ACT_INV = "S";
                aspelDetalleFacturaDAO.NUM_ALM = aspelFacturaDAO.NUM_ALMA;
                aspelDetalleFacturaDAO.POLIT_APLI = "";
                aspelDetalleFacturaDAO.TIP_CAM = 1.0;
                aspelDetalleFacturaDAO.UNI_VENTA = detalle.unidadmedida;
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
                aspelDetalleFacturaDAO.CUOTA_IEPS = detalle.ieps;
                aspelDetalleFacturaDAO.APL_MAN_IEPS = null;
                aspelDetalleFacturaDAO.MTO_PORC = null;
                aspelDetalleFacturaDAO.MTO_CUOTA = null;
                aspelDetalleFacturaDAO.CVE_ESQ = 0;
                aspelDetalleFacturaDAO.DESCR_ART = detalle.descripcion;
                
                log.info(Reflector.toStringAllFields(aspelDetalleFacturaDAO));
                ds.insert(aspelDetalleFacturaDAO);
            }

            mntotalIva = Numero.redondea(mntotalIva);
            mntotalSinIva = Numero.redondea(mntotalSinIva);
            mntotal = Numero.redondea(mntotal);
            mncosto = Numero.redondea(mncosto);
        }

        if (detalles.isEmpty())
            throw new WebException("No hay Detalles para Facturar.");

        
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

        log.info(Reflector.toStringAllFields(aspelFacturaDAO));
        ds.update(aspelFacturaDAO, new String[] {"CAN_TOT", "IMP_TOT1", "IMP_TOT2", "IMP_TOT3", "IMP_TOT4",
            "DES_TOT_PORC", "DES_FIN_PORC", "DES_TOT", "DES_FIN", "COM_TOT", "IMPORTE"});
        
        //
        // Direcciones
        //

        DireccionesCollection direccionesCollection = new DireccionesCollection();

        ArrayList direcciones = ds.collection(direccionesCollection,
                direccionesCollection.getSQL("d.direccion IN ('"+companiaDAO.direccion+"','"+clienteDAO.direccion+"')"));

        DireccionesCollection direccionesCollectionCompania = null;
        DireccionesCollection direccionesCollectionCliente = null;

        for(Object object : direcciones) {
            DireccionesCollection direccion = (DireccionesCollection)object;
            if (direccion.direccion.compareTo(companiaDAO.direccion)==0)
                direccionesCollectionCompania = direccion;
            if (direccion.direccion.compareTo(clienteDAO.direccion)==0)
                direccionesCollectionCliente = direccion;
        }
        
        if (clienteDAO.rfc.equals("XAXX010101000"))
            direccionesCollectionCliente.codigopostal = direccionesCollectionCompania.codigopostal;
        
        aspelFacturaDAO.DAT_ENVIO = Integer.parseInt(direccionesCollectionCliente.direccion);
        
        log.info(Reflector.toStringAllFields(aspelFacturaDAO));
        ds.update(aspelFacturaDAO, new String[] {"DAT_ENVIO"});

        //ComprobanteCFD comprobanteCFDImp = new ComprobanteCFDImp(companiaDAO, direccionesCollectionCompania, comprobanteTO,
        //        receptorCFD, direccionesCollectionCliente, direccionesCollectionCliente, detalles, null, null);

        //String urlTimbrado = Configuracion.getInstance().getProperty(companiaDAO.compania+".timbrado.url");
        //String userTimbrado = Configuracion.getInstance().getProperty(companiaDAO.compania+".timbrado.usuario");
        //String passwordTimbrado = Configuracion.getInstance().getProperty(companiaDAO.compania+".timbrado.password");

        //TimbradoCFD timbradoCFDImp = new TimbradoSWCFDImp(urlTimbrado, userTimbrado, passwordTimbrado);
        //HashMap<String, String> propiedades = new HashMap<>();
        //propiedades.put("url", "http://services.test.sw.com.mx");
        //propiedades.put("url", urlTimbrado);
        //propiedades.put("usuario", "joelbecerram@gmail.com");
        //propiedades.put("usuario", userTimbrado);
        //propiedades.put("password", "CRC+SW");
        //propiedades.put("password", passwordTimbrado);
        //TimbradoCFD timbradoCFDImp = new TimbradoSWCFDImp(propiedades);
        //log.debug("Crea timbradoCFDImp ["+timbradoCFDImp+"]");
        
        //String fecha = Fecha.getFechaHora(comprobanteTO.fecha);
        //CertificadoSelloDigitalDAO certificadoSelloDigitalDAO = (CertificadoSelloDigitalDAO)ds.first(new CertificadoSelloDigitalDAO(),
        //    "compania = '"+companiaDAO.compania+"' AND fechainicial <= '"+fecha+"' AND fechafinal >= '"+fecha+"'");
        //if(certificadoSelloDigitalDAO==null)
        //    throw new Exception("No existe CSD para la compania = '"+companiaDAO.compania+"' fecha = '"+fecha+"'");
        
        //ExtraccionImp extraccionImp = new ExtraccionImp();
        //log.debug("Crea extraccionImp ["+extraccionImp+"]");
        //extraccionImp.setCertificadoSelloDigital(certificadoSelloDigitalDAO);
        //log.debug("setCertificadoSelloDigital ["+extraccionImp+"]");
        //RespuestaComprobante respuesta = extraccionImp.getComprobante(comprobanteCFDImp, timbradoCFDImp);
        //log.debug("respuesta ["+respuesta+"]");
        
        //TimbreFiscalDigitalDocument.TimbreFiscalDigital timbreFiscalDigital = respuesta.getTfd().getTimbreFiscalDigital();
        //String xml = new String(respuesta.getXml(), "UTF-8");
        
        //Date fechaCertificacion = respuesta.getTfd().getTimbreFiscalDigital().getFechaTimbrado().getTime();
        
        //String uuid = timbreFiscalDigital.getUUID();
        //log.debug("uuid: "+uuid);

        //cfdiDAO.compania = companiaDAO.compania;
        //cfdiDAO.uuid = uuid;
        //cfdiDAO.status = "A";
        //cfdiDAO.rfc = clienteDAO.rfc;
        //cfdiDAO.xml = respuesta.getXml();
        //cfdiDAO.fecertificacion = fechaCertificacion;
        //cfdiDAO.qr = respuesta.getQr();
        //cfdiDAO.cadenaoriginal = respuesta.getCadenaoriginal();

        //ds.insert(cfdiDAO);
        
        //MYSQLCFDIDAO mysqlCFDIDAO = new MYSQLCFDIDAO();
        //mysqlCFDIDAO.compania = companiaDAO.compania;
        //mysqlCFDIDAO.TIPO_DOC = "F";
        //mysqlCFDIDAO.CVE_DOC = aspelFacturaDAO.CVE_DOC;
        //mysqlCFDIDAO.UUID = timbreFiscalDigital.getUUID();
        //mysqlCFDIDAO.NO_SERIE = certificadoSelloDigitalDAO.nocertificado;
        //mysqlCFDIDAO.FECHA_CERT = timbreFiscalDigital.getFechaTimbrado().toString();
        //mysqlCFDIDAO.XML_DOC = null;
        //mysqlCFDIDAO.XML = formatXmlASPEL("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"+xml);
        //mysqlCFDIDAO.qr = respuesta.getQr();
        //mysqlCFDIDAO.cadenaoriginal = respuesta.getCadenaoriginal();

        //log.debug(Reflector.toStringAllFields(mysqlCFDIDAO));
        //ds.save(mysqlCFDIDAO);

        for(ContenedorSurtidoDAO contenedorsurtidoDAO : ventas) {
            contenedorsurtidoDAO.status = Constantes.ESTADO_FACTURADO;
            ds.update(contenedorsurtidoDAO, new String[] {"status"});
            
            BitacoraFacturacionDAO bitacorafacturacionDAO = new BitacoraFacturacionDAO();
            bitacorafacturacionDAO.compania = companiaDAO.compania;
            bitacorafacturacionDAO.fecharegistro = new Date();
            bitacorafacturacionDAO.usuario = usuario;
            bitacorafacturacionDAO.flcontenedor = contenedorsurtidoDAO.flcontenedor;
            bitacorafacturacionDAO.documentopedidosae = contenedorsurtidoDAO.documento;
            bitacorafacturacionDAO.flpedido = contenedorsurtidoDAO.flpedido;
            bitacorafacturacionDAO.cliente = clienteDAO.cliente;
            bitacorafacturacionDAO.tipoProcesoFactura = "FA";
            bitacorafacturacionDAO.tipoDetalleFactura = "F";
            bitacorafacturacionDAO.fechaFactura = new Date();
            bitacorafacturacionDAO.serieFactura = aspelFacturaDAO.SERIE;
            bitacorafacturacionDAO.folioFactura = aspelFacturaDAO.FOLIO;
            bitacorafacturacionDAO.uuid = "";
            bitacorafacturacionDAO.fechaCertificado = new Date();
            bitacorafacturacionDAO.status = "FA";
            bitacorafacturacionDAO.veces = 0;
            bitacorafacturacionDAO.error = "";
            bitacorafacturacionDAO.afectoInventario = 1;
            
            ds.insert(bitacorafacturacionDAO);
        }
        
        log.debug("Saldo actual del cliente: " + clienteDAO.saldo);
        log.debug("Importe de la factura: " + aspelFacturaDAO.IMPORTE);
        // Saldo del Cliente
        clienteDAO.saldo = aspelFacturaDAO.IMPORTE + clienteDAO.saldo;
        ds.update(clienteDAO, new String[] {"saldo"});
        
        log.debug("Saldo Final del cliente: " + clienteDAO.saldo);
        
        if (clienteDAO.credito.equals("S")){
            CuentaPorCobrarBussines cuentaPorCobrarBussines = new CuentaPorCobrarBussines();
            cuentaPorCobrarBussines.gereraCuentaPorCobrar(ds, aspelFacturaDAO.getEmpresa(), clienteDAO.cliente,
                    aspelFacturaDAO.CVE_DOC, aspelFacturaDAO.IMPORTE, usuario);
        }
    }

    public void cancelaCFDI(DatabaseServices ds, CfdiDAO cfdiDAO) throws Exception {
        String xmlText = new String(cfdiDAO.xml, "UTF-8");
        log.debug(xmlText);

        ComprobanteDocument cd = ComprobanteDocument.Factory.parse(xmlText);

        String nocertificado = cd.getComprobante().getNoCertificado();

        CertificadoSelloDigitalDAO certificadoSelloDigitalDAO = new CertificadoSelloDigitalDAO(cfdiDAO.compania, nocertificado);
        if (!ds.exists(certificadoSelloDigitalDAO)) {
            log.error("No existe este Certificado de Sello Digital ["+certificadoSelloDigitalDAO+"].");
            return;
        }

        ComprobanteDocument.Comprobante comprobante = cd.getComprobante();
        String rfc = comprobante.getEmisor().getRfc();
        String rfcReceptor = comprobante.getReceptor().getRfc();
        double total = comprobante.getTotal().doubleValue();

        Base64 base = new Base64();

        //
        // Cancelo el Comprobante
        //
        TimbradoCFD timbradoCFDImp = TimbradoFactory.getInstance().makeTimbradoCFD(ds, cfdiDAO.compania);

        RespuestaCancelacionPAC respuestaCancelacionPAC = timbradoCFDImp.cancelaCFDI(rfc, rfcReceptor, total, cfdiDAO.uuid, "02", null,
                certificadoSelloDigitalDAO.nocertificado, certificadoSelloDigitalDAO.password,
                new String(base.encode(certificadoSelloDigitalDAO.archivocer)), new String(base.encode(certificadoSelloDigitalDAO.archivokey)));

        CfdiCanceladoDAO cfdiCanceladoDAO = new CfdiCanceladoDAO();
        cfdiCanceladoDAO.compania = cfdiDAO.compania;
        cfdiCanceladoDAO.uuid = cfdiDAO.uuid;
        cfdiCanceladoDAO.rfc = rfc;
        cfdiCanceladoDAO.xml = respuestaCancelacionPAC.getXmlAcuse().getBytes("UTF-8");
        cfdiCanceladoDAO.fecancelacion = new Date();

        if (ds.update(cfdiCanceladoDAO)==0)
            ds.insert(cfdiCanceladoDAO);

        cfdiDAO.status = "C";
        ds.update(cfdiDAO, new String[] {"status"});

        ArrayList<MYSQLCFDIDAO> array = ds.select(new MYSQLCFDIDAO(), "UUID = '"+cfdiDAO.uuid+"'");
        for(MYSQLCFDIDAO mysqlCFDIDAO : array) {
            mysqlCFDIDAO.UUID = null;
            ds.updateNULL(mysqlCFDIDAO, "UUID");
        }
    }
    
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
