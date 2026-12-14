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
import java.util.ArrayList;
import java.util.Date;
import mx.com.quezada.web.dao.entity.OrdenSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDetalleCajaDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDetalleDAO;
import mx.com.quezada.web.dao.entity.PedidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.dao.entity.PedidoDetalleDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class CancelaTerminoOrdenSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(CancelaTerminoOrdenSurtidoCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String foliosurtido = request.getParameter("foliosurtido");
            String usuario = request.getParameter("usuario");

            //
            //
            //
            OrdenSurtidoDAO ordenSurtidoDAO = new OrdenSurtidoDAO();
            ordenSurtidoDAO.compania = compania;
            ordenSurtidoDAO.flsurtido = Numero.getIntFromString(foliosurtido);
            if (!ds.exists(ordenSurtidoDAO))
                throw new WebException("No existe esta Orden de Surtido ["+foliosurtido+"].");

            if (ordenSurtidoDAO.compania.compareTo(compania)!=0)
                throw new WebException("Esta Orden Surtido ["+ordenSurtidoDAO+"] no es de esta Sucursal ["+compania+"].");

            if (ordenSurtidoDAO.status.compareTo(Constantes.ESTADO_TERMINADO_SURTIR)!=0)
                throw new WebException("Esta Orden Surtido ["+ordenSurtidoDAO+"] no esta Terminado de Surtir, su estado es ["+ordenSurtidoDAO.status+"].");

            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.compania = ordenSurtidoDAO.compania;
            pedidoDAO.flpedido = ordenSurtidoDAO.flpedido;
            if (!ds.exists(pedidoDAO))
                throw new WebException("No existe este Pedido ["+pedidoDAO+"]");

            try {
                ds.beginTransaction();

                ds.updateNULL(ordenSurtidoDAO, "fechainicio");

                ordenSurtidoDAO.status = Constantes.ESTADO_PENDIENTE;
                ordenSurtidoDAO.fechastatus = new Date();
                ordenSurtidoDAO.surtidor = "";
                ds.update(ordenSurtidoDAO, new String[] {"status", "fechastatus", "surtidor"});

                //
                // Bitacora
                //
                OrdenSurtidoBitacoraDAO ordenSurtidoBitacoraDAO = new OrdenSurtidoBitacoraDAO();
                Reflector.copyAllFields(ordenSurtidoDAO, ordenSurtidoBitacoraDAO);
                ordenSurtidoBitacoraDAO.id = null;
                ordenSurtidoBitacoraDAO.fechabitacora = new Date();
                ordenSurtidoBitacoraDAO.usuario = usuario;
                ordenSurtidoBitacoraDAO.status = Constantes.ESTADO_PENDIENTE;

                ds.insert(ordenSurtidoBitacoraDAO);

                //
                // Detalles
                //
                ArrayList detalles = ds.select(new OrdenSurtidoDetalleDAO(), ordenSurtidoDAO.getWhere());
                for (Object object : detalles) {
                    OrdenSurtidoDetalleDAO ordenSurtidoDetalleDAO = (OrdenSurtidoDetalleDAO)object;
                    if (ordenSurtidoDetalleDAO.surtidas==0.0)
                        continue;

                    PedidoDetalleDAO pedidoDetalleDAO = new PedidoDetalleDAO();
                    pedidoDetalleDAO.compania = pedidoDAO.compania;
                    pedidoDetalleDAO.flpedido = pedidoDAO.flpedido;
                    pedidoDetalleDAO.codigo = ordenSurtidoDetalleDAO.codigo;

                    if (!ds.exists(pedidoDetalleDAO))
                        throw new WebException("No existe este Detalle de Pedido ["+pedidoDetalleDAO+"].");

                    pedidoDetalleDAO.surtidas -= ordenSurtidoDetalleDAO.surtidas;
                    ds.update(pedidoDetalleDAO, new String[] {"surtidas"});

                    ordenSurtidoDetalleDAO.surtidas = 0.0;
                    ds.update(ordenSurtidoDetalleDAO, new String[] {"surtidas"}, ordenSurtidoDAO.getWhere());
                }

                //
                // Detalles Cajas
                //
                OrdenSurtidoDetalleCajaDAO ordenSurtidoDetalleCajaDAO = new OrdenSurtidoDetalleCajaDAO();
                ds.delete(ordenSurtidoDetalleCajaDAO, ordenSurtidoDAO.getWhere());

                // Piezas Surtidas
                ordenSurtidoDAO.surtidas = 0.0;
                ds.update(ordenSurtidoDAO, new String[] {"surtidas"});

                //
                // Se coloca ESTADO_PORSURTIR al Pedido cuando todas las Ordenes de Surtido del Pedido regresan a Pendiente o estan Canceladas
                //
                int os = ds.count(ordenSurtidoDAO, ordenSurtidoDAO.getWherePedido());
                int osp = ds.count(ordenSurtidoDAO, ordenSurtidoDAO.getWherePedido()+" AND status IN ('"+Constantes.ESTADO_PENDIENTE+"','"+Constantes.ESTADO_CANCELADO+"')");

                if (os==osp) {
                    pedidoDAO.status = Constantes.ESTADO_PORSURTIR;
                    pedidoDAO.femodificacion = new Date();
                    ds.update(pedidoDAO, new String[] {"status", "femodificacion"});

                    PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
                    Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
                    pedidoBitacoraDAO.status = Constantes.ESTADO_PORSURTIR;
                    pedidoBitacoraDAO.fechabitacora = new Date();
                    pedidoBitacoraDAO.usuario = usuario;

                    ds.update(pedidoBitacoraDAO);

                    // Borro la bitacora del siguiente estado, para que el regreso al estado ESTADO_PORSURTIR sea coherente
                    pedidoBitacoraDAO.status = Constantes.ESTADO_TERMINADO_SURTIR;
                    ds.delete(pedidoBitacoraDAO);
                    // Borro la bitacora del siguiente estado, para que el regreso al estado ESTADO_PORSURTIR sea coherente
                    pedidoBitacoraDAO.status = Constantes.ESTADO_SURTIDO;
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