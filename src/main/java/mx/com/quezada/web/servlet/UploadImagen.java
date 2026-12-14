/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.servlet;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.web.WebException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.sql.Connection;
import java.util.Iterator;
import java.util.List;
import javax.naming.InitialContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import mx.com.quezada.web.dao.entity.CertificadoSelloDigitalDAO;
import mx.com.quezada.web.util.Configuracion;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileItemFactory;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.log4j.Logger;

/**
 *
 * @author Luis
 */
public class UploadImagen extends HttpServlet {
    static Logger log = Logger.getLogger(UploadImagen.class.getName());

    public Connection getConnection() throws Exception {
        InitialContext ic = new InitialContext();
        DataSource ds = (DataSource)ic.lookup("java:comp/env/jdbc/pmna");
        return ds.getConnection();
    }

    public void processRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setContentType("application/json");
        response.setHeader("Cache-Control", "no-cache");
        
        Connection connection = getConnection();
        DatabaseServices ds = new DatabaseServices(connection);
        String nombreArchivo = "";
        CertificadoSelloDigitalDAO daoResponse = new CertificadoSelloDigitalDAO();
            
        try {
            log.debug("UploadImagen processRequest() ...");
            
            boolean isMultipart = ServletFileUpload.isMultipartContent(request);
            if (!isMultipart) {
            } else {

                // Create a factory for disk-based file items
                FileItemFactory factory = new DiskFileItemFactory();
                // Create a new file upload handler
                ServletFileUpload upload = new ServletFileUpload(factory);

                // Parse the request
                List items = upload.parseRequest(request);

                // Process the uploaded items
                Iterator iterator = items.iterator();
                while (iterator.hasNext()) {
                    FileItem item = (FileItem)iterator.next();

                    if (item.isFormField()) {
                        String name = item.getFieldName();
                        String value = item.getString();

                        log.debug("parameter ["+name+"] = "+value);                       
                        
                        
                        if(name.equals("compania"))
                            nombreArchivo = nombreArchivo + value;
                        else if(name.equals("flpedido"))
                            nombreArchivo = nombreArchivo + "_" + value;
                        else if(name.equals("codigo"))
                            nombreArchivo = nombreArchivo + "_" + value;
                        
                    } else {
                        String fieldName = item.getFieldName();
                        String fileName = item.getName();
                        String contentType = item.getContentType();
                        //boolean isInMemory = item.isInMemory();
                        long sizeInBytes = item.getSize();

                        log.debug("file ["+fieldName+"] = "+fileName+" "+contentType+" len "+sizeInBytes);

                        InputStream uploadedStream = item.getInputStream();
                        byte[] data = new byte[(int)sizeInBytes];
                        uploadedStream.read(data);
                        uploadedStream.close();

                        
                        daoResponse.archivokey = data;
                    }
                }                
            }
            try {
                File outFile = new File(new File("/Program Files/Apache Software Foundation/Tomcat 9.0/webapps/frevasa-static"), nombreArchivo+".jpg");
                log.debug("FILEPATH ["+outFile.getAbsolutePath()+"]");
                
                // Initialize a pointer in file
                // using OutputStream
                FileOutputStream os = new FileOutputStream(outFile);
                //OutputStream os = new FileOutputStream(archivo);

                //log.debug("archivokey ["+daoResponse.archivokey.toString()+"]");
                // Starting writing the bytes in it
                os.write(daoResponse.archivokey);
                
                // Close the file connections
                os.close();
            }

            // Catch block to handle the exceptions
            catch (Exception e) {

                // Display exception on console
                System.out.println("Exception: " + e);
            }

            PrintWriter out = response.getWriter();
            JSON.writeObject(out, daoResponse);
            out.close();
            
            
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
