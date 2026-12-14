/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.command;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import mx.com.quezada.web.collection.OrdenesTraspasoCollection;
import mx.com.quezada.web.dao.entity.SurtidorDAO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author lenovo
 */
public class ListaOrdenesTraspasoEntrantesCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ListaOrdenesTraspasoEntrantesCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String fltraspaso = request.getParameter("fltraspaso");
                


            ArrayList detalles = getOrdenesTraspaso(ds, compania, usuario, fltraspaso);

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

    private ArrayList getOrdenesTraspaso(DatabaseServices ds, String compania, String usuario, String fltraspaso) throws Exception {
        //
        // Debe de regresar las PE pendientes de su equipo de surtidores del usuario
        //
        SurtidorDAO surtidorDAO = new SurtidorDAO();
        surtidorDAO.compania = compania;
        surtidorDAO.surtidor = usuario;
        if (!ds.exists(surtidorDAO))
            throw new WebException("No existe este Surtidor ["+surtidorDAO+"].");

        StringBuilder whereOrdenTraspaso = new StringBuilder();
        whereOrdenTraspaso.append("t.compania = '").append(compania).append("' ")
            .append("AND t.status = '").append(Constantes.ESTADO_TRASPASO_ENTRANSITO).append("' ")
            .append("AND t.numalmacendestino = ").append(surtidorDAO.almacen).append(" ");
        if (fltraspaso!=null&&!fltraspaso.isEmpty())
            whereOrdenTraspaso.append("AND t.fltraspaso > ").append(fltraspaso).append(" ");
        
        OrdenesTraspasoCollection ordenesTraspasoCollection = new OrdenesTraspasoCollection();
        ArrayList<OrdenesTraspasoCollection> ordenestraspaso = ds.collection(new OrdenesTraspasoCollection(),
                ordenesTraspasoCollection.getSQL(whereOrdenTraspaso.toString()));
        return ordenestraspaso;
    }
}
