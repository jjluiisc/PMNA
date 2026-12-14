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
import mx.com.quezada.web.dao.entity.ContenedorSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDetalleDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDetalleDAO;
import mx.com.quezada.web.dao.entity.PedidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class CancelaTerminoContenedorSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(CancelaTerminoContenedorSurtidoCommand.class.getName());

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
                throw new WebException("No existe este Contenedor Surtido ["+foliocontenedor+"].");

            if (contenedorSurtidoDAO.compania.compareTo(compania)!=0)
                throw new WebException("Este Contenedor Surtido ["+contenedorSurtidoDAO+"] no es de esta Sucursal ["+compania+"].");

            if (contenedorSurtidoDAO.status.compareTo(Constantes.ESTADO_TERMINADO)!=0)
                throw new WebException("Esta Contenedor Surtido ["+contenedorSurtidoDAO+"] no esta Terminado, su estado es ["+contenedorSurtidoDAO.status+"].");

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

                ds.updateNULL(contenedorSurtidoDAO, "fechainicio");

                contenedorSurtidoDAO.status = Constantes.ESTADO_PENDIENTE;
                contenedorSurtidoDAO.fechastatus = new Date();
                contenedorSurtidoDAO.verificador = "";
                ds.update(contenedorSurtidoDAO, new String[] {"status", "fechastatus", "verificador"});

                //
                // Bitacora
                //
                ContenedorSurtidoBitacoraDAO contenedorSurtidoBitacoraDAO = new ContenedorSurtidoBitacoraDAO();
                Reflector.copyAllFields(contenedorSurtidoDAO, contenedorSurtidoBitacoraDAO);
                contenedorSurtidoBitacoraDAO.id = null;
                contenedorSurtidoBitacoraDAO.fechabitacora = new Date();
                contenedorSurtidoBitacoraDAO.usuario = usuario;
                contenedorSurtidoBitacoraDAO.status = Constantes.ESTADO_PENDIENTE;

                ds.insert(contenedorSurtidoBitacoraDAO);

                //
                // Detalles
                //
                // 1ro los borro porque es mejor generarlos nuevamente por la creacion de los splits 'split'
                ds.delete(new ContenedorSurtidoDetalleDAO(), contenedorSurtidoDAO.getWhere());
                // 2do los vuelvo a crear
                contenedorSurtidoDAO.surtidas = 0.0;
                contenedorSurtidoDAO.total = 0.0;
                contenedorSurtidoDAO.verificadas = 0.0;

                int fldcontenedor = 1;
                ArrayList<OrdenSurtidoDetalleDAO> detalles = ds.select(new OrdenSurtidoDetalleDAO(), ordenSurtidoDAO.getWhere());
                for(OrdenSurtidoDetalleDAO ordenSurtidoDetalleDAO : detalles) {
                    ContenedorSurtidoDetalleDAO contenedorSurtidoDetalleDAO = new ContenedorSurtidoDetalleDAO();
                    Reflector.copyAllFields(ordenSurtidoDetalleDAO, contenedorSurtidoDetalleDAO);

                    //
                    // Solo Detalles de Surtido con Surtidas
                    //
                    if (ordenSurtidoDetalleDAO.surtidas==0.0)
                        continue;

                    // Verificamos la cantidad surtida
                    contenedorSurtidoDetalleDAO.surtidas = ordenSurtidoDetalleDAO.surtidas;

                    //
                    // Solo Detalles de Surtido con Piezas Positivas
                    //
                    if (contenedorSurtidoDetalleDAO.surtidas<=0.0)
                        continue;

                    contenedorSurtidoDetalleDAO.flcontenedor = contenedorSurtidoDAO.flcontenedor;
                    contenedorSurtidoDetalleDAO.fldcontenedor = fldcontenedor++;
                    contenedorSurtidoDetalleDAO.status = "PE";
                    contenedorSurtidoDetalleDAO.verificadas = 0.0;
                    contenedorSurtidoDetalleDAO.total = Numero.redondea(contenedorSurtidoDetalleDAO.surtidas * contenedorSurtidoDetalleDAO.precio);

                    ds.insert(contenedorSurtidoDetalleDAO);

                    contenedorSurtidoDAO.surtidas += contenedorSurtidoDetalleDAO.surtidas;
                    contenedorSurtidoDAO.total += contenedorSurtidoDetalleDAO.total;
                }

                ds.update(contenedorSurtidoDAO, new String[] {"surtidas", "total", "verificadas"});

                //
                // Se coloca ESTADO_PORVERIFICAR al Pedido cuando todos los Contenedores de Surtido del Pedido regresan a Pendiente o estan Canceladas
                //
                int os = ds.count(contenedorSurtidoDAO, contenedorSurtidoDAO.getWherePedido());
                int osp = ds.count(contenedorSurtidoDAO, contenedorSurtidoDAO.getWherePedido()+" AND status IN ('"+Constantes.ESTADO_PENDIENTE+"','"+Constantes.ESTADO_CANCELADO+"')");

                if (os==osp) {
                    pedidoDAO.status = Constantes.ESTADO_PORVERIFICAR;
                    pedidoDAO.femodificacion = new Date();
                    ds.update(pedidoDAO, new String[] {"status", "femodificacion"});

                    PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
                    Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
                    pedidoBitacoraDAO.status = Constantes.ESTADO_PORVERIFICAR;
                    pedidoBitacoraDAO.fechabitacora = new Date();
                    pedidoBitacoraDAO.usuario = usuario;

                    ds.update(pedidoBitacoraDAO);

                    // Borro la bitacora del siguiente estado, para que el regreso al estado ESTADO_PORVERIFICAR sea coherente
                    pedidoBitacoraDAO.status = Constantes.ESTADO_TERMINADO;
                    ds.delete(pedidoBitacoraDAO);
                    // Borro la bitacora del siguiente estado, para que el regreso al estado ESTADO_PORVERIFICAR sea coherente
                    pedidoBitacoraDAO.status = Constantes.ESTADO_VERIFICANDO;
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