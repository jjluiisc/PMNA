package mx.com.quezada.web.reports;

import com.atcloud.dao.engine.DatabaseServices;
import mx.gob.sat.cartaPorte20.CartaPorteDocument;
import mx.gob.sat.cfd.x4.ComprobanteDocument;
import mx.gob.sat.pagos20.PagosDocument;
import mx.gob.sat.timbreFiscalDigital.TimbreFiscalDigitalDocument;

public interface PDFFactory {
    public void setup(String fontPath) throws Exception;
    public byte[] genera(DatabaseServices ds, ComprobanteDocument cd, TimbreFiscalDigitalDocument tfd, CartaPorteDocument cpd, PagosDocument pd,
            String cadenaOriginal, String qr, String fileLogo) throws Exception;
    public void terminate();
}
