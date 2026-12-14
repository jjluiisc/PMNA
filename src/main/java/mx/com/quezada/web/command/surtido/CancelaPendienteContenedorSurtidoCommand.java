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
import mx.com.quezada.web.dao.entity.OrdenSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDAO;
import mx.com.quezada.web.dao.entity.PedidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class CancelaPendienteContenedorSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(CancelaPendienteContenedorSurtidoCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String foliocontenedor = request.getParameter("foliocontenedor");
            String usuario = request.getParameter("usuario");

            //
            //
            //
            ContenedorSurtidoDAO contenedorSurtidoDAO = new ContenedorSurtidoDAO();
            contenedorSurtidoDAO.compania = compania;
            contenedorSurtidoDAO.flcontenedor = Numero.getIntFromString(foliocontenedor);
            if (!ds.exists(contenedorSurtidoDAO))
                throw new WebException("No existe este Contenedor urtido ["+foliocontenedor+"].");

            if (contenedorSurtidoDAO.compania.compareTo(compania)!=0)
                throw new WebException("Esta Orden Surtido ["+contenedorSurtidoDAO+"] no es de esta Sucursal ["+compania+"].");

            if (contenedorSurtidoDAO.status.compareTo(Constantes.ESTADO_PENDIENTE)!=0)
                throw new WebException("Esta Orden Surtido ["+contenedorSurtidoDAO+"] no esta Pendiente, su estado es ["+contenedorSurtidoDAO.status+"].");

            OrdenSurtidoDAO ordenSurtidoDAO = new OrdenSurtidoDAO();
            ordenSurtidoDAO.compania = contenedorSurtidoDAO.compania;
            ordenSurtidoDAO.flsurtido = contenedorSurtidoDAO.flsurtido;
            if (!ds.exists(ordenSurtidoDAO))
                throw new WebException("No existe esta Orden de Surtido ["+ordenSurtidoDAO+"]");
                        
            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.compania = contenedorSurtidoDAO.compania;
            pedidoDAO.flpedido = contenedorSurtidoDAO.flpedido;
            if (!ds.exists(pedidoDAO))
                throw new WebException("No existe este Pedido ["+pedidoDAO+"]");

            try {
                ds.beginTransaction();

                contenedorSurtidoDAO.status = Constantes.ESTADO_CANCELADO;
                contenedorSurtidoDAO.fechastatus = new Date();
                ds.update(contenedorSurtidoDAO, new String[] {"status", "fechastatus"});

                //
                // Bitacora
                //
                ContenedorSurtidoBitacoraDAO contenedorSurtidoBitacoraDAO = new ContenedorSurtidoBitacoraDAO();
                Reflector.copyAllFields(contenedorSurtidoDAO, contenedorSurtidoBitacoraDAO);
                contenedorSurtidoBitacoraDAO.id = null;
                contenedorSurtidoBitacoraDAO.fechabitacora = new Date();
                contenedorSurtidoBitacoraDAO.usuario = usuario;
                contenedorSurtidoBitacoraDAO.status = Constantes.ESTADO_CANCELADO;

                ds.insert(contenedorSurtidoBitacoraDAO);
                
                //
                // Se coloca ESTADO_TERMINADO_SURTIR en la Orden de Surtido
                //
                ordenSurtidoDAO.status = Constantes.ESTADO_TERMINADO_SURTIR;
                ordenSurtidoDAO.fechastatus = new Date();
                ds.update(ordenSurtidoDAO, new String[] {"status", "fechastatus"});
                
                //
                // Bitacora
                //
                OrdenSurtidoBitacoraDAO ordenSurtidoBitacoraDAO = new OrdenSurtidoBitacoraDAO();
                Reflector.copyAllFields(ordenSurtidoDAO, ordenSurtidoBitacoraDAO);
                ordenSurtidoBitacoraDAO.id = null;
                ordenSurtidoBitacoraDAO.fechabitacora = new Date();
                ordenSurtidoBitacoraDAO.usuario = usuario;
                ordenSurtidoBitacoraDAO.status = Constantes.ESTADO_TERMINADO_SURTIR;

                ds.insert(ordenSurtidoBitacoraDAO);                
                
                //
                // Se coloca ESTADO_TERMINADO_SURTIR al Pedido cuando todas las Ordenes de Surtido del Pedido estan Canceladas
                //
                int os = ds.count(contenedorSurtidoDAO, contenedorSurtidoDAO.getWherePedido());
                int osp = ds.count(contenedorSurtidoDAO, contenedorSurtidoDAO.getWherePedido()+" AND status = '"+Constantes.ESTADO_CANCELADO+"'");

                if (os==osp) {
                    pedidoDAO.status = Constantes.ESTADO_TERMINADO_SURTIR;
                    ds.update(pedidoDAO, new String[] {"status"});

                    PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
                    Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
                    pedidoBitacoraDAO.status = Constantes.ESTADO_TERMINADO_SURTIR;
                    pedidoBitacoraDAO.fechabitacora = new Date();
                    pedidoBitacoraDAO.usuario = usuario;

                    ds.update(pedidoBitacoraDAO);

                    // Borro la bitacora del siguiente estado, para que el regreso al estado ESTADO_FINALIZADO sea coherente
                    pedidoBitacoraDAO.status = Constantes.ESTADO_PORVERIFICAR;
                    ds.delete(pedidoBitacoraDAO);
                }
                //
                //
                //

                ds.commit();
            } catch(Exception e) {
                ds.rollback();

                throw e;
            }

            MensajeTO mensajeTO = new MensajeTO();
            mensajeTO.msg = "OK";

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