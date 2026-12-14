package mx.com.quezada.web.command.ventas;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.Numero;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Date;
import mx.com.quezada.web.bussines.SubePedidoGenera;
import mx.com.quezada.web.dao.engine.DatabaseDataSource;
import mx.com.quezada.web.dao.entity.SubePedidoDAO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class GeneraSubePedidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(GeneraSubePedidoCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String flsubepedido = request.getParameter("flsubepedido");

            SubePedidoDAO subePedidoDAO = new SubePedidoDAO(compania, Numero.getIntFromString(flsubepedido));
            if (!ds.exists(subePedidoDAO))
                throw new WebException("Este SubePedido no existe ["+subePedidoDAO+"]");

            if (subePedidoDAO.status.compareTo("VA")!=0)
                throw new WebException("Este SubePedido no esta Validado ["+subePedidoDAO+"]");

            ArrayList pedidos = null;

            log.debug("Conectando ASPEL ...");
            DatabaseDataSource databaseDataSource = new DatabaseDataSource(compania);
            Connection connection = databaseDataSource.getConnection();
            DatabaseServices dsA = new DatabaseServices(connection);

            //
            // Sube a ASPEL
            //
            ds.beginTransaction();

            try {
                SubePedidoGenera generator = new SubePedidoGenera();
                generator.setDatabaseServices(ds, dsA);
                generator.genera(subePedidoDAO, usuario);
                pedidos = generator.getPedidos();

                subePedidoDAO.status = "PR";
                subePedidoDAO.fechaproceso = new Date();
                ds.update(subePedidoDAO, new String[]{"status", "fechaproceso"});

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
                JSON.writeArrayOfObjects(out, pedidos);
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