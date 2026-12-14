package mx.com.quezada.web.command.surtido;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import java.util.ArrayList;
import mx.com.quezada.web.collection.surtido.OrdenesSurtidoCollection;
import mx.com.quezada.web.dao.entity.SurtidorDAO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class ListaOrdenesSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ListaOrdenesSurtidoCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String foliosurtido = request.getParameter("foliosurtido");

            ArrayList detalles = getOrdenesSurtido(ds, compania, usuario, foliosurtido);

            try (PrintWriter out = response.getWriter()) {
                JSON.writeArrayOfObjects(out, detalles);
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

    private ArrayList getOrdenesSurtido(DatabaseServices ds, String compania, String usuario, String foliosurtido) throws Exception {
        //
        // Debe de regresar las PE pendientes de su equipo de surtidores del usuario
        //
        SurtidorDAO surtidorDAO = new SurtidorDAO();
        surtidorDAO.compania = compania;
        surtidorDAO.surtidor = usuario;
        if (!ds.exists(surtidorDAO))
            throw new WebException("No existe este Surtidor ["+surtidorDAO+"].");

        StringBuilder whereOrdenSurtido = new StringBuilder();
        whereOrdenSurtido.append("os.compania = '").append(compania).append("' ")
            .append("AND os.status = '").append(Constantes.ESTADO_PENDIENTE).append("' ")
            .append("AND os.equipo = '").append(surtidorDAO.almacen).append("' ");
        if (foliosurtido!=null&&!foliosurtido.isEmpty())
            whereOrdenSurtido.append("AND os.flsurtido > ").append(foliosurtido).append(" ");

        OrdenesSurtidoCollection ordenesSurtidoCollection = new OrdenesSurtidoCollection();
        ArrayList<OrdenesSurtidoCollection> ordenessurtido = ds.collection(new OrdenesSurtidoCollection(),
                ordenesSurtidoCollection.getSQL(whereOrdenSurtido.toString()));
        return ordenessurtido;
    }
}