package mx.com.quezada.web.command.surtido;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import mx.com.quezada.web.dao.entity.SurtidorDAO;
import mx.com.quezada.web.dao.entity.VerificadorDAO;
import mx.com.quezada.web.to.MensajeTO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class ValidaSurtidorVerficadorCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ValidaSurtidorVerficadorCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String password = request.getParameter("password");

            SurtidorDAO surtidorDAO = new SurtidorDAO();
            surtidorDAO.compania = compania;
            surtidorDAO.surtidor = usuario;
            if (ds.exists(surtidorDAO)) {
                if (surtidorDAO.compania.compareTo(compania)!=0)
                    throw new WebException("Este Surtidor ["+surtidorDAO+"] no es de esta Sucursal ["+compania+"].");

                if (surtidorDAO.password.compareTo(password)!=0)
                    throw new WebException("Esta Surtidor ["+surtidorDAO+"] tiene otra contraseña.");

            } else {
                VerificadorDAO verificadorDAO = new VerificadorDAO();
                verificadorDAO.compania = compania;
                verificadorDAO.verificador = usuario;
                if (!ds.exists(verificadorDAO))
                    throw new WebException("No existe este Verificador ["+surtidorDAO+"].");

                if (verificadorDAO.compania.compareTo(compania)!=0)
                    throw new WebException("Este Verificador ["+surtidorDAO+"] no es de esta Sucursal ["+compania+"].");

                if (verificadorDAO.password.compareTo(password)!=0)
                    throw new WebException("Esta Verificador ["+surtidorDAO+"] tiene otra contraseña.");
            }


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