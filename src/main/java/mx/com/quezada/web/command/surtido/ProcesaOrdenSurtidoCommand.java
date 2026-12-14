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
import mx.com.quezada.web.collection.surtido.OrdenesSurtidoCollection;
import mx.com.quezada.web.dao.entity.OrdenSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDetalleDAO;
import mx.com.quezada.web.dao.entity.PedidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;
/**
 *
 * @author jbecerra
 */
public class ProcesaOrdenSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ProcesaOrdenSurtidoCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String foliosurtido = request.getParameter("foliosurtido");
            String usuario = request.getParameter("usuario");

            OrdenSurtidoDAO ordenSurtidoDAO = new OrdenSurtidoDAO();
            ordenSurtidoDAO.compania = compania;
            ordenSurtidoDAO.flsurtido = Numero.getIntFromString(foliosurtido);
            if (!ds.exists(ordenSurtidoDAO))
                throw new Exception("Esta Orden de Surtido ["+ordenSurtidoDAO+"] no existe.");

            if (ordenSurtidoDAO.compania.compareTo(compania)!=0)
                throw new Exception("Esta Orden de Surtido ["+ordenSurtidoDAO.flsurtido
                        +"] pertenece a otra Sucursal ["+ordenSurtidoDAO.compania+"].");

            if (ordenSurtidoDAO.status.compareTo(Constantes.ESTADO_PENDIENTE)!=0)
                throw new Exception("Esta Orden de Surtido ["+ordenSurtidoDAO.flsurtido
                        +"] no esta Pendiente ["+ordenSurtidoDAO.status+"].");

            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.compania = ordenSurtidoDAO.compania;
            pedidoDAO.flpedido = ordenSurtidoDAO.flpedido;
            if (!ds.exists(pedidoDAO))
                throw new WebException("No existe este Pedido ["+pedidoDAO+"]");

            StringBuilder whereOrdenSurtido = new StringBuilder();
            whereOrdenSurtido.append("os.compania = '").append(compania).append("' ")
                .append("AND os.status = '").append(Constantes.ESTADO_PENDIENTE).append("' ")
                .append("AND os.flsurtido = '").append(ordenSurtidoDAO.flsurtido).append("' ");

            OrdenesSurtidoCollection ordenesSurtidoCollection = new OrdenesSurtidoCollection();
            ArrayList<OrdenesSurtidoCollection> ordenessurtido = ds.collection(new OrdenesSurtidoCollection(),
                    ordenesSurtidoCollection.getSQL(whereOrdenSurtido.toString()));
            if (ordenessurtido.isEmpty())
                throw new Exception("No encontre los datos de la Orden de Surtido ["+ordenSurtidoDAO+"].");

            ordenesSurtidoCollection = (OrdenesSurtidoCollection)ordenessurtido.get(0);

            ArrayList detalles = null;

            //
            //
            //
            ds.beginTransaction();

            try {
                //
                // Se coloca ESTADO_SURTIDO al Pedido desde que se surte las Orden(es) de Surtido
                //
                pedidoDAO.status = Constantes.ESTADO_SURTIDO;
                pedidoDAO.femodificacion = new Date();
                ds.update(pedidoDAO, new String[] {"status", "femodificacion"});

                PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
                Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
                pedidoBitacoraDAO.status = Constantes.ESTADO_SURTIDO;
                pedidoBitacoraDAO.fechabitacora = new Date();
                pedidoBitacoraDAO.usuario = usuario;

                ds.insert(pedidoBitacoraDAO);

                //
                String status = ordenSurtidoDAO.status;

                ordenSurtidoDAO.status = Constantes.ESTADO_SURTIDO;
                ordenSurtidoDAO.fechastatus = new Date();
                ordenSurtidoDAO.fechainicio = new Date();
                ordenSurtidoDAO.surtidor = usuario;
                ds.update(ordenSurtidoDAO, new String[] {"status", "fechastatus", "fechainicio", "surtidor"});

                ordenSurtidoDAO.status = status;

                OrdenSurtidoBitacoraDAO ordenSurtidoBitacoraDAO = new OrdenSurtidoBitacoraDAO();
                Reflector.copyAllFields(ordenSurtidoDAO, ordenSurtidoBitacoraDAO);
                ordenSurtidoBitacoraDAO.id = null;
                ordenSurtidoBitacoraDAO.fechabitacora = new Date();
                ordenSurtidoBitacoraDAO.usuario = usuario;
                ordenSurtidoBitacoraDAO.status = Constantes.ESTADO_SURTIDO;

                ds.insert(ordenSurtidoBitacoraDAO);

                detalles = ds.select(new OrdenSurtidoDetalleDAO(), ordenSurtidoDAO.getWhere());

                ds.commit();
            } catch(Exception e) {
                ds.rollback();
                log.error(e.getMessage(), e);
                throw e;
            }

            try (PrintWriter out = response.getWriter()) {
                out.write("{");
                out.write("\"surtido\": ");
                JSON.writeObject(out, ordenesSurtidoCollection);
                out.write(", \"detalles\": ");
                JSON.writeArrayOfObjects(out, detalles);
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