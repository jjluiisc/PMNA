package mx.com.quezada.web.command.surtido;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import java.util.Date;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class CambiaContenedorSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(CambiaContenedorSurtidoCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String foliocontenedor = request.getParameter("foliocontenedor");
            String foliocontenedor2 = request.getParameter("foliocontenedor2");

            //
            //
            //
            ContenedorSurtidoDAO contenedorSurtidoDAO = new ContenedorSurtidoDAO();
            contenedorSurtidoDAO.compania = compania;
            contenedorSurtidoDAO.flcontenedor = Numero.getIntFromString(foliocontenedor);
            if (!ds.exists(contenedorSurtidoDAO))
                throw new WebException("No existe este Contenedor Surtido ["+contenedorSurtidoDAO+"].");

            ContenedorSurtidoDAO contenedorSurtidoDAO2 = new ContenedorSurtidoDAO();
            contenedorSurtidoDAO2.compania = compania;
            contenedorSurtidoDAO2.flcontenedor = Numero.getIntFromString(foliocontenedor2);
            if (!ds.exists(contenedorSurtidoDAO2))
                throw new WebException("No existe este Contenedor Surtido ["+contenedorSurtidoDAO2+"].");

            int orden = contenedorSurtidoDAO.florden;
            int orden2 = contenedorSurtidoDAO2.florden;

            try {
                ds.beginTransaction();

                contenedorSurtidoDAO.florden = orden2;
                ds.update(contenedorSurtidoDAO, new String[] {"florden"});

                contenedorSurtidoDAO2.florden = orden;
                ds.update(contenedorSurtidoDAO2, new String[] {"florden"});

                //
                // Bitacora
                //
                ContenedorSurtidoBitacoraDAO contenedorSurtidoBitacoraDAO = new ContenedorSurtidoBitacoraDAO();
                Reflector.copyAllFields(contenedorSurtidoDAO, contenedorSurtidoBitacoraDAO);
                contenedorSurtidoBitacoraDAO.id = null;
                contenedorSurtidoBitacoraDAO.fechabitacora = new Date();
                contenedorSurtidoBitacoraDAO.usuario = usuario;
                contenedorSurtidoBitacoraDAO.status = Constantes.ESTADO_CAMBIO_ORDEN;

                ds.insert(contenedorSurtidoBitacoraDAO);

                ContenedorSurtidoBitacoraDAO contenedorSurtidoBitacoraDAO2 = new ContenedorSurtidoBitacoraDAO();
                Reflector.copyAllFields(contenedorSurtidoDAO2, contenedorSurtidoBitacoraDAO2);
                contenedorSurtidoBitacoraDAO2.id = null;
                contenedorSurtidoBitacoraDAO2.fechabitacora = new Date();
                contenedorSurtidoBitacoraDAO2.usuario = usuario;
                contenedorSurtidoBitacoraDAO2.status = Constantes.ESTADO_CAMBIO_ORDEN;

                ds.insert(contenedorSurtidoBitacoraDAO2);

                //
                //
                //
                ds.commit();
            } catch(Exception e) {
                ds.rollback();

                throw e;
            }
            //
            //
            //

            MensajeTO mensajeTO = new MensajeTO();
            mensajeTO.msg = "OK";

            PrintWriter out = response.getWriter();
            JSON.writeObject(out, mensajeTO);
            out.close();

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