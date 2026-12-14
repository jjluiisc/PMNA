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
import mx.com.quezada.web.collection.OrdenesTraspasoDetallesCollection;
import org.apache.log4j.Logger;

/**
 *
 * @author lenovo
 */
public class ListaOrdenesTraspasoDetallesCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ListaOrdenesTraspasoDetallesCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String fltraspaso = request.getParameter("fltraspaso");              


            ArrayList detalles = getOrdenesTraspaso(ds, compania, fltraspaso);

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

    private ArrayList getOrdenesTraspaso(DatabaseServices ds, String compania, String fltraspaso) throws Exception {
        //
        // Debe de regresar las PE pendientes de su equipo de surtidores del usuario
        //
        
        StringBuilder whereOrdenTraspaso = new StringBuilder();
        whereOrdenTraspaso.append("td.compania = '").append(compania).append("' ")
            .append("AND td.fltraspaso = ").append(fltraspaso).append(" ");        
        
        OrdenesTraspasoDetallesCollection ordenesTraspasoDetallesCollection = new OrdenesTraspasoDetallesCollection();
        ArrayList<OrdenesTraspasoDetallesCollection> ordenestraspaso = ds.collection(new OrdenesTraspasoDetallesCollection(),
                ordenesTraspasoDetallesCollection.getSQL(whereOrdenTraspaso.toString()));
        return ordenestraspaso;
    }
}
