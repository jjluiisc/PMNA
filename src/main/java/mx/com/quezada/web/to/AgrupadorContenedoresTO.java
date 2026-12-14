/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mx.com.quezada.web.to;

import java.util.ArrayList;
import mx.com.quezada.web.dao.entity.ClienteDAO;

/**
 *
 * @author Luis
 */
public class AgrupadorContenedoresTO {
    public ClienteDAO clienteDAO = null;
    public String compania = null;
    public int flpedido = 0;
    public ArrayList<AgrupadorDetallesContenedoresTO> agrupadorDetallesContenedoresTO = new ArrayList<>();
    public ArrayList<ContenedorSurtidoDetalleAgregadoTO> detallesAgregados = new ArrayList<>();
}
