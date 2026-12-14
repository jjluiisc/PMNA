package mx.com.quezada.web.command;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import java.util.ArrayList;
import mx.com.quezada.web.dao.entity.ClaveAlternaDAO;
import mx.com.quezada.web.to.ClaveAlternaTO;
import mx.com.quezada.web.to.ProductoTO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class ProductoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ProductoCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            if (compania==null)
                throw new WebException("Debe de especificar la Compania");
            String usuario = request.getParameter("usuario");
            if (usuario==null)
                throw new WebException("Debe de especificar el Usuario");
            String codigo = request.getParameter("codigo");
            if (codigo==null)
                throw new WebException("Debe de especificar el Codigo");

            ProductoTO productoTO = new ProductoTO();

            ArrayList productos = ds.collection(new ProductoTO(),
                    "SELECT * FROM Producto WHERE compania = '"+compania+"' AND codigo = '"+codigo+"'");
            if (productos.size()>0)
                productoTO = (ProductoTO)productos.get(0);
            else{
                ArrayList alternas = ds.collection(new ClaveAlternaTO(),
                    "SELECT * FROM ClaveAlterna WHERE compania = '"+compania+"' AND clave = '"+codigo+"'");
                if(alternas.size()>0){
                    ClaveAlternaTO claveAlternaTO = new ClaveAlternaTO();
                    claveAlternaTO = (ClaveAlternaTO)alternas.get(0);
                    
                    ArrayList productosC = ds.collection(new ProductoTO(),
                            "SELECT * FROM Producto WHERE compania = '"+compania+"' AND codigo = '"+claveAlternaTO.codigo+"'");
                    if (productosC.size()>0)
                        productoTO = (ProductoTO)productosC.get(0);
                }
            }
            try (PrintWriter out = response.getWriter()) {
                JSON.writeObject(out, productoTO);
            }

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
}