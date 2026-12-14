/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.servlet;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.web.WebException;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.sql.Connection;
import java.util.ArrayList;
import javax.naming.InitialContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import mx.com.quezada.web.reports.ContenedorSurtidoDS;
import mx.com.quezada.web.reports.ReporteadorImp;
import org.apache.log4j.Logger;

/**
 *
 * @author Luis
 */
public class DownloadEtiqueta extends HttpServlet {
    static Logger log = Logger.getLogger(ReporteadorImp.class.getName());

    public Connection getConnection() throws Exception {
        InitialContext ic = new InitialContext();
        DataSource ds = (DataSource)ic.lookup("java:comp/env/jdbc/pmna");
        return ds.getConnection();
    }
    
    public void processRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setContentType("text/plain");
        response.setHeader("Content-Disposition", "attachment; filename=\"ContenedorSurtidoTicket.txt\"");
         
        Connection connection = getConnection();
        DatabaseServices databaseServices = new DatabaseServices(connection);

        try {
            log.debug("CargaInformacion processRequest() ...");
            
            String compania = request.getParameter("compania");
            String flcontenedor = request.getParameter("flcontenedor");
            String contenedor = request.getParameter("contenedor");

            ArrayList<DatabaseRecordEntity> contenedores =
                    databaseServices.collection("SELECT DISTINCT contenedor "
                            +"FROM ContenedorSurtidoDetalle where compania = '"+compania+"' AND flcontenedor = "+flcontenedor+" AND verificadas > 0");
            String leyendacontenedor = "";
            if (contenedor==null) {
                leyendacontenedor = "Total de Contenedores: "+contenedores.size();
            } else {
                int index = 0;
                for (DatabaseRecordEntity record : contenedores) {
                    index ++;
                    if (record.getString("contenedor").compareTo(contenedor)==0)
                        break;
                }
                leyendacontenedor = "Contenedor "+index+" / "+contenedores.size();
            }

            ContenedorSurtidoDS ds = new ContenedorSurtidoDS();
            ds.getDataTicket(databaseServices, compania, flcontenedor, contenedor);
            String outputResult = ds.getZPL2Ticket(leyendacontenedor);
            OutputStream outputStream = response.getOutputStream();
            outputStream.write(outputResult.getBytes());
            outputStream.flush();
            outputStream.close();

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
        connection.close();
    }
    
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            processRequest(request, response);
        } catch(Exception e) {
            e.printStackTrace();
            throw new ServletException(e.getMessage());
        }
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            processRequest(request, response);
        } catch(Exception e) {
            e.printStackTrace();
            throw new ServletException(e.getMessage());
        }
    }
}