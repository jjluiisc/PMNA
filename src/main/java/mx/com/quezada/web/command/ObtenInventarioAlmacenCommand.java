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
import mx.com.quezada.web.to.InventarioAlmacenResponse;
import org.apache.log4j.Logger;

public class ObtenInventarioAlmacenCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ObtenInventarioAlmacenCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String usuario = request.getParameter("usuario");
            String compania = request.getParameter("compania");
            String almacen = request.getParameter("almacen");

            InventarioAlmacenResponse inventario = new InventarioAlmacenResponse();

            //
            // Obten Inventario
            //
            try {
                InventarioBussines business = new InventarioBussines();
                business.setDatabaseServices(ds);
                inventario = business.obtenInventarioAlmacen(usuario, compania, almacen);
            } catch(Exception e) {
                log.error(e.getMessage(), e);
                throw e;
            }

            try (PrintWriter out = response.getWriter()) {
                out.write("{\"almacen\": ");
                JSON.writeObject(out, inventario.almacenDAO);
                out.write(", \"inventario\": ");
                JSON.writeObject(out, inventario.inventarioDAO);
                out.write(", \"ubicaciones\": ");
                JSON.writeArrayOfObjects(out, inventario.ubicaciones);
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