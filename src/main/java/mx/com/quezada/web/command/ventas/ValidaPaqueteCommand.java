package mx.com.quezada.web.command.ventas;

import com.atcloud.commerce.services.JSON;
import com.atcloud.dao.engine.DatabaseServices;
import com.atcloud.to.ErrorTO;
import com.atcloud.util.Numero;
import com.atcloud.web.WebCommandInterface;
import com.atcloud.web.WebException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.URL;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import mx.com.quezada.web.dao.entity.PaqueteDAO;
import mx.com.quezada.web.dao.entity.RfidDAO;
import mx.com.quezada.web.to.MensajeTO;
import mx.com.quezada.web.util.Configuracion;
import mx.com.quezada.web.util.Constantes;
import org.apache.log4j.Logger;

/**
 *
 * @author jbecerra
 */
public class ValidaPaqueteCommand implements WebCommandInterface {
    static Logger log = Logger.getLogger(ValidaPaqueteCommand.class.getName());

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response, DatabaseServices ds) throws WebException {
        try {
            String idpaquete = request.getParameter("idpaquete");
            String status = "OK";

            ArrayList<MensajeTO> mensajes = new ArrayList<MensajeTO>();
            
            log.info("Configurando url ...");
            Configuracion configuracion = Configuracion.getInstance();
            
            try {
                ds.beginTransaction();
                /*
                String rutaCarpeta = "C:/Apps/Pmna/verificador";
                String rutaCarpetaLog = "C:/Apps/Pmna/verificador/log";
                try {
                    File directorio = new File(rutaCarpeta);
                    if (directorio.exists() && directorio.isDirectory()) {
                        File[] archivos = directorio.listFiles();
                        for (File archivo : archivos) {
                            int index = archivo.getName().indexOf(".txt");
                            if (index > 0 ) {
                                log.info(rutaCarpeta+"/"+archivo.getName());
                                ////////////////////////////
                                    try (BufferedReader br = new BufferedReader(new FileReader(rutaCarpeta+"/"+archivo.getName()))) {
                                        String linea;
                                        while ((linea = br.readLine()) != null) {
                                            log.info(linea);
                                            PaqueteDAO paqueteDAO = new PaqueteDAO(Numero.getIntFromString(linea));
                                            if (!ds.exists(paqueteDAO))
                                                log.info("No existe este Paquete ["+paqueteDAO+"].");
                                            if(paqueteDAO.status.equals(Constantes.STATUS_PAQUETE_ALTA)){
                                                status = "NOK";
                                                mensajes.add(new MensajeTO("<font color=red>Favor de pagar producto ["+ paqueteDAO.idpaquete + " - " + paqueteDAO.descripcion+"]</font>",status));
                                            }else if (paqueteDAO.status.equals(Constantes.MOVIMIENTO_VENTA)){
                                                mensajes.add(new MensajeTO("<font color=green>Gracias por su compra ["+ paqueteDAO.idpaquete + " - " +  paqueteDAO.descripcion+"]</font>",status));
                                            }
                                            
                                            paqueteDAO.verificado = "1";
                                            ds.update(paqueteDAO, new String[]{"verificado"});
                                        }
                                    } catch (IOException e) {
                                        log.error(e.getMessage(), e);
                                    }
                                    
                                    try {
                                        Path origenPath = FileSystems.getDefault().getPath(rutaCarpeta+"/"+archivo.getName());
                                        Path destinoPath = FileSystems.getDefault().getPath(rutaCarpetaLog+"/"+archivo.getName());
                                        //sobreescribir el fichero de destino si existe y lo copia
                                        Files.move(origenPath, destinoPath, StandardCopyOption.REPLACE_EXISTING);
                                        
                                        File archivoLog = new File(rutaCarpetaLog+"/"+archivo.getName());
                                        if(archivoLog.exists()){
                                            File archivoOrige = new File(rutaCarpeta+"/"+archivo.getName());
                                            if(archivoOrige.delete())
                                                log.info("El fichero ["+rutaCarpeta+"/"+archivo.getName()+"] ha sido borrado satisfactoriamente");
                                            else
                                                log.info("El fichero ["+rutaCarpeta+"/"+archivo.getName()+"] no pudo ser borrado");
                                        }
                                    } catch (IOException ex) {
                                        log.info(ex.getMessage());
                                    }
                                    
                                ////////////////////////////
                            } else {
                                log.info("El archivo ["+archivo.getName()+"]no tiene una extension valida.");
                            }

                        }
                    } else {
                        log.info("La ruta ["+rutaCarpeta+"]no es un directorio válido o no existe.");
                    }
                }catch (Exception e) {
                    log.error(e.getMessage(), e);
                    throw e;
                }*/
                
                try {
                    ////////////////////////////////////////////////////////////
                    String urlString = configuracion.getProperty("paquete.url");
                    int indice = Integer.parseInt(configuracion.getProperty("paquete.indice"));
                    String tipo = configuracion.getProperty("paquete.tipo");
                    log.info("Indice: "+indice);        
        
                    try {
                        // 1. Crear objeto URL
                        URL url = new URL(urlString);

                        // 2. Abrir un InputStream desde la URL
                        // 3. Envolverlo en un InputStreamReader (para caracteres) y luego en BufferedReader (para leer líneas)
                        try (BufferedReader reader = new BufferedReader(new InputStreamReader(url.openStream()))) {
                            String linea;
                            // 4. Leer línea por línea hasta el final del archivo (null)
                            while ((linea = reader.readLine()) != null) {
                                String datos[] = linea.split(",");
                                if(datos.length > 4){
                                    String epc = datos[indice].trim();
                                    String epc_completo = datos[indice].trim();
                                    String fecha = datos[2].trim();
                                    String hora = datos[3].trim();
                                    log.info(epc);
                                    String identificador = "0";
                                    if(tipo.equals("EPC"))
                                        if(epc.length()>=12)
                                            identificador = epc.substring(12);
                                        else
                                            log.info("El tamanio es menor a 12.");
                                    else
                                        identificador = epc;
                                                
                                    log.info(identificador);
                                    int id = 0;
                                    
                                    try{
                                        id = Numero.getIntFromString(identificador);
                                    }catch(Exception e) {
                                        log.error(e.getMessage(), e);
                                        throw e;
                                    }
                                    
                                    PaqueteDAO paqueteDAO = new PaqueteDAO(id);
                                    if (!ds.exists(paqueteDAO))
                                        log.info("No existe este Paquete ["+paqueteDAO+"].");
                                    if(paqueteDAO.status.equals(Constantes.STATUS_PAQUETE_ALTA)){
                                        status = "NOK";
                                        mensajes.add(new MensajeTO("<font color=red>Favor de pagar producto ["+ paqueteDAO.idpaquete + " - " + paqueteDAO.descripcion+"]</font>",status));
                                    }else if (paqueteDAO.status.equals(Constantes.MOVIMIENTO_VENTA)){
                                        mensajes.add(new MensajeTO("<font color=green>Gracias por su compra ["+ paqueteDAO.idpaquete + " - " +  paqueteDAO.descripcion+"]</font>",status));
                                    }

                                    paqueteDAO.verificado = "1";
                                    paqueteDAO.fecha = fecha;
                                    paqueteDAO.hora = hora;
                                    ds.update(paqueteDAO, new String[]{"verificado","fecha","hora"});
                                    
                                    RfidDAO rfidDAO = new RfidDAO();                                    
                                    ds.delete(rfidDAO, "EPC = '"+epc_completo+"'");
                                }
                            }
                        }
                    } catch (IOException e) {
                        log.error(e.getMessage(), e);
                        throw e;
                    }
                    ////////////////////////////////////////////////////////////
                }catch (Exception e) {
                    log.error(e.getMessage(), e);
                    throw e;
                }

                ds.commit();
            } catch(Exception e) {
                ds.rollback();

                log.error(e.getMessage(), e);
                throw e;
            }

            try (PrintWriter out = response.getWriter()) {
                out.write("{");
                out.write("\"mensajes\": ");
                JSON.writeArrayOfObjects(out, mensajes);
                out.write(", \"status\": " + "\""+status+"\"");
                //JSON.writeObject(out, status);
                out.write("}");
            }

        } catch(WebException e) {
            ErrorTO errorTO = new ErrorTO();
            errorTO.fromException(e);

            try {
                PrintWriter out = response.getWriter();
                JSON.writeObject(out, errorTO);
                out.close();

            } catch(Exception ex) {
                throw new WebException(ex.getMessage());
            }

        } catch(Exception e) {
            log.error(e.getMessage(), e);

            ErrorTO errorTO = new ErrorTO();
            errorTO.fromException(e);

            try {
                PrintWriter out = response.getWriter();
                JSON.writeObject(out, errorTO);
                out.close();

            } catch(Exception ex) {
                throw new WebException(ex.getMessage());
            }
        }
    }
}
