package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.Numero;
import mx.com.quezada.web.dao.entity.TraspasoDAO;
import mx.com.quezada.web.dao.entity.TraspasoDetalleDAO;
import mx.com.quezada.web.to.MensajeTO;
import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
/**
 *
 * @author jbecerra
 */
public class TerminaTraspasoSalienteCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(TerminaTraspasoSalienteCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String fltraspaso = request.getParameter("fltraspaso");
            String usuario = request.getParameter("usuario");
            String detalles = request.getParameter("detalles");
            
            log.debug(detalles);
            JSONArray array = (JSONArray)JSONValue.parse(detalles);
            
            TraspasoDAO traspasoDAO = new TraspasoDAO();
            traspasoDAO.compania = compania;
            traspasoDAO.fltraspaso = Numero.getIntFromString(fltraspaso);
            if (!ds.exists(traspasoDAO))
                throw new Exception("Este Traspaso ["+traspasoDAO+"] no existe.");
            
            if (traspasoDAO.compania.compareTo(compania)!=0)
                throw new WebException("Esta Traspaso ["+traspasoDAO+"] no es de esta Sucursal ["+compania+"].");

            //
            //
            // 
            ds.beginTransaction();

            try {
                //
                // Se coloca ESTADO_VERIFICANDO al Pedido desde que se surte las Orden(es) de Surtido
                //
                
                double totSurtidas = 0.0d;

                for (int i=0; i<array.size(); i++) {
                    JSONObject detalle = (JSONObject)array.get(i);
                    
                    TraspasoDetalleDAO traspasoDetalleDAO = new TraspasoDetalleDAO();
                    traspasoDetalleDAO.compania = compania;
                    traspasoDetalleDAO.fltraspaso = Numero.getIntFromString(detalle.get("fltraspaso").toString());
                    traspasoDetalleDAO.codigo = detalle.get("codigo").toString();

                    if (!ds.exists(traspasoDetalleDAO))
                        throw new WebException("No existe este Detalle de traspaso ["+traspasoDetalleDAO+"].");
                
                    double surtidas = Numero.getDoubleFromString(detalle.get("surtido").toString());
                    totSurtidas += surtidas;                                       

                    if (surtidas > 0.00) {
                        traspasoDetalleDAO.surtido += surtidas;
                        ds.update(traspasoDetalleDAO, new String[] {"surtido"});
                    }
                }
                //
                
                ds.commit();
            } catch(Exception e) {
                ds.rollback();
                log.error(e.getMessage(), e);
                throw e;
            }

            MensajeTO mensajeTO = new MensajeTO();
            mensajeTO.msg = "OK";
            
            try (PrintWriter out = response.getWriter()) {
                out.write("{");
                out.write("\"mensaje\": ");
                JSON.writeObject(out, mensajeTO);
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