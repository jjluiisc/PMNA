package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.Reflector;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import mx.com.quezada.web.dao.entity.UsuarioDAO;
import mx.com.quezada.web.to.UsuarioTO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class IniciaSesionAppCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(IniciaSesionAppCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String password = request.getParameter("password");

            UsuarioTO usuarioTO = new UsuarioTO();

            if (usuario==null||password==null) {
                throw new WebException("Debe de especificar la compania, el usuario y la contrase&ntilde;a");
            } else {
                UsuarioDAO usuarioDAO = (UsuarioDAO)ds.first(new UsuarioDAO(), "compania = '"+compania+"' AND usuario = '"+usuario+"'");
                if (usuarioDAO==null) {
                    throw new WebException("No existe el Usuario ["+usuario+"] para esta compañia.");
                } else {
                    if (usuarioDAO.password.compareTo(password)!=0) {
                        throw new WebException("La contraseña no es correcta.");
                    } else {
                        Reflector.copyAllFields(usuarioDAO, usuarioTO);
                    }
                }
            }

            try (PrintWriter out = response.getWriter()) {
                JSON.writeObject(out, usuarioTO);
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

    public String getClientIpAddr(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip==null||ip.length()==0||ip.equalsIgnoreCase("unknown")) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip==null||ip.length()==0||ip.equalsIgnoreCase("unknown")) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip==null||ip.length()==0||ip.equalsIgnoreCase("unknown")) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip==null||ip.length()==0||ip.equalsIgnoreCase("unknown")) {
            ip = request.getHeader("HTTP_X_FORWARDED");
        }
        if (ip==null||ip.length()==0||ip.equalsIgnoreCase("unknown")) {
            ip = request.getHeader("HTTP_X_CLUSTER_CLIENT_IP");
        }
        if (ip==null||ip.length()==0||ip.equalsIgnoreCase("unknown")) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip==null||ip.length()==0||ip.equalsIgnoreCase("unknown")) {
            ip = request.getHeader("HTTP_FORWARDED_FOR");
        }
        if (ip==null||ip.length()==0||ip.equalsIgnoreCase("unknown")) {
            ip = request.getHeader("HTTP_FORWARDED");
        }
        if (ip==null||ip.length()==0||ip.equalsIgnoreCase("unknown")) {
            ip = request.getHeader("HTTP_VIA");
        }
        if (ip==null||ip.length()==0||ip.equalsIgnoreCase("unknown")) {
            ip = request.getHeader("REMOTE_ADDR");
        }
        if (ip==null||ip.length()==0||ip.equalsIgnoreCase("unknown")) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    private String getHash(String useragent) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(useragent.getBytes());
        byte[] digest = md.digest();
        String result = String.format("%032x", new BigInteger(1, digest));
        return result;
    }
}