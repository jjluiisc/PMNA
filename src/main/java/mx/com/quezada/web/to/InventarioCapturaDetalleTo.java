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
public class InventarioCapturaDetalleTo {
    public Integer fldcapturainventario = 0;
    public String compania = "";
    public int flcapturainventario = 0;
    public int flinventario = 0;
    public String status = "";
    public String codigo = "";
    public String descripcion = "";
    public String ubicacion = "";
    public double cantidad = 0.0;
    public List<InventarioCapturaDetallePaqueteTo> paquetes;
    
    public InventarioCapturaDetalleTo(){
        paquetes = new ArrayList<InventarioCapturaDetallePaqueteTo>();
    }
    
}
