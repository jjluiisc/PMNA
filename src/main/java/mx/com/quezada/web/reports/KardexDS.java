package mx.com.quezada.web.reports;

import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Fecha;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.to.KardexTO;

public class KardexDS extends ReporteadorDS {

    public void getData(DatabaseServices ds, String compania, String fechainicial, String fechafinal,
            String linea, String familia, String fabricante, String marca, String existencia, String codigo) throws Exception {
        companiaDAO = new CompaniaDAO(compania);
        ds.exists(companiaDAO);

        StringBuilder sql = new StringBuilder();

        sql.append("SELECT p.compania, p.codigo, p.descripcion, p.costopromedio, IF(ISNULL(p.clavelinea),'',p.clavelinea) AS linea, p.existencia, ")
            .append("k.tipomovimiento, k.femovimiento, k.existencia AS existenciainicial, k.cantidad, k.existenciafinal, k.referencia, k.usuario, ")
            .append("'' AS descripcionlinea ")
            .append("FROM Producto p ")
            //.append("INNER JOIN Linea l USING (compania, linea) ")
            .append("INNER JOIN KardexProducto k USING (compania, codigo) ");
        sql.append("WHERE p.compania = ").append(compania).append(" ");
        if (fechainicial==null&&fechafinal==null)
            sql.append("AND k.femovimiento > '").append(Fecha.getFechaHora(companiaDAO.feiniciomes)).append("' ");
        if (fechainicial!=null&&!fechainicial.isEmpty())
            sql.append("AND k.femovimiento > '").append(fechainicial+" 00:00:00").append("' ");
        if (fechafinal!=null&&!fechafinal.isEmpty())
            sql.append("AND k.femovimiento < '").append(fechafinal+" 23:59:59").append("' ");
        if (linea!=null&&!linea.isBlank())
            sql.append("AND IF(ISNULL(p.clavelinea),'',p.clavelinea) = '").append(linea).append("' ");
        if (familia!=null&&!familia.isBlank())
            sql.append("AND p.familia = '").append(familia).append("' ");
        if (fabricante!=null&&!fabricante.isBlank())
            sql.append("AND p.fabricante = '").append(fabricante).append("' ");
        if (marca!=null&&!marca.isBlank())
            sql.append("AND p.marca = '").append(marca).append("' ");
        if (existencia!=null&&!existencia.isBlank())
            sql.append("AND p.existencia ").append(existencia).append(" ");
        if (codigo!=null&&!codigo.isBlank())
            sql.append("AND p.codigo = '").append(codigo).append("' ");
        sql.append("ORDER BY p.compania, IF(ISNULL(p.clavelinea),'',p.clavelinea), p.codigo, k.femovimiento");

        datos = ds.collection(new KardexTO(), sql.toString());
    }
}
