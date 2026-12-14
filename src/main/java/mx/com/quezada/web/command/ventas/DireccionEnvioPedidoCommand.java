package mx.com.quezada.web.command.ventas;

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
import mx.com.quezada.web.collection.ClienteDireccionesCollection;
import mx.com.quezada.web.dao.entity.ClienteDAO;
import mx.com.quezada.web.dao.entity.DireccionFiscalDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.to.DescripcionDireccionTO;
import org.apache.log4j.Logger;
/**
 *
 * @author jbecerra
 */
public class DireccionEnvioPedidoCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(DireccionEnvioPedidoCommand.class);

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String compania = request.getParameter("compania");
            String pedido = request.getParameter("pedido");

            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.compania = compania;
            pedidoDAO.flpedido = Numero.getIntFromString(pedido);
            if (!ds.exists(pedidoDAO))
                throw new WebException("No existe este Pedido ["+pedidoDAO+"]");

            DescripcionDireccionTO descripcionDireccionTO = new DescripcionDireccionTO();
            if (pedidoDAO.direccion!=null&&!pedidoDAO.direccion.isEmpty()) {
                descripcionDireccionTO.direccion = pedidoDAO.direccion;

                ClienteDireccionesCollection clienteDireccionesCollection = new ClienteDireccionesCollection();
                ArrayList direcciones = ds.collection(clienteDireccionesCollection, clienteDireccionesCollection.getSQL("d.direccion = '"+pedidoDAO.direccion+"'"));

                
                
                if (!direcciones.isEmpty()) {
                    clienteDireccionesCollection = (ClienteDireccionesCollection)direcciones.get(0);
                    descripcionDireccionTO.descripcion = clienteDireccionesCollection.calle
                        +(clienteDireccionesCollection.noexterior.isBlank() ? "" : " No. Ext. "+clienteDireccionesCollection.noexterior)
                        +(clienteDireccionesCollection.nointerior.isBlank() ? "" : " No. Int. "+clienteDireccionesCollection.nointerior);
                    if (clienteDireccionesCollection.colonia!=null) {
                        descripcionDireccionTO.descripcion = descripcionDireccionTO.descripcion
                            +"\n"+clienteDireccionesCollection.dscolonia+", "+clienteDireccionesCollection.dspoblacion
                            +"\n"+clienteDireccionesCollection.dsentidadfederativa+", "+clienteDireccionesCollection.dspais;
                    }
                    descripcionDireccionTO.descripcion = descripcionDireccionTO.descripcion+" C.P.: "+clienteDireccionesCollection.codigopostal;
                }
            }
            if (descripcionDireccionTO.descripcion.isBlank()) {
                ClienteDAO clienteDAO = new ClienteDAO(pedidoDAO.compania, pedidoDAO.cliente);
                if (!ds.exists(clienteDAO))
                    throw new WebException("No existe este Cliente ["+clienteDAO+"]");
                
                DireccionFiscalDAO direccionFiscalDAO = new DireccionFiscalDAO();
                direccionFiscalDAO.direccion = clienteDAO.direccion;

                descripcionDireccionTO.descripcion = direccionFiscalDAO.calle
                    +(direccionFiscalDAO.noexterior==null||direccionFiscalDAO.noexterior.isBlank() ? "" : " No. Ext. "+direccionFiscalDAO.noexterior)
                    +(direccionFiscalDAO.nointerior==null||direccionFiscalDAO.nointerior.isBlank() ? "" : " No. Int. "+direccionFiscalDAO.nointerior);
                if (direccionFiscalDAO.colonia!=null) {
                    descripcionDireccionTO.descripcion = descripcionDireccionTO.descripcion
                        +"\n"+direccionFiscalDAO.colonia+", "+direccionFiscalDAO.poblacion
                        +"\n"+direccionFiscalDAO.entidadfederativa+", "+direccionFiscalDAO.pais;
                }
                descripcionDireccionTO.descripcion = descripcionDireccionTO.descripcion+" C.P.: "+direccionFiscalDAO.codigopostal;
            }

            //
            //
            //

            try (PrintWriter out = response.getWriter()) {
                out.write("{");
                out.write("\"pedido\": ");
                JSON.writeObject(out, pedidoDAO);
                out.write(", \"direccion\": ");
                JSON.writeObject(out, descripcionDireccionTO);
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