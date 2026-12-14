package mx.com.quezada.web.command.surtido;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import java.util.ArrayList;
import mx.com.quezada.web.bussines.GeneraContenedoresSurtido;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class GeneraContenedoresSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(GeneraContenedoresSurtidoCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String registros = request.getParameter("registros");
            String equipo = request.getParameter("equipo");

            ArrayList contenedores = null;

            //
            // Genera Conenedores Surtido
            //
            ds.beginTransaction();

            try {
                GeneraContenedoresSurtido generator = new GeneraContenedoresSurtido();
                generator.setDatabaseServices(ds);
                generator.genera(registros, usuario, equipo);
                contenedores = generator.getContenedores();

                ds.commit();
            } catch(Exception e) {
                ds.rollback();
                log.error(e.getMessage(), e);
                throw e;
            }

            try (PrintWriter out = response.getWriter()) {
                JSON.writeArrayOfObjects(out, contenedores);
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