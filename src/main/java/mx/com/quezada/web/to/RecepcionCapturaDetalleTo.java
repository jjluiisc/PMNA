/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.to;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Luis
 */
public class RecepcionCapturaDetalleTo {
    public Integer flcompra = 0;
    public String compania = "";
    public String status = "";
    public String codigo = "";
    public String descripcion = "";
    public String ubicacion = "";
    public double cantidad = 0.0;
    public List<RecepcionCapturaDetallePaqueteTo> paquetes;
    
    public RecepcionCapturaDetalleTo(){
        paquetes = new ArrayList<RecepcionCapturaDetallePaqueteTo>();
    }
    
}
