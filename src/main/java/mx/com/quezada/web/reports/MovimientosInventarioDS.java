package mx.com.quezada.web.reports;

import java.util.ArrayList;
import java.util.HashMap;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Fecha;
import mx.com.quezada.web.dao.entity.CompaniaDAO;
import mx.com.quezada.web.to.KardexCantidadTO;
import mx.com.quezada.web.to.MovimientosInventarioTO;

public class MovimientosInventarioDS extends ReporteadorDS {

    public void getData(DatabaseServices ds, String compania, String fechainicial, String fechafinal,
            String linea, String familia, String fabricante, String marca, String existencia, String codigo) throws Exception {
        companiaDAO = new CompaniaDAO(compania);
        ds.exists(companiaDAO);

        StringBuilder sql = new StringBuilder();

        sql.append("SELECT k.compania, k.codigo, k.tipomovimiento, SUM(k.cantidad) AS cantidad ")
            .append("FROM KardexProducto k ");
        sql.append("WHERE k.compania = ").append(compania).append(" ")
            .append("AND k.femovimiento > '").append(Fecha.getFechaHora(companiaDAO.feiniciomes)).append("' ");
        sql.append("GROUP BY k.compania, k.codigo, k.tipomovimiento ");
        sql.append("ORDER BY k.compania, k.codigo, k.tipomovimiento");

        ArrayList datosKardex = ds.collection(new KardexCantidadTO(), sql.toString());

        HashMap<String, KardexCantidadTO> movimientos = new HashMap<>();
        for (Object object : datosKardex) {
            KardexCantidadTO kardexCantidadTO = (KardexCantidadTO)object;
            movimientos.put(kardexCantidadTO.codigo+";"+kardexCantidadTO.tipomovimiento, kardexCantidadTO);
        }

        sql = new StringBuilder();

        sql.append("SELECT p.compania, p.codigo, p.descripcion, p.costopromedio, IF(ISNULL(p.clavelinea),'',p.clavelinea) AS linea, p.existencia, ")
            .append("0 AS existenciaInicial, 0 AS ajustes, 0 AS compras, 0 AS ventas, 0 AS devoluciones, ")
            .append("0 AS mermas, 0 AS traspasos, '' AS descripcionlinea ")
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
        sql.append("GROUP BY p.compania, p.codigo ");
        sql.append("ORDER BY p.compania, IF(ISNULL(p.clavelinea),'',p.clavelinea), p.codigo");

        datos = new ArrayList();

        ArrayList datosMovimientos = ds.collection(new MovimientosInventarioTO(), sql.toString());
        for (Object object : datosMovimientos) {
            MovimientosInventarioTO movInvTO = (MovimientosInventarioTO)object;

            KardexCantidadTO kardexAJI = movimientos.get(movInvTO.codigo+";AJI");
            if (kardexAJI!=null)
                movInvTO.ajustes += (double)kardexAJI.cantidad;
            KardexCantidadTO kardexREM = movimientos.get(movInvTO.codigo+";REM");
            if (kardexREM!=null)
                movInvTO.compras += (double)kardexREM.cantidad;
            KardexCantidadTO kardexVTA = movimientos.get(movInvTO.codigo+";VTA");
            if (kardexVTA!=null)
                movInvTO.ventas += (double)kardexVTA.cantidad;
            KardexCantidadTO kardexVTD = movimientos.get(movInvTO.codigo+";VTD");
            if (kardexVTD!=null)
                movInvTO.ventas += (double)kardexVTD.cantidad;
            KardexCantidadTO kardexDEV = movimientos.get(movInvTO.codigo+";DEV");
            if (kardexDEV!=null)
                movInvTO.devoluciones += (double)kardexDEV.cantidad;
            KardexCantidadTO kardexMER = movimientos.get(movInvTO.codigo+";MER");
            if (kardexMER!=null)
                movInvTO.mermas += (double)kardexMER.cantidad;
            KardexCantidadTO kardexTRA = movimientos.get(movInvTO.codigo+";TRA");
            if (kardexTRA!=null)
                movInvTO.traspasos += (double)kardexTRA.cantidad;

            movInvTO.calcula();

            datos.add(movInvTO);
        }
    }
}
