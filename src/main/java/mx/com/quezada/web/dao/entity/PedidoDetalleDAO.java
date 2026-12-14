package mx.com.quezada.web.dao.entity;

import com.atcloud.dao.engine.DatabaseRecord;
import com.atcloud.dao.engine.DatabaseRecordABC;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.util.Numero;
import com.atcloud.web.WebException;
import java.util.Date;
import mx.com.quezada.web.util.Constantes;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

public class PedidoDetalleDAO implements DatabaseRecord, DatabaseRecordABC {
    public String compania = "";
    public int flpedido = 0;
    public String codigo = "";
    public String clave = "";
    public String descripcion = "";
    public double costo = 0.0d;
    public double cantidad = 0.0d;
    public double preciolista = 0.0d;
    public int flpromocion = 0;
    public double ieps = 0.0d;
    public double priva = 0.0d;
    public String tipopromocion = "";
    public double valorpromocion = 0.0d;
    public double precio = 0.0d;
    public double preciocliente = 0.0d;
    public double importe = 0.0d;
    public double prdescuentocomercial = 0.0d;
    public double prdescuento = 0.0d;
    public double descuento = 0.0d;
    public double prieps = 0.0d;
    public double iva = 0.0d;
    public double total = 0.0d;
    public Date femodificacion = null;
    public String precioespecial = "";
    public double surtidas = 0.0d;

    public PedidoDetalleDAO() {
    }

    public PedidoDetalleDAO(String compania, int flpedido, String codigo, String clave) {
        this.compania = compania;
        this.flpedido = flpedido;
        this.codigo = codigo;
        this.clave = clave;
    }

    @Override
    public String getTable() {
        return "PedidoDetalle";
    }

    @Override
    public String getOrder() {
        return "compania, flpedido, codigo, clave";
    }

    @Override
    public String getWhere() {
        return "compania = '"+compania+"' AND flpedido = "+flpedido+" AND codigo = '"+codigo+"'" +" AND clave = '"+clave+"'";
    }

    @Override
    public String getWhereFirst() {
        return "compania = '"+compania+"' AND flpedido = "+flpedido;
    }

    @Override
    public String getWhereNext() {
        return "compania = '"+compania+"' AND flpedido = "+flpedido+" AND codigo > '"+codigo+"'";
    }

    @Override
    public String getWherePrev() {
        return "compania = '"+compania+"' AND flpedido = "+flpedido+" AND codigo < '"+codigo+"'";
    }

    @Override
    public String getWhereLast() {
        return "compania = '"+compania+"' AND flpedido = "+flpedido;
    }

    @Override
    public String getOrderFirst() {
        return "compania, flpedido, codigo, clave";
    }

    @Override
    public String getOrderLast() {
        return "compania, flpedido, codigo, calve DESC";
    }

    @Override
    public void setKey(String[] values) throws Exception {
        compania = values[0];
        flpedido = Integer.parseInt(values[1]);
        codigo = values[2];
        clave = values[3];
    }

    @Override
    public void setValues(String[] values) throws Exception {
        compania = values[0];
        flpedido = Integer.parseInt(values[1]);
        codigo = values[2];
        clave = values[3];
    }

    @Override
    public String toString() {
        return compania+";"+flpedido+";"+codigo+";"+clave;
    }

    public void guarda(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flpedido = Integer.parseInt(json.get("flpedido").toString());
        this.codigo = (String)json.get("codigo");
        this.clave = (String)json.get("clave");

        boolean existe = ds.exists(this);

        ProductoDAO productoDAO = new ProductoDAO();
        productoDAO.compania = this.compania;
        productoDAO.codigo = this.codigo;

        if (!ds.exists(productoDAO))
            throw new WebException("No existe este Producto ["+productoDAO+"].");

        this.clave = (String)json.get("clave");
        if (clave==null||clave.isEmpty()) {
            ClaveAlternaDAO claveAlternaDAO = (ClaveAlternaDAO)ds.first(new ClaveAlternaDAO(), productoDAO.getWhere());
            this.clave = claveAlternaDAO==null ? "" : claveAlternaDAO.clave;
        }

        this.descripcion = productoDAO.descripcion;
        //this.costo = productoDAO.ultimocostocalculado;
        this.cantidad = Double.parseDouble(json.get("cantidad").toString());
        this.prdescuentocomercial = Double.parseDouble(json.get("prdescuentocomercial").toString());
        this.prdescuento = Double.parseDouble(json.get("prdescuento").toString());
        this.femodificacion = new Date();
        this.precioespecial = "0";

        if (this.prdescuentocomercial >= 1.0)
            this.prdescuentocomercial = Numero.redondea2(this.prdescuentocomercial / 100.0);
        if (this.prdescuento >= 1.0)
            this.prdescuento = Numero.redondea2(this.prdescuento / 100.0);

        this.prieps = productoDAO.ieps;
        this.priva = productoDAO.iva;

        // Tasa 0
        String clavepais = (String)json.get("clavepais");
        //if (clavepais!=null&&!clavepais.isBlank()&&!clavepais.equals("MEX"))
        //    this.priva = 0.0;

        this.preciolista = Double.parseDouble(json.get("preciolista").toString());
        this.flpromocion = Integer.parseInt(json.get("flpromocion").toString());
        this.tipopromocion = (String)json.get("tipopromocion");
        //this.valorpromocion = Double.parseDouble(json.get("valorpromocion").toString());

        this.precio = Double.parseDouble(json.get("precio").toString());
        if (precio<=0.0)
            throw new WebException("El Precio ["+precio+"] del Codigo ["+codigo+"] debe de ser mayor a cero.");
        this.preciocliente = Double.parseDouble(json.get("preciocliente").toString());

        // Si hay precio especial
        if (this.precio!=this.preciolista) {
            this.prdescuento = 0.0;
        }
        // Si hay Promocion
        if (this.flpromocion!=0) {
            this.precio = this.preciolista;
            this.prdescuento = 0.0;
        } else {
            this.flpromocion = 0;
            this.tipopromocion = "";
            this.valorpromocion = 0.0d;
        }

        this.calculaNota();

        if (existe) {
            ds.update(this);
        } else {
            ds.insert(this);
        }
    }
    
    public void carga(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);
        
        String productos = (String)json.get("productos");
        if (!productos.isBlank()) {
            String[] tokensl = productos.split(",");
            for(String token : tokensl) {
                if(token.isEmpty())
                    continue;
                ///////////////
                
                PedidoDetalleDAO pedidoDetalleDAO = new PedidoDetalleDAO();
                
                pedidoDetalleDAO.compania = (String)json.get("compania");
                pedidoDetalleDAO.flpedido = Integer.parseInt(json.get("flpedido").toString());
                
                PaqueteDAO paqueteDAO = new PaqueteDAO();
                paqueteDAO.idpaquete = Integer.parseInt(token);
                paqueteDAO.compania =  pedidoDetalleDAO.compania;
                
                if (!ds.exists(paqueteDAO))
                    throw new WebException("No existe este Paquete ["+paqueteDAO+"].");
                
                if(!paqueteDAO.status.equals(Constantes.STATUS_PAQUETE_ALTA))
                    throw new WebException("Este Paquete ["+paqueteDAO+"] tiene otro estado.");
                
                pedidoDetalleDAO.codigo = paqueteDAO.codigo;
                pedidoDetalleDAO.clave = token;
                
                boolean existe = ds.exists(pedidoDetalleDAO);

                ProductoDAO productoDAO = new ProductoDAO();
                productoDAO.compania = pedidoDetalleDAO.compania;
                productoDAO.codigo = pedidoDetalleDAO.codigo;                

                if (!ds.exists(productoDAO))
                    throw new WebException("No existe este Producto ["+productoDAO+"].");
                
                /*if (clave==null||clave.isEmpty()) {
                    ClaveAlternaDAO claveAlternaDAO = (ClaveAlternaDAO)ds.first(new ClaveAlternaDAO(), productoDAO.getWhere());
                    this.clave = claveAlternaDAO==null ? "" : claveAlternaDAO.clave;
                }*/

                pedidoDetalleDAO.descripcion = productoDAO.descripcion;
                //this.costo = productoDAO.ultimocostocalculado;
                pedidoDetalleDAO.cantidad = 1;
                pedidoDetalleDAO.prdescuentocomercial = 0.0;
                pedidoDetalleDAO.prdescuento = 0.0;
                pedidoDetalleDAO.femodificacion = new Date();
                pedidoDetalleDAO.precioespecial = "0";

                if (pedidoDetalleDAO.prdescuentocomercial >= 1.0)
                    pedidoDetalleDAO.prdescuentocomercial = Numero.redondea2(this.prdescuentocomercial / 100.0);
                if (pedidoDetalleDAO.prdescuento >= 1.0)
                    pedidoDetalleDAO.prdescuento = Numero.redondea2(this.prdescuento / 100.0);

                pedidoDetalleDAO.prieps = productoDAO.ieps;
                pedidoDetalleDAO.priva = productoDAO.iva;

                // Tasa 0
                //String clavepais = (String)json.get("clavepais");
                //if (clavepais!=null&&!clavepais.isBlank()&&!clavepais.equals("MEX"))
                //    this.priva = 0.0;

                pedidoDetalleDAO.preciolista = 0;
                pedidoDetalleDAO.flpromocion = 0;
                pedidoDetalleDAO.tipopromocion = "";
                //this.valorpromocion = Double.parseDouble(json.get("valorpromocion").toString());

                pedidoDetalleDAO.precio = productoDAO.precio;
                if (pedidoDetalleDAO.precio<=0.0)
                    throw new WebException("El Precio ["+pedidoDetalleDAO.precio+"] del Codigo ["+token+"] debe de ser mayor a cero.");
                pedidoDetalleDAO.preciocliente = productoDAO.precio;

                // Si hay precio especial
                /*if (pedidoDetalleDAO.precio!=pedidoDetalleDAO.preciolista) {
                    pedidoDetalleDAO.prdescuento = 0.0;
                }
                // Si hay Promocion
                if (pedidoDetalleDAO.flpromocion!=0) {
                    pedidoDetalleDAO.precio = this.preciolista;
                    pedidoDetalleDAO.prdescuento = 0.0;
                } else {
                    pedidoDetalleDAO.flpromocion = 0;
                    pedidoDetalleDAO.tipopromocion = "";
                    pedidoDetalleDAO.valorpromocion = 0.0d;
                }*/

                pedidoDetalleDAO.calculaNota(pedidoDetalleDAO);

                if (existe) {
                    ds.update(pedidoDetalleDAO);
                } else {
                    ds.insert(pedidoDetalleDAO);
                }
                ///////////////
            }
        }
    }

    public void borra(DatabaseServices ds, String[] valores) throws Exception {
        JSONObject json = (JSONObject)JSONValue.parse(valores[0]);

        this.compania = (String)json.get("compania");
        this.flpedido = Integer.parseInt(json.get("flpedido").toString());
        this.codigo = (String)json.get("codigo");
        this.clave = (String)json.get("clave");
        boolean existe = ds.exists(this);

        if (!existe)
            throw new WebException("Esta Recepcion Detalle ["+this+"] no existe.");

        ds.delete(this);
    }

    public void calculaNota() {
        costo = Numero.redondea(costo);
        cantidad = Numero.redondea2(cantidad);
        valorpromocion = Numero.redondea(valorpromocion);

        if (flpromocion!=0 && tipopromocion.compareTo("P")==0)
            precio = valorpromocion;
        if (flpromocion!=0 && tipopromocion.compareTo("D")==0)
            prdescuento = Numero.redondea2(valorpromocion / 100.0d);

        precio = Numero.redondea(precio);
        importe = Numero.redondea(precio * cantidad);
        descuento = Numero.redondea(importe * prdescuento);
        ieps = Numero.redondea((importe - descuento) * prieps);
        iva = Numero.redondea((importe - descuento) * priva);
        total = Numero.redondea(importe - descuento + ieps + iva);
    }
    
    public void calculaNota(PedidoDetalleDAO pedidoDetalleDAO) {
        pedidoDetalleDAO.costo = Numero.redondea(pedidoDetalleDAO.costo);
        pedidoDetalleDAO.cantidad = Numero.redondea2(pedidoDetalleDAO.cantidad);
        pedidoDetalleDAO.valorpromocion = Numero.redondea(pedidoDetalleDAO.valorpromocion);

        if (flpromocion!=0 && pedidoDetalleDAO.tipopromocion.compareTo("P")==0)
            pedidoDetalleDAO.precio = pedidoDetalleDAO.valorpromocion;
        if (pedidoDetalleDAO.flpromocion!=0 && pedidoDetalleDAO.tipopromocion.compareTo("D")==0)
            pedidoDetalleDAO.prdescuento = Numero.redondea2(pedidoDetalleDAO.valorpromocion / 100.0d);

        pedidoDetalleDAO.precio = Numero.redondea(pedidoDetalleDAO.precio);
        pedidoDetalleDAO.importe = Numero.redondea(pedidoDetalleDAO.precio * pedidoDetalleDAO.cantidad);
        pedidoDetalleDAO.descuento = Numero.redondea(pedidoDetalleDAO.importe * pedidoDetalleDAO.prdescuento);
        pedidoDetalleDAO.ieps = Numero.redondea((pedidoDetalleDAO.importe - pedidoDetalleDAO.descuento) * pedidoDetalleDAO.prieps);
        pedidoDetalleDAO.iva = Numero.redondea((pedidoDetalleDAO.importe - pedidoDetalleDAO.descuento) * pedidoDetalleDAO.priva);
        pedidoDetalleDAO.total = Numero.redondea(pedidoDetalleDAO.importe - pedidoDetalleDAO.descuento + pedidoDetalleDAO.ieps + pedidoDetalleDAO.iva);
    }
    
}
