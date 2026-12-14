package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseServices;
import java.lang.reflect.Field;
import mx.com.quezada.web.dao.GenericDAO;
import mx.com.quezada.web.dao.entity.ContenedorSurtidoDAO;
import mx.com.quezada.web.dao.entity.ObservacionesDAO;
import mx.com.quezada.web.util.Constantes;

/**
 *
 * @author joelbecerramiranda
 */
public class ContenedorSurtidoBussines {
    
    public int guardarObservaciones(DatabaseServices ds, ContenedorSurtidoDAO contenedorSurtidoDAO, String usuario, String campo, String observaciones) throws Exception {
        Field field = contenedorSurtidoDAO.getClass().getField(campo);
        Integer flobservaciones = (Integer)field.get(contenedorSurtidoDAO);

        if (flobservaciones==null||flobservaciones==0) {
            flobservaciones = GenericDAO.obtenerSiguienteFolio(ds, contenedorSurtidoDAO.compania, Constantes.FOLIO_OBSERVACIONES);
            field.set(contenedorSurtidoDAO, flobservaciones);

            ds.update(contenedorSurtidoDAO, new String[] {campo});
        }

        ObservacionesDAO observacionesDAO = new ObservacionesDAO(contenedorSurtidoDAO.compania, flobservaciones);
        observacionesDAO.observaciones = observaciones;
        observacionesDAO.usuario = usuario;

        ds.save(observacionesDAO);

        return flobservaciones;
    }    
}
