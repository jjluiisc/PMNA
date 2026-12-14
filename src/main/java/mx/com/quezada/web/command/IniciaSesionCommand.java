package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.Reflector;
import java.util.ArrayList;
import mx.com.quezada.web.collection.PermisoPerfilCollection;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.dao.entity.UsuarioDAO;
import mx.com.quezada.web.to.PermisosTO;
import mx.com.quezada.web.to.UsuarioTO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class IniciaSesionCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(IniciaSesionCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String usuario = request.getParameter("usuario");
            String password = request.getParameter("password");
            String compania = request.getParameter("compania");
            String cerrar = request.getParameter("cerrar");

            UsuarioTO usuarioTO = new UsuarioTO();

            if (cerrar!=null) {
                HttpSession sesion = request.getSession();
                sesion.invalidate();

            } else {
                if (usuario==null||password==null) {
                    throw new WebException("Debe de especificar el usuario y la contrase&ntilde;a");
                } else {
                    UsuarioDAO usuarioDAO = (UsuarioDAO)ds.first(new UsuarioDAO(), "compania = '"+compania+"' AND usuario = '"+usuario+"'");
                    if (usuarioDAO==null) {
                        throw new WebException("No existe el Usuario ["+usuario+"] para la compañia seleccionada.");
                    } else {
                        if (usuarioDAO.password.compareTo(password)!=0) {
                            throw new WebException("La contrase&ntilde;a no es correcta.");
                        } else {
                            Reflector.copyAllFields(usuarioDAO, usuarioTO);
                            
                            CompaniaDAO companiaDAO = new CompaniaDAO(compania);
                            if (!ds.exists(companiaDAO))
                                throw new WebException("No existe la Compania ["+companiaDAO+"].");
                            
                            usuarioTO.compania = compania;
                            usuarioTO.razonsocial = companiaDAO.razonsocial;

                            PermisoPerfilCollection permisoPerfilCollection = new PermisoPerfilCollection();
                            permisoPerfilCollection.perfil = usuarioTO.perfil;

                            ArrayList<PermisoPerfilCollection> arrayPermisos = ds.collection(permisoPerfilCollection,
                                    permisoPerfilCollection.getSQL("pp.perfil = '"+usuarioTO.perfil+"'"));
                            usuarioTO.permisos = new PermisosTO();
                            for(PermisoPerfilCollection permisoPerfilCollection1 : arrayPermisos)
                                usuarioTO.permisos.addPermiso(permisoPerfilCollection1.nombre);                            
                            
                            response.setHeader("Pragma-directive", "no-cache");
                            response.setHeader("Cache-directive", "no-cache");
                            response.setHeader("Cache-control", "no-cache");
                            response.setHeader("Pragma", "no-cache");
                            response.setHeader("Expires", "0");

                            HttpSession sesion = request.getSession();
                            sesion.setMaxInactiveInterval(45 * 60);
                            sesion.setAttribute("usuario", usuarioTO);
                        }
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
}