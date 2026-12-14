package mx.com.quezada.web.bussines;

import com.atcloud.dao.engine.DatabaseServices;
import java.util.ArrayList;
import mx.com.quezada.web.dao.entity.AlmacenDAO;
import org.apache.log4j.Logger;

/**
 *
 * @author joelbecerramiranda
 */
public class AlmacenBusiness {
    static Logger log = Logger.getLogger(AlmacenBusiness.class.getName());

    private DatabaseServices ds;

    public void setDatabaseServices(DatabaseServices ds) {
        this.ds = ds;
    }

    public ArrayList<AlmacenDAO> obtenAlmacenes(String usuario, String compania,
            String where, String order, String limit) throws Exception {
        ArrayList<AlmacenDAO> almacenes = ds.select(new AlmacenDAO(),
                "compania = '"+compania+"' "
                        +(where==null||where.isEmpty() ? "" : "AND "+where),
                order+" LIMIT "+limit);
        return almacenes;
    }
}
