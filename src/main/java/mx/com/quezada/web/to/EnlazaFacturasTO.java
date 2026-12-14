package mx.com.quezada.web.to;

import com.atcloud.to.TransferObject;
import java.io.Serializable;

public class EnlazaFacturasTO implements TransferObject, Serializable {
    public String compania = "";
    public int flsurtido = 0;
    public int flpedido = 0;
    public String documento = "";
    public String documentofactura = "";
}
