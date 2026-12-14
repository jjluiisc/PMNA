/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.servlet;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.ServletUtilities;
import com.atcloud.web.WebException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import javax.naming.InitialContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import mx.com.quezada.web.dao.entity.EmpledoDAO;
import static mx.com.quezada.web.servlet.UploadCertificado.log;
import mx.com.quezada.web.to.MensajeTO;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileItemFactory;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.log4j.Logger;

/**
 *
 * @author Luis
 */
public class UploadFileCsv extends HttpServlet {
    static Logger log = Logger.getLogger(UploadFileCsv.class.getName());
    
    public Connection getConnection() throws Exception {
        InitialContext ic = new InitialContext();
        DataSource ds = (DataSource)ic.lookup("java:comp/env/jdbc/pmna");
        return ds.getConnection();
    }

    public void processRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setContentType("application/json");
        response.setHeader("Cache-Control", "no-cache");
        
        //byte[] archivoTxt = null;
        String nombreArchivo = "";
        MensajeTO mensajeTO = new MensajeTO();
            
        try {
            log.debug("UploadFileCsv processRequest() ...");
            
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
                    if (!item.isFormField()){
                        String fieldName = item.getFieldName();
                        String fileName = item.getName();
                        String contentType = item.getContentType();
                        //boolean isInMemory = item.isInMemory();
                        long sizeInBytes = item.getSize();

                        log.debug("file ["+fieldName+"] = "+fileName+" "+contentType+" len "+sizeInBytes);

                        InputStream uploadedStream = item.getInputStream();
                        BufferedReader reader = new BufferedReader(new InputStreamReader(uploadedStream));
                        String linea;
                        Connection connection = getConnection();
                        DatabaseServices ds = new DatabaseServices(connection);
                        DateFormat simpleDateFormat=new SimpleDateFormat("dd/MM/yyyy");
                        try{
                            ds.beginTransaction();
                            while ((linea = reader.readLine()) != null) {
                                String[] parts = linea.split(",");
                                EmpledoDAO empledoDAO = new EmpledoDAO();
                                empledoDAO.numero = parts[0];
                                empledoDAO.altaimss = (Date)simpleDateFormat.parse(parts[1]);
                                empledoDAO.estado = parts[2];
                                empledoDAO.servicio = parts[3];
                                empledoDAO.planta = parts[4];
                                empledoDAO.turno = parts[5];
                                empledoDAO.area = parts[6];
                                empledoDAO.nombre = parts[7];
                                empledoDAO.puesto = parts[8];
                                empledoDAO.tipopuesto = parts[9];
                                empledoDAO.caet = parts[10];
                                empledoDAO.salario = Double.parseDouble((parts[11].trim().length()>0 ? parts[11]: "0.0"));
                                empledoDAO.prestamomonto = Double.parseDouble((parts[12].trim().length()>0 ? parts[12]: "0.0"));
                                empledoDAO.prestamofaltante = Double.parseDouble((parts[13].trim().length()>0 ? parts[13]: "0.0"));
                                empledoDAO.curp = parts[14];
                                empledoDAO.rfc = parts[15];
                                empledoDAO.fechanacimiento = (Date)simpleDateFormat.parse(parts[16]);
                                empledoDAO.nss = parts[17];
                                empledoDAO.domicilio = parts[18];
                                empledoDAO.ultimogradoestudios = parts[19];
                                empledoDAO.titulo = parts[20];
                                empledoDAO.cedula = parts[21];
                                empledoDAO.cartillamilitar = parts[22];
                                empledoDAO.constanciaantecedentes = parts[23];
                                empledoDAO.licenciamanejo = parts[24];
                                empledoDAO.licenciaportacion = parts[25];
                                empledoDAO.pertenecelicenciaempresa = parts[26];
                                empledoDAO.tipolicenciaempresa = parts[27];
                                empledoDAO.retenciones = parts[28];
                                empledoDAO.certificadomedico = parts[29];
                                empledoDAO.tiposangre = parts[30];
                                empledoDAO.banco = parts[31];
                                empledoDAO.cuenta = parts[32];
                                empledoDAO.claveinterbancaria = parts[33];
                                empledoDAO.telefono = parts[34];
                                empledoDAO.correo = parts[35];
                                empledoDAO.alergias = parts[36];
                                empledoDAO.enfermedades = parts[37];
                                empledoDAO.contactoemergencia = parts[38];
                                empledoDAO.nombrecontactoemergencia = parts[39];
                                empledoDAO.parentescoprimercontacto = parts[40];
                                empledoDAO.segundocontactoemergencia = parts[41];
                                empledoDAO.nombresegundocontactoemergencia = parts[42];
                                empledoDAO.parentescosegundocontacto = parts[43];
                                boolean existe = ds.exists(empledoDAO);
                                
                                if (existe) {
                                    ds.update(empledoDAO);
                                } else {
                                    ds.insert(empledoDAO);
                                }
                            }
                            ds.commit();
                        } catch(Exception e) {
                            log.error(e.getMessage(), e);

                            try {
                                ds.rollback();
                            } catch(SQLException SQLe) {
                            }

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
                        
                        reader.close();
                        
                        //byte[] data = new byte[(int)sizeInBytes];
                        //uploadedStream.read(data);
                        //uploadedStream.close();

                        //archivoTxt = data;
                    }
                }
                Date fecha = new Date();
                long milisegundos = fecha.getTime();
                nombreArchivo = "datos_" +milisegundos;
                
                mensajeTO.msg = "Archvo ["+ nombreArchivo+".txt] guardado correctamete ";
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
