package mx.com.quezada.web.command.ventas;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.Numero;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import mx.com.quezada.web.bussines.PedidoBussines;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.to.MensajeTO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class GuardarObservacionesCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(GuardarObservacionesCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String usuario = request.getParameter("usuario");
            String compania = request.getParameter("compania");
            String flpedido = request.getParameter("flpedido");
            String campo = request.getParameter("campo");
            String observaciones = request.getParameter("observaciones");

            PedidoDAO pedidoDAO = new PedidoDAO(compania, Numero.getIntFromString(flpedido));
            if (!ds.exists(pedidoDAO))
                throw new WebException("No existe este Pedido ["+pedidoDAO+"].");

            PedidoBussines pedidoBussines = new PedidoBussines();
            int flobservaciones = pedidoBussines.guardarObservaciones(ds, pedidoDAO, usuario, campo, observaciones);

            MensajeTO mensajeTO = new MensajeTO();
            mensajeTO.msg = "OK";
            mensajeTO.wrn = String.valueOf(flobservaciones);

            try (PrintWriter out = response.getWriter()) {
                JSON.writeObject(out, mensajeTO);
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
