package mx.com.quezada.web.command.credito;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import java.sql.Connection;
import java.util.ArrayList;
import mx.com.quezada.web.bussines.FacturaBussines;
import mx.com.quezada.web.dao.engine.DatabaseDataSource;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class GeneraFacturasCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(GeneraFacturasCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String registros = request.getParameter("registros");
            String metodoPago = request.getParameter("metodoPago");
            String formaPago = request.getParameter("formaPago");
            String usoDeCFDI = request.getParameter("usoDeCFDI");
            
            log.debug("MetodoPagoCommand ["+metodoPago+"] ... ");
            log.debug("FormaPagoCommand ["+formaPago+"] ... ");
            log.debug("UsoDeCFDICommand ["+usoDeCFDI+"] ... ");

            ArrayList facturadas = null;
            String errores = null;

            //
            // Genera Ordenes Surtido
            //
            try {
                FacturaBussines facturaBussines = new FacturaBussines();
                facturaBussines.setDatabaseServices(ds);
                facturaBussines.factura(registros, usuario, compania, metodoPago, formaPago, usoDeCFDI);
                facturadas = facturaBussines.getFacturadas();
                errores = facturaBussines.getErrores();
            } catch(Exception e) {
                log.error(e.getMessage(), e);
                throw e;
            } finally {
                log.debug("Cierro Conexion ASPEL ...");
            }

            MensajeTO mensajeTO = new MensajeTO();
            mensajeTO.msg = "OK";
            mensajeTO.wrn = errores;

            try (PrintWriter out = response.getWriter()) {
                JSON.writeObject(out, mensajeTO);
            }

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
}