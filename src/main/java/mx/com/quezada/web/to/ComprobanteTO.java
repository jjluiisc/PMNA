
package mx.com.quezada.web.to;

import java.math.BigDecimal;
import java.util.Date;
import mx.com.quezada.web.cfdi.entity.DocumentoCFD;

/**
 *
 * @author BURGU
 */
public class ComprobanteTO implements DocumentoCFD {
    public String serie;
    public String folio;
    public String tipo;
    public String moneda;
    public BigDecimal tipocambio;
    public String exportacion;
    public String informacionglobal;
    public String relacionados;
    public Date fecha;

    @Override
    public String getSerie() {
        return serie;
    }

    @Override
    public String getFolio() {
        return folio;
    }

    @Override
    public Date getFecha() {
        return fecha;
    }

    @Override
    public String getTipoDeComprobante() {
        return tipo;
    }

    @Override
    public String getMoneda() {
        return moneda;
    }

    @Override
    public String getExportacion() {
        return exportacion;
    }

    @Override
    public String getCfdiRelacionados() {
        return relacionados;
    }

    @Override
    public String getInformacionGlobal() {
        return informacionglobal;
    }

    @Override
    public BigDecimal getTipoCambio() {
        return tipocambio;
    }
}
