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
public class ReordenaContenedoresSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ReordenaContenedoresSurtidoCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String orden = request.getParameter("orden");
            String folios = request.getParameter("folios");

            //
            //
            //
            String[] tokensOrden = orden.split(",");
            String[] tokensFolios = folios.split(",");

            if (tokensOrden.length!=tokensFolios.length)
                throw new WebException("La longitud del Orden ["+tokensOrden.length+"] no es la misa de los Folios ["+tokensFolios.length+"].");

            try {
                ds.beginTransaction();

                for(int indx=0; indx<tokensFolios.length; indx++) {
                    ContenedorSurtidoDAO contenedorSurtidoDAO = new ContenedorSurtidoDAO();
                    contenedorSurtidoDAO.compania = compania;
                    contenedorSurtidoDAO.flcontenedor = Numero.getIntFromString(tokensFolios[indx]);
                    if (!ds.exists(contenedorSurtidoDAO))
                        throw new WebException("No existe esta Orden de Surtido ["+tokensFolios[indx]+"].");

                    contenedorSurtidoDAO.florden = Numero.getIntFromString(tokensOrden[indx]);
                    ds.update(contenedorSurtidoDAO, new String[] {"florden"});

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
                }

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