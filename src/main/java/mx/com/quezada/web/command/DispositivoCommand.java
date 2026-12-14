package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import java.util.ArrayList;
import java.util.Date;
import mx.com.quezada.web.dao.entity.DispositivoDAO;
import mx.com.quezada.web.to.ParametroTO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class DispositivoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(DispositivoCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String usuario = request.getParameter("usuario");
            if (usuario==null)
                throw new WebException("Debe de especificar el Usuario");
            String serie = request.getParameter("serie");
            if (serie==null)
                throw new WebException("Debe de especificar el numero de Serie");
            String numero = request.getParameter("numero");
            if (numero==null)
                throw new WebException("Debe de especificar el numero de Telefono");
            String sim = request.getParameter("sim");
            if (sim==null)
                throw new WebException("Debe de especificar el numero de SIM");
            String imei = request.getParameter("imei");
            if (imei==null)
                throw new WebException("Debe de especificar el numero de IMEI");
            String version = request.getParameter("version");
            if (version==null)
                throw new WebException("Debe de especificar el numero de Version");

            DispositivoDAO dispositivoDAO = new DispositivoDAO();
            dispositivoDAO.usuario = usuario;
            dispositivoDAO.serie = serie;
            dispositivoDAO.numero = numero;
            dispositivoDAO.sim = sim;
            dispositivoDAO.imei = imei;
            dispositivoDAO.version = version;
            dispositivoDAO.fecha = new Date();

            ds.save(dispositivoDAO);

            ArrayList parametros = ds.collection(new ParametroTO(),
                    "SELECT parametro, valor, activo FROM Parametro");
            parametros.addAll(ds.collection(new ParametroTO(),
                    "SELECT parametro, valor, activo FROM ParametroUsuario WHERE usuario = '"+usuario+"'"));

            try (PrintWriter out = response.getWriter()) {
                JSON.writeArrayOfObjects(out, parametros, new ParametroTO());
            }

        } catch(WebException e) {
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