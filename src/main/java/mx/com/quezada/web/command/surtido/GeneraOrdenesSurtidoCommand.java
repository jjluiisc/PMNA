package mx.com.quezada.web.command.surtido;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import java.sql.Connection;
import java.util.ArrayList;
import mx.com.quezada.web.bussines.GeneraOrdenesSurtido;
import mx.com.quezada.web.dao.engine.DatabaseDataSource;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class GeneraOrdenesSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(GeneraOrdenesSurtidoCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String registros = request.getParameter("registros");
            String equipo = request.getParameter("equipo");

            ArrayList surtidos = null;

            log.debug("Conectando ASPEL ...");
            log.debug("Conectando a base de datos ["+compania+"] ... ");
            DatabaseDataSource databaseDataSource = new DatabaseDataSource(compania);
            Connection connection = databaseDataSource.getConnection();
            DatabaseServices dsA = new DatabaseServices(connection);

            //
            // Genera Ordenes Surtido
            //
            ds.beginTransaction();

            try {
                GeneraOrdenesSurtido generator = new GeneraOrdenesSurtido();
                generator.setDatabaseServices(ds, dsA);
                generator.genera(registros, usuario, equipo);
                surtidos = generator.getSurtidos();

                ds.commit();
            } catch(Exception e) {
                ds.rollback();
                log.error(e.getMessage(), e);
                throw e;
            } finally {
                log.debug("Cierro Conexion ASPEL ...");
                connection.close();
            }

            try (PrintWriter out = response.getWriter()) {
                JSON.writeArrayOfObjects(out, surtidos);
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