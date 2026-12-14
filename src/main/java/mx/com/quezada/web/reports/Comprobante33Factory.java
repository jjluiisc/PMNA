
package mx.com.quezada.web.reports;

import com.atcloud.util.Fecha;
import com.atcloud.util.Numero;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import mx.com.quezada.web.cfdi.imp.ImpuestoAcumulado;
import mx.gob.sat.cfd.x4.ComprobanteDocument;
import mx.gob.sat.cfd.x4.ComprobanteDocument.Comprobante;
import mx.gob.sat.sitioInternet.cfd.catalogos.CClaveUnidad;
import mx.gob.sat.sitioInternet.cfd.catalogos.CFormaPago;
import mx.gob.sat.sitioInternet.cfd.catalogos.CImpuesto;
import mx.gob.sat.sitioInternet.cfd.catalogos.CMetodoPago;
import mx.gob.sat.sitioInternet.cfd.catalogos.CMoneda;
import mx.gob.sat.sitioInternet.cfd.catalogos.CRegimenFiscal;
import mx.gob.sat.sitioInternet.cfd.catalogos.CTipoDeComprobante;
import mx.gob.sat.sitioInternet.cfd.catalogos.CTipoFactor;
import mx.gob.sat.sitioInternet.cfd.catalogos.CTipoRelacion;
import mx.gob.sat.sitioInternet.cfd.catalogos.CUsoCFDI;
import com.atcloud.util.CommonServices;
import org.apache.log4j.Logger;

/**
 *
 * @author lenovo
 */
public class Comprobante33Factory {
    static Logger log = Logger.getLogger(Comprobante33Factory.class.getName());

    private CommonServices cs = new CommonServices();

    public ComprobanteDocument build(String xmlText) throws Exception {
        ComprobanteDocument cd = ComprobanteDocument.Factory.newInstance();
        Comprobante comprobante = cd.addNewComprobante();
        buildComprobante(xmlText, comprobante);

        return cd;
    }

    private void buildComprobante(String xmlText, Comprobante comprobante) throws Exception {
        cargaGenerales(xmlText, comprobante);
        cargaConceptos(xmlText, comprobante);
        cargaImpuestos(comprobante);
    }

    private void cargaGenerales(String xmlText, Comprobante comprobante) throws Exception {
        String version = cs.getStringBetween(xmlText, "Version=\"", "\"");
        String serie = cs.getStringBetween(xmlText, "Serie=\"", "\"");
        String folio = cs.getStringBetween(xmlText, "Folio=\"", "\"");
        String fecha = cs.getStringBetween(xmlText, "Fecha=\"", "\"");
        String lugarexpedicion = cs.getStringBetween(xmlText, "LugarExpedicion=\"", "\"");
        String nocertificado = cs.getStringBetween(xmlText, "NoCertificado=\"", "\"");
        String certificado = cs.getStringBetween(xmlText, "Certificado=\"", "\"");
        String sello = cs.getStringBetween(xmlText, "Sello=\"", "\"");
        String tipocomprobante = cs.getStringBetween(xmlText, "TipoDeComprobante=\"", "\"");
        String moneda = cs.getStringBetween(xmlText, "Moneda=\"", "\"");
        String formapago = cs.getStringBetween(xmlText, "FormaPago=\"", "\"");
        String metodopago = cs.getStringBetween(xmlText, "MetodoPago=\"", "\"");

        comprobante.setVersion(version);
        comprobante.setSerie(serie);
        comprobante.setFolio(folio);

        comprobante.setFecha(Fecha.getCalendar(Fecha.getDate(fecha.replaceAll("T", " "))));
        comprobante.setLugarExpedicion(lugarexpedicion);
        comprobante.setNoCertificado(nocertificado);
        comprobante.setCertificado(certificado);
        comprobante.setSello(sello);

        comprobante.setTipoDeComprobante(CTipoDeComprobante.Enum.forString(tipocomprobante));
        comprobante.setMoneda(CMoneda.Enum.forString(moneda));

        if (tipocomprobante.compareTo("P")!=0&&tipocomprobante.compareTo("T")!=0)
            comprobante.setFormaPago(CFormaPago.Enum.forString(formapago));
        if (metodopago!=null&&!metodopago.isEmpty())
            comprobante.setMetodoPago(CMetodoPago.Enum.forString(metodopago));

        cargaInformacionGlobal(xmlText, comprobante);
        cargaRelacionados(xmlText, comprobante);
        cargaEmisor(xmlText, comprobante);
        cargaReceptor(xmlText, comprobante);
    }

    public void cargaInformacionGlobal(String xmlText, Comprobante comprobante) throws Exception {
    }

    public void cargaRelacionados(String xmlText, Comprobante comprobante) throws Exception {
        String srelacionados = cs.getStringBetween(xmlText, "cfdi:CfdiRelacionados", "</cfdi:CfdiRelacionados>");
        if (srelacionados==null||srelacionados.isEmpty())
            return;

        String tiporelacion = cs.getStringBetween(srelacionados, "TipoRelacion=\"", "\"");
        Comprobante.CfdiRelacionados cfdiRelacionados = comprobante.addNewCfdiRelacionados();
        cfdiRelacionados.setTipoRelacion(CTipoRelacion.Enum.forString(tiporelacion));

        ArrayList<String> arelacionados = cs.getAllStringBetween(srelacionados, "cfdi:CfdiRelacionado", "/>");
        for (String srelacionado : arelacionados) {
            String UUID = cs.getStringBetween(srelacionado, "UUID=\"", "\"");

            Comprobante.CfdiRelacionados.CfdiRelacionado cfdiRelacionado = cfdiRelacionados.addNewCfdiRelacionado();
            cfdiRelacionado.setUUID(UUID);
        }
    }

    public void cargaEmisor(String xmlText, Comprobante comprobante) throws Exception {
        String semisor = cs.getStringBetween(xmlText, "<cfdi:Emisor", "/>");
        String nombre = cs.getStringBetween(semisor, "Nombre=\"", "\"");
        String rfc = cs.getStringBetween(semisor, "Rfc=\"", "\"");
        String regimenfiscal = cs.getStringBetween(semisor, "RegimenFiscal=\"", "\"");

        Comprobante.Emisor emisor = comprobante.addNewEmisor();
        emisor.setNombre(nombre);
        emisor.setRfc(rfc);
        emisor.setRegimenFiscal(CRegimenFiscal.Enum.forString(regimenfiscal));
    }

    public void cargaReceptor(String xmlText, Comprobante comprobante) throws Exception {
        String sreceptor = cs.getStringBetween(xmlText, "<cfdi:Receptor", "/>");
        String nombre = cs.getStringBetween(sreceptor, "Nombre=\"", "\"");
        String rfc = cs.getStringBetween(sreceptor, "Rfc=\"", "\"");
        String usocfdi = cs.getStringBetween(sreceptor, "UsoCFDI=\"", "\"");

        Comprobante.Receptor receptor = comprobante.addNewReceptor();
        receptor.setNombre(nombre);
        receptor.setRfc(rfc);
        receptor.setDomicilioFiscalReceptor("00000");
        receptor.setRegimenFiscalReceptor(CRegimenFiscal.Enum.forString("000"));
        receptor.setUsoCFDI(CUsoCFDI.Enum.forString(usocfdi));
    }

    public void cargaConceptos(String xmlText, Comprobante comprobante) throws Exception {
        Comprobante.Conceptos conceptos = comprobante.addNewConceptos();

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal descuento = BigDecimal.ZERO;

        String sconceptos = cs.getStringBetween(xmlText, "<cfdi:Conceptos>", "</cfdi:Conceptos>");

        //
        // Se parsea de esta forma porque los metodos de CommonService no aplican para todos los casos de los conceptos en el XML
        // Esto es lo que falla:
        // cs.getAllStringBetween(sconceptos, "<cfdi:Concepto", "</cfdi:Concepto>"); +++ cs.getAllStringBetween(sconceptos, "<cfdi:Concepto", "/>");
        // Por eso se parsean los conceptos asi
        //
        ArrayList<String> aconceptos = new ArrayList<>();

        int begin = 0;
        int end = 0;
        while(true) {
            begin = sconceptos.indexOf("<cfdi:Concepto", begin);
            end = sconceptos.indexOf("<cfdi:Concepto", begin+1);

            if (begin==-1)
                break;

            String sconcepto = end==-1 ?
                    sconceptos.substring(begin) : sconceptos.substring(begin, end);
            aconceptos.add(sconcepto);

            if (end==-1)
                break;

            begin = begin+1;
        }

        for (String sconcepto : aconceptos) {
            String cantidad = cs.getStringBetween(sconcepto, "Cantidad=\"", "\"");
            String unidad = cs.getStringBetween(sconcepto, "Unidad=\"", "\"");
            String descripcion = cs.getStringBetween(sconcepto, "Descripcion=\"", "\"");
            String noidentificacion = cs.getStringBetween(sconcepto, "NoIdentificacion=\"", "\"");
            String valorunitario = cs.getStringBetween(sconcepto, "ValorUnitario=\"", "\"");
            String importe = cs.getStringBetween(sconcepto, "Importe=\"", "\"");
            String _descuento = cs.getStringBetween(sconcepto, "Descuento=\"", "\"");
            String claveprodserv = cs.getStringBetween(sconcepto, "ClaveProdServ=\"", "\"");
            String claveunidad = cs.getStringBetween(sconcepto, "ClaveUnidad=\"", "\"");

            Comprobante.Conceptos.Concepto concepto = conceptos.addNewConcepto();

            concepto.setCantidad(Numero.getBigDecimal(Numero.getDoubleFromString(cantidad), 4));
            concepto.setUnidad(unidad);
            concepto.setDescripcion(descripcion);
            concepto.setNoIdentificacion(noidentificacion);
            concepto.setValorUnitario(Numero.getBigDecimal(Numero.getDoubleFromString(valorunitario), 4));
            concepto.setImporte(Numero.getBigDecimal(Numero.getDoubleFromString(importe)));
            concepto.setClaveProdServ(claveprodserv);
            concepto.setClaveUnidad(CClaveUnidad.Enum.forString(claveunidad));
            if (!_descuento.isEmpty())
                concepto.setDescuento(Numero.getBigDecimal(Numero.getDoubleFromString(_descuento)));

            subtotal = subtotal.add(concepto.getImporte());
            descuento = descuento.add(Numero.getBigDecimal(Numero.getDoubleFromString(_descuento)));

            ArrayList<String> straslados = cs.getAllStringBetween(sconcepto, "<cfdi:Traslado ", "/>");
            if (!straslados.isEmpty()) {
                Comprobante.Conceptos.Concepto.Impuestos impuestos = concepto.addNewImpuestos();
                Comprobante.Conceptos.Concepto.Impuestos.Traslados traslados = impuestos.addNewTraslados();
                for (String straslado : straslados) {
                    String tbase = cs.getStringBetween(straslado, "Base=\"", "\"");
                    String timporte = cs.getStringBetween(straslado, "Importe=\"", "\"");
                    String ttasaocuota = cs.getStringBetween(straslado, "TasaOCuota=\"", "\"");
                    String timpuesto = cs.getStringBetween(straslado, "Impuesto=\"", "\"");
                    String ttipofactor = cs.getStringBetween(straslado, "TipoFactor=\"", "\"");

                    Comprobante.Conceptos.Concepto.Impuestos.Traslados.Traslado trasladoIva = traslados.addNewTraslado();
                    trasladoIva.setBase(Numero.getBigDecimal(tbase));
                    trasladoIva.setImporte(Numero.getBigDecimal(timporte));
                    trasladoIva.setTasaOCuota(Numero.getBigDecimal(Numero.getDoubleFromString(ttasaocuota), 6));
                    trasladoIva.setImpuesto(CImpuesto.Enum.forString(timpuesto));
                    trasladoIva.setTipoFactor(CTipoFactor.Enum.forString(ttipofactor));
                }
            }
        }

        comprobante.setSubTotal(Numero.getBigDecimal(subtotal));
        if (descuento.doubleValue()>0.0)
            comprobante.setDescuento(Numero.getBigDecimal(descuento));
    }

    public void cargaImpuestos(Comprobante comprobante) throws Exception {
        HashMap<String, ImpuestoAcumulado> impuestosTrasladados = new HashMap<>();

        Comprobante.Conceptos.Concepto[] conceptos = comprobante.getConceptos().getConceptoArray();
        for(Comprobante.Conceptos.Concepto concepto : conceptos) {
            Comprobante.Conceptos.Concepto.Impuestos impuestos = concepto.getImpuestos();

            if (impuestos!=null) {
                Comprobante.Conceptos.Concepto.Impuestos.Traslados.Traslado[] traslados = impuestos.getTraslados().getTrasladoArray();
                for(Comprobante.Conceptos.Concepto.Impuestos.Traslados.Traslado traslado : traslados) {
                    ImpuestoAcumulado impuesto = new ImpuestoAcumulado();
                    impuesto.impuesto = traslado.getImpuesto();
                    impuesto.tipofactor = traslado.getTipoFactor();
                    impuesto.tasa = traslado.getTasaOCuota().doubleValue();
                    impuesto.base = traslado.getBase().doubleValue();
                    impuesto.importe = traslado.getImporte().doubleValue();

                    // Impuestos del Pago
                    ImpuestoAcumulado impuestoAcumulado = impuestosTrasladados.get(impuesto.getKey());
                    if (impuestoAcumulado==null) {
                        impuestoAcumulado = impuesto;
                    } else {
                        impuestoAcumulado.acumula(impuesto);
                    }
                    impuestosTrasladados.put(impuestoAcumulado.getKey(), impuestoAcumulado);
                }
            }
        }

        Comprobante.Impuestos impuestos = comprobante.addNewImpuestos();
        BigDecimal totalImpuestos = BigDecimal.ZERO;

        if (!impuestosTrasladados.isEmpty()) {
            Comprobante.Impuestos.Traslados traslados = impuestos.addNewTraslados();
            for (ImpuestoAcumulado impuestoAcumulado : impuestosTrasladados.values()) {
                log.debug("impuesto = "+impuestoAcumulado.getKey()+" base = "+impuestoAcumulado.base+" importe = "+impuestoAcumulado.importe);
                Comprobante.Impuestos.Traslados.Traslado traslado = traslados.addNewTraslado();
                traslado.setBase(Numero.getBigDecimal(impuestoAcumulado.base));
                traslado.setImporte(Numero.getBigDecimal(impuestoAcumulado.importe));
                traslado.setTasaOCuota(Numero.getBigDecimal(impuestoAcumulado.tasa, 6));
                traslado.setImpuesto(impuestoAcumulado.impuesto);
                traslado.setTipoFactor(impuestoAcumulado.tipofactor);

                totalImpuestos = totalImpuestos.add(traslado.getImporte());
            }
        }

        impuestos.setTotalImpuestosTrasladados(Numero.getBigDecimal(totalImpuestos));

        // Elimina el nodo si no hay impuestos
        if (totalImpuestos.doubleValue()==0.0d)
            comprobante.unsetImpuestos();

        if (comprobante.getDescuento()!=null)
            comprobante.setTotal(Numero.getBigDecimal(comprobante.getSubTotal()).add(totalImpuestos).subtract(comprobante.getDescuento()));
        else
            comprobante.setTotal(Numero.getBigDecimal(comprobante.getSubTotal()).add(totalImpuestos));
    }
}
