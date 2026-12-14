package mx.com.quezada.web.servlet;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import mx.com.quezada.web.bussines.ImportadorBussines;
import org.apache.log4j.Logger;

/**
 *
 * @author joelbecerram
 */
public class ImportadorServlet extends HttpServlet {
    static Logger log = Logger.getLogger(ImportadorServlet.class.getName());

    public void processRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
        ImportadorBussines importadorBussines = new ImportadorBussines();
        importadorBussines.importa();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        try {
            processRequest(request, response);
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            throw new ServletException(ex.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        try {
            processRequest(request, response);
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            throw new ServletException(ex.getMessage());
        }
    }
}
