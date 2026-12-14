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
import mx.com.quezada.web.collection.surtido.ContenedoresSurtidoCollection;
import mx.com.quezada.web.dao.entity.VerificadorDAO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class ListaContenedoresSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ListaContenedoresSurtidoCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String foliocontenedor = request.getParameter("foliocontenedor");

            ArrayList detalles = getContenedoresSurtido(ds, compania, usuario, foliocontenedor);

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

    private ArrayList getContenedoresSurtido(DatabaseServices ds, String compania, String usuario, String foliocontenedor) throws Exception {
        //
        // Debe de regresar las PE pendientes de su equipo de verificadores del usuario
        //
        VerificadorDAO verificadorDAO = new VerificadorDAO();
        verificadorDAO.compania = compania;
        verificadorDAO.verificador = usuario;
        if (!ds.exists(verificadorDAO))
            throw new WebException("No existe este Verificador ["+verificadorDAO+"].");

        StringBuilder whereContenedorSurtido = new StringBuilder();
        whereContenedorSurtido.append("cs.compania = '").append(compania).append("' ")
            .append("AND cs.status = '").append(Constantes.ESTADO_PENDIENTE).append("' ")
            .append("AND cs.equipo = '").append(verificadorDAO.equipo).append("' ");
        if (foliocontenedor!=null&&!foliocontenedor.isEmpty())
            whereContenedorSurtido.append("AND cs.flcontenedor > ").append(foliocontenedor).append(" ");

        ContenedoresSurtidoCollection contenedoresSurtidoCollection = new ContenedoresSurtidoCollection();
        ArrayList<ContenedoresSurtidoCollection> contenedoressurtido = ds.collection(new ContenedoresSurtidoCollection(),
                contenedoresSurtidoCollection.getSQL(whereContenedorSurtido.toString()));
        return contenedoressurtido;
    }
}