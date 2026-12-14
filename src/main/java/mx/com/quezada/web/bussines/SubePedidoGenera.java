package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.web.WebException;
import java.util.ArrayList;
import mx.com.quezada.web.collection.PedidosCollection;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.ListaPrecioDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.dao.entity.PedidoDetalleDAO;
import mx.com.quezada.web.dao.entity.PrePedidoDAO;
import mx.com.quezada.web.dao.entity.PrePedidoDetalleDAO;
import mx.com.quezada.web.dao.entity.SubePedidoDAO;
import org.apache.log4j.Logger;
import org.json.simple.JSONObject;

/**
 *
 * @author joelbecerram
 */
public class SubePedidoGenera {
    static Logger log = Logger.getLogger(SubePedidoGenera.class);
    private DatabaseServices ds;
    private DatabaseServices dsA;
    private ArrayList pedidos;

    public void setDatabaseServices(DatabaseServices ds, DatabaseServices dsA) {
        this.ds = ds;
        this.dsA = dsA;
    }

    public void genera(SubePedidoDAO subePedidoDAO, String usuario) throws Exception {
        dsA.beginTransaction();

        try {
            ArrayList<PrePedidoDAO> prePedidos = ds.select(new PrePedidoDAO(), subePedidoDAO.getWhere(), "tiempo");
            for(PrePedidoDAO prePedidoDAO : prePedidos) {
                if (prePedidoDAO.referencia!=null&&!prePedidoDAO.referencia.isBlank()) {
                    //
                    // Valida que el Pedido no exista
                    //
                    PedidoDAO pedidoDAO1 = (PedidoDAO)ds.first(new PedidoDAO(),
                            "compania = '"+prePedidoDAO.compania+"' "
                            +"AND cliente = '"+prePedidoDAO.cliente+"' "
                            +"AND referencia = '"+prePedidoDAO.referencia+"' "
                            +"AND status NOT IN ('CA','BO')");
                    if (pedidoDAO1!=null)
                        throw new WebException("Ya existe un Pedido con este Cliente ["
                                +prePedidoDAO.cliente+"] y Referencia ["
                                +prePedidoDAO.referencia+"].");
                }

                ClienteDAO clienteDAO = new ClienteDAO();
                clienteDAO.compania = prePedidoDAO.compania;
                clienteDAO.cliente = prePedidoDAO.cliente;
                if (!ds.exists(clienteDAO))
                    throw new WebException("No existe este Cliente ["+clienteDAO+"]");

                if (clienteDAO.prdescuento==null)
                    clienteDAO.prdescuento = 0.0d;
                if (clienteDAO.listaprecio==null)
                    clienteDAO.listaprecio = 0;

                String vendedor = clienteDAO.vendedor;
                if (vendedor==null||vendedor.isBlank())
                    vendedor = "    1";
                
                //
                // Pedido
                //
                PedidoBussines pedidoBussines = new PedidoBussines();
                PedidoDAO pedidoDAO = pedidoBussines.agregaPedido(ds, prePedidoDAO.compania, vendedor, prePedidoDAO.cliente, usuario, prePedidoDAO.prcomision);

                pedidoDAO.flsubepedido = prePedidoDAO.flsubepedido;
                pedidoDAO.referencia = prePedidoDAO.referencia;
                ds.update(pedidoDAO, new String[] {"flsubepedido", "referencia"});

                //
                // Direccion de Envio
                //

                //
                // Detalles de Pedido
                //

                ArrayList<PrePedidoDetalleDAO> detalles = ds.select(new PrePedidoDetalleDAO(), prePedidoDAO.getWhere(), "sku");
                for(PrePedidoDetalleDAO prePedidoDetalleDAO : detalles) {
                    JSONObject json = new JSONObject();
                    json.put("compania", pedidoDAO.compania);
                    json.put("flpedido", pedidoDAO.flpedido);
                    json.put("clavepais", pedidoDAO.clavepais);
                    json.put("codigo", prePedidoDetalleDAO.sku);
                    json.put("cantidad", prePedidoDetalleDAO.piezas);
                    json.put("prdescuentocomercial", clienteDAO.prdescuento);
                    json.put("prdescuento", prePedidoDetalleDAO.prdescuento);
                    json.put("flpromocion", prePedidoDetalleDAO.flpromocion);
                    json.put("tipopromocion", prePedidoDetalleDAO.tipopromocion);
                    json.put("valorpromocion", prePedidoDetalleDAO.valorpromocion);
                    json.put("precio", prePedidoDetalleDAO.precio);

                    double preciocliente = Numero.redondea(prePedidoDetalleDAO.precio * (1.0 - prePedidoDetalleDAO.prdescuento));
                    json.put("preciocliente", preciocliente);

                    ListaPrecioDAO listaPrecioDAO = new ListaPrecioDAO(prePedidoDetalleDAO.compania, prePedidoDetalleDAO.sku, clienteDAO.listaprecio);
                    if (!ds.exists(listaPrecioDAO))
                        throw new WebException("No existe la Lista de Precio ["+listaPrecioDAO+"].");
                    json.put("preciolista", listaPrecioDAO.precio);

                    PedidoDetalleDAO pedidoDetalleDAO = new PedidoDetalleDAO();
                    pedidoDetalleDAO.guarda(ds, new String[] {json.toString()});
                }

                // Reserva Existencias
                pedidoBussines.reservaExistencias(ds, pedidoDAO, 1.0);

                /*
                *
                *
                Maria victoria Mejia Lopez <vikymejia@yahoo.com.mx>
                Mon 9/21/2020 7:30 PM
                To: Joel Alejandro Becerra Miranda

                Una vez que sube el pedido que no lo finalice que lo deje como pendiente para que se pueda editar y se pueda seleccionar la dirección de envío, agregar comentario.
                *
                *

                // Finaliza el Pedido
                //pedidoBussines.finalizaPedido(ds, pedidoDAO, usuario);

                // Valida el Pedido
                //ArrayList<MensajeTO> mensajes = pedidoBussines.validarPedido(ds, pedidoDAO, usuario);
                *
                */
            }

            log.debug("Commit ...");
            dsA.commit();
        } catch(Exception e) {
            log.debug("Rollback ...");
            dsA.rollback();

            throw e;
        }

        PedidosCollection pedidosCollection = new PedidosCollection();
        pedidos = ds.collection(pedidosCollection,
                pedidosCollection.getSQL("p.compania = '"+subePedidoDAO.compania+"' AND p.flsubepedido = "+subePedidoDAO.flsubepedido));
    }

    public ArrayList getPedidos() {
        return pedidos;
    }
}
