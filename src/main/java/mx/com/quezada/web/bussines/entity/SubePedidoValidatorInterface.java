package mx.com.quezada.web.bussines.entity;

import com.atcloud.dao.engine.DatabaseServices;
import java.util.ArrayList;
import mx.com.quezada.web.dao.entity.SubePedidoDAO;

/**
 *
 * @author joelbecerram
 */
public interface SubePedidoValidatorInterface {
    public void setDatabaseServices(DatabaseServices ds, DatabaseServices dbA);
    public void validate(SubePedidoDAO subePedidoDAO) throws Exception;
    public SubePedidoCifras getCifras();
    public ArrayList<SubePedidoInconsistencia> getInconsistencias();
    public ArrayList getPedidos();
}
