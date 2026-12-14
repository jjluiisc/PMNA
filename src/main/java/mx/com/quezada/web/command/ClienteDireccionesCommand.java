package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import java.util.ArrayList;
import mx.com.quezada.web.collection.ClienteDireccionesCollection;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class ClienteDireccionesCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ClienteDireccionesCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            if (compania==null)
                throw new WebException("Debe de especificar la Compania");
            String cliente = request.getParameter("cliente");
            if (cliente==null)
                throw new WebException("Debe de especificar el Cliente");
            
            String where = "cd.compania = '"+compania+"' AND cd.cliente = '"+cliente+"'";
            
            ClienteDireccionesCollection clienteDireccionesCollection = new ClienteDireccionesCollection();
            ArrayList direcciones = ds.collection(clienteDireccionesCollection, clienteDireccionesCollection.getSQL(where));

            try (PrintWriter out = response.getWriter()) {
                JSON.writeArrayOfObjects(out, direcciones);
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