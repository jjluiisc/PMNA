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
import mx.com.quezada.web.bussines.entity.ClasePedido;
import mx.com.quezada.web.bussines.entity.SubePedidoCifras;
import mx.com.quezada.web.bussines.entity.SubePedidoInconsistencia;
import mx.com.quezada.web.bussines.entity.SubePedidoValidatorInterface;
import mx.com.quezada.web.dao.engine.DatabaseDataSource;
import mx.com.quezada.web.dao.entity.PrePedidoDAO;
import mx.com.quezada.web.dao.entity.SubePedidoDAO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class ValidaSubePedidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ValidaSubePedidoCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String flsubepedido = request.getParameter("flsubepedido");

            SubePedidoDAO subePedidoDAO = new SubePedidoDAO(compania, Numero.getIntFromString(flsubepedido));
            if (!ds.exists(subePedidoDAO))
                throw new WebException("Este SubePedido no existe ["+subePedidoDAO+"]");
            if (subePedidoDAO.status.compareTo("VA")==0)
                throw new WebException("Este SubePedido ["+subePedidoDAO+"] ya esta validado.");

            ClasePedido clasePedido = ClasePedido.valueOf(subePedidoDAO.clase);

            SubePedidoCifras cifras = null;
            ArrayList<SubePedidoInconsistencia> inconsistencias = null;
            ArrayList pedidos = null;

            log.debug("Conectando ASPEL ...");
            DatabaseDataSource databaseDataSource = new DatabaseDataSource(compania);
            Connection connection = databaseDataSource.getConnection();
            DatabaseServices dsA = new DatabaseServices(connection);

            //
            // Valida Pedidos
            //
            ds.beginTransaction();

            try {
                SubePedidoValidatorInterface validator = (SubePedidoValidatorInterface)
                        Class.forName("mx.com.quezada.web.bussines.SubePedidoValidator"+clasePedido.name()).newInstance();
                validator.setDatabaseServices(ds, dsA);
                validator.validate(subePedidoDAO);
                cifras = validator.getCifras();
                inconsistencias = validator.getInconsistencias();
                pedidos = validator.getPedidos();

                subePedidoDAO.status = "VA";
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
                out.write("{");
                out.write("\"inconsistencias\": ");
                JSON.writeArrayOfObjects(out, inconsistencias, new SubePedidoInconsistencia());
                out.write(", \"pedidos\": ");
                JSON.writeArrayOfObjects(out, pedidos, new PrePedidoDAO());
                out.write(", \"cifras\": ");
                JSON.writeObject(out, cifras);
                out.write("}");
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