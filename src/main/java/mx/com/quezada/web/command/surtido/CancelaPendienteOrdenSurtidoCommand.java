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
import mx.com.quezada.web.dao.entity.PedidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.dao.entity.PedidoDetalleDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class CancelaPendienteOrdenSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(CancelaPendienteOrdenSurtidoCommand.class.getName());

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

            //if (ordenSurtidoDAO.status.compareTo(Constantes.ESTADO_PENDIENTE)!=0)
            //    throw new WebException("Esta Orden Surtido ["+ordenSurtidoDAO+"] no esta Pendiente, su estado es ["+ordenSurtidoDAO.status+"].");

            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.compania = ordenSurtidoDAO.compania;
            pedidoDAO.flpedido = ordenSurtidoDAO.flpedido;
            if (!ds.exists(pedidoDAO))
                throw new WebException("No existe este Pedido ["+pedidoDAO+"]");

            try {
                ds.beginTransaction();

                ordenSurtidoDAO.status = Constantes.ESTADO_CANCELADO;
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
                ordenSurtidoBitacoraDAO.status = Constantes.ESTADO_CANCELADO;

                ds.insert(ordenSurtidoBitacoraDAO);

                //
                // Se coloca ESTADO_FINALIZADO al Pedido cuando todas las Ordenes de Surtido del Pedido estan Canceladas
                //
                int os = ds.count(ordenSurtidoDAO, ordenSurtidoDAO.getWherePedido());
                int osp = ds.count(ordenSurtidoDAO, ordenSurtidoDAO.getWherePedido()+" AND status = '"+Constantes.ESTADO_CANCELADO+"'");

                if (os==osp) {
                    pedidoDAO.status = Constantes.ESTADO_FINALIZADO;
                    ds.update(pedidoDAO, new String[] {"status"});

                    PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
                    Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
                    pedidoBitacoraDAO.status = Constantes.ESTADO_FINALIZADO;
                    pedidoBitacoraDAO.fechabitacora = new Date();
                    pedidoBitacoraDAO.usuario = usuario;

                    ds.update(pedidoBitacoraDAO);

                    pedidoBitacoraDAO.status = Constantes.ESTADO_VALIDACION_VALIDADO;
                    pedidoBitacoraDAO.fechabitacora = new Date();
                    pedidoBitacoraDAO.usuario = usuario;

                    ds.update(pedidoBitacoraDAO);

                    // Borro la bitacora del siguiente estado, para que el regreso al estado ESTADO_FINALIZADO sea coherente
                    pedidoBitacoraDAO.status = Constantes.ESTADO_PORSURTIR;
                    ds.delete(pedidoBitacoraDAO);
                }
                //
                //
                //

                //regreso el pedido a status PE
                PedidoDAO pedidoDAO1 = new PedidoDAO();
                pedidoDAO1.compania = ordenSurtidoDAO.compania;
                pedidoDAO1.flpedido = ordenSurtidoDAO.flpedido;
                
                pedidoDAO1.status = Constantes.ESTADO_PENDIENTE;
                pedidoDAO1.femodificacion = new Date();
                pedidoDAO1.validacion = Constantes.ESTADO_VALIDACION_PENDIENTE;
                ds.update(pedidoDAO1, new String[] {"status", "femodificacion", "validacion"});

                PedidoBitacoraDAO pedidoBitacoraDAO1 = new PedidoBitacoraDAO();
                Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO1);
                pedidoBitacoraDAO1.status = Constantes.ESTADO_PENDIENTE;
                pedidoBitacoraDAO1.fechabitacora = new Date();
                pedidoBitacoraDAO1.usuario = usuario;

                ds.update(pedidoBitacoraDAO1);

                // Borro la bitacora del siguiente estado, para que el regreso al estado ESTADO_PENDIENTE sea coherente
                pedidoBitacoraDAO1.status = Constantes.ESTADO_VALIDACION_VALIDADO;
                ds.delete(pedidoBitacoraDAO1);
                pedidoBitacoraDAO1.status = Constantes.ESTADO_FINALIZADO;
                ds.delete(pedidoBitacoraDAO1);

                // Regresa las Existencias Reservadas
                //reservaExistencias(ds, pedidoDAO, -1.0);
                double signo = -1.0;
                
                ArrayList<PedidoDetalleDAO> detalles = ds.select(new PedidoDetalleDAO(), pedidoDAO1.getWhere());
                for(PedidoDetalleDAO pedidoDetalleDAO : detalles) {
                    ProductoDAO productoDAO = new ProductoDAO(pedidoDetalleDAO.compania, pedidoDetalleDAO.codigo);
                    if (ds.exists(productoDAO)) {
                        double reservada = pedidoDetalleDAO.cantidad * signo;
                        productoDAO.reservada += reservada;
                        productoDAO.modificacion = new Date();

                        ds.update(productoDAO, new String[] {"reservada", "modificacion"});
                    }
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