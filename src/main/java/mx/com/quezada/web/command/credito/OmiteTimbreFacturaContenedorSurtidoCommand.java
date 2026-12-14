package mx.com.quezada.web.command.credito;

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
import mx.com.quezada.web.dao.entity.BitacoraFacturacionDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDAO;
import mx.com.quezada.web.dao.entity.PedidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class OmiteTimbreFacturaContenedorSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(OmiteTimbreFacturaContenedorSurtidoCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String id = request.getParameter("idbitacora");
            String flcontenedor = request.getParameter("flcontenedor");
            String flpedido = request.getParameter("flpedido");
            String usuario = request.getParameter("usuario");

            //
            //
            //
            BitacoraFacturacionDAO bitacoraFacturacionDAO = new BitacoraFacturacionDAO();
            bitacoraFacturacionDAO.id = Numero.getIntFromString(id);
            bitacoraFacturacionDAO.compania = compania;
            bitacoraFacturacionDAO.flpedido = Numero.getIntFromString(flpedido);
            if (!ds.exists(bitacoraFacturacionDAO))
                throw new WebException("No existe este Contenedor Surtido ["+id+"].");

            if (bitacoraFacturacionDAO.compania.compareTo(compania)!=0)
                throw new WebException("Este Contenedor Surtido ["+bitacoraFacturacionDAO+"] no es de esta Sucursal ["+compania+"].");

            if (bitacoraFacturacionDAO.status.compareTo(Constantes.ESTADO_PENDIENTE_TIMBRAR)!=0)
                throw new WebException("Esta Contenedor Surtido ["+bitacoraFacturacionDAO+"] no esta pendinte de Timbrar, su estado es ["+bitacoraFacturacionDAO.status+"].");

            
            ContenedorSurtidoDAO contenedorSurtidoDAO = new ContenedorSurtidoDAO();
            contenedorSurtidoDAO.compania = compania;
            contenedorSurtidoDAO.flcontenedor = Numero.getIntFromString(flcontenedor);
            if (!ds.exists(contenedorSurtidoDAO))
                throw new WebException("No existe este Contenedor Surtido ["+flcontenedor+"].");
            
            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.compania = bitacoraFacturacionDAO.compania;
            pedidoDAO.flpedido = bitacoraFacturacionDAO.flpedido;
            if (!ds.exists(pedidoDAO))
                throw new WebException("No existe este Pedido ["+pedidoDAO+"]");

            try {
                ds.beginTransaction();

                bitacoraFacturacionDAO.status = Constantes.ESTADO_FACTURADO;
                bitacoraFacturacionDAO.usuario = usuario;
                ds.update(bitacoraFacturacionDAO, new String[] {"status", "usuario"});

                //
                // Bitacora
                //
                ContenedorSurtidoBitacoraDAO contenedorSurtidoBitacoraDAO = new ContenedorSurtidoBitacoraDAO();
                Reflector.copyAllFields(contenedorSurtidoDAO, contenedorSurtidoBitacoraDAO);
                contenedorSurtidoBitacoraDAO.id = null;
                contenedorSurtidoBitacoraDAO.fechabitacora = new Date();
                contenedorSurtidoBitacoraDAO.usuario = usuario;
                contenedorSurtidoBitacoraDAO.status = Constantes.ESTADO_TERMINADO;

                ds.insert(contenedorSurtidoBitacoraDAO);

                //
                // Se coloca ESTADO_TERMINADO al Pedido cuando todos los Contenedores de Surtido del Pedido regresan a Terminado o estan Canceladas
                //
                int os = ds.count(contenedorSurtidoDAO, contenedorSurtidoDAO.getWherePedido());
                int osp = ds.count(contenedorSurtidoDAO, contenedorSurtidoDAO.getWherePedido()+" AND status IN ('"+Constantes.ESTADO_TERMINADO+"','"+Constantes.ESTADO_CANCELADO+"')");

                if (os==osp) {
                    pedidoDAO.status = Constantes.ESTADO_TERMINADO;
                    pedidoDAO.femodificacion = new Date();
                    ds.update(pedidoDAO, new String[] {"status", "femodificacion"});

                    PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
                    Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
                    pedidoBitacoraDAO.status = Constantes.ESTADO_TERMINADO;
                    pedidoBitacoraDAO.fechabitacora = new Date();
                    pedidoBitacoraDAO.usuario = usuario;

                    ds.update(pedidoBitacoraDAO);

                    // Borro la bitacora del siguiente estado, para que el regreso al estado ESTADO_TERMINADO sea coherente
                    pedidoBitacoraDAO.status = Constantes.ESTADO_FACTURADO;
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