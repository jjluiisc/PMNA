package mx.com.quezada.web.command.surtido;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.Numero;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import mx.com.quezada.web.bussines.ContenedorSurtidoBussines;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDAO;
import mx.com.quezada.web.to.MensajeTO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class GuardarObservacionesCSCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(GuardarObservacionesCSCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String usuario = request.getParameter("usuario");
            String compania = request.getParameter("compania");
            String flcontenedor = request.getParameter("flcontenedor");
            String campo = request.getParameter("campo");
            String observaciones = request.getParameter("observaciones");

            ContenedorSurtidoDAO contenedorSurtidoDAO = new ContenedorSurtidoDAO(compania, Numero.getIntFromString(flcontenedor));
            if (!ds.exists(contenedorSurtidoDAO))
                throw new WebException("No existe este Contenedor Surtido ["+contenedorSurtidoDAO+"].");

            ContenedorSurtidoBussines contenedorSurtidoBussines = new ContenedorSurtidoBussines();
            int flobservaciones = contenedorSurtidoBussines.guardarObservaciones(ds, contenedorSurtidoDAO, usuario, campo, observaciones);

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
