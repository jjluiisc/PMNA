
function initReporteProductividadSurtido() {
    var $compania = $("#parametros [name=compania]");
    comboRegistros("mx.com.quezada.web.dao.entity.CompaniaDAO", "1 = 1", "razonsocial",
        $compania, "compania", "razonsocial");
        
    notify_info("Listo.");
}

function validaParametrosReporte() {
    var $form = $("#parametros");
    var pass = validaDatosForma($form);
    if (!pass)
        notify_error("Hay errores con los par&aacute;metros, favor de corregirlos.");
    return pass;
}

function generarReporte() {
    if (!validaParametrosReporte())
        return;
    
    var parametros = getValoresForma("#parametros");
    parametros["usuario"] = usuario.usuario;

    var reporte = "ProductividadSurtido";
    
    notify_secondary("Generando Reporte ...");
    
    var complete = function() {
        notify_success("Reporte Generado.");
    };
    download("ExportadorExcel?export="+reporte+getValoresParametros(parametros), complete);
}

function generarReporteII() {
    if (!validaParametrosReporte())
        return;
    
    var parametros = getValoresForma("#parametros");
    parametros["usuario"] = usuario.usuario;

    var reporte = "ProductividadVerificador";
    
    notify_secondary("Generando Reporte ...");
    
    var complete = function() {
        notify_success("Reporte Generado.");
    };
    download("ExportadorExcel?export="+reporte+getValoresParametros(parametros), complete);
}