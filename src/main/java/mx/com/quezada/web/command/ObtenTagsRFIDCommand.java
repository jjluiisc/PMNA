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
import mx.com.quezada.web.bussines.ImpresionEtiquetasBusiness;
import org.apache.log4j.Logger;
import org.json.simple.JSONArray;

public class ObtenTagsRFIDCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ObtenTagsRFIDCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String usuario = request.getParameter("usuario");
            String compania = request.getParameter("compania");
            String tags = request.getParameter("tags");
            String movimiento = request.getParameter("movimiento");
            String folio = request.getParameter("folio");

            ArrayList<String> paquetes = new ArrayList<>();

            //
            // Obten Paquetes
            //
            try {
                ImpresionEtiquetasBusiness business = new ImpresionEtiquetasBusiness();
                business.setDatabaseServices(ds);
                paquetes = business.obtenPaquetesTagsRFID(usuario, compania, tags, movimiento, Integer.parseInt(folio));
            } catch(Exception e) {
                log.error(e.getMessage(), e);
                throw e;
            }

            JSONArray jsonPaquetes = new JSONArray();
            for (String paquete : paquetes)
                jsonPaquetes.add(paquete);

            try (PrintWriter out = response.getWriter()) {
                out.write("{\"paquetes\": ");
                out.write(jsonPaquetes.toString());
                out.write("}");
                log.debug(jsonPaquetes.toString());
            }

        /*} catch(WebException e) {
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
            */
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