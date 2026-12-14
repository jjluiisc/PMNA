
function initCaptura() {
    creaGridTraspasos();

    obtenTraspasos();

    notify_info("Listo.");
}

var filterColor = "#FFFECF";
var filtros = {};

function filtroCampo(button, campo) {
    if (button.style.backgroundColor)
        button.style.removeProperty("background-color");
    else
        button.style.backgroundColor = filterColor;
    var aplica = button.style.backgroundColor ? true : false;

    var $input = $("#traspaso-datos [name="+campo+"]");
    filtros[campo] = aplica ? $input.val() : null;

    obtenTraspasos();
}

function aplicaFiltro(campo) {
    var $input = $("#traspaso-datos [name="+campo+"]");
    filtros[campo] = $input.val();

    obtenTraspasos();
}

function obtenTraspasos() {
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
        muestraTraspasos(array);
    };
    var onComplete = function(response) {
        muestraTraspasos(response);
        notify_info("Listo.");
    };

    // Todos los Traspasos
    var where = "p.compania = '"+usuario.compania+"'";

    var properties = getProperties(filtros);
    properties.forEach(function(element) {
        if (filtros[element])
            where += " AND p."+element+" LIKE '%"+filtros[element]+"%'";
    });

    notify_secondary("Buscando los registros de Traspasos ...");
    coleccion("mx.com.quezada.web.collection.TraspasosCollection", where,
        onComplete, onError, onFail);
}

var selectedRows;
var sourceGrid;

function creaGridTraspasos() {
    sourceGrid = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
            {name: "fltraspaso", type: "number"},
            {name: "fecreacion", type: "string"},
            {name: "status", type: "string"},
            {name: "usuario", type: "string"},
            {name: "numalmacenorigen", type: "number"},
            {name: "almacenorigen", type: "string"},
            {name: "numalmacendestino", type: "number"},
            {name: "almacendestino", type: "string"},
            {name: "detalles", type: "number"},
            {name: "cantidad", type: "number"},
            {name: "surtido", type: "number"},
            {name: "recibido", type: "number"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {
        var status = sourceGrid.localdata[row].status;
        if (status==="RE") {
            var selected = selectedRows.get(row);
            return typeof selected==="undefined" ?
                "row-green" : selected ? "row-dark-green" : "row-green";
        }
        else if (status==="CA") {
            var selected = selectedRows.get(row);
            return typeof selected==="undefined" ?
                "row-yellow" : selected ? "row-dark-yellow" : "row-yellow";
        }
        else if (status==="AS") {
            var selected = selectedRows.get(row);
            return typeof selected==="undefined" ?
                "row-blue" : selected ? "row-dark-blue" : "row-blue";
        }
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_traspasos\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Compania", datafield: "compania", width: "5%", cellclassname: cellclass},
            {text: "Folio", datafield: "fltraspaso", width: "5%", cellclassname: cellclass},
            {text: "Estado", datafield: "status", width: "5%", cellclassname: cellclass},
            {text: "Fecha", datafield: "fecreacion", width: "15%", cellclassname: cellclass},
            {text: "Usuario", datafield: "usuario", width: "10%", cellclassname: cellclass},
            {text: "Cve_Alm", datafield: "numalmacenorigen", width: "8%", cellclassname: cellclass},
            {text: "Almacen Origen", datafield: "almacenorigen", width: "15%", cellclassname: cellclass},
            {text: "Cve_Alm", datafield: "numalmacendestino", width: "8%", cellclassname: cellclass},
            {text: "Almacen Destino", datafield: "almacendestino", width: "15%", cellclassname: cellclass},
            {text: "Cantidad", datafield: "cantidad", width: "8%", cellsformat: "f2", cellsalign: "right", cellclassname: cellclass},
            {text: "Can. Salida", datafield: "surtido", width: "8%", cellsformat: "f2", cellsalign: "right", cellclassname: cellclass},
            {text: "Can. Entrada", datafield: "recibido", width: "8%", cellsformat: "f2", cellsalign: "right", cellclassname: cellclass}
        ],
        ready: function() {
            //$grid.jqxGrid("selectrow", 0);
            //$grid.jqxGrid("focus");
        },
        handlekeyboardnavigation: function(event) {
            var key = event.charCode ? event.charCode :
                event.keyCode ? event.keyCode : 0;
            if (key===13) {
                revisaTraspaso();
                return true;
            }
            return false;
        }
    });
    $grid.on("rowunselect", function (event) {
        var unselectedrowindex = event.args.rowindex;

        selectedRows.put(unselectedrowindex, false);
        $grid.jqxGrid("refresh");
    });
    $grid.on("rowselect", function (event) {
        var selectedrowindex = event.args.rowindex;
        if (selectedrowindex===-1)
            return;

        selectedRows.put(selectedrowindex, true);
        $grid.jqxGrid("refresh");

        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
    });

    $("#traspasos").append($grid);
}

function muestraTraspasos(response) {
    sourceGrid.localdata = response;
    selectedRows = new Map();

    var pe = 0;
    var as = 0;
    var re = 0;
    for(var indx=0; indx<response.length; indx++) {
        if (response[indx].status==="PE")
            pe++;
        else if (response[indx].status==="AS")
            as++;
        else if (response[indx].status==="RE")
            re++;
    }

    $("#traspasos-totales input[name=tpe]").val(pe);
    $("#traspasos-totales input[name=tas]").val(as);
    $("#traspasos-totales input[name=tre]").val(re);

    var $grid = $("#grid_traspasos");
    $grid.jqxGrid("updatebounddata", "cells");

    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function nuevoTraspaso() {
    traspasosCaptura();
}

function revisaTraspaso() {
    var $grid = $("#grid_traspasos");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun traspaso.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var selectedrowindex = rowindexes[0];
    var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);

    traspasosCaptura(rowdata);
}

function cancelarTraspaso() {
    if (!validaPermiso("traspasoCancelar"))
        return false;

    var $grid = $("#grid_traspasos");
    var rowindexes = $grid.jqxGrid("getselectedrowindexes");
    if (rowindexes.length===0) {
        var msg = "No ha seleccionado ningun Traspasos.";
        precaucion(msg);
        notify_warning(msg);
        return;
    }

    var documentos = "";
    var registros = "";
    for(var indx=0; indx<rowindexes.length; indx++) {
        var selectedrowindex = rowindexes[indx];
        var rowdata = $grid.jqxGrid("getrowdata", selectedrowindex);
        if (rowdata) {
            if (rowdata.status!=="PE") {
                var msg = "Este Traspaso ["+rowdata.documento+"] no esta con estado PE.";
                precaucion(msg);
                notify_warning(msg);
                return;
            }
            documentos = documentos+rowdata.documento+";";
            registros = registros+rowdata.compania+";"+rowdata.fltraspaso+";"+rowdata.ordencompra+"|";
        }
    }

    var cancelar = function() {
    };
    var aceptar = function() {
        cancelarTraspasosConfirmado(registros);
    };
    pregunta("&iquest;Realmente desea Cancelar los Traspasos <b>["+documentos+"]</b>", aceptar, cancelar);
}

function cancelarTraspasosConfirmado(registros) {
    var data = {
        id: "CancelarTraspasos",
        compania: usuario.compania,
        usuario: usuario.usuario,
        registros: registros
    };

    var onAceptar = function() {
    };
    var onFail = function(err) {
        var msg = "Error al cancelar los registros.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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
    };
    var onComplete = function(response) {
        var complete = function() {
            obtenTraspasos();
        };
        mensaje("<b>Cancelacion de Traspasos terminada correctamente.</b>", complete);
        notify_info("Listo.");
    };

    mvc(data, onComplete, onFail, onError);
}



