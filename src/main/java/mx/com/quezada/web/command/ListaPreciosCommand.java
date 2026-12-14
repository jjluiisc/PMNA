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
import mx.com.quezada.web.to.ListaPrecioTO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class ListaPreciosCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ListaPreciosCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String fecha = request.getParameter("fecha");
            if (fecha==null)
                throw new WebException("Debe de especificar la fecha");

            ArrayList listaprecios = ds.collection(new ListaPrecioTO(),
                    "SELECT * FROM ListaPrecio WHERE modificacion >= '"+fecha+"')");

            try (PrintWriter out = response.getWriter()) {
                JSON.writeArrayOfObjects(out, listaprecios, new ListaPrecioTO());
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