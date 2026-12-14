package mx.com.quezada.web.to;

public class MensajeArchivoTO {
    public String msg = "";
    public String wrn = "";
    public String archivo = "";

    public MensajeArchivoTO() {
    }

    public MensajeArchivoTO(String msg, String wrn) {
        this.msg = msg;
        this.wrn = wrn;
    }
}
