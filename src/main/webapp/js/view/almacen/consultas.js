function initReporte() {
    creaGridInventarios();
    
    obtenInventarios();
        
    notify_info("Listo.");
}

function creaGridInventarios() {
    sourceGrid = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
            {name: "flinventario", type: "number"},
            {name: "descripcion", type: "string"},
            {name: "feinicio", type: "string"},
            {name: "fetermino", type: "string"},
            {name: "status", type: "string"},
            {name: "fase", type: "string"},
            {name: "fefase", type: "string"},
            {name: "feprimerconteo", type: "string"},
            {name: "fesegundoconteo", type: "string"},
            {name: "fetercerconteo", type: "string"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {
        //var selected = selectedRows.get(row);
        //var status = sourceGrid.localdata[row].status;
        //if (status==="CE")
            //return selected ? "row-dark-green" : "row-green";
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_inventarios\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Inventario", datafield: "flinventario", width: "8%", cellclassname: cellclass},
            {text: "Estado", datafield: "status", width: "14%", cellclassname: cellclass},
            {text: "Fase", datafield: "fase", width: "14%", cellclassname: cellclass},
            {text: "Descripcion", datafield: "descripcion", width: "25%", cellclassname: cellclass},
            {text: "Fecha", datafield: "feinicio", width: "15%", cellclassname: cellclass}
        ],
        ready: function() {
            //$grid.jqxGrid("selectrow", 0);
            //$grid.jqxGrid("focus");
        }
    });
    $grid.on("rowunselect", function (event) {
        var unselectedrowindex = event.args.rowindex;

        $grid.jqxGrid("refresh");
    });
    $grid.on("rowselect", function (event) {
        var selectedrowindex = event.args.rowindex;
        if (selectedrowindex===-1)
            return;

        $grid.jqxGrid("refresh");

        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            pasaValoresForma("#parametrosReportes", rowdata);
        }
    });

    $("#inventarios").append($grid);
}

function obtenInventarios() {
    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al buscar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
        notify_error(msg);
    };
    var onError = function(response) {
        if (response.exception.indexOf("WebException")!==-1) {
            precaucion(response.mensaje, onAceptar);
            notify_warning(response.mensaje);
        } else {
            error(response.exception, onAceptar);
            notify_error(response.exception);
        }
        var array = {};
        muestraInventarios(array);
    };
    var onComplete = function(response) {
        muestraInventarios(response);
        $("#parametrosReportes [name=flinventario]").val("");
        notify_info("Listo.");
    };
    
    var filtrofecha = "";
    var parametros = getValoresForma("#parametros");
    if(parametros["feinicio"] != null && parametros["feinicio"] != "" && parametros["feinicio"] != undefined){
        filtrofecha = " AND feinicio between '"+parametros["feinicio"]+" 00:00:00' AND '"+parametros["feinicio"]+" 23:59:59'";
    }
    var where = "compania = '"+usuario.compania+"' AND status = 'FI' "+ filtrofecha;

    notify_secondary("Buscando los inventarios ...");
    coleccion("mx.com.quezada.web.collection.InventariosCollection", where,
        onComplete, onError, onFail);
}

function muestraInventarios(response) {
    currentOrder = [];
    sourceGrid.localdata = response;

    var $grid = $("#grid_inventarios");
    $grid.jqxGrid("updatebounddata", "cells");
    $grid.jqxGrid("removesort");
    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function filtroCampo() {
    obtenInventarios();
}

function valuacionInventarioConteo(conteo) {
    var flinventario = $("#parametrosReportes [name=flinventario]").val();
    
    if(flinventario != null && flinventario != "" && flinventario != undefined){
        download("ExportadorExcel?export=ValuacionInventarioConteo&compania="+usuario.compania+"&flinventario="+flinventario+"&conteo="+conteo);
    }else{
        var msg = "Primero debe seleccionar un registro";
        notify_error(msg);
    }
}

function diferenciasInventarioConteo(conteo) {
    var flinventario = $("#parametrosReportes [name=flinventario]").val();
    
    if(flinventario != null && flinventario != "" && flinventario != undefined){
        download("ExportadorExcel?export=DiferenciasInventarioConteo&compania="+usuario.compania+"&flinventario="+flinventario+"&conteo="+conteo);
    }else{
        var msg = "Primero debe seleccionar un registro";
        notify_error(msg);
    }
}

function archivoInventario() {
    var aceptar = function() {
        archivoInventarioValidado();
    };
    pregunta("Este proceso <b>GENERA EL ARCHIVO DE EXCEL CON LA TOMA DE INVENTARIO.</b><br>"
            +"&iquest;Realmente desea continuar?", aceptar);
}

function archivoInventarioValidado() {
    var flinventario = $("#parametrosReportes [name=flinventario]").val();
    
    if(flinventario != null && flinventario != "" && flinventario != undefined){
        download("ExportadorExcel?export=ArchivoInventario&compania="+usuario.compania+"&flinventario="+flinventario);
    }else{
        var msg = "Primero debe seleccionar un registro";
        notify_error(msg);
    }
}