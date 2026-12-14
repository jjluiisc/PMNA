package mx.com.quezada.web.jobs;

import javax.sql.DataSource;
import org.apache.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

//import mx.com.quezada.web.bussines.TimbradoBussines;

public class FacturasEnviaJob implements Job {
    static Logger log = Logger.getLogger(FacturasEnviaJob.class);
    private static DataSource dataSource;
    
    public static void setDataSource(DataSource ds)
    {
        dataSource = ds;
    }
    public void execute(JobExecutionContext context)
            throws JobExecutionException {
        log.debug("Init JobExecutionContext...");
        
        try {
            String[] companias = {
                "01", "02", "03"
            };
            //for(String compania : companias) {
                //TimbradoBussines timbradoBussines = new TimbradoBussines();
                //timbradoBussines.enviaFacturas(compania);
            //}
        } catch(Exception e) {
            log.error(e.getMessage(), e);
            throw new RuntimeException(e);
        } finally {
            log.debug("End FacturasEnviaJob...");
        }
    }
}
