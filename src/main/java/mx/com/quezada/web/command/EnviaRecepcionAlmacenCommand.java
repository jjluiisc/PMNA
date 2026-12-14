package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import mx.com.quezada.web.bussines.RecepcionBussines;
import mx.com.quezada.web.to.EnviaRecepcionAlmacenResponse;
import org.apache.log4j.Logger;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class EnviaRecepcionAlmacenCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(EnviaRecepcionAlmacenCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String usuario = request.getParameter("usuario");
            String compania = request.getParameter("compania");
            String documento = request.getParameter("documento");
            String json = request.getParameter("json");

            log.debug(json);
            JSONObject jsonObject = (JSONObject)JSONValue.parse(json);

            ds.beginTransaction();

            EnviaRecepcionAlmacenResponse enviaResponse = new EnviaRecepcionAlmacenResponse();

            //
            // Obten Rutas
            //
            try {
                RecepcionBussines business = new RecepcionBussines();
                business.setDatabaseServices(ds);
                enviaResponse = business.enviaRecepcionAlmacen(usuario, compania, documento, jsonObject);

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