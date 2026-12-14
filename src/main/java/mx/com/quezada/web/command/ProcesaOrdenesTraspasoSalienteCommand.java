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
import com.atcloud.util.Reflector;
import java.util.ArrayList;
import java.util.Date;
import mx.com.quezada.web.collection.OrdenesTraspasoCollection;
import mx.com.quezada.web.dao.entity.TraspasoBitacoraDAO;
import mx.com.quezada.web.dao.entity.TraspasoDAO;
import mx.com.quezada.web.dao.entity.TraspasoDetalleDAO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;
/**
 *
 * @author jbecerra
 */
public class ProcesaOrdenesTraspasoSalienteCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ProcesaOrdenesTraspasoSalienteCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String fltraspaso = request.getParameter("fltraspaso");
            String usuario = request.getParameter("usuario");

            TraspasoDAO traspasoDAO = new TraspasoDAO();
            traspasoDAO.compania = compania;
            traspasoDAO.fltraspaso = Numero.getIntFromString(fltraspaso);
            if (!ds.exists(traspasoDAO))
                throw new Exception("Este traspaso ["+traspasoDAO+"] no existe.");

            if (traspasoDAO.compania.compareTo(compania)!=0)
                throw new Exception("Este Traspaso ["+traspasoDAO.fltraspaso
                        +"] pertenece a otra Sucursal ["+traspasoDAO.compania+"].");

            if (traspasoDAO.status.compareTo(Constantes.ESTADO_ASIGNADO)!=0)
                throw new Exception("Este Traspaso ["+traspasoDAO.fltraspaso
                        +"] no esta Asignado ["+traspasoDAO.status+"].");
            
            StringBuilder whereOrdenTraspaso = new StringBuilder();
                whereOrdenTraspaso.append("t.compania = '").append(compania).append("' ")
                .append("AND t.fltraspaso = ").append(fltraspaso).append(" ");
                    
            OrdenesTraspasoCollection ordenesTraspasoCollection = new OrdenesTraspasoCollection();
            ArrayList<OrdenesTraspasoCollection> ordenestraspaso = ds.collection(new OrdenesTraspasoCollection(),
                ordenesTraspasoCollection.getSQL(whereOrdenTraspaso.toString()));
            
            if (ordenestraspaso.isEmpty())
                throw new Exception("No encontre los datos de la Orden de Surtido ["+traspasoDAO+"].");

            OrdenesTraspasoCollection ordenTraspasoCollection = (OrdenesTraspasoCollection)ordenestraspaso.get(0);

            ArrayList detalles = null;
            
            //
            //
            //
            ds.beginTransaction();

            try {
                //
                // Se coloca ESTADO_VERIFICANDO al Pedido desde que se surte las Orden(es) de Surtido
                //
                
                traspasoDAO.status = Constantes.ESTADO_TRASPASO_ENTRANSITO;
                traspasoDAO.femodificacion = new Date();
                ds.update(traspasoDAO, new String[] {"status", "femodificacion"});

                TraspasoBitacoraDAO traspasoBitacoraDAO = new TraspasoBitacoraDAO();
                Reflector.copyAllFields(traspasoDAO, traspasoBitacoraDAO);
                traspasoBitacoraDAO.status = Constantes.ESTADO_TRASPASO_ENTRANSITO;
                traspasoBitacoraDAO.fechabitacora = new Date();
                traspasoBitacoraDAO.usuario = usuario;

                ds.insert(traspasoBitacoraDAO);

                detalles = ds.select(new TraspasoDetalleDAO(), traspasoDAO.getWhere());

                ds.commit();
            } catch(Exception e) {
                ds.rollback();
                log.error(e.getMessage(), e);
                throw e;
            }

            try (PrintWriter out = response.getWriter()) {
                out.write("{");
                out.write("\"traspaso\": ");
                JSON.writeObject(out, ordenTraspasoCollection);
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