package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import mx.com.quezada.web.dao.entity.ConfiguracionDAO;
import mx.com.quezada.web.to.ConfiguracionTO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class ConfiguracionCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ConfiguracionCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");

            ConfiguracionDAO configuracionDAO = new ConfiguracionDAO();
            configuracionDAO.compania = compania;
            if (!ds.exists(configuracionDAO))
                throw new WebException("No existe la Configuraci&oacute;n.");

            ConfiguracionTO configuracionTO = new ConfiguracionTO();
            configuracionTO.configuracion = configuracionDAO.configuracion.isEmpty()
                    ? "{}" : configuracionDAO.configuracion;

            try (PrintWriter out = response.getWriter()) {
                out.write(configuracionTO.configuracion);
            }

        } catch(WebException e) {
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