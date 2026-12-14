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
import javax.servlet.http.HttpSession;
import mx.com.quezada.web.bussines.PedidoBussines;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.to.UsuarioTO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class ValidarPedidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ValidarPedidoCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String usuario = request.getParameter("usuario");
            String flpedido = request.getParameter("flpedido");

            HttpSession sesion = request.getSession();

            UsuarioTO usuarioTO = (UsuarioTO)sesion.getAttribute("usuario");
            if (usuarioTO==null)
                throw new WebException("No hay sesion del usuario.");

            PedidoDAO pedidoDAO = new PedidoDAO(usuarioTO.compania, Numero.getIntFromString(flpedido));
            if (!ds.exists(pedidoDAO))
                throw new WebException("No existe este Pedido ["+pedidoDAO+"].");

            ArrayList<MensajeTO> mensajes;
            
            try {
                ds.beginTransaction();

                PedidoBussines pedidoBussines = new PedidoBussines();
                mensajes = pedidoBussines.validarPedido(ds, pedidoDAO, usuario);

                ds.commit();
            } catch(Exception e) {
                ds.rollback();

                log.error(e.getMessage(), e);
                throw e;
            }

            try (PrintWriter out = response.getWriter()) {
                out.write("{");
                out.write("\"mensajes\": ");
                JSON.writeArrayOfObjects(out, mensajes);
                out.write(", \"pedido\": ");
                JSON.writeObject(out, pedidoDAO);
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
