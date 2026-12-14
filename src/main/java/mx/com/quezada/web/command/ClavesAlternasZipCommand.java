package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.servlet.ServletOutputStream;
import mx.com.quezada.web.to.ClaveAlternaTO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class ClavesAlternasZipCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ClavesAlternasZipCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String fecha = request.getParameter("fecha");
            if (fecha==null)
                throw new WebException("Debe de especificar la fecha");

            ArrayList clavesalternas = ds.collection(new ClaveAlternaTO(),
                    "SELECT * FROM ClaveAlterna WHERE modificacion >= '"+fecha+"'");

            ServletOutputStream sos = response.getOutputStream();
            response.setContentType("application/zip");
            response.setHeader("Content-Disposition", "attachment; filename=\"clavesalternas.zip\"");

            String data = JSON.arrayOfObjects(clavesalternas);
            //
            // Necesario el \n para que se pueda leer linea por linea del lado del cliente
            //
            data = data.replaceAll("},", "},\n");
            byte[] zip = zipData(data);

            sos.write(zip);
            sos.flush();
            sos.close();

        } catch(WebException e) {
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

    private byte[] zipData(String data) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ZipOutputStream zos = new ZipOutputStream(baos);

        zos.putNextEntry(new ZipEntry("clavesalternas.json"));
        zos.write(data.getBytes("UTF-8"));
        zos.closeEntry();

        zos.close();
        baos.close();

        return baos.toByteArray();
    }
}