package mx.com.quezada.web.to;

import com.atcloud.to.TransferObject;
import java.io.Serializable;

public class TokenTO implements TransferObject, Serializable {
    public String Acompania;
    public String Busuario;
    public String Ctoken;
}