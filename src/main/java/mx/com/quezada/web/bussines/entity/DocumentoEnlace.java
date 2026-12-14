package mx.com.quezada.web.bussines.entity;

import java.util.Date;

/**
 *
 * @author joelbecerramiranda
 */
public interface DocumentoEnlace {
    public void setEmpresa(String empresa);
    public void setCVE_DOC(String CVE_DOC);
    public void setValoresEnlace(String STATUS, String TIP_DOC_E, String FORMAENVIO, String TIP_DOC_ANT, String DOC_ANT);
    public Date getFECHA_DOC();
    public Integer getDAT_ENVIO();
    public void setDAT_ENVIO(Integer CVE_INFO);
}
