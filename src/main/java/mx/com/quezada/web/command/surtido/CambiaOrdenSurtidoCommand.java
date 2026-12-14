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
import mx.com.quezada.web.dao.entity.OrdenSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class CambiaOrdenSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(CambiaOrdenSurtidoCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String foliosurtido = request.getParameter("foliosurtido");
            String foliosurtido2 = request.getParameter("foliosurtido2");

            //
            //
            //
            OrdenSurtidoDAO ordenSurtidoDAO = new OrdenSurtidoDAO();
            ordenSurtidoDAO.compania = compania;
            ordenSurtidoDAO.flsurtido = Numero.getIntFromString(foliosurtido);
            if (!ds.exists(ordenSurtidoDAO))
                throw new WebException("No existe esta Orden de Surtido ["+ordenSurtidoDAO+"].");

            OrdenSurtidoDAO ordenSurtidoDAO2 = new OrdenSurtidoDAO();
            ordenSurtidoDAO2.compania = compania;
            ordenSurtidoDAO2.flsurtido = Numero.getIntFromString(foliosurtido2);
            if (!ds.exists(ordenSurtidoDAO2))
                throw new WebException("No existe esta Orden de Surtido ["+ordenSurtidoDAO2+"].");

            int orden = ordenSurtidoDAO.florden;
            int orden2 = ordenSurtidoDAO2.florden;

            try {
                ds.beginTransaction();

                ordenSurtidoDAO.florden = orden2;
                ds.update(ordenSurtidoDAO, new String[] {"florden"});

                ordenSurtidoDAO2.florden = orden;
                ds.update(ordenSurtidoDAO2, new String[] {"florden"});

                //
                // Bitacora
                //
                OrdenSurtidoBitacoraDAO ordenSurtidoBitacoraDAO = new OrdenSurtidoBitacoraDAO();
                Reflector.copyAllFields(ordenSurtidoDAO, ordenSurtidoBitacoraDAO);
                ordenSurtidoBitacoraDAO.id = null;
                ordenSurtidoBitacoraDAO.fechabitacora = new Date();
                ordenSurtidoBitacoraDAO.usuario = usuario;
                ordenSurtidoBitacoraDAO.status = Constantes.ESTADO_CAMBIO_ORDEN;

                ds.insert(ordenSurtidoBitacoraDAO);

                OrdenSurtidoBitacoraDAO ordenSurtidoBitacoraDAO2 = new OrdenSurtidoBitacoraDAO();
                Reflector.copyAllFields(ordenSurtidoDAO2, ordenSurtidoBitacoraDAO2);
                ordenSurtidoBitacoraDAO2.id = null;
                ordenSurtidoBitacoraDAO2.fechabitacora = new Date();
                ordenSurtidoBitacoraDAO2.usuario = usuario;
                ordenSurtidoBitacoraDAO2.status = Constantes.ESTADO_CAMBIO_ORDEN;

                ds.insert(ordenSurtidoBitacoraDAO2);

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