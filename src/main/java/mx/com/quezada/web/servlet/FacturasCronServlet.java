package mx.com.quezada.web.servlet;

import javax.naming.InitialContext;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.sql.DataSource;

import org.apache.log4j.Logger;

import mx.com.quezada.web.jobs.FacturasEnviaJob;
import mx.com.quezada.web.jobs.FacturasTimbradoJob;

public class FacturasCronServlet extends HttpServlet {
    static Logger log = Logger.getLogger(FacturasCronServlet.class);
    private String dataSourceName = null;


    public DataSource getConnection() throws Exception {
        InitialContext ic = new InitialContext();
        DataSource ds = null; //(DataSource)ic.lookup(dataSourceName);
        return ds;
    }
    
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.dataSourceName = "java:comp/env/"+config.getInitParameter("dataSourceName");
        log.debug("init() ...");    
        
        try {
            DataSource ds = getConnection();
            FacturasTimbradoJob.setDataSource(ds);
            FacturasEnviaJob.setDataSource(ds);
           
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
