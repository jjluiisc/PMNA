
function initReporte() {
    var hoy = getISODateTime();
    hoy = hoy.substring(0,10);
    //$("#parametros [name=fechainicial]").val(hoy);
    //$("#parametros [name=fechafinal]").val(hoy);

    notify_info("Listo.");
}

function validaParametrosReporte() {
    var $form = $("#parametros");
    var pass = validaDatosForma($form);
    if (!pass)
        notify_error("Hay errores con los par&aacute;metros, favor de corregirlos.");
    return pass;
}

function getWhereEmpleados() {
    var parametros = getValoresForma("#parametros");

    var wherePedidos = " 1=1 ";
    
    if (parametros.numero!=="")
        wherePedidos += "AND numero LIKE '%"+parametros.numero+"%' ";
    if (parametros.nombre!=="")
        wherePedidos += "AND nombre LIKE '%"+parametros.nombre+"%' ";
    if (parametros.domicilio!=="")
        wherePedidos += "AND domicilio LIKE '%"+parametros.domicilio+"%' ";
    if (parametros.altaimss!=="" && parametros.altaimss!==" 00:00:00")
        wherePedidos += "AND altaimss = '"+parametros.altaimss+"' ";
    if (parametros.fechanacimiento!=="" && parametros.fechanacimiento!==" 00:00:00")
        wherePedidos += "AND fechanacimiento = '"+parametros.fechanacimiento+"' ";
    if (parametros.nss!=="")
        wherePedidos += "AND nss LIKE '%"+parametros.nss+"%' ";
    if (parametros.rfc!=="")
        wherePedidos += "AND rfc LIKE '%"+parametros.rfc+"%' ";
    if (parametros.curp!=="")
        wherePedidos += "AND curp LIKE '%"+parametros.curp+"%' ";
    if (parametros.puesto!=="")
        wherePedidos += "AND puesto LIKE '%"+parametros.puesto+"%' ";

    
    return wherePedidos;
}

function verDatos() {
    if (!validaParametrosReporte())
        return;

    var fechacellclass = function (row, columnfield, value) {
        var valuecell = sourceGrid.localdata[row][columnfield];
        if (valuecell)
            return "row-green";
        return "row-red";
    };
    
    var parametros = {
        coleccion: "mx.com.quezada.web.collection.EmpleadosCollection",
        where: getWhereEmpleados(),
        height: 370,
        title: "Empleados",
        datafields: [
            {name: "numero", type: "string"},
            {name: "altaimss", type: "date"},
            {name: "estado", type: "string"},
            {name: "servicio", type: "string"},
            {name: "planta", type: "string"},
            {name: "turno", type: "string"},
            {name: "area", type: "string"},
            {name: "nombre", type: "string"},
            {name: "puesto", type: "string"},
            {name: "tipopuesto", type: "string"},
            {name: "prestamomonto", type: "string"},
            {name: "prestamofaltante", type: "string"},
            {name: "curp", type: "string"},
            {name: "rfc", type: "string"},
            {name: "fechanacimiento", type: "date"},
            {name: "nss", type: "string"},
            {name: "domicilio", type: "string"},
            {name: "ultimogradoestudios", type: "string"},
            {name: "titulo", type: "string"},
            {name: "cedula", type: "string"},
            {name: "cartillamilitar", type: "string"},
            {name: "constanciaantecedentes", type: "string"},
            {name: "licenciamanejo", type: "string"},
            {name: "licenciaportacion", type: "string"},
            {name: "pertenecelicenciaempresa", type: "string"},
            {name: "tipolicenciaempresa", type: "string"},
            {name: "retenciones", type: "string"},
            {name: "certificadomedico", type: "string"},
            {name: "tiposangre", type: "string"},
            {name: "banco", type: "string"},
            {name: "cuenta", type: "string"},
            {name: "claveinterbancaria", type: "string"},
            {name: "correo", type: "string"},
            {name: "alergias", type: "string"},
            {name: "enfermedades", type: "string"},
            {name: "contactoemergencia", type: "string"},
            {name: "nombrecontactoemergencia", type: "string"},
            {name: "parentescoprimercontacto", type: "string"},
            {name: "segundocontactoemergencia", type: "string"},
            {name: "nombresegundocontactoemergencia", type: "string"},
            {name: "parentescosegundocontacto", type: "string"},
            {name: "expediente", type: "string"}
        ],
        columns: [
            {text: "Numero", datafield: "numero", width: "10%"},
            {text: "Alta IMSS", datafield: "altaimss", width: "10%", cellsformat: "d/M/yyyy HH:mm:ss"},
            {text: "Estado", datafield: "estado", width: "10%"},
            {text: "Servicio", datafield: "servicio", width: "10%"},
            {text: "Planta", datafield: "planta", width: "10%"},
            {text: "Tuno", datafield: "turno", width: "10%"},
            {text: "Area", datafield: "area", width: "10%"},
            {text: "Nombre", datafield: "nombre", width: "15%"},
            {text: "Puesto", datafield: "puesto", width: "10%"},
            {text: "Tipo puesto", datafield: "tipopuesto", width: "10%"},
            {text: "CAET", datafield: "caet", width: "10%"},
            {text: "Salario", datafield: "salario", width: "10%", cellsalign: "right"},
            {text: "Prestamo monto", datafield: "prestamomonto", width: "10%", cellsalign: "right"},
            {text: "Prestamo faltante", datafield: "prestamofaltante", width: "10%", cellsalign: "right"},
            {text: "CURP", datafield: "curp", width: "10%"},
            {text: "RFC", datafield: "rfc", width: "10%"},            
            {text: "Fecha nacimiento", datafield: "fechanacimiento", width: "10%", cellsformat: "d/M/yyyy HH:mm:ss"},
            {text: "NSS", datafield: "nss", width: "10%"},
            {text: "Domicilio", datafield: "domicilio", width: "20%"},
            {text: "Ultimo grado estudios", datafield: "ultimogradoestudios", width: "10%"},
            {text: "Titulo", datafield: "titulo", width: "10%"},
            {text: "Cedula", datafield: "cedula", width: "10%"},
            {text: "Cartilla militar", datafield: "cartillamilitar", width: "10%"},
            {text: "Constancia antecedentes penales", datafield: "constanciaantecedentes", width: "10%"},            
            {text: "Licencia manejo", datafield: "licenciamanejo", width: "10%"},
            {text: "Licenci portacion", datafield: "licenciaportacion", width: "10%"},
            {text: "Licencia pertenece a la empresa", datafield: "pertenecelicenciaempresa", width: "10%"},
            {text: "Tipo licencia", datafield: "tipolicenciaempresa", width: "10%"},
            {text: "Retenciones", datafield: "retenciones", width: "10%"},
            {text: "Certificado medico", datafield: "certificadomedico", width: "10%"},
            {text: "Tipo sangre", datafield: "tiposangre", width: "10%"},
            {text: "Banco", datafield: "banco", width: "10%"},
            
            {text: "Cuenta", datafield: "cuenta", width: "10%"},
            {text: "Clave interbancaria", datafield: "claveinterbancaria", width: "10%"},
            {text: "Correo", datafield: "correo", width: "10%"},
            {text: "Alergias", datafield: "alergias", width: "10%"},
            {text: "Enfermedades", datafield: "enfermedades", width: "10%"},
            {text: "Contacto emergencia", datafield: "contactoemergencia", width: "10%"},
            {text: "Nombre contacto emergencia", datafield: "nombrecontactoemergencia", width: "10%"},
            {text: "Parentesco contacto", datafield: "parentescoprimercontacto", width: "10%"},            
            {text: "Segundo contacto emergencia", datafield: "segundocontactoemergencia", width: "10%"},
            {text: "Nombre segundo contacto emergencia", datafield: "nombresegundocontactoemergencia", width: "10%"},
            {text: "Parentesco segundo contacto", datafield: "parentescosegundocontacto", width: "10%"},
            {text: "Expediene", datafield: "expediente", width: "10%"}
            
        ]
    };
    
    

    var onFail = function(err) {
        var mensaje = "Error al buscar el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(mensaje);
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            notify_warning(response.mensaje);
        } else {
            notify_error(response.exception);
        }
    };
    var onComplete = function(response) {
        dibujaTablaDatos(parametros, response);
        notify_info("Listo.");
    };
    coleccion(parametros.coleccion, parametros.where, onComplete, onError, onFail);
}

var sourceGrid;

function dibujaTablaDatos(parametros, response) {
    sourceGrid = {
        localdata: response,
        datafields: parametros.datafields,
        datatype: "array"
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_datos\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: parametros.height,
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: parametros.columns
    });

    var $datos = $("#datos");
    $datos.empty();
    $datos.append($grid);
}

/*function generarReporte() {
    if (!validaParametrosReporte())
        return;

    var parametros = getValoresForma("#parametros");
    parametros["compania"] = usuario.compania;
    parametros["usuario"] = usuario.usuario;
    parametros["vendedorUsuario"] = usuario.vendedor;

    var reporte = $("input[name='reporte']:checked").val();

    notify_secondary("Generando Reporte ...");

    var complete = function() {
        notify_success("Reporte Generado.");
    };
    download("ExportadorExcel?export="+reporte+getValoresParametros(parametros), complete);
}*/