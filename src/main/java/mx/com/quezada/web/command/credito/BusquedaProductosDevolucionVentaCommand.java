
package mx.com.quezada.web.command.credito;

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
import mx.com.quezada.web.command.ventas.BusquedaProductosDevolucionCommand;
import mx.com.quezada.web.to.ProductoBusquedaTO;
import mx.com.quezada.web.to.UsuarioTO;
import org.apache.log4j.Logger;

/**
 *
 * @author Usuario
 */
public class BusquedaProductosDevolucionVentaCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(BusquedaProductosDevolucionVentaCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String valor = request.getParameter("valor");
            String documento = request.getParameter("documento");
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
            /*
            sql.append("SELECT p.compania, p.codigo, '' AS clave, p.descripcion, p.unidadmedida, p.unidadesempaque, ")
                .append("p.reservada, p.existencia, fd.PREC AS precio, fd.COST AS costopromedio, p.iva AS priva, p.ultimocosto, p.status, p.clasificacion, p.modificacion, ")
                .append("p.minimo, p.maximo, p.marca, p.fechaalta, p.feultmovimiento ")
                .append("FROM factf f ")
                .append("INNER JOIN par_factf fd ON f.compania = fd.compania AND f.CVE_DOC = fd.CVE_DOC ")
                .append("INNER JOIN producto p ON fd.CVE_ART = p.codigo AND fd.compania = p.compania ");
            sql.append("WHERE p.compania = '").append(compania).append("' ")
                .append("AND f.CVE_DOC = '"+documento+"' ")
                .append("AND (p.descripcion LIKE '%").append(valor).append("%' OR p.codigo LIKE '%").append(valor).append("%') ")
                .append("AND p.status = 'A' AND clasificacion = 'V' ");
            sql.append("ORDER BY p.descripcion");
            */
            
            sql.append("SELECT p.compania, p.codigo, fd.clave, p.descripcion, p.unidadmedida, p.unidadesempaque, ")
                .append("p.reservada, p.existencia, fd.precio AS precio, fd.costo AS costopromedio, p.iva AS priva, p.ultimocosto, p.status, p.clasificacion, p.modificacion, ")
                .append("p.minimo, p.maximo, p.marca, p.fechaalta, p.feultmovimiento ")
                .append("FROM pedido f ")
                .append("INNER JOIN PedidoDetalle fd ON f.compania = fd.compania AND f.flpedido = fd.flpedido ")
                .append("INNER JOIN producto p ON fd.codigo = p.codigo AND fd.compania = p.compania  ");
            sql.append("WHERE p.compania = '").append(compania).append("' ")
                .append("AND f.documento = '"+documento.trim()+"' ")
                .append("AND (p.descripcion LIKE '%").append(valor.trim()).append("%' OR p.codigo LIKE '%").append(valor.trim()).append("%') ");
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
