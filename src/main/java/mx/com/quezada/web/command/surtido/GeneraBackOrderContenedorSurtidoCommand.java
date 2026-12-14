package mx.com.quezada.web.command.surtido;

import java.io.PrintWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.Numero;
import java.util.ArrayList;
import mx.com.quezada.web.bussines.PedidoBussines;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDAO;
import mx.com.quezada.web.dao.entity.ListaPrecioDAO;
import mx.com.quezada.web.dao.entity.ObservacionesDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.dao.entity.PedidoDetalleDAO;
import mx.com.quezada.web.dao.entity.VendedorDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;
import org.json.simple.JSONObject;

/**
 *
 * @author jbecerra
 */
public class GeneraBackOrderContenedorSurtidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(GeneraBackOrderContenedorSurtidoCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String foliocontenedor = request.getParameter("foliocontenedor");
            String usuario = request.getParameter("usuario");

            //
            //
            //
            ContenedorSurtidoDAO contenedorSurtidoDAO = new ContenedorSurtidoDAO();
            contenedorSurtidoDAO.compania = compania;
            contenedorSurtidoDAO.flcontenedor = Numero.getIntFromString(foliocontenedor);
            if (!ds.exists(contenedorSurtidoDAO))
                throw new WebException("No existe este Contenedor Surtido ["+foliocontenedor+"].");

            if (contenedorSurtidoDAO.compania.compareTo(compania)!=0)
                throw new WebException("Este Contenedor Surtido ["+contenedorSurtidoDAO+"] no es de esta Sucursal ["+compania+"].");

            if (contenedorSurtidoDAO.status.compareTo(Constantes.ESTADO_FACTURADO)!=0)
                throw new WebException("Esta Contenedor Surtido ["+contenedorSurtidoDAO+"] no esta Facturado, su estado es ["+contenedorSurtidoDAO.status+"].");

            PedidoDAO pedidoDAO1 = new PedidoDAO();
            pedidoDAO1.compania = contenedorSurtidoDAO.compania;
            pedidoDAO1.flpedido = contenedorSurtidoDAO.flpedido;
            if (!ds.exists(pedidoDAO1))
                throw new WebException("No existe este Pedido ["+pedidoDAO1+"]");

            PedidoDAO pedidoDAO = new PedidoDAO();
            ArrayList<MensajeTO> mensajes = new ArrayList<>();

            ds.beginTransaction();

            try {
                VendedorDAO vendedorDAO = new VendedorDAO();
                vendedorDAO.compania = compania;
                vendedorDAO.vendedor = pedidoDAO1.vendedor;
                if (!ds.exists(vendedorDAO))
                    throw new WebException("No existe este Vendedor ["+vendedorDAO+"]");

                ClienteDAO clienteDAO = new ClienteDAO();
                clienteDAO.compania = compania;
                clienteDAO.cliente = pedidoDAO1.cliente;
                if (!ds.exists(clienteDAO))
                    throw new WebException("No existe este Cliente ["+clienteDAO+"]");

                if (clienteDAO.prdescuento==null)
                    clienteDAO.prdescuento = 0.0d;
                if (clienteDAO.listaprecio==null)
                    clienteDAO.listaprecio = 0;

                PedidoBussines pedidoBussines = new PedidoBussines();
                pedidoDAO = pedidoBussines.agregaPedido(ds, clienteDAO.compania, vendedorDAO.vendedor, clienteDAO.cliente, usuario, pedidoDAO1.prcomision);

                pedidoDAO.flbackorder = pedidoDAO1.flpedido;
                ds.update(pedidoDAO, new String[] {"flbackorder"});

                if (pedidoDAO1.referencia!=null&&!pedidoDAO1.referencia.isBlank()) {
                    pedidoDAO.referencia = pedidoDAO1.referencia;
                    ds.update(pedidoDAO, new String[] {"referencia"});
                }
                
                if (pedidoDAO1.direccion.isEmpty())
                    throw new WebException("Favor de seleccionar una direccion");    
                if (pedidoDAO1.direccion!=null&&!pedidoDAO1.direccion.isBlank()) {
                    pedidoDAO.direccion = pedidoDAO1.direccion;
                    ds.update(pedidoDAO, new String[] {"direccion"});
                }

                if (pedidoDAO1.observaciones!=null&&pedidoDAO1.observaciones!=0) {
                    ObservacionesDAO observacionesDAO = new ObservacionesDAO(pedidoDAO1.compania, pedidoDAO1.observaciones);
                    if (!ds.exists(observacionesDAO))
                        throw new WebException("No existen las Observaciones ["+observacionesDAO+"]");
                    pedidoBussines.guardarObservaciones(ds, pedidoDAO, usuario, "observaciones", observacionesDAO.observaciones);
                }

                if (pedidoDAO1.enlazado!=null&&!pedidoDAO1.enlazado.isBlank()) {
                    pedidoDAO.enlazado = pedidoDAO1.enlazado;
                    ds.update(pedidoDAO, new String[] {"enlazado"});
                }

                //
                // Detalles de Pedido
                //
                boolean hayDetalles = false;
                
                ArrayList<PedidoDetalleDAO> detalles = ds.select(new PedidoDetalleDAO(), pedidoDAO1.getWhere());
                for(PedidoDetalleDAO pedidoDetalleDAO1 : detalles) {
                    double porsurtir = pedidoDetalleDAO1.cantidad - pedidoDetalleDAO1.surtidas;
                    if (porsurtir<=0.0)
                        continue;

                    JSONObject detalle = new JSONObject();

                    ListaPrecioDAO listaPrecioDAO = new ListaPrecioDAO(clienteDAO.compania, pedidoDetalleDAO1.codigo, clienteDAO.listaprecio);
                    if (!ds.exists(listaPrecioDAO))
                        throw new WebException("No existe la Lista de Precio ["+listaPrecioDAO+"].");

                    detalle.put("compania",pedidoDAO.compania);
                    detalle.put("flpedido", pedidoDAO.flpedido);
                    detalle.put("clavepais", pedidoDAO.clavepais);

                    detalle.put("codigo", pedidoDetalleDAO1.codigo);
                    detalle.put("clave", pedidoDetalleDAO1.clave);
                    detalle.put("cantidad", porsurtir);
                    detalle.put("prdescuentocomercial", pedidoDetalleDAO1.prdescuentocomercial);
                    detalle.put("prdescuento", pedidoDetalleDAO1.prdescuento);
                    detalle.put("preciolista", pedidoDetalleDAO1.preciolista);
                    detalle.put("flpromocion", pedidoDetalleDAO1.flpromocion);
                    detalle.put("tipopromocion", pedidoDetalleDAO1.tipopromocion);
                    detalle.put("valorpromocion", pedidoDetalleDAO1.valorpromocion);
                    detalle.put("precio", pedidoDetalleDAO1.precio);
                    detalle.put("preciocliente", pedidoDetalleDAO1.preciocliente);

                    PedidoDetalleDAO pedidoDetalleDAO = new PedidoDetalleDAO();
                    pedidoDetalleDAO.guarda(ds, new String[] {detalle.toString()});
                    
                    hayDetalles = true;
                }
                
                if (!hayDetalles)
                    throw new WebException("No se genero ningun Detalle de Pedido de Backorder.");

                // Reserva Existencias
                pedidoBussines.reservaExistencias(ds, pedidoDAO, 1.0);
                // Finaliza el Pedido
                pedidoBussines.finalizaPedido(ds, pedidoDAO, usuario);

                // Valida el Pedido
                mensajes = pedidoBussines.validarPedido(ds, pedidoDAO, usuario);

                ds.commit();
            } catch(Exception e) {
                ds.rollback();

                throw e;
            }
            //
            //
            //

            try (PrintWriter out = response.getWriter()) {
                out.write("{");
                out.write("\"mensajes\": ");
                JSON.writeArrayOfObjects(out, mensajes);
                out.write(", \"pedido\": ");
                JSON.writeObject(out, pedidoDAO);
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