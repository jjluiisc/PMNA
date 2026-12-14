package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import mx.com.quezada.web.bussines.InventarioBussines;
import mx.com.quezada.web.to.EnviaInventarioAlmacenResponse;
import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class EnviaInventarioAlmacenCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(EnviaInventarioAlmacenCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String usuario = request.getParameter("usuario");
            String compania = request.getParameter("compania");
            String json = request.getParameter("json");

            log.debug(json);
            JSONObject jsonObject = (JSONObject)JSONValue.parse(json);

            ds.beginTransaction();

            EnviaInventarioAlmacenResponse enviaResponse = new EnviaInventarioAlmacenResponse();

            //
            // Obten Rutas
            //
            try {
                InventarioBussines business = new InventarioBussines();
                business.setDatabaseServices(ds);
                enviaResponse = business.enviaInventarioAlmacen(usuario, compania, jsonObject);

                ds.commit();
            } catch(Exception e) {
                ds.rollback();
                log.error(e.getMessage(), e);
                throw e;
            }

            try (PrintWriter out = response.getWriter()) {
                out.write("{\"respuesta\": ");
                JSON.writeObject(out, enviaResponse);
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