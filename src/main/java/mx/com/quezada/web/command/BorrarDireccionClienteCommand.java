package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.ClienteDireccionDAO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class BorrarDireccionClienteCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(BorrarDireccionClienteCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String cliente = request.getParameter("cliente");
            String direccion = request.getParameter("direccion");

            ClienteDAO clienteDAO = new ClienteDAO(compania, cliente);
            if (!ds.exists(clienteDAO))
                throw new WebException("No existe este Cliente ["+clienteDAO+"].");

            ClienteDireccionDAO clienteDireccionDAO = new ClienteDireccionDAO(compania, cliente, direccion);
            if (!ds.exists(clienteDireccionDAO))
                throw new WebException("No existe esta Direcion de Cliente ["+clienteDireccionDAO+"].");

            ds.delete(clienteDireccionDAO);

            try (PrintWriter out = response.getWriter()) {
                JSON.writeObject(out, clienteDireccionDAO);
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