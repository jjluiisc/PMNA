package mx.com.quezada.web.command.ventas;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import java.util.ArrayList;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.CuentaPorCobrarDAO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class DocumentosClienteCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(DocumentosClienteCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String cliente = request.getParameter("cliente");

            ClienteDAO clienteDAO1 = new ClienteDAO(compania, cliente);
            if (!ds.exists(clienteDAO1))
                throw new WebException("No existe el Cliente ["+clienteDAO1+"]");

            ArrayList documentos = new ArrayList();

            //
            // Busca los documentos del Cliente, por RFC, de todas las companias
            //
            ArrayList<ClienteDAO> clientes = ds.select(clienteDAO1, "rfc = '"+clienteDAO1.rfc+"'");
            for (ClienteDAO clienteDAO : clientes) {
                ArrayList array = ds.select(new CuentaPorCobrarDAO(), clienteDAO.getWhere()+" AND ROUND(saldo,2) <> 0", "fecha DESC");
                documentos.addAll(array);
            }

            try (PrintWriter out = response.getWriter()) {
                JSON.writeArrayOfObjects(out, documentos);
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
            e.printStackTrace();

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