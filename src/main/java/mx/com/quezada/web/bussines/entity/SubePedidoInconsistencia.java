package mx.com.quezada.web.bussines.entity;

/**
 *
 * @author joelbecerram
 */
public class SubePedidoInconsistencia {
    public InconsistenciaTipo tipo;
    public String inconsistencia;

    public SubePedidoInconsistencia() {
    }

    public SubePedidoInconsistencia(InconsistenciaTipo tipo, String inconsistencia) {
        this.tipo = tipo;
        this.inconsistencia = inconsistencia;
    }
}
