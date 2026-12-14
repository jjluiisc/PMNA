
package mx.com.quezada.web.command.credito;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import mx.com.quezada.web.bussines.FacturaBussines;
import mx.com.quezada.web.bussines.NotaVentaBussines;
import mx.com.quezada.web.to.MensajeTO;
import org.apache.log4j.Logger;

/**
 *
 * @author Usuario
 */
public class GeneraNotaVentaCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(GeneraNotaVentaCommand.class);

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
                NotaVentaBussines notaventaBussines = new NotaVentaBussines();
                notaventaBussines.setDatabaseServices(ds);
                notaventaBussines.nota(registros, usuario, compania, metodoPago, formaPago, usoDeCFDI);
                facturadas = notaventaBussines.getFacturadas();
                errores = notaventaBussines.getErrores();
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
