package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.F;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.ClienteDireccionDAO;
import mx.com.quezada.web.dao.entity.DireccionDAO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class AgregarDireccionClienteCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(AgregarDireccionClienteCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String cliente = request.getParameter("cliente");

            ClienteDAO clienteDAO = new ClienteDAO(compania, cliente);
            if (!ds.exists(clienteDAO))
                throw new WebException("No existe este Cliente ["+clienteDAO+"].");

            DireccionDAO direccionDAO = new DireccionDAO();

            long count = (Long)ds.aggregate(new DireccionDAO(), "COUNT", "direccion") + 1;
            direccionDAO.direccion = F.f(count, 10, F.ZF);

            ds.insert(direccionDAO);

            ClienteDireccionDAO clienteDireccionDAO = new ClienteDireccionDAO();
            clienteDireccionDAO.compania = clienteDAO.compania;
            clienteDireccionDAO.cliente = clienteDAO.cliente;
            clienteDireccionDAO.direccion = direccionDAO.direccion;

            ds.insert(clienteDireccionDAO);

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