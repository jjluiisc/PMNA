package mx.com.quezada.web.to;

import java.util.ArrayList;
import mx.com.quezada.web.dao.entity.AlmacenDAO;
import mx.com.quezada.web.dao.entity.InventarioDAO;
import mx.com.quezada.web.dao.entity.UbicacionDAO;

/**
 *
 * @author joelbecerramiranda
 */
public class InventarioAlmacenResponse {
    public AlmacenDAO almacenDAO;
    public InventarioDAO inventarioDAO;
    public ArrayList<UbicacionDAO> ubicaciones;
}
