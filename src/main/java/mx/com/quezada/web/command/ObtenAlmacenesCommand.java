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
import mx.com.quezada.web.bussines.AlmacenBusiness;
import mx.com.quezada.web.dao.entity.AlmacenDAO;
import org.apache.log4j.Logger;

public class ObtenAlmacenesCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ObtenAlmacenesCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String usuario = request.getParameter("usuario");
            String compania = request.getParameter("compania");
            String where = request.getParameter("where");
            String order = request.getParameter("order");
            String limit = request.getParameter("limit");

            ArrayList<AlmacenDAO> almacenes = new ArrayList<>();

            //
            // Obten Rutas
            //
            try {
                AlmacenBusiness business = new AlmacenBusiness();
                business.setDatabaseServices(ds);
                almacenes = business.obtenAlmacenes(usuario, compania, where, order, limit);
            } catch(Exception e) {
                log.error(e.getMessage(), e);
                throw e;
            }

            try (PrintWriter out = response.getWriter()) {
                out.write("{\"almacenes\": ");
                JSON.writeArrayOfObjects(out, almacenes);
                out.write("}");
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