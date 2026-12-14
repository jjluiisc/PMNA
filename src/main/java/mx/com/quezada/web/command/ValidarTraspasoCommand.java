/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.command;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.Numero;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import mx.com.quezada.web.bussines.TraspasoBussines;
import mx.com.quezada.web.dao.entity.TraspasoDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.to.UsuarioTO;
import org.apache.log4j.Logger;

/**
 *
 * @author lenovo
 */
public class ValidarTraspasoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ValidarTraspasoCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String usuario = request.getParameter("usuario");
            String flpedido = request.getParameter("fltraspaso");

            HttpSession sesion = request.getSession();

            UsuarioTO usuarioTO = (UsuarioTO)sesion.getAttribute("usuario");
            if (usuarioTO==null)
                throw new WebException("No hay sesion del usuario.");

            TraspasoDAO traspasoDAO = new TraspasoDAO(usuarioTO.compania, Numero.getIntFromString(flpedido));
            if (!ds.exists(traspasoDAO))
                throw new WebException("No existe este Pedido ["+traspasoDAO+"].");

            ArrayList<MensajeTO> mensajes;
            
            try {
                ds.beginTransaction();

                TraspasoBussines traspasoBussines = new TraspasoBussines();
                mensajes = traspasoBussines.ValidarTraspaso(ds, traspasoDAO, usuario);

                ds.commit();
            } catch(Exception e) {
                ds.rollback();

                log.error(e.getMessage(), e);
                throw e;
            }

            try (PrintWriter out = response.getWriter()) {
                out.write("{");
                out.write("\"mensajes\": ");
                JSON.writeArrayOfObjects(out, mensajes);
                out.write(", \"traspaso\": ");
                JSON.writeObject(out, traspasoDAO);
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
