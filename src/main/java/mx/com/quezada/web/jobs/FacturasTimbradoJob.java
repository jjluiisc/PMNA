package mx.com.quezada.web.jobs;

import javax.sql.DataSource;

import org.apache.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

//import mx.com.quezada.web.bussines.TimbradoBussines;

public class FacturasTimbradoJob implements Job {
    static Logger log = Logger.getLogger(FacturasTimbradoJob.class);
    private static DataSource dataSource;

    public static void setDataSource(DataSource ds)
    {
        dataSource = ds;
    }
    
    public void execute(JobExecutionContext context)
            throws JobExecutionException {
        log.debug("Init FacturasTimbradoJob...");
        try {
            String[] companias = {
                "01", "02", "03"
            };
            //for(String compania : companias) {
                //TimbradoBussines timbradoBussines = new TimbradoBussines();
                //timbradoBussines.timbraFacturas(compania);
            //}
        } catch(Exception e) {
            log.error(e.getMessage(), e);
            throw new RuntimeException(e);
        } finally {
            log.debug("End FacturasTimbradoJob...");
        }
    }
}
