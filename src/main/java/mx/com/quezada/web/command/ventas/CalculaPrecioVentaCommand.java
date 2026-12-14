package mx.com.quezada.web.command.ventas;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import mx.com.quezada.web.collection.ListaPrecioCollection;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.ProductoDAO;
import mx.com.quezada.web.to.ProductoPedidoTO;
import mx.com.quezada.web.to.PromocionTO;
import mx.com.quezada.web.to.UsuarioTO;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class CalculaPrecioVentaCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(CalculaPrecioVentaCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String cliente = request.getParameter("cliente");
            String codigo = request.getParameter("codigo");
            String listaprecio = request.getParameter("listaprecio");
            String cantidad = request.getParameter("cantidad");

            HttpSession sesion = request.getSession();

            UsuarioTO usuarioTO = (UsuarioTO)sesion.getAttribute("usuario");
            if (usuarioTO==null)
                throw new WebException("No hay sesion del usuario.");

            ClienteDAO clienteDAO = new ClienteDAO(compania, cliente);
            if (!ds.exists(clienteDAO))
                throw new WebException("No existe este Cliente ["+clienteDAO+"].");

            ProductoDAO productoDAO = new ProductoDAO(usuarioTO.compania, codigo);
            if (!ds.exists(productoDAO))
                throw new WebException("No existe este Producto ["+productoDAO+"].");

            ProductoPedidoTO productoPedidoTO = new ProductoPedidoTO();

            productoPedidoTO.agregado = System.currentTimeMillis();
            Reflector.copyAllFields(productoDAO, productoPedidoTO);

            productoPedidoTO.precioespecial = "0";
            productoPedidoTO.usuario = null;

            /*ListaPrecioCollection listaPrecioCollection = new ListaPrecioCollection();
            listaPrecioCollection.compania = usuarioTO.compania;
            listaPrecioCollection.listaprecio = Numero.getIntFromString(listaprecio);
            listaPrecioCollection.codigo = codigo;

            ArrayList listasPrecio = ds.collection(listaPrecioCollection, listaPrecioCollection.getSQL());
            if (listasPrecio.isEmpty()) {
                throw new WebException("No existe el Precio de este Producto ["+productoDAO+"] para la Lista de Precios ["+listaprecio+"].");
            }

            listaPrecioCollection = (ListaPrecioCollection)listasPrecio.get(0);

            productoPedidoTO.listaprecio = listaPrecioCollection.listaprecio;
            */
            productoPedidoTO.precio = productoDAO.precio;

            // Los Pedidos de Clientes especiales no relizan la Validacion de Precios
            //      por eso no importa que vaya el precio en cero
            if (productoPedidoTO.precio<=0.0)
                throw new WebException("El Precio de este Producto ["+productoDAO+"] es menor o igual a cero ["+Numero.getMoneda(productoPedidoTO.precio)+"].");

            if (clienteDAO.prdescuento==null)
                clienteDAO.prdescuento = 0.0d;

            //
            // Busqueda de Promociones
            //
            productoPedidoTO.promociones = (ArrayList<PromocionTO>)ds.collection(new PromocionTO(),
                    "SELECT * FROM Promocion WHERE compania = '"+productoPedidoTO.compania
                    +"' AND (cliente IS NULL OR cliente = '"+cliente+"') AND codigo = '"+productoPedidoTO.codigo
                    +"' AND status = 'PE' AND feiniciovigencia <= now() AND (fefinvigencia IS NULL OR fefinvigencia >= now()) "
                    +"ORDER BY escala DESC");

            productoPedidoTO.existencia = productoDAO.existencia;
            productoPedidoTO.prieps = productoDAO.ieps;
            productoPedidoTO.priva = productoDAO.iva;
            productoPedidoTO.cantidad = Numero.getDoubleFromString(cantidad);
            productoPedidoTO.prdescuento = clienteDAO.prdescuento;
            if (productoPedidoTO.prdescuento > 1.0)
                productoPedidoTO.prdescuento = Numero.redondea2(clienteDAO.prdescuento / 100.0);

            productoPedidoTO.calculaNota();

            try (PrintWriter out = response.getWriter()) {
                out.write("{");
                out.write("\"detalle\": ");
                JSON.writeObject(out, productoPedidoTO);
                out.write(", \"promociones\": ");
                JSON.writeArrayOfObjects(out, productoPedidoTO.promociones);
                out.write("}");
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
