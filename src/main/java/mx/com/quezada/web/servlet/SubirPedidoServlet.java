package mx.com.quezada.web.servlet;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.CommonServices;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import javax.naming.InitialContext;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import mx.com.quezada.web.bussines.SubePedidoDetector;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.entity.SubePedidoDAO;
import mx.com.quezada.web.to.UsuarioTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileItemFactory;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.log4j.Logger;

public class SubirPedidoServlet extends HttpServlet {
    static Logger log = Logger.getLogger(SubirPedidoServlet.class);
    private String dataSurceName = null;
    private DatabaseServices ds;
    private CommonServices cs;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.dataSurceName = "java:comp/env/"+config.getInitParameter("dataSourceName");
    }

    public Connection getConnection() throws Exception {
        InitialContext ic = new InitialContext();
        DataSource ds = (DataSource)ic.lookup(dataSurceName);
        return ds.getConnection();
    }

    public void processRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
        log.debug("processRequest() ...");

        response.setContentType("application/json");
        response.setHeader("Cache-Control", "no-cache");

        Connection connection = getConnection();
        ds = new DatabaseServices(connection);
        ds.beginTransaction();

        cs = new CommonServices();

        UsuarioTO usuario = (UsuarioTO)request.getSession().getAttribute("usuario");
        if (usuario==null)
            usuario = new UsuarioTO();

        log.debug(Reflector.toStringAllFields(usuario));

        SubePedidoDAO subePedidoDAO = new SubePedidoDAO();
        subePedidoDAO.compania = usuario.compania;
        subePedidoDAO.flsubepedido = GenericDAO.obtenerSiguienteFolio(ds, subePedidoDAO.compania, Constantes.FOLIO_SUBEPEDIDO);
        subePedidoDAO.usuario = usuario.usuario;

        try {
            boolean isMultipart = ServletFileUpload.isMultipartContent(request);
            if (!isMultipart) {
            } else {
                FileItemFactory factory = new DiskFileItemFactory();
                ServletFileUpload upload = new ServletFileUpload(factory);

                // Parse the request
                List items = upload.parseRequest(request);
                log.debug("items: "+items);

                // Process the uploaded items
                Iterator iterator = items.iterator();
                while (iterator.hasNext()) {
                    FileItem item = (FileItem)iterator.next();

                    if (item.isFormField()) {
                        String name = item.getFieldName();
                        String value = item.getString();

                        log.debug("parameter ["+name+"] = "+value);

                        /*switch (name) {
                            case "rfc":
                                subePedidoDAO.rfc = value;
                                break;
                            case "tiponomina":
                                subePedidoDAO.tiponomina = value;
                                break;
                        }*/

                    } else {
                        String fieldName = item.getFieldName();
                        String fileName = item.getName();
                        String contentType = item.getContentType();
                        //boolean isInMemory = item.isInMemory();
                        long sizeInBytes = item.getSize();

                        log.debug("file ["+fieldName+"] = "+fileName+" "+contentType+" len "+sizeInBytes);

                        if (fieldName.compareTo("archivo")==0) {
                            subePedidoDAO.archivo = fileName;
                            subePedidoDAO.tipo = contentType;
                            subePedidoDAO.tamano = (int)sizeInBytes;
                        }

                        InputStream uploadedStream = item.getInputStream();
                        subePedidoDAO.datos = new byte[(int)sizeInBytes];
                        uploadedStream.read(subePedidoDAO.datos);
                        uploadedStream.close();

                        SubePedidoDetector subePedidoDetector = new SubePedidoDetector();
                        subePedidoDAO.clase = subePedidoDetector.getClasePedido(fileName, subePedidoDAO.datos);

                        subePedidoDAO.fecha = new Date();
                        subePedidoDAO.status = "PE";
                        subePedidoDAO.fechaproceso = null;

                        ds.insert(subePedidoDAO);
                    }
                }
            }

            try (PrintWriter out = response.getWriter()) {
                JSON.writeObject(out, subePedidoDAO);
            }

            ds.commit();

        } catch(Exception e) {
            log.error(e.getMessage(), e);

            try {
                ds.rollback();
            } catch(SQLException SQLe) {
                log.error(SQLe.getMessage(), SQLe);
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
