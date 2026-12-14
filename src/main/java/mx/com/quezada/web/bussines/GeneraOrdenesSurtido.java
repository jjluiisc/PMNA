package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDAO;
import mx.com.quezada.web.dao.entity.OrdenSurtidoDetalleDAO;
import mx.com.quezada.web.dao.entity.PedidoBitacoraDAO;
import mx.com.quezada.web.dao.entity.PedidoDAO;
import mx.com.quezada.web.dao.entity.PedidoDetalleDAO;
import mx.com.quezada.web.dao.entity.SurtidorDAO;
import mx.com.quezada.web.util.Configuracion;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author joelbecerram
 */
public class GeneraOrdenesSurtido {
    static Logger log = Logger.getLogger(GeneraOrdenesSurtido.class);
    private DatabaseServices ds;
    private DatabaseServices dsA;
    private ArrayList surtidos;

    public void setDatabaseServices(DatabaseServices ds, DatabaseServices dsA) {
        this.ds = ds;
        this.dsA = dsA;
    }

    public void genera(String registros, String usuario, String equipo) throws Exception {
        //
        // Valida Surtidor
        //
        SurtidorDAO surtidorDAO = (SurtidorDAO)ds.first(new SurtidorDAO(), "equipo = '"+equipo+"' AND estado = 'A'");
        if (surtidorDAO==null)
            throw new WebException("No hay ningun Surtidor de este equipo de Surtido ["+equipo+"]");

        surtidos = new ArrayList();

        String[] tokens = registros.split("\\|");
        for (String token : tokens) {
            if (token.isEmpty())
                continue;
            String[] tokensD = token.split(";");
            if (tokensD.length<2)
                continue;

            PedidoDAO pedidoDAO = new PedidoDAO();
            pedidoDAO.compania = tokensD[0];
            pedidoDAO.flpedido = Numero.getIntFromString(tokensD[1]);

            if (!ds.exists(pedidoDAO))
                throw new WebException("No existe este Pedido ["+pedidoDAO+"]");
            
            if(pedidoDAO.status.equals(Constantes.ESTADO_CANCELADO))
                throw new WebException("El Pedido esta en status["+pedidoDAO.status+"]");
            
            generaOrdenesSurtido(pedidoDAO, usuario, equipo);

            pedidoDAO.status = Constantes.ESTADO_PORSURTIR;
            ds.update(pedidoDAO, new String[] {"status"});

            PedidoBitacoraDAO pedidoBitacoraDAO = new PedidoBitacoraDAO();
            Reflector.copyAllFields(pedidoDAO, pedidoBitacoraDAO);
            pedidoBitacoraDAO.status = Constantes.ESTADO_PORSURTIR;
            pedidoBitacoraDAO.fechabitacora = new Date();
            pedidoBitacoraDAO.usuario = usuario;

            ds.insert(pedidoBitacoraDAO);
        }
    }

    private void generaOrdenesSurtido(PedidoDAO pedidoDAO, String usuario, String equipo) throws Exception {
        String compania = pedidoDAO.compania;

        String catalogos = Configuracion.getInstance().getProperty(compania+".aspel.catalogos");
        if (catalogos==null)
            catalogos = compania;
        
        //
        // Obtengo las Ubicaciones de ASPEL de ese Pedido
        //
        HashMap<String, String> ubicacionesA = new HashMap<>();
        ArrayList<DatabaseRecordEntity> arrayU = dsA.collection(
                "SELECT i.CVE_ART, i.CTRL_ALM FROM PAR_FACTP"+catalogos+" dp "
                +"INNER JOIN INVE"+catalogos+" i ON dp.CVE_ART = i.CVE_ART "
                +"WHERE dp.CVE_DOC = '"+pedidoDAO.documento+"'");
        for(DatabaseRecordEntity record : arrayU) {
            String ean = record.getString("CVE_ART");
            String ubicacion = record.getString("CTRL_ALM");
            if (ubicacion==null)
                ubicacion = "";
            ubicacionesA.put(ean, ubicacion);
        }

        OrdenSurtidoDAO ordenSurtidoDAO = new OrdenSurtidoDAO();
        Reflector.copyAllFields(pedidoDAO, ordenSurtidoDAO);
        ordenSurtidoDAO.flsurtido = GenericDAO.obtenerSiguienteFolio(ds, ordenSurtidoDAO.compania, Constantes.FOLIO_ORDENSURTIDO);
        ordenSurtidoDAO.florden = ordenSurtidoDAO.flsurtido;
        ordenSurtidoDAO.status = Constantes.ESTADO_PENDIENTE;
        ordenSurtidoDAO.fechastatus = new Date();
        ordenSurtidoDAO.usuario = usuario;
        ordenSurtidoDAO.fecha = new Date();
        ordenSurtidoDAO.tiempo = System.currentTimeMillis();
        ordenSurtidoDAO.equipo = equipo;
        ordenSurtidoDAO.surtidor = "";
        ordenSurtidoDAO.fechainicio = null;
        ordenSurtidoDAO.fechatermino = null;
        ordenSurtidoDAO.piezas = 0.0;
        ordenSurtidoDAO.total = 0.0;
        ordenSurtidoDAO.surtidas = 0.0;

        ds.insert(ordenSurtidoDAO);

        OrdenSurtidoBitacoraDAO ordenSurtidoBitacoraDAO = new OrdenSurtidoBitacoraDAO();
        Reflector.copyAllFields(ordenSurtidoDAO, ordenSurtidoBitacoraDAO);
        ordenSurtidoBitacoraDAO.id = null;
        ordenSurtidoBitacoraDAO.fechabitacora = new Date();
        ordenSurtidoBitacoraDAO.usuario = usuario;
        ordenSurtidoBitacoraDAO.status = Constantes.ESTADO_PENDIENTE;

        ds.insert(ordenSurtidoBitacoraDAO);

        int fldsurtido = 1;
        ArrayList<PedidoDetalleDAO> detalles = ds.select(new PedidoDetalleDAO(), pedidoDAO.getWhere());
        for(PedidoDetalleDAO pedidoDetalleDAO : detalles) {
            OrdenSurtidoDetalleDAO ordenSurtidoDetalleDAO = new OrdenSurtidoDetalleDAO();
            Reflector.copyAllFields(pedidoDetalleDAO, ordenSurtidoDetalleDAO);

            //
            // Solo Detalles de Surtido con Piezas
            //
            if (pedidoDetalleDAO.cantidad==0.0)
                continue;

            // Surtimos la cantidad solicitada
            ordenSurtidoDetalleDAO.piezas = pedidoDetalleDAO.cantidad;
            //// Quitamos las piezas facturadas (por los back-orders)
            ////ordenSurtidoDetalleDAO.piezas -= pedidoDetalleDAO.facturadas;

            //
            // Solo Detalles de Surtido con Piezas Positivas
            //
            if (ordenSurtidoDetalleDAO.piezas<=0.0)
                continue;

            ordenSurtidoDetalleDAO.flsurtido = ordenSurtidoDAO.flsurtido;
            ordenSurtidoDetalleDAO.fldsurtido = fldsurtido++;
            ordenSurtidoDetalleDAO.status = "PE";
            ordenSurtidoDetalleDAO.surtidas = 0.0;
            ordenSurtidoDetalleDAO.total = Numero.redondea(ordenSurtidoDetalleDAO.piezas * ordenSurtidoDetalleDAO.precio);

            String ubicacion = ubicacionesA.get(ordenSurtidoDetalleDAO.codigo);
            if (ubicacion==null)
                ubicacion = "";

            ordenSurtidoDetalleDAO.ubicacion = ubicacion;

            ds.insert(ordenSurtidoDetalleDAO);

            ordenSurtidoDAO.piezas += ordenSurtidoDetalleDAO.piezas;
            ordenSurtidoDAO.total += ordenSurtidoDetalleDAO.total;
        }

        ds.update(ordenSurtidoDAO, new String[] {"piezas", "total"});

        surtidos.add(ordenSurtidoDAO);
    }

    public ArrayList getSurtidos() {
        return surtidos;
    }
}
