
package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseRecordEntity;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.util.Reflector;
import com.atcloud.web.WebException;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.engine.DatabaseDataSource;
import mx.com.quezada.web.dao.entity.AlmacenDAO;
import mx.com.quezada.web.dao.entity.OrdenTraspasoBitacoraDAO;
import mx.com.quezada.web.dao.entity.OrdenTraspasoDAO;
import mx.com.quezada.web.dao.entity.OrdenTraspasoDetalleDAO;
import mx.com.quezada.web.dao.entity.TraspasoBitacoraDAO;
import mx.com.quezada.web.dao.entity.TraspasoDAO;
import mx.com.quezada.web.dao.entity.TraspasoDetalleDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.util.Configuracion;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author lenovo
 */
public class TraspasoBussines {
    static Logger log = Logger.getLogger(TraspasoBussines.class);
    private ArrayList traspasos;
    
    public TraspasoDAO agregaTraspaso(DatabaseServices ds, String compania, String usuario, int numalmacenorigen, String almacenorigen, int numalmacendestino, String almacendestino) throws Exception {
        int folio = GenericDAO.obtenerSiguienteFolio(ds, compania, Constantes.FOLIO_TRASPASO);

        //AlmacenDAO almacenDAO = new AlmacenDAO();
        //almacenDAO.compania = compania;
        //almacenDAO.descripcion = almacenorigen;
        //if (!ds.exists(almacenDAO))
        //    throw new WebException("No existe este Almacen de Origen ["+almacenDAO+"]");
        
        //int numalmacenorigen = almacenDAO.almacen;
        
        //AlmacenDAO almacenDAO2 = new AlmacenDAO();
        //almacenDAO2.compania = compania;
        //almacenDAO2.descripcion = almacendestino;
        //if (!ds.exists(almacenDAO))
        //    throw new WebException("No existe este Almacen de Destino ["+almacenDAO+"]");
        
        //int numalmacendestino = almacenDAO2.almacen;

        TraspasoDAO traspasoDAO = new TraspasoDAO();
        traspasoDAO.compania = compania;
        traspasoDAO.fltraspaso = folio;
        traspasoDAO.fecreacion = new Date();
        traspasoDAO.femodificacion = new Date();
        traspasoDAO.status = Constantes.ESTADO_PENDIENTE;
        traspasoDAO.usuario = usuario;
        traspasoDAO.numalmacenorigen = numalmacenorigen;
        traspasoDAO.almacenorigen = almacenorigen;
        traspasoDAO.numalmacendestino = numalmacendestino;
        traspasoDAO.almacendestino = almacendestino;

        ds.insert(traspasoDAO);

        TraspasoBitacoraDAO traspasoBitacoraDAO = new TraspasoBitacoraDAO();
        Reflector.copyAllFields(traspasoDAO, traspasoBitacoraDAO);
        traspasoBitacoraDAO.status = Constantes.ESTADO_PENDIENTE;
        traspasoBitacoraDAO.fechabitacora = new Date();
        traspasoBitacoraDAO.usuario = usuario;

        ds.insert(traspasoBitacoraDAO);

        return traspasoDAO;
    }

    public TraspasoDAO guardaTraspaso(DatabaseServices ds, TraspasoDAO traspasoDAO) throws Exception {
        traspasoDAO.femodificacion = new Date();   
        ds.save(traspasoDAO);

        return traspasoDAO;
    }
    
    public void finalizaTraspaso(DatabaseServices ds, TraspasoDAO traspasoDAO, String usuario) throws Exception {
        traspasoDAO.status = Constantes.ESTADO_TRASPASO_FIALIZADO;
        traspasoDAO.femodificacion = new Date();

        ds.update(traspasoDAO, new String[] {"status", "femodificacion"});

        TraspasoBitacoraDAO traspasoBitacoraDAO = new TraspasoBitacoraDAO();
        Reflector.copyAllFields(traspasoDAO, traspasoBitacoraDAO);
        traspasoBitacoraDAO.status = Constantes.ESTADO_TRASPASO_FIALIZADO;
        traspasoBitacoraDAO.fechabitacora = new Date();
        traspasoBitacoraDAO.usuario = usuario;

        ds.insert(traspasoBitacoraDAO);
    }
    
    public void borraTraspaso(DatabaseServices ds, TraspasoDAO traspasoDAO, String usuario) throws Exception {
        traspasoDAO.status = Constantes.ESTADO_BORRADO;
        traspasoDAO.femodificacion = new Date();

        ds.update(traspasoDAO, new String[] {"status", "femodificacion", "usuario"});

        TraspasoBitacoraDAO traspasoBitacoraDAO = new TraspasoBitacoraDAO();
        Reflector.copyAllFields(traspasoDAO, traspasoBitacoraDAO);
        traspasoBitacoraDAO.status = Constantes.ESTADO_BORRADO;
        traspasoBitacoraDAO.fechabitacora = new Date();
        traspasoBitacoraDAO.usuario = usuario;

        ds.insert(traspasoBitacoraDAO);
    }
    
    public void cancelar(DatabaseServices ds, String compania, String usuario, String registros) throws Exception {
        String[] tokens = registros.split("\\|");
        for (String token : tokens) {
            if (token.isEmpty())
                continue;
            String[] tokensD = token.split(";");
            if (tokensD.length<2)
                continue;

            if (compania.compareTo(tokensD[0])!=0)
                throw new WebException("El numero de Compania de la llave ["+tokens[0]+"] es diferente a la Compania ["+compania+"]");

            String fltraspaso = tokensD[1];

            TraspasoDAO traspasoDAO = new TraspasoDAO(compania, Numero.getIntFromString(fltraspaso));
            if (!ds.exists(traspasoDAO))
                throw new WebException("Este Traspaso no existe ["+traspasoDAO+"]");

            if (traspasoDAO.status.compareTo("PE")!=0)
                throw new WebException("Este Traspaso ["+traspasoDAO+"] no esta con estado PE.");

            traspasoDAO.status = Constantes.ESTADO_CANCELADO;
            traspasoDAO.femodificacion = new Date();
            ds.update(traspasoDAO, new String[] {"status", "femodificacion"});

            TraspasoBitacoraDAO traspasoBitacoraDAO = new TraspasoBitacoraDAO();
            Reflector.copyAllFields(traspasoDAO, traspasoBitacoraDAO);
            traspasoBitacoraDAO.status = Constantes.ESTADO_CANCELADO;
            traspasoBitacoraDAO.fechabitacora = new Date();
            traspasoBitacoraDAO.usuario = usuario;

            ds.insert(traspasoBitacoraDAO);

            // Regresa las Existencias Reservadas
            //reservaExistencias(ds, pedidoDAO, -1.0);

            // Si ya genero pedido en ASPEL, faltaria cancelar el pedido en ASPEL
            //if (pedidoDAO.documento!=null&&!pedidoDAO.documento.isEmpty()) {
            //    cancelarPedidoASPEL(ds, pedidoDAO);
            //}
        }
    }
    
    public ArrayList<MensajeTO> ValidarTraspaso(DatabaseServices ds, TraspasoDAO traspasoDAO, String usuario) throws Exception {
        ArrayList<MensajeTO> mensajes = new ArrayList<>();
        if (traspasoDAO.status.compareTo(Constantes.ESTADO_PENDIENTE)!=0)
            throw new WebException("Este Traspaso ["+traspasoDAO+"] no tiene el estado PE.");
        
        String compania = traspasoDAO.compania;
        
        DatabaseDataSource databaseDataSource = new DatabaseDataSource(compania);
        Connection connection = databaseDataSource.getConnection();
        DatabaseServices dsA = new DatabaseServices(connection);
        
        traspasos = new ArrayList();

        traspasoDAO.status = Constantes.ESTADO_VALIDADO;
        ds.update(traspasoDAO, new String[] {"status"});

        TraspasoBitacoraDAO traspasoBitacoraDAO = new TraspasoBitacoraDAO();
        Reflector.copyAllFields(traspasoDAO, traspasoBitacoraDAO);
        traspasoBitacoraDAO.status = Constantes.ESTADO_VALIDADO;
        traspasoBitacoraDAO.fechabitacora = new Date();
        traspasoBitacoraDAO.usuario = usuario;

        ds.insert(traspasoBitacoraDAO);

        if (traspasoDAO.status.compareTo(Constantes.ESTADO_VALIDADO)==0){

            String catalogos = Configuracion.getInstance().getProperty(compania+".aspel.catalogos");
            if (catalogos==null)
                catalogos = compania;

            //
            // Obtengo las Ubicaciones de ASPEL de ese traspaso
            //

            OrdenTraspasoDAO ordenTraspasoDAO = new OrdenTraspasoDAO();
            Reflector.copyAllFields(traspasoDAO, ordenTraspasoDAO);
            ordenTraspasoDAO.flsurtidotraspaso = GenericDAO.obtenerSiguienteFolio(ds, ordenTraspasoDAO.compania, Constantes.FOLIO_SURTIDO_TRASPASO);
            ordenTraspasoDAO.florden = ordenTraspasoDAO.flsurtidotraspaso;
            ordenTraspasoDAO.status = Constantes.ESTADO_PENDIENTE;
            ordenTraspasoDAO.fechastatus = new Date();
            ordenTraspasoDAO.usuario = usuario;
            ordenTraspasoDAO.equipo = traspasoDAO.almacenorigen;
            ordenTraspasoDAO.surtidor = "";
            ordenTraspasoDAO.fechainicio = null;
            ordenTraspasoDAO.fechatermino = null;
            ordenTraspasoDAO.piezas = 0.0;
            ordenTraspasoDAO.surtidas = 0.0;

            ds.insert(ordenTraspasoDAO);

            OrdenTraspasoBitacoraDAO ordenTraspasoBitacoraDAO = new OrdenTraspasoBitacoraDAO();
            Reflector.copyAllFields(ordenTraspasoDAO, ordenTraspasoBitacoraDAO);
            ordenTraspasoBitacoraDAO.id = null;
            ordenTraspasoBitacoraDAO.fechabitacora = new Date();
            ordenTraspasoBitacoraDAO.usuario = usuario;
            ordenTraspasoBitacoraDAO.status = Constantes.ESTADO_PENDIENTE;

            ds.insert(ordenTraspasoBitacoraDAO);

            int fldsurtidotraspaso = 1;
            ArrayList<TraspasoDetalleDAO> detalles = ds.select(new TraspasoDetalleDAO(), traspasoDAO.getWhere());
            for(TraspasoDetalleDAO traspasoDetalleDAO : detalles) {
                OrdenTraspasoDetalleDAO ordenTraspasoDetalleDAO = new OrdenTraspasoDetalleDAO();
                Reflector.copyAllFields(traspasoDetalleDAO, ordenTraspasoDetalleDAO);

                //
                // Solo Detalles de Traspaso con Piezas
                //
                if (traspasoDetalleDAO.cantidad==0.0)
                    continue;

                // Surtimos la cantidad solicitada
                ordenTraspasoDetalleDAO.piezas = traspasoDetalleDAO.cantidad;
                //// Quitamos las piezas facturadas (por los back-orders)
                ////ordenSurtidoDetalleDAO.piezas -= pedidoDetalleDAO.facturadas;

                //
                // Solo Detalles de traspaso con Piezas Positivas
                //
                if (ordenTraspasoDetalleDAO.piezas<=0.0)
                    continue;

                ordenTraspasoDetalleDAO.flsurtidotraspaso = ordenTraspasoDAO.flsurtidotraspaso;
                ordenTraspasoDetalleDAO.fldsurtidotraspaso = fldsurtidotraspaso++;
                ordenTraspasoDetalleDAO.status = "PE";
                ordenTraspasoDetalleDAO.surtidas = 0.0;

                ds.insert(ordenTraspasoDetalleDAO);

                ordenTraspasoDAO.piezas += ordenTraspasoDetalleDAO.piezas;
            }

            ds.update(ordenTraspasoDAO, new String[] {"piezas"});

            traspasos.add(ordenTraspasoDAO);
        }
        
        if(traspasos!=null){
            traspasoDAO.status = Constantes.ESTADO_ASIGNADO;
            ds.update(traspasoDAO, new String[] {"status"});

            TraspasoBitacoraDAO traspasoBitacoraDAO1 = new TraspasoBitacoraDAO();
            Reflector.copyAllFields(traspasoDAO, traspasoBitacoraDAO1);
            traspasoBitacoraDAO1.status = Constantes.ESTADO_ASIGNADO;
            traspasoBitacoraDAO1.fechabitacora = new Date();
            traspasoBitacoraDAO1.usuario = usuario;

            ds.insert(traspasoBitacoraDAO1);
            
            String mensaje = "Traspaso Asignado Correctamente.";

            log.debug(mensaje);
            mensajes.add(new MensajeTO(mensaje, ""));
        }
        
        return mensajes;
    }
    
    public ArrayList getTraspasos() {
        return traspasos;
    }
}
