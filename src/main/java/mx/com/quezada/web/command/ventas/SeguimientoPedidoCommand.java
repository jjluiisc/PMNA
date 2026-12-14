package mx.com.quezada.web.command.ventas;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.Numero;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import mx.com.quezada.web.dao.entity.PedidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import org.apache.log4j.Logger;

/**
 *
 * @author joelbecerramiranda
 */
public class SeguimientoPedidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(SeguimientoPedidoCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String pedido = request.getParameter("pedido");

            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.compania = compania;
            pedidoDAO.flpedido = Numero.getIntFromString(pedido);
            if (!ds.exists(pedidoDAO))
                throw new WebException("Este Pedido ["+pedidoDAO+"] no existe.");

            ArrayList bitacora = ds.select(new PedidoBitacoraDAO(), pedidoDAO.getWhere());

            try (PrintWriter out = response.getWriter()) {
                JSON.writeArrayOfObjects(out, bitacora);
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
