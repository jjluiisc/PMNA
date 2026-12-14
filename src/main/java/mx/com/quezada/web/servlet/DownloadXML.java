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
import mx.com.quezada.web.dao.entity.MYSQLCFDIDAO;
import mx.com.quezada.web.reports.ReporteadorImp;
import org.apache.log4j.Logger;

/**
 *
 * @author Luis
 */
public class DownloadXML extends HttpServlet {
    static Logger log = Logger.getLogger(ReporteadorImp.class.getName());

    public Connection getConnection() throws Exception {
        InitialContext ic = new InitialContext();
        DataSource ds = (DataSource)ic.lookup("java:comp/env/jdbc/pmna");
        return ds.getConnection();
    }
    
    public void processRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setContentType("text/plain");
        response.setHeader("Content-Disposition", "attachment; filename=\"factura.xml\"");
         
        Connection connection = getConnection();
        DatabaseServices databaseServices = new DatabaseServices(connection);

        try {
            log.debug("CargaInformacion processRequest() ...");
                        
            String compania = request.getParameter("compania");
            String flfactura = request.getParameter("flfactura");
            String CVE_DOC = "";
            String TIP_DOC = "";
            

            ArrayList<DatabaseRecordEntity> facturas =
                    databaseServices.collection("SELECT  CVE_DOC, TIP_DOC  "
                            +"FROM factf where compania = '"+compania+"' AND flfactura = "+flfactura);
            
            if (facturas.size()>0) {
                for (DatabaseRecordEntity record : facturas) {
                    CVE_DOC = record.getString("CVE_DOC");
                    TIP_DOC = record.getString("TIP_DOC");
                    break;
                }
            } 
            
            MYSQLCFDIDAO cfdi = new MYSQLCFDIDAO();
            cfdi.compania = compania;
            cfdi.CVE_DOC = CVE_DOC;
            cfdi.TIPO_DOC = TIP_DOC;

            databaseServices.exists(cfdi);
            
            String outputResult = cfdi.XML;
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