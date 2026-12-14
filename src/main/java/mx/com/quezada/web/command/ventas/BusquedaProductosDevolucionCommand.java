package mx.com.quezada.web.command.ventas;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import mx.com.quezada.web.to.ProductoBusquedaTO;
import mx.com.quezada.web.to.UsuarioTO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class BusquedaProductosDevolucionCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(BusquedaProductosDevolucionCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String valor = request.getParameter("valor");
            String referencia = request.getParameter("referencia");
            if (valor==null)
                valor = "";

            String compania = "";

            HttpSession sesion = request.getSession();
            UsuarioTO usuarioTO = (UsuarioTO)sesion.getAttribute("usuario");
            if (usuarioTO!=null)
                compania = usuarioTO.compania;

            StringBuilder sql = new StringBuilder();

            /*
            * Busca en el Nombre y en Codigo tipo LIKE
            */ 
            sql.append("SELECT p.compania, p.codigo, '' AS clave, p.descripcion, p.unidadmedida, p.unidadesempaque, ")
                .append("p.reservada, p.existencia, RD.costo AS costopromedio, p.ultimocosto, p.status, p.clasificacion, p.modificacion, ")
                .append("p.minimo, p.maximo, p.marca, p.fechaalta, p.feultmovimiento ")
                .append("FROM  recepcion R ")
                .append("INNER JOIN recepciondetalle RD ON R.flrecepcion = RD.flrecepcion AND R.compania = RD.compania ")
                .append("INNER JOIN producto p ON RD.codigo = p.codigo AND RD.compania = p.compania ");
            sql.append("WHERE p.compania = '").append(compania).append("' ")
                .append("AND R.referencia = '"+referencia+"' ")
                .append("AND (p.descripcion LIKE '%").append(valor).append("%' OR p.codigo LIKE '%").append(valor).append("%') ")
                .append("AND p.status = 'A' AND clasificacion = 'V' ");
            sql.append("ORDER BY p.descripcion");

            ArrayList productos = ds.collection(new ProductoBusquedaTO(), sql.toString());

            try (PrintWriter out = response.getWriter()) {
                JSON.writeArrayOfObjects(out, productos, new ProductoBusquedaTO());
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
}
