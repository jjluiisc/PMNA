package mx.com.quezada.web.modelo;

import com.atcloud.util.Fecha;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Date;
import org.apache.log4j.Logger;

public class MODFactory {
    static Logger log = Logger.getLogger(MODFactory.class.getName());

    public String creaArchivo(Object header, ArrayList detalles) {
        StringBuilder out = new StringBuilder();

        out.append("<?xml version=\"1.0\" standalone=\"yes\"?>");
        out.append("<DATAPACKET Version=\"2.0\">");
        out.append("<METADATA>");
        out.append("<FIELDS>");
        //
        // HEADER fields
        //
        StringBuilder values = new StringBuilder();
        Field[] fields = header.getClass().getFields();
        for (Field field : fields) {
            try {
                String name = field.getName();
                Object value = field.get(header);

                String fieldtypename = field.getType().getSimpleName();
                String fieldtype = "";
                String width = "";
                switch(fieldtypename) {
                    case "MODString":
                        fieldtype = "string";
                        width = "width=\""+((MODString)value).getLen()+"\"";
                        value = ((MODString)value).getValue();
                        break;
                    case "MODInteger":
                        fieldtype = "i"+((MODInteger)value).getLen();
                        value = ((MODInteger)value).getValue();
                        break;
                    case "Date":
                        fieldtype = "dateTime";
                        value = value==null ? null : Fecha.getFormat("yyyyMMdd", (Date)value);
                        break;
                    case "Double":
                        fieldtype = "r8";
                        break;
                    case "Short":
                        fieldtype = "i4";
                        break;
                    case "Integer":
                        fieldtype = "i8";
                        break;
                }

                out.append("<FIELD attrname=\"").append(name).append("\" fieldtype=\"").append(fieldtype).append("\" ")
                        .append(width).append("/>");
                if (value!=null)
                    values.append(name).append("=\"").append(value).append("\" ");
            } catch(Exception e) {
                log.error(e.getMessage(), e);
            }
        }
        //
        out.append("<FIELD attrname=\"dtfield\" fieldtype=\"nested\">");
        out.append("<FIELDS>");

        //
        // DETAIL fields
        //
        Object detalle = detalles.get(0);
        Field[] fieldsDetalle = detalle.getClass().getFields();
        for (Field field : fieldsDetalle) {
            try {
                String name = field.getName();
                Object value = field.get(detalle);

                String fieldtypename = field.getType().getSimpleName();
                String fieldtype = "";
                String width = "";
                switch(fieldtypename) {
                    case "MODString":
                        fieldtype = "string";
                        width = "width=\""+((MODString)value).getLen()+"\"";
                        break;
                    case "MODInteger":
                        fieldtype = "i"+((MODInteger)value).getLen();
                        break;
                    case "Date":
                        fieldtype = "dateTime";
                        break;
                    case "Double":
                        fieldtype = "r8";
                        break;
                    case "Short":
                        fieldtype = "i4";
                        break;
                    case "Integer":
                        fieldtype = "i8";
                        break;
                }

                out.append("<FIELD attrname=\"").append(name).append("\" fieldtype=\"").append(fieldtype).append("\" ")
                        .append(width).append("/>");
            } catch(Exception e) {
                log.error(e.getMessage(), e);
            }
        }

        //out.append("<FIELD attrname=\"LINK_FIELD\" fieldtype=\"ui4\" hidden=\"true\" linkfield=\"true\"/>");
        out.append("</FIELDS>");
        out.append("<PARAMS />");
        out.append("</FIELD>");
        out.append("</FIELDS>");
        out.append("<PARAMS />");
        out.append("</METADATA>");
        out.append("<ROWDATA>");
        out.append("<ROW ").append(values.toString()).append(">");
        out.append("<dtfield>");

        //
        // DETAIL data
        //
        int row = 0;
        for(Object object : detalles) {
            detalle = object;
            row ++;
            values = new StringBuilder();
            for (Field field : fieldsDetalle) {
                try {
                    String name = field.getName();
                    Object value = field.get(detalle);
                    if (value==null)
                        continue;

                    String fieldtypename = field.getType().getSimpleName();
                    switch(fieldtypename) {
                        case "MODString":
                            value = ((MODString)value).getValue();
                            break;
                        case "MODInteger":
                            value = ((MODInteger)value).getValue();
                            break;
                        case "Date":
                            value = Fecha.getFormat("yyyyMMdd", (Date)value);
                            break;
                    }

                    if (value!=null)
                        values.append(name).append("=\"").append(value).append("\" ");
                } catch(Exception e) {
                    log.error(e.getMessage(), e);
                }
            }
            out.append("<ROWdtfield ").append(values.toString()).append(" />");
        }
        //
        out.append("</dtfield>");
        out.append("</ROW>");
        out.append("</ROWDATA>");
        out.append("</DATAPACKET>");

        return out.toString();
    }
}
