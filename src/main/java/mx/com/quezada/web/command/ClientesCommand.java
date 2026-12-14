package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import mx.com.quezada.web.to.ClienteTO;
import java.util.ArrayList;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class ClientesCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ClientesCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String vendedor = request.getParameter("vendedor");
            if (vendedor==null)
                throw new WebException("Debe de especificar el Vendedor");

            ArrayList clientes = ds.collection(new ClienteTO(),
                    "SELECT * FROM Cliente WHERE vendedor = '"+vendedor+"'");

            try (PrintWriter out = response.getWriter()) {
                JSON.writeArrayOfObjects(out, clientes);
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