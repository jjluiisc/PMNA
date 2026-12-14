
function initCaptura() {
    creaGridListaPrecios();
    obtenListaPrecios();
    var $codigo = $("#listaprecio-datos [name=codigo]");

    var complete = function(record) {
        tengoProducto(record);
    };
    autoBusquedaCodigo($codigo, complete);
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

    var $input = $("#listaprecio-datos [name="+campo+"]");
    filtros[campo] = aplica ? $input.val() : null;

    obtenListaPrecios();
}

function obtenListaPrecios() {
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
        muestraListaPrecios(array);
    };
    var onComplete = function(response) {
        muestraListaPrecios(response);
        notify_info("Listo.");
    };

    // Todos los pedidos
    var where = "l.compania = '"+usuario.compania+"'";

    var properties = getProperties(filtros);
    properties.forEach(function(element) {
        if (filtros[element])
            if(element == 'descripcion')
                where += " AND p."+element+" LIKE '%"+filtros[element]+"%'";
            else
                where += " AND l."+element+" LIKE '%"+filtros[element]+"%'";
    });

    notify_secondary("Buscando los registros de Listas de precios ...");
    coleccion("mx.com.quezada.web.collection.ListaPreciosDetalleCollection", where,
        onComplete, onError, onFail);
}

var selectedRows;
var sourceGrid;

function creaGridListaPrecios() {
    sourceGrid = {
        localdata: [],
        datafields: [
            {name: "compania", type: "string"},
            {name: "codigo", type: "string"},
            {name: "descripcion", type: "string"},
            {name: "listaprecio", type: "number"},            
            {name: "precio", type: "number"},            
            {name: "modificacion", type: "string"}
        ],
        datatype: "array"
    };
    var cellclass = function (row, columnfield, value) {        
        return "";
    };
    var dataAdapter = new $.jqx.dataAdapter(sourceGrid);
    var $grid = $("<div id=\"grid_listaprecios\"></div>");
    $grid.jqxGrid({
        width: "100%",
        height: "400px",
        altrows: true,
        sortable: true,
        columnsresize: true,
        source: dataAdapter,
        columns: [
            {text: "Compania", datafield: "compania", width: "5%", cellclassname: cellclass},
            {text: "Codigo", datafield: "codigo", width: "15%", cellclassname: cellclass},            
            {text: "Descripcion", datafield: "descripcion", width: "25%", cellclassname: cellclass},            
            {text: "Lista Precio", datafield: "listaprecio", width: "10%", cellclassname: cellclass},
            {text: "Precio", datafield: "precio", width: "10%", cellsformat: "c2", cellsalign: "right", cellclassname: cellclass},
            {text: "Fecha", datafield: "modificacion", width: "15%", cellclassname: cellclass}
        ],
        ready: function() {
            //$grid.jqxGrid("selectrow", 0);
            //$grid.jqxGrid("focus");
        },
        handlekeyboardnavigation: function(event) {
            var key = event.charCode ? event.charCode :
                event.keyCode ? event.keyCode : 0;
            if (key===13) {
                revisaPedido();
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

    $("#listaprecios").append($grid);
}

function muestraListaPrecios(response) {
    sourceGrid.localdata = response;
    selectedRows = new Map();

    var $grid = $("#grid_listaprecios");
    $grid.jqxGrid("updatebounddata", "cells");

    if (response.length>0)
        $grid.jqxGrid("clearselection");
}

function limpiar() {
    
    var $forma =$("#listaprecio-datos");
    limpiaValoresForma($forma);
    filtros = {};

    notify_info("Listo.");
};

function validaDatos() {
    var $form = $("#listaprecio-datos");
    var pass = validaDatosForma($form);
    if (!pass)
        notify_error("Hay errores con los datos, favor de corregirlos.");
    return pass;
};

function guardar() {
    
    if (!validaDatos())
        return;

    var valores = getValoresForma("#listaprecio-datos");

    valores["compania"] = usuario.compania;
    
    var $btn = $("#btn-guardar");

    var onAceptar = function() {
        $btn.focus();
    };
    var onFail = function(err) {
        var msg = "Error al ejecutar la accion en el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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
        var $grid = $("#grid_listaprecios");
        var rowdata = response;

        $grid.jqxGrid("clear");
        obtenListaPrecios();
        /*
        var _rowdata = $grid.jqxGrid("getrowdatabyid", rowdata.flpromocion);
        if (_rowdata) {
            var commit = $grid.jqxGrid("updaterow", rowdata.flpromocion, rowdata);
            $grid.jqxGrid("ensurerowvisible", _rowdata.boundindex);
        } else {
            var commit = $grid.jqxGrid("addrow", rowdata.flpromocion, rowdata, "first");
            $grid.jqxGrid("ensurerowvisible", 0);
        }
        $grid.jqxGrid("clearselection");
        */
        
        limpiar();
    };
    notify_secondary("Agregando el registro de detalle ...");
    accion("mx.com.quezada.web.dao.entity.PrecioListaDAO", "save", JSON.stringify(valores),
        onComplete, onError, onFail);
};

function borrar() {
   
    var $grid = $("#grid_listaprecios");
    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        notify_warning("Debe de seleccionar un rengl&oacute;n.");
        return;
    }

    var valores = $grid.jqxGrid("getrowdata", selectedrowindex);

    var onAceptar = function() {
        borrarDetalleConfirmado(selectedrowindex, valores);
    };
    pregunta("&iquest;Esta seguro de borrar este almacen <b>"+valores.almacen+"</b>?", onAceptar);
};

 function borrarDetalleConfirmado(selectedrowindex, valores) {
    var _this = this;

    var $btn = $("#btn-borrar");

    var onAceptar = function() {
        $btn.focus();
    };
    var onFail = function(err) {
        var msg = "Error al ejecutar la accion en el registro.<br><br><b>("+err.status+") "+err.statusText+"</b>";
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
        var $grid = $("#grid_listaprecios");

        var rowid = $grid.jqxGrid("getrowid", selectedrowindex);
        var commit = $grid.jqxGrid("deleterow", rowid);
        $grid.jqxGrid("ensurerowvisible", 0);
        $grid.jqxGrid("clearselection");

        limpiar();
        obtenListaPrecios();
    };
    notify_secondary("Borrando el registro de detalle ...");
    accion("mx.com.quezada.web.dao.entity.PrecioListaDAO", "delete", JSON.stringify(valores),
        onComplete, onError, onFail);
};


function revisar() {
   
    var $grid = $("#grid_listaprecios");
    var selectedrowindex = $grid.jqxGrid("selectedrowindex");
    if (selectedrowindex===-1) {
        notify_warning("Debe de seleccionar un rengl&oacute;n.");
        return;
    }
    
    var valores = $grid.jqxGrid("getrowdata", selectedrowindex);
    $("#listaprecio-datos [name=compania]").val(valores.compania);
    $("#listaprecio-datos [name=codigo]").val(valores.codigo);
    $("#listaprecio-datos [name=listaprecio]").val(valores.listaprecio);
    $("#listaprecio-datos [name=descripcion]").val(valores.descripcion);
    $("#listaprecio-datos [name=precio]").val(valores.precio);

    //var onAceptar = function() {
    //    borrarDetalleConfirmado(selectedrowindex, valores);
    //};
    //pregunta("&iquest;Esta seguro de borrar este almacen <b>"+valores.almacen+"</b>?", onAceptar);
};

function tengoProducto(record) {
    $("#listaprecio-datos [name=codigo]").val(record.codigo);
    $("#listaprecio-datos [name=descripcion]").val(record.descripcion);

};