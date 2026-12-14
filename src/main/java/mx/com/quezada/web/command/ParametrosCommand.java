package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import mx.com.quezada.web.to.ParametroTO;
import java.util.ArrayList;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class ParametrosCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ParametrosCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String usuario = request.getParameter("usuario");
            if (usuario==null)
                throw new WebException("Debe de especificar el Usuario");

            ArrayList parametros = ds.collection(new ParametroTO(),
                    "SELECT parametro, valor, activo FROM Parametro");
            parametros.addAll(ds.collection(new ParametroTO(),
                    "SELECT parametro, valor, activo FROM ParametroUsuario WHERE usuario = '"+usuario+"'"));

            try (PrintWriter out = response.getWriter()) {
                JSON.writeArrayOfObjects(out, parametros, new ParametroTO());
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