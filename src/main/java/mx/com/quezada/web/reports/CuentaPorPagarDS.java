package mx.com.quezada.web.reports;

import com.atcloud.dao.engine.DatabaseServices;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.to.CuentaPorPagarTO;
import com.atcloud.util.Fecha;
import java.util.ArrayList;
import java.util.Date;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRField;

/**
 *
 * @author joelbecerram
 */
public class CuentaPorPagarDS implements JRDataSource {
    public ArrayList datos = null;
    public CuentaPorPagarTO documento = null;
    public CompaniaDAO companiaDAO = null;
    private final long ahora = System.currentTimeMillis();
    private final double milisegundosPorDia = (double)(1000 * 60 * 60 * 24);

    public void getData(DatabaseServices ds, String compania, String proveedor) throws Exception {
        companiaDAO = new CompaniaDAO(compania);
        ds.exists(companiaDAO);

        StringBuilder sql = new StringBuilder();

        sql.append("SELECT cp.compania, cp.proveedor, cp.documento, cp.fedocumento, cp.fevencimiento, cp.total, cp.pagado, cp.saldo, ")
            .append("p.razonsocial AS razonsocialproveedor ")
            .append("FROM CuentaPorPagar cp ")
            .append("INNER JOIN Proveedor p USING (compania, proveedor) ")
            .append("WHERE cp.compania = '").append(compania).append("' ");
        if (proveedor!=null)
            sql.append("AND cp.proveedor = '").append(proveedor).append("' ");
        sql.append("ORDER BY cp.proveedor, cp.fevencimiento");

        datos = ds.collection(new CuentaPorPagarTO(), sql.toString());
    }

    @Override
    public Object getFieldValue(JRField jrField) throws JRException {
        long elapsed = 0;
        try {
            elapsed = ahora - documento.fevencimiento.getTime();
        } catch(Exception e) {
        }
        int dias = (int)(elapsed / milisegundosPorDia);

        if (jrField.getName().equals("proveedor")) {
            return documento.proveedor;
        } else if (jrField.getName().equals("razonsocial")) {
            return companiaDAO.razonsocial;
        } else if (jrField.getName().equals("nombre")) {
            return companiaDAO.nombre;
        } else if (jrField.getName().equals("razonsocialproveedor")) {
            return documento.razonsocialproveedor;
        } else if (jrField.getName().equals("documento")) {
            return documento.documento;
        } else if (jrField.getName().equals("fedocumento")) {
            try {
                return Fecha.getFecha(documento.fedocumento);
            } catch(Exception e) {
                return Fecha.getFecha(new Date(0));
            }
        } else if (jrField.getName().equals("fevencimiento")) {
            try {
                return Fecha.getFecha(documento.fevencimiento);
            } catch(Exception e) {
                return Fecha.getFecha(new Date(0));
            }
        } else if (jrField.getName().equals("saldo")) {
            return documento.saldo;
        } else if (jrField.getName().equals("saldo60")) {
            return dias >= 60 ? documento.saldo : 0.0;
        } else if (jrField.getName().equals("saldo30")) {
            return dias >= 30 && dias < 60 ? documento.saldo : 0.0;
        } else if (jrField.getName().equals("saldo15")) {
            return dias >= 15 && dias < 30 ? documento.saldo : 0.0;
        } else if (jrField.getName().equals("saldo0")) {
            return dias >= 0  && dias < 15? documento.saldo : 0.0;
        } else if (jrField.getName().equals("saldonv")) {
            return dias < 0 ? documento.saldo : 0.0;
        }

        return null;
    }

    @Override
    public boolean next() throws JRException {
        if (datos.size()>0) {
            documento = (CuentaPorPagarTO)datos.remove(0);
            return true;
        }
        return false;
    }
}
