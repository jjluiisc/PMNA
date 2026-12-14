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
import mx.com.quezada.web.bussines.PedidoBussines;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.ListaPrecioDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.dao.entity.PedidoDetalleDAO;
import mx.com.quezada.web.dao.entity.VendedorDAO;
import mx.com.quezada.web.to.MensajeTO;
import org.apache.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

/**
 *
 * @author joelbecerramiranda
 */
public class CreaPedidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(CreaPedidoCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String usuario = request.getParameter("usuario");
            String spedido = request.getParameter("pedido");
            String sdetalles = request.getParameter("detalles");

            log.debug(spedido);
            log.debug(sdetalles);

            if (spedido==null)
                throw new WebException("Debe de especificar el pedido.");
            if (sdetalles==null)
                throw new WebException("Debe de especificar los detalles.");

            JSONObject pedido = (JSONObject)JSONValue.parse(spedido);
            JSONArray detalles = (JSONArray)JSONValue.parse(sdetalles);

            PedidoDAO pedidoDAO = new PedidoDAO();
            ArrayList<MensajeTO> mensajes = new ArrayList<>();

            ds.beginTransaction();

            try {
                VendedorDAO vendedorDAO = new VendedorDAO();
                vendedorDAO.compania = compania;
                vendedorDAO.vendedor = (String)pedido.get("vendedor");
                if (!ds.exists(vendedorDAO))
                    throw new WebException("No existe este Vendedor ["+vendedorDAO+"]");

                ClienteDAO clienteDAO = new ClienteDAO();
                clienteDAO.compania = compania;
                clienteDAO.cliente = (String)pedido.get("cliente");
                if (!ds.exists(clienteDAO))
                    throw new WebException("No existe este Cliente ["+clienteDAO+"]");

                if (clienteDAO.prdescuento==null)
                    clienteDAO.prdescuento = 0.0d;
                if (clienteDAO.listaprecio==null)
                    clienteDAO.listaprecio = 0;

                //
                // Pedido
                //
                // Se cambia la comision por default a 0.04 si es un pedido desde Ecommerce o App
                double prcomision = 0.04;

                PedidoBussines pedidoBussines = new PedidoBussines();
                pedidoDAO = pedidoBussines.agregaPedido(ds, clienteDAO.compania, vendedorDAO.vendedor, clienteDAO.cliente, usuario, prcomision);

                String referencia = (String)pedido.get("referencia");
                if (referencia!=null&&!referencia.isBlank()) {
                    pedidoDAO.referencia = referencia;
                    ds.update(pedidoDAO, new String[] {"referencia"});
                }
                
                String almacen = (String)pedido.get("almacen");
                String surtidor = (String)pedido.get("surtidor");
                if (almacen.isEmpty())
                    throw new WebException("Favor de seleccionar un Chofer");   
                if (almacen!=null&&!almacen.isBlank()){
                    pedidoDAO.almacen = almacen;
                    pedidoDAO.surtidor = surtidor;
                    ds.update(pedidoDAO, new String[] {"almacen, surtidor"});
                }

                String direccion = (String)pedido.get("direccion");
                if (direccion.isEmpty())
                    throw new WebException("Favor de seleccionar una direccion");    
                if (direccion!=null&&!direccion.isBlank()) {
                    pedidoDAO.direccion = direccion;
                    ds.update(pedidoDAO, new String[] {"direccion"});
                }

                String observaciones = (String)pedido.get("observaciones");
                if (observaciones!=null&&!observaciones.isBlank()) {
                    pedidoBussines.guardarObservaciones(ds, pedidoDAO, usuario, "observaciones", observaciones);
                }

                pedidoDAO.enlazado = (String)pedido.get("enlazado");
                ds.update(pedidoDAO, new String[] {"enlazado"});

                //
                // Detalles de Pedido
                //

                for(int indx=0; indx<detalles.size(); indx++) {
                    JSONObject detalle = (JSONObject)detalles.get(indx);

                    ListaPrecioDAO listaPrecioDAO = new ListaPrecioDAO(clienteDAO.compania, detalle.get("codigo").toString(), clienteDAO.listaprecio);
                    if (!ds.exists(listaPrecioDAO))
                        throw new WebException("No existe la Lista de Precio ["+listaPrecioDAO+"].");

                    detalle.put("compania",pedidoDAO.compania);
                    detalle.put("flpedido", pedidoDAO.flpedido);
                    detalle.put("clavepais", pedidoDAO.clavepais);

                    // Si por la version del App, no llega el tipo de promocion, asumo cero
                    if (!detalle.containsKey("tipopromocion")) {
                        detalle.put("flpromocion", "0");
                        detalle.put("tipopromocion", "");
                        detalle.put("valorpromocion", "0.0");
                    }

                    PedidoDetalleDAO pedidoDetalleDAO = new PedidoDetalleDAO();
                    pedidoDetalleDAO.guarda(ds, new String[] {detalle.toString()});
                }

                // Reserva Existencias
                pedidoBussines.reservaExistencias(ds, pedidoDAO, 1.0);
                // Finaliza el Pedido
                pedidoBussines.finalizaPedido(ds, pedidoDAO, usuario);

                // Valida el Pedido
                mensajes = pedidoBussines.validarPedido(ds, pedidoDAO, usuario);

                ds.commit();
            } catch(Exception e) {
                ds.rollback();
                log.error(e.getMessage(), e);
                throw e;
            } finally {
                log.debug("Cierro Conexion ASPEL ...");
            }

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
            e.printStackTrace();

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
