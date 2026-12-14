
package mx.com.quezada.web.reports;

import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.CommonServices;
import com.atcloud.util.Fecha;
import com.atcloud.util.Numero;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import mx.com.quezada.web.dao.entity.CfdiDAO;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.dao.entity.MYSQLCFDIDAO;
import mx.com.quezada.web.to.ConceptoTO;
import mx.com.quezada.web.to.DireccionTO;
import mx.gob.sat.cfd.x4.ComprobanteDocument;
import mx.gob.sat.cfd.x4.ComprobanteDocument.Comprobante.Conceptos.Concepto;
import mx.gob.sat.sitioInternet.cfd.catalogos.CImpuesto;
import mx.gob.sat.timbreFiscalDigital.TimbreFiscalDigitalDocument;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRField;

/**
 *
 * @author lenovo
 */
public class Cfdi33DS extends ReporteadorDS {
    private MYSQLCFDIDAO mysqlCFDIDAO = null;
    private String xmlCfdi = null;
    private CommonServices cs = null;
    private TimbreFiscalDigitalDocument tfd = null;
    public DireccionTO direccionTO = null;
    public HashMap tasasIva = null;
    public HashMap tasasIesps = null;
    public String etiquetaIva = null;
    public double totalIva = 0.0;
    public String etiquetaIeps = null;
    public double totalIeps = 0.0;

    public void getDataVentaCfdi(DatabaseServices ds, MYSQLCFDIDAO mysqlCFDIDAO, String xmlCfdi, CommonServices cs) throws Exception {
        this.mysqlCFDIDAO = mysqlCFDIDAO;
        this.xmlCfdi = xmlCfdi;
        this.cs = cs;

        int begin = xmlCfdi.indexOf("<tfd:TimbreFiscalDigital");
        int end = xmlCfdi.indexOf("</cfdi:Complemento>", begin);
        String timbreFiscal = xmlCfdi.substring(begin, end);

        tfd = TimbreFiscalDigitalDocument.Factory.parse(timbreFiscal);

        tasasIva = new HashMap();
        tasasIesps = new HashMap();

        datos = new ArrayList();

        ArrayList<String> sconteptos = cs.getAllStringBetween(xmlCfdi, "<cfdi:Concepto", "</cfdi:Concepto>");
        for(String concepto : sconteptos) {
            ConceptoTO conceptoTO = new ConceptoTO();
            conceptoTO.noidentificacion = cs.getStringBetween(concepto, " NoIdentificacion=\"", "\"");
            conceptoTO.descripcion = cs.getStringBetween(concepto, " Descripcion=\"", "\"");
            conceptoTO.cantidad = Numero.getDoubleFromString(cs.getStringBetween(concepto, " Cantidad=\"", "\""));
            conceptoTO.valorunitario = Numero.getDoubleFromString(cs.getStringBetween(concepto, " ValorUnitario=\"", "\""));
            conceptoTO.importe = Numero.getDoubleFromString(cs.getStringBetween(concepto, " Importe=\"", "\""));
            conceptoTO.impuesto = "";

            String impuestos = cs.getStringBetween(concepto, "<cfdi:Impuestos>", "</cfdi:Impuestos>");
            if (impuestos!=null&&!impuestos.isEmpty()) {
                ArrayList<String> straslados = cs.getAllStringBetween(concepto, "<cfdi:Traslado", "/>");
                for(String traslado : straslados) {

                    String impuesto = cs.getStringBetween(traslado, " Impuesto=\"", "\"");
                    // IVA
                    if (impuesto.compareTo("002")==0) {
                        String tasaOCuota = cs.getStringBetween(traslado, " TasaOCuota=\"", "\"");
                        String tasaIva = String.valueOf(Numero.redondea(Numero.getDoubleFromString(tasaOCuota) * 100.0));
                        String importe = cs.getStringBetween(traslado, " Importe=\"", "\"");
                        BigDecimal iva = Numero.getBigDecimal(Numero.getDoubleFromString(importe));
                        BigDecimal montoAcumulado = (BigDecimal)tasasIva.get(tasaIva);
                        if(montoAcumulado == null)
                            montoAcumulado = iva;
                        else
                            montoAcumulado = montoAcumulado.add(iva);
                        tasasIva.put(tasaIva, montoAcumulado);

                        conceptoTO.impuesto += " IVA "
                                +Numero.getPorcentaje(Numero.getDoubleFromString(tasaOCuota))
                                +" "+Numero.getMoneda(iva.doubleValue());

                    }
                    // IESPS
                    else if (impuesto.compareTo("003")==0) {
                        String tasaOCuota = cs.getStringBetween(traslado, " TasaOCuota=\"", "\"");
                        String tasaIesps = String.valueOf(Numero.redondea(Numero.getDoubleFromString(tasaOCuota) * 100.0));
                        String importe = cs.getStringBetween(traslado, " Importe=\"", "\"");
                        BigDecimal iesps = Numero.getBigDecimal(Numero.getDoubleFromString(importe));
                        BigDecimal montoAcumulado = (BigDecimal)tasasIesps.get(tasaIesps);
                        if(montoAcumulado == null)
                            montoAcumulado = iesps;
                        else
                            montoAcumulado = montoAcumulado.add(iesps);
                        tasasIesps.put(tasaIesps, montoAcumulado);

                        conceptoTO.impuesto += " IESP "
                                +Numero.getPorcentaje(Numero.getDoubleFromString(tasaOCuota))
                                +" "+Numero.getMoneda(iesps.doubleValue());

                    }
                }
            }

            datos.add(conceptoTO);
        }

        etiquetaIva = "";
        etiquetaIeps = "";
        if (tasasIva.size()>0||tasasIesps.size()>0) {
            Iterator itIVA = tasasIva.keySet().iterator();
            while(itIVA.hasNext()) {
                String tazaIva = (String)itIVA.next();
                BigDecimal montoAcumulado = (BigDecimal)tasasIva.get(tazaIva);
                etiquetaIva = "IVA "+Numero.getPorcentaje(Numero.redondea(Numero.getDoubleFromString(tazaIva) / 100.0d))+":";
                totalIva = Numero.redondea(montoAcumulado.doubleValue());
            }
            Iterator itIESPS = tasasIesps.keySet().iterator();
            while(itIESPS.hasNext()) {
                String tazaIesps = (String)itIESPS.next();
                BigDecimal montoAcumulado = (BigDecimal)tasasIesps.get(tazaIesps);
                etiquetaIeps = "IESP "+Numero.getPorcentaje(Numero.redondea(Numero.getDoubleFromString(tazaIesps) / 100.0d))+":";
                totalIeps = Numero.redondea(montoAcumulado.doubleValue());
            }
        }

        companiaDAO = new CompaniaDAO(mysqlCFDIDAO.compania);
        ds.exists(companiaDAO);

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT d.compania, d.direccion, d.calle, d.noexterior, d.nointerior, d.colonia, d.poblacion, d.entidadfederativa, d.pais, d.codigopostal, ")
            .append("c.nombre AS nombrecolonia, p.nombre AS nombrepoblacion, e.nombre AS nombreentidadfederativa, pa.nombre AS nombrepais ")
            .append("FROM Direccion d ")
            .append("INNER JOIN Colonia c ON c.compania = d.compania AND c.colonia = d.colonia ")
            .append("INNER JOIN Poblacion p ON p.compania = d.compania AND p.poblacion = d.poblacion ")
            .append("INNER JOIN EntidadFederativa e ON e.compania = d.compania AND e.entidadfederativa = d.entidadfederativa ")
            .append("INNER JOIN Pais pa ON pa.compania = d.compania AND pa.pais = d.pais ");
        sql.append("WHERE d.compania = ").append(mysqlCFDIDAO.compania).append(" ")
            .append("AND d.direccion = '").append(companiaDAO.direccion).append("' ");

        ArrayList direcciones = ds.collection(new DireccionTO(), sql.toString());
        if (direcciones.isEmpty())
            direccionTO = new DireccionTO();
        else
            direccionTO = (DireccionTO)direcciones.get(0);
    }

    @Override
    public Object getFieldValue(JRField jrField) throws JRException {
        String name = jrField.getName();

        try {

            Field field = detalleTO.getClass().getField(name);
            Object value = field.get(detalleTO);
            return value;

        } catch(NoSuchFieldException e) {

            if (name.equals("razonsocial"))
                return cs.getStringBetween(xmlCfdi, "<cfdi:Emisor", " Nombre=\"", "\"");
            else if (name.equals("rfc"))
                return cs.getStringBetween(xmlCfdi, "<cfdi:Emisor", " Rfc=\"", "\"");
            else if (name.equals("direccion")) {
                return direccionTO.calle+" "+direccionTO.noexterior+" Col. "+direccionTO.nombrecolonia
                        +" "+direccionTO.nombrepoblacion+", "+direccionTO.nombreentidadfederativa+" C.P. "+direccionTO.codigopostal;
            }

            else if (name.equals("factura"))
                return cs.getStringBetween(xmlCfdi, " Serie=\"", "\"")+"-"+cs.getStringBetween(xmlCfdi, " Folio=\"", "\"");
            else if (name.equals("uuid"))
                return tfd.getTimbreFiscalDigital().getUUID();
            else if (name.equals("certificado"))
                return cs.getStringBetween(xmlCfdi, " NoCertificado=\"", "\"");
            else if (name.equals("certificadosat"))
                return tfd.getTimbreFiscalDigital().getNoCertificadoSAT();
            else if (name.equals("fechacertificacion"))
                return Fecha.getFechaHora(tfd.getTimbreFiscalDigital().getFechaTimbrado().getTime());
            else if (name.equals("fechaemision")) {
                try {
                    return cs.getStringBetween(xmlCfdi, " Fecha=\"", "\"").replaceAll("T", " ");
                } catch(Exception ex) {
                }
            }

            else if (name.equals("razonsocialreceptor"))
                return cs.getStringBetween(xmlCfdi, "<cfdi:Receptor", " Nombre=\"", "\"");
            else if (name.equals("rfcreceptor"))
                return cs.getStringBetween(xmlCfdi, "<cfdi:Receptor", " Rfc=\"", "\"");
            else if (name.equals("usocfdi"))
                return cs.getStringBetween(xmlCfdi, "<cfdi:Receptor", " UsoCFDI=\"", "\"");
            else if (name.equals("direccionreceptor")) {
                return "";
            }

            else if (name.equals("regimenfiscal"))
                return cs.getStringBetween(xmlCfdi, "<cfdi:Emisor", " RegimenFiscal=\"", "\"");
            else if (name.equals("lugarexpedicion"))
                return cs.getStringBetween(xmlCfdi, " LugarExpedicion=\"", "\"");

            else if (name.equals("formapago"))
                return cs.getStringBetween(xmlCfdi, " FormaPago=\"", "\"");
            else if (name.equals("metodopago"))
                return cs.getStringBetween(xmlCfdi, " MetodoPago=\"", "\"");
            else if (name.equals("numerocuentapago"))
                return "";

            else if (name.equals("sello"))
                return tfd.getTimbreFiscalDigital().getSelloCFD();
            else if (name.equals("sellosat"))
                return tfd.getTimbreFiscalDigital().getSelloSAT();
            else if (name.equals("cadenaoriginal"))
                return mysqlCFDIDAO.cadenaoriginal;
            else if (name.equals("qr"))
                return mysqlCFDIDAO.qr;

            else if (name.equals("subtotal"))
                return Numero.getDoubleFromString(cs.getStringBetween(xmlCfdi, " SubTotal=\"", "\""));
            else if (name.equals("descuento")) {
                String descuento = cs.getStringBetween(xmlCfdi, " Descuento=\"", "\"");
                return descuento.isEmpty() ? 0.0d : Numero.getDoubleFromString(descuento);
            }
            else if (name.equals("impuestos")) {
                String impuestos = cs.getStringBetween(xmlCfdi, " TotalImpuestosTrasladados=\"", "\"");
                return impuestos.isEmpty() ? 0.0d : Numero.getDoubleFromString(impuestos);
            }
            else if (name.equals("total"))
                return Numero.getDoubleFromString(cs.getStringBetween(xmlCfdi, " Total=\"", "\""));
            else if (name.equals("etiquetaiva"))
                return etiquetaIva;
            else if (name.equals("totaliva"))
                return totalIva;
            else if (name.equals("etiquetaieps"))
                return etiquetaIeps;
            else if (name.equals("totalieps"))
                return totalIeps;

            try {

                Field field = CompaniaDAO.class.getField(name);
                Object value = field.get(companiaDAO);
                return value;

            } catch(NoSuchFieldException eex) {
            } catch(Exception eex) {
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    private String nullValue(String value) {
        if (value==null)
            return "";
        return value;
    }
}
